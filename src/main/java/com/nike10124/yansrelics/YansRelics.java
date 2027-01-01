package com.nike10124.yansrelics;

import com.mojang.logging.LogUtils;
import com.nike10124.yansrelics.handler.BranchAwakeningHandler;
import com.nike10124.yansrelics.handler.ExistenceSealHandler;
import com.nike10124.yansrelics.handler.RingProtectionHandler;
import com.nike10124.yansrelics.network.YansNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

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

        // 游戏总线的物品效果（指环的生存端、枝条的唤醒仪式）。
        MinecraftForge.EVENT_BUS.register(RingProtectionHandler.class);
        MinecraftForge.EVENT_BUS.register(BranchAwakeningHandler.class);
        MinecraftForge.EVENT_BUS.register(ExistenceSealHandler.class);
        YansNetwork.register();

        modBus.addListener(this::commonSetup);

    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Curios 5 允许「物品自己实现 ICurioItem」，但仍要登记一次，槽位与佩戴判定才会走它。
        event.enqueueWork(() -> {
            CuriosApi.registerCurio(ModItems.ORDINARY_RING.get(), (ICurioItem) ModItems.ORDINARY_RING.get());
            CuriosApi.registerCurio(ModItems.ORDINARY_BRANCH.get(), (ICurioItem) ModItems.ORDINARY_BRANCH.get());
            CuriosApi.registerCurio(ModItems.EXISTENCE_SEAL.get(), (ICurioItem) ModItems.EXISTENCE_SEAL.get());
        });
        LOGGER.info("[{}] 已加载", MODID);
    }
}
