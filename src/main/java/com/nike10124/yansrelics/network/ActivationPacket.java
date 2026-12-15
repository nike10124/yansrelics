package com.nike10124.yansrelics.network;

import com.nike10124.yansrelics.client.ClientActivation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端 → 客户端：把指定物品做一次「图腾式」浮空展示。
 *
 * <p>原版实体事件 35 的浮空物品固定找不死图腾（没有就默认显示一个图腾），
 * 没法换成自定义物品，所以改用这个包。
 */
public final class ActivationPacket {

    private final ItemStack stack;

    public ActivationPacket(ItemStack stack) {
        this.stack = stack;
    }

    public ItemStack stack() {
        return stack;
    }

    public static void encode(ActivationPacket msg, FriendlyByteBuf buf) {
        buf.writeItem(msg.stack);
    }

    public static ActivationPacket decode(FriendlyByteBuf buf) {
        return new ActivationPacket(buf.readItem());
    }

    public static void handle(ActivationPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientActivation.show(msg.stack)));
        context.setPacketHandled(true);
    }
}
