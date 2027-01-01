package com.nike10124.yansrelics;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 创造模式页签。
 *
 * <p>图标用「一枚看似普通的指环」；新物品在 {@code displayItems} 里逐件
 * {@code output.accept(...)}。
 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YansRelics.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.yansrelics.main"))
            .icon(() -> new ItemStack(ModItems.ORDINARY_RING.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.ORDINARY_BRANCH.get());
                output.accept(ModItems.ORDINARY_RING.get());
                output.accept(ModItems.LETHE_WATER.get());
                output.accept(ModItems.EXISTENCE_SEAL.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
