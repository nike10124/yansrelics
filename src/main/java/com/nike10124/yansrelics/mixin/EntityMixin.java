package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 第 4 层的核心：拦 {@code Entity#setRemoved(RemovalReason)}。
 *
 * <p>{@code setRemoved} 是 final 方法，也是 1.20.1 里所有移除路径的<b>唯一收口</b>：
 * {@code discard()}、{@code remove(reason)}、{@code kill()}、{@code ServerLevel#removePlayerImmediately}、
 * 世界层 {@code ServerLevel#removeEntity} 等等最终都走到它（以及 {@code Player#remove} 先跑的那段）。
 * 所以在这里拦，覆盖面比逐个拦 discard/remove 更全。
 *
 * <p>放行条件见 {@link RingProtectionHandler#shouldBlockRemoval}：只有原版自己的移除入口
 * （退服/踢出/关服、重生、换维度）在调用期间打了合法标记才放行；其余一律取消。
 *
 * <p>priority = 900：Mixin 的 {@code MixinInfo.compareTo} 按 priority 升序应用，默认 1000，
 * 数值越小越早应用、注入在 HEAD 的代码也越靠前执行——让我们先于默认优先级的 mixin 生效。
 */
@Mixin(value = Entity.class, priority = 900)
public abstract class EntityMixin {

    @Inject(method = "setRemoved(Lnet/minecraft/world/entity/Entity$RemovalReason;)V",
            at = @At("HEAD"), cancellable = true)
    private void yansrelics$blockIllegalRemoval(Entity.RemovalReason reason, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player
                && RingProtectionHandler.shouldBlockRemoval(player, reason)) {
            ci.cancel();
        }
    }

    @Inject(method = "unsetRemoved()V", at = @At("HEAD"))
    private void yansrelics$onUnsetRemoved(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) {
            RingProtectionHandler.clearLegitRemoved(player);
        }
    }
}
