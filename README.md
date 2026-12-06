# Yan's Relics of the Gods

> 物品填充型模组：武器、工具、**饰品（为主）**、**道具（为主）**。
> Minecraft 1.20.1 / Forge 47；依赖 Curios（必装）、JEI（可选）。

## 构建

```powershell
cmd /c "gradlew.bat build --offline"
```

产物在 `build/libs/yansrelics-<版本>.jar`。

离线依赖：`build.gradle` 里指向本机共享仓库 `D:/MCModDev/forge-mdk/libs-m2/maven`
（由书籍模组的 `design/make_local_m2.py` 生成）。换机器时要改成自己的路径或联网。

## 目录

```
src/main/java/com/nike10124/yansrelics/
├─ YansRelics.java        入口
├─ ModItems.java          全部物品注册
├─ ModCreativeTabs.java   创造页签
├─ item/                  一件物品一个文件
└─ compat/                JEI 等联动
src/main/resources/assets/yansrelics/
├─ lang/{en_us,zh_cn}.json
└─ models/item/*.json     目前用原版贴图占位，换美术后改 layer0
```

## 开发约定

1. **一件物品一个文件**，注册集中在 `ModItems`。
2. **无条件属性写物品侧**：饰品的 `getAttributeModifiers`、装备的默认属性；只有条件型（血量、层数、触发）才进事件。
3. 强度型能力必须给配置开关（`ForgeConfigSpec.BooleanValue` + 中文 comment）。
4. 按玩家 UUID 记账的 Map 要能下线清理。
5. 不硬编码其他模组的类名/实体 ID/字段名；必须特判时在注释标「例外」。
6. 贴图交给外部，代码里只用原版贴图占位。

## 当前内容

| 类别 | 物品 |
| --- | --- |
| 武器 | 神铸之刃 `divine_blade` |
| 工具 | 遗物镐 `relic_pickaxe` |
| 饰品 | 神明护符 `god_charm`（护符栏，+6 攻击 / +4 护甲） |
| 道具 | 神馔 `ambrosia`（随时可吃，回血） |

设计总表见 [`docs/物品设计总表.md`](docs/物品设计总表.md)。
