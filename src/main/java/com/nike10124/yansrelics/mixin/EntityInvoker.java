package com.nike10124.yansrelics.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * 访问 {@code Entity#unsetRemoved()} —— 巡检复原被反射改状态的受保护玩家时用（它不在任何原版公开入口里）。
 */
@Mixin(Entity.class)
public interface EntityInvoker {

    @Invoker("unsetRemoved")
    void yansrelics$unsetRemoved();
}
