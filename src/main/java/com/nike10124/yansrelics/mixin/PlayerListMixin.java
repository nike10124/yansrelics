package com.nike10124.yansrelics.mixin;

import com.nike10124.yansrelics.handler.RingProtectionHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 把原版自己的两个「玩家该走了」入口标记为合法移除上下文：
 * <ul>
 *   <li>{@code PlayerList#remove(ServerPlayer)} —— 退服 / 踢出（{@code disconnect} 最终会来到这）/ 关服；</li>
 *   <li>{@code PlayerList#respawn(ServerPlayer, boolean)} —— 死亡重生（旧实体在这里被 DISCARDED 移除）。</li>
 * </ul>
 * 上下文只在方法执行期间有效；方法里对玩家的移除照常执行，方法外任何来源的移除都会被拦。
 */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {

    @Inject(method = "remove(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"))
    private void yansrelics$beginLegitRemove(ServerPlayer player, CallbackInfo ci) {
        RingProtectionHandler.beginLegitRemoval(player);
    }

    @Inject(method = "remove(Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("RETURN"))
    private void yansrelics$endLegitRemove(ServerPlayer player, CallbackInfo ci) {
        RingProtectionHandler.endLegitRemoval(player);
    }

    @Inject(method = "respawn(Lnet/minecraft/server/level/ServerPlayer;Z)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At("HEAD"))
    private void yansrelics$beginLegitRespawn(ServerPlayer player, boolean keepEverything,
                                              CallbackInfoReturnable<ServerPlayer> cir) {
        RingProtectionHandler.beginLegitRemoval(player);
    }

    @Inject(method = "respawn(Lnet/minecraft/server/level/ServerPlayer;Z)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At("RETURN"))
    private void yansrelics$endLegitRespawn(ServerPlayer player, boolean keepEverything,
                                            CallbackInfoReturnable<ServerPlayer> cir) {
        RingProtectionHandler.endLegitRemoval(player);
    }
}
