package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦下 {@code Player#remove(RemovalReason.KILLED)} —— 绕过伤害管道、直接抹除玩家的写法。
 *
 * <p>为什么只拦 KILLED：原版玩家「重生」（{@code PlayerList#respawn}）与「退服」
 * 走的是 {@code removePlayerImmediately(..., DISCARDED)}，换维度走 {@code CHANGED_DIMENSION}；
 * 这两种必须放行，否则会卡在重生/传送界面。KILLED 在玩家身上没有原版调用点，
 * 只有外部「清除实体」会用到，拦它不会破坏原版行为。
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
            at = @At("HEAD"), cancellable = true)
    private void yansrelics$blockKilledRemoval(Entity.RemovalReason reason, CallbackInfo ci) {
        if (reason == Entity.RemovalReason.KILLED
                && (Object) this instanceof ServerPlayer player
                && RingProtectionHandler.shouldBlockErasure(player)) {
            ci.cancel();
        }
    }
}
