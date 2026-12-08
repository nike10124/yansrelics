package com.nike10124.yansrelics.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 「一枚看似普通的指环」／「不朽之戒」——同一件物品的两副面孔。
 *
 * <p><b>未唤醒</b>：没有效果，只有一行灰字提示。
 * <br><b>唤醒仪式</b>（作者 2026-12-08 定）：指环放副手、主手拿一颗下界之星，右键 →
 * 不死图腾的特效与音效，物品改名为「不朽之戒」，提示改为「佩戴此戒者，登临不朽。」。
 * <br><b>唤醒后</b>：戴上即生效，逻辑在
 * {@link com.nike10124.yansrelics.handler.RingProtectionHandler} 与两个 mixin。
 *
 * <p>状态存在物品 NBT 的 {@value #TAG_AWAKENED} 上，不新增第二件注册物品。
 */
public class OrdinaryRingItem extends Item implements ICurioItem {

    /** 唤醒标记：{@code {Awakened:1b}}。 */
    public static final String TAG_AWAKENED = "Awakened";

    /** 物品启用的实体事件：35 = 不死图腾的粒子/音效/浮空物品。 */
    private static final byte TOTEM_EVENT = 35;

    public OrdinaryRingItem() {
        super(new Properties().stacksTo(1));
    }

    /** 这枚指环是否已经被唤醒（唤醒后才有效果）。 */
    public static boolean isAwakened(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(TAG_AWAKENED);
    }

    /** 唤醒：直接改这枚指环的 NBT。 */
    public static void awaken(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(TAG_AWAKENED, true);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(isAwakened(stack)
                ? "item.yansrelics.immortal_ring"
                : "item.yansrelics.ordinary_ring");
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "ring".equals(slotContext.identifier());
    }

    /**
     * 唤醒仪式：副手指环 + 主手一颗下界之星 + 右键。
     *
     * <p>主手的下界之星没有 use 行为，客户端会接着用副手，所以逻辑挂在副手这边。
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ring = player.getItemInHand(hand);
        if (isAwakened(ring) || hand != InteractionHand.OFF_HAND) {
            return InteractionResultHolder.pass(ring);
        }
        if (!player.getMainHandItem().is(Items.NETHER_STAR)) {
            return InteractionResultHolder.pass(ring);
        }

        if (!level.isClientSide) {
            awaken(ring);
            player.getMainHandItem().shrink(1);
            // 图腾的粒子、音效与浮空物品动画都在客户端处理这个事件。
            level.broadcastEntityEvent(player, TOTEM_EVENT);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    net.minecraft.sounds.SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.yansrelics.ordinary_ring.awakened"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(ring, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!isAwakened(stack)) {
            tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_ring.hint")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        // 装死状态下的那一行「风采」
        tooltip.add(Component.translatable("tooltip.yansrelics.immortal_ring.flavor")
                .withStyle(ChatFormatting.GRAY));

        if (isShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.yansrelics.immortal_ring.header")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.yansrelics.immortal_ring.l1")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.yansrelics.immortal_ring.l2")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    /** 只在客户端读 Shift；用 DistExecutor 保证服务端不会去碰 client 类。 */
    private static boolean isShiftDown() {
        return Boolean.TRUE.equals(DistExecutor.unsafeRunForDist(
                () -> () -> net.minecraft.client.gui.screens.Screen.hasShiftDown(),
                () -> () -> false));
    }
}
