package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 拦下 {@code Entity#discard()} —— 很多「清除实体」的 OP 武器/指令就是循环 discard。
 *
 * <p>纯加法：只有戴着指环的服务端玩家会被拦，其他一切实体、一切情况行为不变。
 * 注意 {@code discard()} 是 final 方法，注入只取消执行、不改变调用方逻辑。
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "discard()V", at = @At("HEAD"), cancellable = true)
    private void yansrelics$blockDiscard(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && RingProtectionHandler.shouldBlockErasure(player)) {
            ci.cancel();
        }
    }
}
