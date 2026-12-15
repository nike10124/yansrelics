package com.nike10124.yansrelics.network;

import com.nike10124.yansrelics.YansRelics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** 本模组唯一的网络通道（服务端 → 客户端）。 */
public final class YansNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(YansRelics.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private static int nextId;

    private YansNetwork() {
    }

    /** 在模组构造里调用（两端都要注册）。 */
    public static void register() {
        CHANNEL.messageBuilder(ActivationPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ActivationPacket::encode)
                .decoder(ActivationPacket::decode)
                .consumerMainThread(ActivationPacket::handle)
                .add();
    }

    /** 让某个玩家客户端展示一件物品的浮空动画。 */
    public static void sendActivation(ServerPlayer player, ItemStack stack) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ActivationPacket(stack));
    }
}
