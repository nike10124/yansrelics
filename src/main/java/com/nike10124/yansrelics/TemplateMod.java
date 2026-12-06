package com.nike10124.yansrelics;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * 模组入口。
 *
 * <p>用 {@code tools/newmod.py} 生成新工程时，包名、modid、类名会一起替换；
 * 手工改造时记得这四处必须一致：本类 {@link #MODID}、{@code gradle.properties} 的 mod_id、
 * {@code META-INF/mods.toml} 的 modId、资源目录 {@code assets/<modid>}。
 */
@Mod(TemplateMod.MODID)
public class TemplateMod {

    /** modid 必须是全小写字母/数字/下划线，且与 gradle.properties、mods.toml 一致。 */
    public static final String MODID = "yansrelics";

    private static final Logger LOGGER = LogUtils.getLogger();

    public TemplateMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::commonSetup);

        // 注册入口都从这里接：
        //  MOD_BUS  -> DeferredRegister（物品/方块/实体/音效/配方序列化器…）
        //  FORGE_BUS -> 事件（玩家 tick、伤害、指令…）
        // 这里留空即可构建；加第一个物品时再建 ModItems 之类的类。
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[{}] common setup 完成", MODID);
    }
}
