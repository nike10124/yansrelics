package com.nike10124.yansrelics.handler;

import com.nike10124.yansrelics.network.YansNetwork;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * 觉醒仪式共用的「特效包」：图腾粒子 + 图腾音效 + 浮空展示**被消耗的那件物品**。
 *
 * <p>不再用原版实体事件 35——那会把浮空物品写死成不死图腾。
 */
public final class RelicActivation {

    private RelicActivation() {
    }

    public static void play(ServerPlayer player, ItemStack consumed) {
        ServerLevel level = player.serverLevel();
        double x = player.getX();
        double y = player.getY() + player.getBbHeight() * 0.5D;
        double z = player.getZ();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 30, 0.45D, 0.45D, 0.45D, 0.1D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        YansNetwork.sendActivation(player, consumed.copyWithCount(1));
    }
}
