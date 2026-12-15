package com.nike10124.yansrelics.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * 客户端表现：让一件物品做原版不死图腾那种「浮空展示」动画。
 *
 * <p>单独成类，保证服务端不会加载 {@code net.minecraft.client.*}。
 */
public final class ClientActivation {

    private ClientActivation() {
    }

    public static void show(ItemStack stack) {
        Minecraft.getInstance().gameRenderer.displayItemActivation(stack);
    }
}
