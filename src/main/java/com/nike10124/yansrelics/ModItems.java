package com.nike10124.yansrelics;

import com.nike10124.yansrelics.item.AmbrosiaItem;
import com.nike10124.yansrelics.item.DivineBladeItem;
import com.nike10124.yansrelics.item.GodCharmItem;
import com.nike10124.yansrelics.item.RelicPickaxeItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 全部物品的注册表。
 *
 * <p>加新物品的流程：在这里加一行 → 在 {@code item/} 下建一个类 → 补
 * {@code assets/yansrelics/models/item/<id>.json} 与两条 lang 键。
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, YansRelics.MODID);

    // ---------------- 武器 ----------------
    /** 神铸之刃：伤害高于下界合金剑，攻速略慢。 */
    public static final RegistryObject<Item> DIVINE_BLADE =
            ITEMS.register("divine_blade", DivineBladeItem::new);

    // ---------------- 工具 ----------------
    /** 遗物镐：挖掘等级与下界合金镐相同。 */
    public static final RegistryObject<Item> RELIC_PICKAXE =
            ITEMS.register("relic_pickaxe", RelicPickaxeItem::new);

    // ---------------- 饰品（核心）----------------
    /** 神明护符：戴在护符栏，提供攻击与护甲加成。 */
    public static final RegistryObject<Item> GOD_CHARM =
            ITEMS.register("god_charm", GodCharmItem::new);

    // ---------------- 道具 ----------------
    /** 神馔：任何时候都能吃的高饱食度食物。 */
    public static final RegistryObject<Item> AMBROSIA =
            ITEMS.register("ambrosia", AmbrosiaItem::new);

    private ModItems() {
    }
}
