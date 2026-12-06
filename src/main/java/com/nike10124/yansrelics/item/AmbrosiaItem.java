package com.nike10124.yansrelics.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 神馔（道具示例）。
 *
 * <p>{@code alwaysEat()} 让它满饱食度也能吃；吃完给短暂的生命恢复。
 * 想改成「一次性消耗品 + 冷却」，在这里重写 {@link #use} 并自行记冷却时间即可。
 */
public class AmbrosiaItem extends Item {

    public AmbrosiaItem() {
        super(new Properties().food(new FoodProperties.Builder()
                .nutrition(8)
                .saturationMod(1.2F)
                .alwaysEat()
                .build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        }
        return result;
    }
}
