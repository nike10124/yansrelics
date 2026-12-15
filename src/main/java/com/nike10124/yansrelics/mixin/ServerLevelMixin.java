package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 配合 {@code ServerPlayer#changeDimension}：它把玩家从当前世界移除（CHANGED_DIMENSION）只发生在
 * {@code isChangingDimension()} 为 true 的窗口里（changeDimension 开头置 true，客户端确认换维度后
 * 才清回 false）。在这个窗口里调 {@code removePlayerImmediately(..., CHANGED_DIMENSION)} 属于原版
 * 换维度流程，放行；窗口外任何人拿 CHANGED_DIMENSION 来移除玩家，照样被 Entity/Player 的闸拦下。
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Inject(method = "removePlayerImmediately(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
            at = @At("HEAD"))
    private void yansrelics$beginLegitDimension(ServerPlayer player, Entity.RemovalReason reason, CallbackInfo ci) {
        if (reason == Entity.RemovalReason.CHANGED_DIMENSION && player.isChangingDimension()) {
            RingProtectionHandler.beginLegitRemoval(player);
        }
    }

    @Inject(method = "removePlayerImmediately(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
            at = @At("RETURN"))
    private void yansrelics$endLegitDimension(ServerPlayer player, Entity.RemovalReason reason, CallbackInfo ci) {
        if (reason == Entity.RemovalReason.CHANGED_DIMENSION && player.isChangingDimension()) {
            RingProtectionHandler.endLegitRemoval(player);
        }
    }
}
