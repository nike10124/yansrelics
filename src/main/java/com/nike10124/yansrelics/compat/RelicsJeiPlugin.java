package com.nike10124.yansrelics.compat;

import com.nike10124.yansrelics.ModItems;
import com.nike10124.yansrelics.YansRelics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * JEI 支持：在物品上按「用途/信息」键能看到一段说明。
 *
 * <p>{@link JeiPlugin} 由 JEI 自己扫描注册，不需要在 {@code mods.toml} 里声明。
 * 缺 JEI 时这个类不会被加载（mods.toml 里已声明为 CLIENT 可选依赖）。
 */
@JeiPlugin
public class RelicsJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = new ResourceLocation(YansRelics.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.GOD_CHARM.get())),
                Component.translatable("jei.yansrelics.god_charm.info"));
        registration.addItemStackInfo(List.of(new ItemStack(ModItems.DIVINE_BLADE.get())),
                Component.translatable("jei.yansrelics.divine_blade.info"));
    }
}
