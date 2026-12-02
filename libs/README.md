# libs/ —— 编译期依赖（不入库）

本目录需要手动放入两个 jar，仅用于编译期解析 Mixin 注入点符号。
**不参与打包，不随仓库分发，也不进 `build/libs` 产物。**

| 文件 | 来源 |
|---|---|
| `appliedenergistics2-19.2.20.jar` | https://modrinth.com/mod/ae2 （1.21.1 / NeoForge 版本） |
| `ExtendedAE-1.21-2.2.44-neoforge.jar` | https://github.com/GlodBlock/ExtendedAE/releases 或 CurseForge / Modrinth |

之所以不入库：两者分别以 LGPL-3.0 授权，公开仓库不应再分发他人二进制；
`build.gradle` 用的是 `compileOnly files(...)`，运行时由玩家自己安装的模组提供这些类。

文件名必须与 `build.gradle` 里写的一致，否则改 `build.gradle` 或重命名文件。
