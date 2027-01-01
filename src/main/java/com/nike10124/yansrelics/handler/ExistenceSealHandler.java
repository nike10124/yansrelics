package com.nike10124.yansrelics.handler;

import com.nike10124.yansrelics.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 「存在之印」的效果：佩戴者每次攻击额外造成一次真实伤害。
 *
 * <p>作者 2026-12-07 定：该伤害固定为<b>目标最大生命值的 10%</b>，不受攻击力、防御、
 * 伤害减免，以及任何手段的限伤影响。
 *
 * <p>为什么挂在 {@link LivingHurtEvent}（{@code receiveCanceled = false}）：
 * <ul>
 *   <li>作者 2027-01-01 定：{@code receiveCanceled = false}，事件被其他模组/机制取消时本效果不生效。</li>
 *   <li>{@code LivingHurtEvent} 在护甲/抗性/吸收结算之前触发，即使盾牌把本次伤害挡到 0，
 *       原版仍会调用 {@code actuallyHurt(source, 0)} 触发它；而 {@code LivingDamageEvent}
 *       在「减到 0 就直接 return」之后才发，盾牌完全格挡时收不到。</li>
 *   <li>额外伤害不走 {@code hurt()}／{@code event.setAmount()}，而是直接 {@code setHealth}：
 *       这样不经过护甲、抗性、伤害吸收，也不经过任何按事件数值做限伤的逻辑。</li>
 *   <li>血量归零后，同一次 {@code hurt()} 的尾部会走正常的
 *       {@code checkTotemDeathProtection → die(source)}，掉落物与击杀归属由原版处理。</li>
 * </ul>
 */
public final class ExistenceSealHandler {

    /** 额外真实伤害占目标最大生命值的比例。 */
    public static final float MAX_HEALTH_RATIO = 0.10F;

    private ExistenceSealHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player attacker)) {
            return;
        }
        if (target == attacker || target.isDeadOrDying()) {
            return;
        }
        if (!isWorn(attacker)) {
            return;
        }

        float extra = target.getMaxHealth() * MAX_HEALTH_RATIO;
        if (extra <= 0.0F) {
            return;
        }
        // 直接扣血：绕过护甲、抗性、伤害吸收与任何事件式限伤；setHealth 自带 0 下限。
        target.setHealth(target.getHealth() - extra);
    }

    /** 玩家身上是否佩戴着存在之印（服务端判定）。 */
    public static boolean isWorn(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.isEquipped(ModItems.EXISTENCE_SEAL.get()))
                .orElse(false);
    }
}
