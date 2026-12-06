package com.nike10124.yansrelics;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 创造模式页签。
 *
 * <p>图标暂用原版书本占位；有第一件物品后把 {@code icon} 换成它，
 * 并在 {@code displayItems} 里逐件 {@code output.accept(...)}。
 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YansRelics.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.yansrelics.main"))
            .icon(() -> new ItemStack(Items.BOOK))
            .displayItems((parameters, output) -> {
                // 物品加入后在这里 accept
            })
            .build());

    private ModCreativeTabs() {
    }
}
