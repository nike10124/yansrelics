package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 第 4 层的巡检点：在 {@code ServerGamePacketListenerImpl#tick()} 开头检查玩家实体是否被绕过移除。
 *
 * <p>玩家实体被移出世界后，实体 tick 不再跑（第 3 层血量巡检管不到），
 * 但网络连接的 tick 仍然每 tick 执行，所以把「防反射绕过」的巡检放在这里。
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void yansrelics$auditRemovedPlayer(CallbackInfo ci) {
        RingProtectionHandler.auditRemovedPlayer(this.player);
    }
}
