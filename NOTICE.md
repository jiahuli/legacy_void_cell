# 第三方声明 / Third-Party Notices

本项目（旧版虚空元件 / Legacy Void Cell）本身以 **MIT** 授权发布，源码见本仓库。

本项目的源码**不包含**下列任何项目的代码，仓库与发布产物中也**不再分发**下列项目的
二进制文件。构建时需要它们仅作为 `compileOnly` 编译期依赖（用于解析 Mixin 目标符号），
运行时不打包、不加载。

## ExtendedAE

- 项目：ExtendedAE
- 作者：GlodBlock 及贡献者
- 源码：https://github.com/GlodBlock/ExtendedAE
- 许可：**GNU Lesser General Public License v3.0**（全文见 `LICENSES/LGPL-3.0.txt`）
- 本项目与它的关系：本 mod 在**运行时**通过 Minecraft 的 Mixin 框架修改
  `com.glodblock.github.extendedae.common.inventory.VoidCellInventory#insert`
  中两处方法调用的行为。未复制、未改编其源码，未静态或动态链接其二进制。
- 从何处获取：请自行从上述仓库或 CurseForge / Modrinth 下载，本项目不提供。

## Applied Energistics 2

- 项目：Applied Energistics 2 (AE2)
- 源码：https://github.com/AppliedEnergistics/Applied-Energistics-2
- 许可：**GNU Lesser General Public License v3.0**
- 本项目与它的关系：仅引用其公开 API `appeng.api.stacks.AEKey` 的方法签名作为
  Mixin 注入点描述符，不含其代码。

## AppFlux

- 项目：AppliedFlux (AppFlux)
- 源码：https://github.com/GlodBlock/AppFlux
- 许可：**LGPL-3.0**
- 本项目与它的关系：无代码依赖。仅在文档中说明 FE 换算倍率的来源。

## Minecraft / NeoForge

- Minecraft 版权归 Mojang Studios / Microsoft 所有。
- NeoForge 以 LGPL-2.1 授权。
- 本项目不包含上述任何一方的资源或代码，仅在开发期使用其公开 API。

## LGPL-3.0 合规说明

本项目对 ExtendedAE / AE2 的使用方式属于「使用库的接口」，而非「基于库的作品」：

1. 不分发被修改库的二进制，用户使用自己下载的 ExtendedAE。
2. 不阻碍用户替换 ExtendedAE 版本 —— 本 mod 是独立的 mod jar，用户删除它或更换
   ExtendedAE 均不受限制（这满足 LGPL-3.0 第 4 条关于「可替换库」的要求）。
3. 已随仓库提供 LGPL-3.0 全文，并在 README 与 mod 元数据中显著声明所引用的库及其许可。
4. 本项目全部源码公开，任何人均可审阅、复现构建。
