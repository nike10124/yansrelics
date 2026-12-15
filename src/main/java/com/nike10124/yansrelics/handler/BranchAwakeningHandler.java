package com.nike10124.yansrelics.handler;

import com.nike10124.yansrelics.item.OrdinaryBranchItem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * 「世界树的枝条」的唤醒仪式。
 *
 * <p>作者 2026-12-15 定：未唤醒的枝条放<b>副手</b>、<b>主手</b>拿一颗附魔金苹果、
 * 且当前生命值不高于最大生命的 10% 时，右键 → 不死图腾的特效与音效，
 * 枝条变成「世界树的枝条」，附魔金苹果消耗一颗。
 *
 * <p>为什么不写在枝条自己的 {@code use()} 里：主手是附魔金苹果时，
 * 原版 {@code Minecraft.startUseItem} 会先去用主手，主手返回「消耗」就直接结束，
 * 副手的 {@code use} 根本轮不到。{@link PlayerInteractEvent.RightClickItem} 在
 * 主手物品 {@code use} 之前触发，而且客户端与服务端都会触发，是唯一合适的入口。
 */
public final class BranchAwakeningHandler {

    /** 实体事件 35 = 不死图腾的粒子、音效与浮空物品（原版 {@code ClientPacketListener} 处理）。 */
    private static final byte TOTEM_EVENT = 35;

    /** 触发仪式所需的生命值比例：不高于最大生命的 10%。 */
    private static final float HEALTH_THRESHOLD = 0.10F;

    private BranchAwakeningHandler() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }

        Player player = event.getEntity();
        ItemStack offhand = player.getOffhandItem();
        if (!(offhand.getItem() instanceof OrdinaryBranchItem) || OrdinaryBranchItem.isAwakened(offhand)) {
            return;
        }
        if (!player.getMainHandItem().is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return;
        }
        if (player.getHealth() > player.getMaxHealth() * HEALTH_THRESHOLD) {
            return;
        }

        // 两端都取消，主手的苹果才不会被吃掉、也不会出现进食动作。
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);

        if (event.getLevel().isClientSide) {
            return;
        }

        OrdinaryBranchItem.awaken(offhand);
        player.getMainHandItem().shrink(1);
        // 服务端只广播事件；粒子、音效、浮空物品都由客户端表现。
        event.getLevel().broadcastEntityEvent(player, TOTEM_EVENT);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.yansrelics.ordinary_branch.awakened"), true);
        }
    }
}
