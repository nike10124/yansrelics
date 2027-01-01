package com.nike10124.yansrelics;

import com.nike10124.yansrelics.item.OrdinaryBranchItem;
import com.nike10124.yansrelics.item.OrdinaryRingItem;
import com.nike10124.yansrelics.item.LetheWaterItem;
import com.nike10124.yansrelics.item.ExistenceSealItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 全部物品的注册表。
 *
 * <p><b>这里是空的，等设计稿。</b>加一件物品的完整步骤：
 * <ol>
 *   <li>在 {@code item/} 下新建一个类（继承 {@code Item} / {@code SwordItem} / 实现 {@code ICurioItem}）；</li>
 *   <li>在本类里加一行 {@code public static final RegistryObject<Item> XXX = ITEMS.register("xxx", XxxItem::new);}</li>
 *   <li>在 {@link ModCreativeTabs#MAIN} 的 {@code displayItems} 里 {@code output.accept(XXX.get());}</li>
 *   <li>补 {@code assets/yansrelics/models/item/xxx.json}（贴图未定时可先用原版：{@code "layer0": "minecraft:item/iron_sword"}）；</li>
 *   <li>补 {@code assets/yansrelics/lang/zh_cn.json} 与 {@code en_us.json} 的 {@code item.yansrelics.xxx}；</li>
 *   <li>{@code cmd /c "gradlew.bat build --offline"}。</li>
 * </ol>
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, YansRelics.MODID);

    // 物品登记在这里，一件一行。

    /** 一段看似普通的枝条（功能未定，先占位）。 */
    public static final RegistryObject<Item> ORDINARY_BRANCH =
            ITEMS.register("ordinary_branch", OrdinaryBranchItem::new);

    /** 一枚看似普通的指环（功能未定，先占位）。 */
    public static final RegistryObject<Item> ORDINARY_RING =
            ITEMS.register("ordinary_ring", OrdinaryRingItem::new);

    /** 忘川之水：使用后清除周围 6 格内所有生物的 AI。 */
    public static final RegistryObject<Item> LETHE_WATER =
            ITEMS.register("lethe_water", LetheWaterItem::new);

    /** 存在之印：饰品；佩戴者每次攻击额外造成目标最大生命值 10% 的真实伤害。 */
    public static final RegistryObject<Item> EXISTENCE_SEAL =
            ITEMS.register("existence_seal", ExistenceSealItem::new);

    private ModItems() {
    }
}
