package com.nike10124.yansrelics.handler;

import com.nike10124.yansrelics.ModItems;
import com.nike10124.yansrelics.item.OrdinaryRingItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 「一枚看似普通的指环」的生存端。
 *
 * <p>作者 2026-12-08 的需求：<b>防止玩家实体被清除、取消玩家死亡事件、生命值不低于 10%</b>。
 * 判定口径照 D:\MCModDev\forge-mdk《如我所书》的生存端——「防清不是简单的不死，
 * 针对的是 OP 级武器的清除实体效果」。
 *
 * <p>三层防护（与书籍模组一致，另外补一层真正拦「抹除实体」的 mixin）：
 * <ol>
 *   <li><b>伤害夹紧</b>（{@link LivingDamageEvent}，LOWEST）：任何伤害最多把血打到 {@code 10% 上限}，
 *       所以 /kill（LivingEntity.kill → hurt(genericKill, MAX)）与虚空都打不死；</li>
 *   <li><b>取消死亡</b>（{@link LivingDeathEvent}，HIGHEST）：万一血还是被扣到 0，直接取消死亡事件
 *       并回填到 10%（这是 Forge 允许的，不是「不可取消」）；</li>
 *   <li><b>每 tick 巡检</b>：别的模组直接 {@code setHealth(0)} 时不走伤害管道，靠巡检兜底；</li>
 *   <li><b>抹除拦截</b>（mixin，见 {@code EntityMixin} / {@code PlayerMixin}）：{@code discard()} 与
 *       {@code remove(KILLED)} 这类绕过伤害管道的「清除实体」直接取消；重生/换维度/退服走的是
 *       DISCARDED / CHANGED_DIMENSION，不受影响。</li>
 * </ol>
 *
 * <p>所有防护只在「戒指戴在身上」且服务端生效，未装备时与原版表现完全一致。
 */
public final class RingProtectionHandler {

    /** 生命值下限：最大生命值的 10%。 */
    public static final float HEALTH_FLOOR_RATIO = 0.10F;

    private RingProtectionHandler() {
    }

    /**
     * 该玩家是否戴着**已唤醒**的指环（服务端判定；Curios 的查询在客户端没有意义）。
     *
     * <p>没唤醒的「看似普通的指环」只有一行提示，不提供任何防护。
     */
    public static boolean isProtected(Player player) {
        if (player.level().isClientSide) {
            return false;
        }
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findFirstCurio(ModItems.ORDINARY_RING.get())
                        .map(slotResult -> OrdinaryRingItem.isAwakened(slotResult.stack()))
                        .orElse(false))
                .orElse(false);
    }

    /** 生命值下限的绝对值。 */
    public static float healthFloor(Player player) {
        return Math.max(0.0F, player.getMaxHealth() * HEALTH_FLOOR_RATIO);
    }

    /**
     * 第 1 层：伤害夹紧。
     *
     * <p>放在 LOWEST + receiveCanceled，其他模组把事件取消了也无所谓——我们要的是「最终扣多少血」。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !isProtected(player)) {
            return;
        }
        float floor = healthFloor(player);
        float allowed = Math.max(0.0F, player.getHealth() - floor);
        if (event.getAmount() > allowed) {
            event.setAmount(allowed);
        }
    }

    /**
     * 第 2 层：取消死亡事件。
     *
     * <p>{@code LivingDeathEvent} 在 Forge 里是可取消的（{@code LivingEntity.die} 开头就检查
     * {@code ForgeHooks.onLivingDeath}），所以直接取消 + 回填血量即可，不需要图腾那套绕路。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || !isProtected(player)) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(healthFloor(player));
        if (player instanceof ServerPlayer) {
            player.displayClientMessage(
                    Component.translatable("message.yansrelics.ordinary_ring.saved"), true);
        }
    }

    /**
     * 第 3 层：每 tick 巡检。
     *
     * <p>别的模组直接 {@code player.setHealth(0)} 时不会触发任何伤害事件；这里只做「血量被压到
     * 下限以下」的兜底，不参与正常伤害结算（正常伤害已被第 1 层夹住）。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Player player = event.player;
        if (!isProtected(player)) {
            return;
        }
        float floor = healthFloor(player);
        if (player.getHealth() <= 0.0F || player.getHealth() < floor) {
            player.setHealth(Math.max(floor, 1.0F));
            if (player instanceof ServerPlayer) {
                player.displayClientMessage(
                        Component.translatable("message.yansrelics.ordinary_ring.saved"), true);
            }
        }
    }

    /** 供 mixin 使用：这个玩家是否应该免疫「实体被抹除」。 */
    public static boolean shouldBlockErasure(Player player) {
        return isProtected(player) && !player.isDeadOrDying();
    }
}
