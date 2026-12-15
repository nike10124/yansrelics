package com.nike10124.yansrelics.item;

import com.nike10124.yansrelics.ModItems;
import com.nike10124.yansrelics.util.Tooltips;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 「一段看似普通的枝条」／「世界树的枝条」——同一件物品的两副面孔。
 *
 * <p><b>未唤醒</b>：没有效果，只有一行灰字提示。
 * <br><b>唤醒仪式</b>（作者 2026-12-15 定）：副手枝条、主手附魔金苹果、生命值不高于
 * 最大生命的 10% 时右键 → 图腾特效音效；附魔金苹果消耗一颗，枝条更名为
 * 「世界树的枝条」，提示改为「怀抱此物者，注入生机。」。
 * <br><b>唤醒后</b>：戴上（Curios 的 {@code charm} 槽）才生效：通过食物恢复生命值时，
 * 原本「1 点血」的单位换成 <b>3% 最大生命值</b>（不低于 1 点）。换算在
 * {@link com.nike10124.yansrelics.handler.FoodHealing}，注入点见
 * {@code mixin/FoodDataMixin}。
 *
 * <p>状态存在物品 NBT 的 {@value #TAG_AWAKENED} 上，不新增第二件注册物品。
 */
public class OrdinaryBranchItem extends Item implements ICurioItem {

    /** 唤醒标记：{@code {Awakened:1b}}。 */
    public static final String TAG_AWAKENED = "Awakened";

    /** 觉醒后风味文字的渐变色：嫩绿 → 暖金。 */
    private static final int FLAVOR_FROM = 0x52E06B;
    private static final int FLAVOR_TO = 0xFFE97A;

    public OrdinaryBranchItem() {
        super(new Properties().stacksTo(1));
    }

    /** 这根枝条是否已经被唤醒（唤醒后才有效果）。 */
    public static boolean isAwakened(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(TAG_AWAKENED);
    }

    /** 唤醒：直接改这根枝条的 NBT。 */
    public static void awaken(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(TAG_AWAKENED, true);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(isAwakened(stack)
                ? "item.yansrelics.world_tree_branch"
                : "item.yansrelics.ordinary_branch");
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return isAwakened(stack) ? Rarity.EPIC : super.getRarity(stack);
    }

    /**
     * 玩家身上是否戴着这根**已唤醒**的枝条（服务端判定）。
     *
     * <p>没唤醒的枝条只有一行提示，不提供任何效果。
     */
    public static boolean isWorn(Player player) {
        if (player.level().isClientSide) {
            return false;
        }
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findFirstCurio(ModItems.ORDINARY_BRANCH.get())
                        .map(slotResult -> isAwakened(slotResult.stack()))
                        .orElse(false))
                .orElse(false);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "charm".equals(slotContext.identifier());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!isAwakened(stack)) {
            tooltip.add(Component.translatable("tooltip.yansrelics.ordinary_branch.hint")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Tooltips.gradient(
                Component.translatable("tooltip.yansrelics.world_tree_branch.flavor").getString(),
                FLAVOR_FROM, FLAVOR_TO));

        if (Tooltips.isShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.yansrelics.world_tree_branch.header")
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("tooltip.yansrelics.world_tree_branch.l1")
                    .withStyle(style -> style.withColor(0x8FE39A)));
        }
    }
}
