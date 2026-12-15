# Yan's Relics of the Gods

物品填充型模组（武器 / 工具 / **饰品为主** / **道具为主**）。
Minecraft 1.20.1 · Forge 47 · 依赖 Curios（必装）、JEI（可选）。
仓库：<https://github.com/nike10124/yansrelics>

> **当前状态：可构建**。三件物品均已实装：`ordinary_ring`（一枚看似普通的指环）唤醒后防清除、免死、血量下限 10%；`ordinary_branch`（一段看似普通的枝条）唤醒后戴着时食物回血改为按最大生命值 3% 结算（不低于 1 点）；`lethe_water`（忘川之水）使用后消耗，清除周围 6 格内所有生物的 AI（范围内没有生物时作用于最近的一只）。
> 设计方向、首批清单由作者给，见 [`docs/交接.md`](docs/交接.md)。

## 构建

```powershell
cmd /c "gradlew.bat build --offline"
```

产物：`build/libs/yansrelics-<版本>.jar`。
离线依赖指向 `D:/MCModDev/forge-mdk/libs-m2/maven`（换机器要改 `build.gradle` 或联网）。

## 目录

```
src/main/java/com/nike10124/yansrelics/
├─ YansRelics.java        入口
├─ ModItems.java          物品注册表
├─ ModCreativeTabs.java   创造页签
├─ item/                  一件物品一个文件
├─ handler/               物品效果（事件驱动）
└─ mixin/                 需要拦原版方法时（EntityMixin / PlayerMixin）
src/main/resources/assets/yansrelics/lang/{zh_cn,en_us}.json
src/main/resources/data/yansrelics/curios/entities/player.json
src/main/resources/data/curios/tags/items/{ring,charm}.json
```

## 开发约定

> 硬性要求（报错必须修根因、mixin 不许降级跳过、功能 1:1 实现、不擅自改原版）见 [`docs/交接.md`](docs/交接.md) 第 0 节。

1. 一件物品一个文件，注册集中在 `ModItems`。
2. 无条件属性写物品侧（饰品的 `getAttributeModifiers`），条件型效果才进事件。
3. 强度型能力给配置开关（`ForgeConfigSpec` + 中文 comment）。
4. 不硬编码其他模组的类名/实体 ID；必须特判时注释标「例外」。
5. 贴图交给外部，代码里用原版贴图占位。
