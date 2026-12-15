package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 把 {@code ServerPlayer#teleportTo(ServerLevel, x, y, z, yaw, pitch)}（跨维度 /tp）标记为合法移除上下文。
 * 方法内部用 {@code serverLevel().removePlayerImmediately(this, CHANGED_DIMENSION)} 再 {@code revive()}。
 *
 * <p>目标方法签名不写全：Forge 给 {@code changeDimension} 加了 {@code ITeleporter} 参数，
 * Mixin 注解处理器在 refmap 里找不到它的混淆映射（编译期报 Unable to locate obfuscation mapping）；
 * 所以换维度走 {@code changeDimension} 的那条路径由 {@link ServerLevelMixin} 配合
 * {@code isChangingDimension()} 标记，这里只管 {@code teleportTo}。
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("HEAD"))
    private void yansrelics$beginLegitTeleport(ServerLevel level, double x, double y, double z,
                                               float yaw, float pitch, CallbackInfo ci) {
        RingProtectionHandler.beginLegitRemoval((ServerPlayer) (Object) this);
    }

    @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V", at = @At("RETURN"))
    private void yansrelics$endLegitTeleport(ServerLevel level, double x, double y, double z,
                                             float yaw, float pitch, CallbackInfo ci) {
        RingProtectionHandler.endLegitRemoval((ServerPlayer) (Object) this);
    }
}
