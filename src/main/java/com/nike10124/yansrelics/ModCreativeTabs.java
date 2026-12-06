package com.nike10124.yansrelics;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** 创造模式页签。 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YansRelics.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.yansrelics.main"))
            .icon(() -> new ItemStack(ModItems.GOD_CHARM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.DIVINE_BLADE.get());
                output.accept(ModItems.RELIC_PICKAXE.get());
                output.accept(ModItems.GOD_CHARM.get());
                output.accept(ModItems.AMBROSIA.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
