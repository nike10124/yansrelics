package com.nike10124.yansrelics.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import com.nike10124.yansrelics.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 「一段看似普通的枝条」。
 *
 * <p>作者 2026-12-08 定的效果：通过食物恢复生命值时，原本「1 点血」的单位换成
 * <b>3% 最大生命值</b>（不低于 1 点）。换算在
 * {@link com.nike10124.yansrelics.handler.FoodHealing}，注入点见
 * {@code mixin/FoodDataMixin}。
 *
 * <p>要戴在饰品栏的 {@code charm}（挂饰）槽里才生效。
 */
public class OrdinaryBranchItem extends Item implements ICurioItem {

    public OrdinaryBranchItem() {
        super(new Properties().stacksTo(1));
    }

    /** 玩家身上是否戴着这根枝条（服务端判定）。 */
    public static boolean isWorn(Player player) {
        if (player.level().isClientSide) {
            return false;
        }
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(ModItems.ORDINARY_BRANCH.get()))
                .orElse(false);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "charm".equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_branch.l1")
                .withStyle(ChatFormatting.GRAY));
    }
}
