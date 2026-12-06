package com.nike10124.yansrelics.item;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * 神明护符（饰品示例）。
 *
 * <p>这个类演示了本模组饰品的三条约定：
 * <ol>
 *   <li>限制栏位用 {@link #canEquip}（护符栏 {@code charm}）；</li>
 *   <li><b>无条件属性一律写在 {@link #getAttributeModifiers} 里</b>，这样 Curios 面板的
 *       「当装备在护符栏：」会自动显示，不需要自己拼 tooltip、也不会重复叠加；</li>
 *   <li>每个属性用固定 UUID（{@link #id(String)}），避免反复装备时堆积修饰符。</li>
 * </ol>
 */
public class GodCharmItem extends Item implements ICurioItem {

    private static final double BONUS_ATTACK = 6.0D;
    private static final double BONUS_ARMOR = 4.0D;

    public GodCharmItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return "charm".equals(slotContext.identifier());
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = ArrayListMultimap.create();
        map.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                id("god_charm_attack"), "yansrelics_god_charm", BONUS_ATTACK, AttributeModifier.Operation.ADDITION));
        map.put(Attributes.ARMOR, new AttributeModifier(
                id("god_charm_armor"), "yansrelics_god_charm", BONUS_ARMOR, AttributeModifier.Operation.ADDITION));
        return map;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.yansrelics.god_charm.line1").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    /** 固定 UUID：同一个 key 永远得到同一个 id，重复装备不会堆出第二条修饰符。 */
    private static UUID id(String key) {
        return UUID.nameUUIDFromBytes(("yansrelics:" + key).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
