package com.nike10124.yansrelics.handler;

import com.mojang.logging.LogUtils;
import com.nike10124.yansrelics.ModItems;
import com.nike10124.yansrelics.item.OrdinaryRingItem;
import com.nike10124.yansrelics.mixin.EntityInvoker;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 「一枚看似普通的指环」的生存端。
 *
 * <p>作者 2026-12-08 的需求：<b>防止玩家实体被清除、取消死亡事件、生命值不低于 10%</b>。
 * 判定口径照 D:\MCModDev\forge-mdk《如我所书》的生存端——「防清不是简单的不死，
 * 针对的是 OP 级武器的清除实体效果」。
 *
 * <p>四层防护（前 3 层管「杀死」，第 4 层管「抹除实体」）：
 * <ol>
 *   <li><b>伤害夹紧</b>（{@link LivingDamageEvent}，LOWEST）：任何伤害最多把血打到 {@code 10% 上限}，
 *       所以 /kill（LivingEntity.kill → hurt(genericKill, MAX)）与虚空都打不死；</li>
 *   <li><b>取消死亡</b>（{@link LivingDeathEvent}，HIGHEST）：万一血还是被扣到 0，直接取消死亡事件
 *       并回填到 10%（这是 Forge 允许的，不是「不可取消」）；</li>
 *   <li><b>每 tick 巡检</b>：别的模组直接 {@code setHealth(0)} 时不走伤害管道，靠巡检兜底；</li>
 *   <li><b>抹除拦截</b>（mixin）：在 {@code Entity#setRemoved(RemovalReason)} 这个<b>唯一收口</b>
 *       拦下所有对受保护玩家的移除（discard / remove / kill / 世界层摘除都会走到它），并在
 *       {@code Player#remove} 再兜一层防止 {@code invalidateCaps()} 之类副作用先跑；
 *       <b>只有原版自己的四个「合法移除入口」被放行</b>：{@code PlayerList#remove}（退服/踢出/关服）、
 *       {@code PlayerList#respawn}（重生）、{@code ServerPlayer#changeDimension}、{@code ServerPlayer#teleportTo}
 *       （换维度）；另外每 tick 巡检 {@code isRemoved()}，发现被反射直接改状态绕过的，当场复原。</li>
 * </ol>
 *
 * <p>所有防护只在「戒指戴在身上」且服务端生效，未装备时与原版表现完全一致。
 */
public final class RingProtectionHandler {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** 生命值下限：最大生命值的 10%。 */
    public static final float HEALTH_FLOOR_RATIO = 0.10F;

    /**
     * 「当前处于合法移除流程中」的玩家栈（线程本地，服务端主线程使用）。
     * 只有原版自己的移除入口会在调用期间把玩家放进来，其它任何来源的 remove/setRemoved 都会被拦。
     */
    private static final ThreadLocal<Map<ServerPlayer, Integer>> LEGIT_REMOVAL =
            ThreadLocal.withInitial(IdentityHashMap::new);

    /** 已经被「合法移除」放行的玩家实体（弱引用），tick 巡检看到它们不会误复活。 */
    private static final Set<Entity> LEGIT_REMOVED =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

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
     * {@code ForgeHooks.onLivingDeath}），所以直接取消 + 回填血量即可。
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
     * 第 3 层：每 tick 巡检血量。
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

    // ---------------------------------------------------------------------
    // 第 4 层：抹除拦截
    // ---------------------------------------------------------------------

    /** 某个原版入口进入「合法移除」上下文。 */
    public static void beginLegitRemoval(ServerPlayer player) {
        LEGIT_REMOVAL.get().merge(player, 1, Integer::sum);
    }

    /** 对应的退出（与 {@link #beginLegitRemoval} 成对调用）。 */
    public static void endLegitRemoval(ServerPlayer player) {
        Map<ServerPlayer, Integer> map = LEGIT_REMOVAL.get();
        Integer count = map.get(player);
        if (count == null) {
            return;
        }
        if (count <= 1) {
            map.remove(player);
            if (map.isEmpty()) {
                LEGIT_REMOVAL.remove();
            }
        } else {
            map.put(player, count - 1);
        }
    }

    /** 该玩家此刻是否正处在原版自己的「合法移除」调用里（同线程）。 */
    public static boolean isInLegitRemoval(Player player) {
        Integer count = LEGIT_REMOVAL.get().get(player);
        return count != null && count > 0;
    }

    /** 记下「这个实体是被合法入口移除的」，供 tick 巡检跳过。 */
    public static void markLegitRemoved(Entity entity) {
        LEGIT_REMOVED.add(entity);
    }

    /** 实体复活（{@code unsetRemoved}）时清掉合法移除标记，之后若再被非法移除会被巡检抓回来。 */
    public static void clearLegitRemoved(Entity entity) {
        LEGIT_REMOVED.remove(entity);
    }

    /** 是否已经被原版合法入口移除过。 */
    public static boolean isLegitRemoved(Entity entity) {
        return LEGIT_REMOVED.contains(entity);
    }

    /**
     * mixin 用：这次移除该不该拦。
     *
     * <p>拦的条件只有三条：有具体的 RemovalReason（null 不是正常移除）、玩家戴着已唤醒的指环、
     * 且当前不在任何原版合法入口的上下文里。合法入口放行时顺手打上合法标记。
     */
    public static boolean shouldBlockRemoval(ServerPlayer player, Entity.RemovalReason reason) {
        if (reason == null || !isProtected(player)) {
            return false;
        }
        if (isInLegitRemoval(player)) {
            markLegitRemoved(player);
            return false;
        }
        LOGGER.debug("[yansrelics] 拦下了对受保护玩家 {} 的移除（reason={}）", player.getGameProfile().getName(), reason);
        return true;
    }

    /**
     * 第 4 层巡检：在 {@code ServerGamePacketListenerImpl#tick} 里调（玩家实体被非法移除后它仍会跑）。
     *
     * <p>用反射/Unsafe 直接改 {@code removalReason} 字段、或绕过我们 mixin 的移除路径，会在这里被
     * 当场复原（{@code unsetRemoved}）；若实体已被摘出世界，再尝试重新加回。
     */
    public static void auditRemovedPlayer(ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (!player.isRemoved()) {
            // 已经不在移除状态：清掉旧的合法移除标记，保证之后的非法移除能被抓到
            clearLegitRemoved(player);
            return;
        }
        if (isInLegitRemoval(player) || isLegitRemoved(player) || !isProtected(player)) {
            return;
        }
        restoreErasedPlayer(player);
    }

    private static void restoreErasedPlayer(ServerPlayer player) {
        ((EntityInvoker) player).yansrelics$unsetRemoved();
        ServerLevel level = player.serverLevel();
        boolean reAdded = true;
        if (level.getEntity(player.getId()) != player) {
            reAdded = level.addFreshEntity(player);
        }
        LOGGER.warn("[yansrelics] 检测到受保护玩家 {} 被绕过移除，已复原（重新加回世界={}）",
                player.getGameProfile().getName(), reAdded);
        player.displayClientMessage(
                Component.translatable("message.yansrelics.ordinary_ring.saved"), true);
    }
}
