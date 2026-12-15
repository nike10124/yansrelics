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
 * 拦 {@code Player#remove(RemovalReason)} —— 任何 reason 都要审。
 *
 * <p>之前只拦 KILLED（为了放行重生/退服的 DISCARDED），但攻击方可以传 DISCARDED/UNLOADED_* 把玩家移掉，
 * 效果是卡重生界面 / 强制退服。现在改成：只要戴着已唤醒的指环、且不在原版合法移除入口的上下文里，
 * 任何非 null reason 都取消。{@code super.remove(reason)} 之后的 {@code invalidateCaps()}、
 * {@code inventoryMenu.removed(this)}、关容器 等副作用也不会发生。
 *
 * <p>{@code setRemoved} 那边（{@link EntityMixin}）还有一道同样的闸，覆盖不经过 Player#remove 的直接调用。
 */
@Mixin(value = Player.class, priority = 900)
public abstract class PlayerMixin {

    @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
            at = @At("HEAD"), cancellable = true)
    private void yansrelics$blockRemoval(Entity.RemovalReason reason, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player
                && RingProtectionHandler.shouldBlockRemoval(player, reason)) {
            ci.cancel();
        }
    }
}
