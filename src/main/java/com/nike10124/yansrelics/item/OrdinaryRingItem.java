package com.nike10124.yansrelics.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 「一枚看似普通的指环」。
 *
 * <p>作者 2026-12-08 定的效果：<b>防止玩家实体被清除、取消玩家死亡事件、生命值不会低于 10%</b>。
 * 判定口径照《如我所书》生存端——防的是 OP 级武器的「清除实体」效果，而不是简单的无敌。
 *
 * <p>放在 Curios 的 ring 栏，逻辑在 {@link com.nike10124.yansrelics.handler.RingProtectionHandler}
 * 与两个 mixin（{@code EntityMixin} / {@code PlayerMixin}）。
 * 物品本身只负责栏位与提示；代价（戴它就必然不死）后续若需要再加。
 */
public class OrdinaryRingItem extends Item implements ICurioItem {

    public OrdinaryRingItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "ring".equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_ring.l1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_ring.l2").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_ring.l3").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_ring.l4").withStyle(ChatFormatting.DARK_GRAY));
    }
}
