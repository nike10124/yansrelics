package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.FoodHealing;
import com.nike10124.yansrelics.item.OrdinaryBranchItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 「一段看似普通的枝条」：把食物回血里的回血调用改道到 {@link FoodHealing}。
 *
 * <p>只改 {@code FoodData.tick(Player)} 里的两处 {@code player.heal(...)}：
 * 饱和回血（每 10 tick）与饥饿值回血（每 80 tick）。金苹果的瞬发治疗不在这里，
 * 不会被动到。
 *
 * <p>没有 Forge 事件能区分「这条血量是食物回复的」，所以只能注入这个方法。
 */
@Mixin(FoodData.class)
public class FoodDataMixin {

    @Redirect(
            method = "tick(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V"))
    private void yansrelics$healFromFood(Player player, float amount) {
        if (!player.level().isClientSide && OrdinaryBranchItem.isWorn(player)) {
            player.heal(FoodHealing.scale(amount, player.getMaxHealth()));
        } else {
            player.heal(amount);
        }
    }
}
