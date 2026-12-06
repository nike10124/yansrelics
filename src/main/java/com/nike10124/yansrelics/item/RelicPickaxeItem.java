package com.nike10124.yansrelics.item;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;

/**
 * 遗物镐。
 *
 * <p>挖掘等级同下界合金；附魔能力（{@link net.minecraft.world.item.Tier#getEnchantmentValue()}）沿用原版层级，
 * 后续想做成独立材料体系时，把这里换成自己的 {@code Tier} 实现即可。
 */
public class RelicPickaxeItem extends PickaxeItem {

    public RelicPickaxeItem() {
        super(Tiers.NETHERITE, 1, -2.8F, new Properties().fireResistant());
    }
}
