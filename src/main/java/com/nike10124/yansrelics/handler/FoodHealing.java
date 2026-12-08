package com.nike10124.yansrelics.handler;

/**
 * 「一段看似普通的枝条」的回血换算.
 *
 * <p>作者 2026-12-08 定：食物回血（自然恢复的两条路径，饱和回血 + 饥饿值回血）
 * 原本每次回「1 点血」的单位，换成 <b>3% 最大生命值</b>；这个单位本身不低于 1 点。
 *
 * <p>原版的两条路径回血量并不一样：
 * <ul>
 *   <li>饱和回血：每 10 tick 回 {@code min(饱和值, 6) / 6} 点（0~1 的分数），</li>
 *   <li>饥饿值回血：每 80 tick 回 1.0 点。</li>
 * </ul>
 * 所以这里保留原版的比例，只把「1 点」这个单位放大成 {@link #unit(float)}：
 * 满饥饿饱食时单击回 1 点，枝条把它变成 3% 最大生命值。
 *
 * <p>金苹果的瞬发 {@code heal} 不走这里，保持原版。
 */
public final class FoodHealing {

    /** 每次回血的单位 = 最大生命值的 3%。 */
    public static final float RATIO = 0.03F;

    /** 单位下限：无论如何不低于 1 点（作者要求「不会低于一滴血」）。 */
    public static final float MIN_UNIT = 1.0F;

    private FoodHealing() {
    }

    /** 一根「1 点血」在某个最大生命值下值多少点。 */
    public static float unit(float maxHealth) {
        return Math.max(MIN_UNIT, maxHealth * RATIO);
    }

    /** 把原版的回血量按单位换算。 */
    public static float scale(float vanillaAmount, float maxHealth) {
        return vanillaAmount * unit(maxHealth);
    }
}
