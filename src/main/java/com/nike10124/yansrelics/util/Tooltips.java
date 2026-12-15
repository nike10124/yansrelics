package com.nike10124.yansrelics.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.fml.DistExecutor;

/**
 * 客户端 tooltip 的小工具：Shift 判定、逐字渐变文本。
 *
 * <p>服务端上没有客户端类，所以 {@link #isShiftDown()} 用 {@link DistExecutor}
 * 把 {@code Screen} 的引用挡在客户端那一侧。
 */
public final class Tooltips {

    private Tooltips() {
    }

    /** 玩家是否按着 Shift（服务端恒为 false）。 */
    public static boolean isShiftDown() {
        return Boolean.TRUE.equals(DistExecutor.unsafeRunForDist(
                () -> () -> net.minecraft.client.gui.screens.Screen.hasShiftDown(),
                () -> () -> false));
    }

    /**
     * 把一段文字按 RGB 从 {@code from} 逐字渐变到 {@code to}。
     *
     * <p>每个字符一个 {@link Component}，颜色线性插值；中文按 1 字 1 步。
     */
    public static Component gradient(String text, int from, int to) {
        MutableComponent out = Component.empty();
        int n = text.length();
        for (int i = 0; i < n; i++) {
            float t = n <= 1 ? 0.0F : (float) i / (float) (n - 1);
            out.append(Component.literal(String.valueOf(text.charAt(i)))
                    .withStyle(style -> style.withColor(lerpColor(from, to, t))));
        }
        return out;
    }

    /** 两个 0xRRGGBB 颜色之间按 t（0~1）线性插值。 */
    public static int lerpColor(int from, int to, float t) {
        int fr = (from >> 16) & 0xFF;
        int fg = (from >> 8) & 0xFF;
        int fb = from & 0xFF;
        int tr = (to >> 16) & 0xFF;
        int tg = (to >> 8) & 0xFF;
        int tb = to & 0xFF;
        int r = Math.round(fr + (tr - fr) * t);
        int g = Math.round(fg + (tg - fg) * t);
        int b = Math.round(fb + (tb - fb) * t);
        return (r << 16) | (g << 8) | b;
    }
}
