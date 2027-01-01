package com.nike10124.yansrelics.item;

import com.nike10124.yansrelics.util.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 「忘川之水」——使用后消耗的消耗品。
 *
 * <p>作者 2026-12-15 定：清除以使用者为圆心、半径 {@value #RADIUS} 格内所有生物的 AI；
 * 若范围内没有任何生物，则取消距离限制，固定作用于离玩家最近的那一个生物。
 * 这里「生物」指带 AI 的 {@link Mob}（玩家与盔甲架之类没有 AI 的实体不算）。
 */
public class LetheWaterItem extends Item {

    /** 作用半径（格）。 */
    public static final double RADIUS = 6.0;

    /** 介绍文字的渐变色：河水深蓝 → 浅青。 */
    private static final int DESCRIPTION_FROM = 0x4A6FD4;
    private static final int DESCRIPTION_TO = 0xB8F2FF;

    public LetheWaterItem() {
        super(new Properties().stacksTo(16));
    }

    /** 作者 2027-01-01 定：忘川之水为史诗稀有度。 */
    @Override
    public Rarity getRarity(ItemStack stack) {
        return Rarity.EPIC;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            clearMinds(level, player);
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** 清除范围内所有生物的 AI；范围内一个都没有时退回到「全场最近的一只」。 */
    private static void clearMinds(Level level, Player player) {
        double radiusSqr = RADIUS * RADIUS;
        List<Mob> nearby = level.getEntitiesOfClass(Mob.class,
                player.getBoundingBox().inflate(RADIUS),
                mob -> mob.isAlive() && mob.distanceToSqr(player) <= radiusSqr);
        if (!nearby.isEmpty()) {
            for (Mob mob : nearby) {
                mob.setNoAi(true);
            }
            return;
        }

        Mob nearest = null;
        double nearestDistSqr = Double.MAX_VALUE;
        if (level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (!(entity instanceof Mob mob) || !mob.isAlive()) {
                    continue;
                }
                double distSqr = mob.distanceToSqr(player);
                if (distSqr < nearestDistSqr) {
                    nearestDistSqr = distSqr;
                    nearest = mob;
                }
            }
        }
        if (nearest != null) {
            nearest.setNoAi(true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Tooltips.gradient(
                Component.translatable("tooltip.yansrelics.lethe_water.description").getString(),
                DESCRIPTION_FROM, DESCRIPTION_TO));
        if (Tooltips.isShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.yansrelics.lethe_water.header")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.yansrelics.lethe_water.l1")
                    .withStyle(style -> style.withColor(0x8FD8FF)));
            tooltip.add(Component.translatable("tooltip.yansrelics.lethe_water.l2")
                    .withStyle(style -> style.withColor(0x8FD8FF)));
        }
    }
}
