package com.nike10124.yansrelics.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 神铸之刃。
 *
 * <p>数值取向：比下界合金剑（伤害 8、攻速 1.6）更痛但更慢 ——
 * 伤害 9（{@code attackDamage = 5} + 基础 4 = 9）、攻速 1.2。
 */
public class DivineBladeItem extends SwordItem {

    public DivineBladeItem() {
        super(Tiers.NETHERITE, 5, -2.8F, new Properties().fireResistant());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.yansrelics.divine_blade.line1").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
