# 旧版虚空元件 / Legacy Void Cell

> ## 使用前必读
>
> **本项目的代码与图标均由 AI 生成**，未经人工智能之外的独立审计，不保证绝对正确、安全或无副作用。
>
> **使用前请一定备份存档！** 把 `.minecraft/saves` 整个目录（或至少当前存档文件夹）复制一份到别处，
> 再安装本 mod。本 mod 通过 Mixin 在运行时修改第三方模组（ExtendedAE）的字节码，
> 属于侵入式改动，存在与其它模组冲突、注入失败导致崩溃、进而损坏存档的可能性。
>
> 因使用本 mod 造成的任何数据丢失、存档损坏或其它损失，作者不承担责任。**风险自负。**

把 ExtendedAE「ME 虚空元件」（ME Void Cell）的 FE → 奇点进度换算倍率，回调到削弱前的水平。

- **Minecraft** 1.21.1
- **NeoForge** ≥ 21.1.268
- **ExtendedAE** ≥ 1.21-2.2.43

## 背景

ExtendedAE 从 `1.21-2.2.43` 起，把 `VoidCellInventory#insert` 中的除数从
`AEKey#getAmountPerUnit()` 换成了 `AEKey#getAmountPerOperation()`。
AppFlux 的 FE 键 `perUnit = 1`、`perOperation = 16384`，于是换算倍率直接放大 16384 倍：

| | 每点进度 | 每个奇点 |
|---|---|---|
| 削弱前（本 mod 还原） | 1 FE | 256,000 FE |
| 削弱后（官方现状） | 16,384 FE | 4,194,304,000 FE |

上游作者明确表示不会提供配置开关（见 ExtendedAE issue #677 / #689 / #690），
也没有第三方回调 mod，所以有了这个补丁。

## 做法

本 mod **不新增任何物品、方块或配置**，只做一件事：用 Mixin 把
`VoidCellInventory#insert` 里的两处 `getAmountPerOperation()` 调用
（`safeAmount` 上限计算、`voidEnergy` 累加除数）重定向回 `getAmountPerUnit()`，
逐字还原 2.2.42 的行为。

```java
@Mixin(VoidCellInventory.class)
public class VoidCellInventoryMixin {
    @Redirect(method = "insert", at = @At(value = "INVOKE",
        target = "Lappeng/api/stacks/AEKey;getAmountPerOperation()I", ordinal = 0))
    private int voidCell$perUnitForCap(AEKey key) { return key.getAmountPerUnit(); }

    @Redirect(method = "insert", at = @At(value = "INVOKE",
        target = "Lappeng/api/stacks/AEKey;getAmountPerOperation()I", ordinal = 1))
    private int voidCell$perUnitForEnergy(AEKey key) { return key.getAmountPerUnit(); }
}
```

## 安装

把 `legacy_void_cell-1.0.0.jar` 放进 `mods/`，与 ExtendedAE 一起加载即可。

## 行为说明

- 只影响 `VoidCellInventory#insert` 内的换算，奇点产出、溢出处理等其它逻辑一行未动。
- 单次插入上限随 `getAmountPerUnit()` 一起回退到 `Integer.MAX_VALUE × perUnit`，
  对 FE 即 21.4 亿。这与削弱前的官方行为完全一致，不是本 mod 引入的问题；喂更大的量请分批。
- 装在未削弱的 EAE（≤ 2.2.42）上不会崩，只是没有任何效果。
- Mixin 配置为 `required: true`：注入失败会直接崩溃并报错，不会静默失效。

## 从源码构建

需要 **JDK 21**。

1. 把两个编译期依赖放进 `libs/`（仓库不包含它们，见 `libs/README.md`）：
   - `appliedenergistics2-19.2.20.jar`
   - `ExtendedAE-1.21-2.2.44-neoforge.jar`
2. 构建：

```bash
./gradlew build      # Windows: gradlew.bat build
```

产物在 `build/libs/legacy_void_cell-1.0.0.jar`。

在 IDE 里调试：用 Gradle 任务 `runClient`，前置模组放进 `run/mods/`。

## 项目结构

```
src/main/java/io/github/jiahuli/legacy_void_cell/
├── VoidCell.java                          主类，仅打印一行日志
└── mixin/VoidCellInventoryMixin.java      补丁本体（两个 @Redirect）
src/main/resources/
├── legacy_void_cell.mixins.json                   Mixin 配置
└── legacy_void_cell.png                           模组图标
src/main/templates/META-INF/neoforge.mods.toml   元数据模板（构建时变量替换）
```

## 实现要点（改代码前必读）

1. `AEKey#getAmountPerOperation()` 返回 **int**，描述符是 `()I`。写成 `()J` 会导致注入点
   匹配失败、启动崩溃。
2. `insert` 里有 **两处** 调用，语义不同，两处都必须改；只改一处会让上限与倍率不自洽。
3. 用 `ordinal = 0 / 1` 显式区分注入点，不依赖 Mixin 对多匹配点的默认策略。
4. 不需要 refmap：NeoForge 20.5+ 运行时即 Mojang 官方名。
5. 编译类路径默认不含 Mixin 注解，`build.gradle` 里的 `compileOnly net.fabricmc:sponge-mixin` 不能删。

## 许可与合规

- 本项目源码：**MIT**，见 [LICENSE](LICENSE)。
- 第三方依赖、来源声明与 LGPL-3.0 合规说明：见 [NOTICE.md](NOTICE.md)，LGPL-3.0 全文在
  [LICENSES/LGPL-3.0.txt](LICENSES/LGPL-3.0.txt)。
- 本项目与 ExtendedAE、Applied Energistics 2 的开发者**无隶属关系**，未包含也未再分发
  它们的任何代码或二进制文件。
- "Minecraft" 是 Mojang Studios 的商标，本项目与其无关联。
