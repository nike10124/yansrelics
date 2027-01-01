package com.nike10124.yansrelics.item;

import com.nike10124.yansrelics.util.Tooltips;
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
 * 「存在之印」——佩戴在 Curios 的通用 {@code curio} 槽（预设槽位与图标）。
 *
 * <p>作者 2026-12-07 定：佩戴者每次攻击额外造成一次真实伤害，固定为目标最大生命值的 10%，
 * 不受攻击力、防御、伤害减免与任何限伤影响。实现见
 * {@link com.nike10124.yansrelics.handler.ExistenceSealHandler}。
 */
public class ExistenceSealItem extends Item implements ICurioItem {

    public ExistenceSealItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "curio".equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.yansrelics.existence_seal.description")
                .withStyle(ChatFormatting.GRAY));
        if (Tooltips.isShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.yansrelics.existence_seal.header")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.yansrelics.existence_seal.l1")
                    .withStyle(style -> style.withColor(0xC9A6FF)));
        }
    }
}
