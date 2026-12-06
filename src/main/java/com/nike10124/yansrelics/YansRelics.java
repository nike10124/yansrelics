package com.nike10124.yansrelics;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * 《Yan's Relics of the Gods》入口。
 *
 * <p>定位：物品填充型模组 —— 武器、工具、饰品（为主）、道具（为主）。
 * 约定：一件物品一个文件（见 {@code item/} 包），注册集中在 {@link ModItems}。
 */
@Mod(YansRelics.MODID)
public class YansRelics {

    public static final String MODID = "yansrelics";

    private static final Logger LOGGER = LogUtils.getLogger();

    public YansRelics() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[{}] 已加载", MODID);
    }
}
