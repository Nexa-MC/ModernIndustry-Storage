# MI: Storage

Modern Industry 的仓储子系统（NeoForge 1.21.1 addon）。
本仓库只包含仓储侧代码，**不包含 Core**，也不修改 Core。

## 模块

| 模块 | 内容 |
|---|---|
| `mi-storage` | 纯逻辑：货架/托盘/库存/PLC 指令/仓储条件。只允许 import `mi-api` 与原版类 |
| `mi-storage-neoforge` | NeoForge 胶水：`@Mod` 入口、方块/方块实体/物品注册、能力暴露、GameTest |

## 依赖来源

当前 `mi-api` **不是**从 maven 坐标获取的，而是从指挥方提供的 Core fat jar 中抽取：

1. 把 Core fat jar（`modern-industry-neoforge-*.jar`）放进 `libs/`；
2. `libs/mi-api-0.2.0.jar` 由该 jar 的 `io/github/muxue1230/mi/api` 包抽取而来，供 `compileOnly` 使用；
3. 运行期同样需要 Core fat jar：`gradlew syncMiJar` 会把它同步到 `mi-storage-neoforge/run/mods`；
4. Core 正式发布到 maven 后，改回
   `compileOnly "io.github.muxue1230.mi:mi-api:${mi_api_version}"`
   并删除 `libs/` 相关接线即可。

`libs/` 已在 `.gitignore`，**jar 不入库**。

## 构建

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot"
.\gradlew :mi-storage-neoforge:build
.\gradlew syncMiJar :mi-storage-neoforge:runClient
.\gradlew syncMiJar :mi-storage-neoforge:runGameTestServer
```

> 本机当前 `maven.neoforged.net` 与 Java 侧 HTTPS 不可达（证书链被中间人拦断），
> 构建全部走本地 Gradle 缓存，命令需带 `--offline`。

## 规约

- 逻辑模块只 import `mi-api` + 原版；禁止 import Core 实现包。
- 一托一物，不混装；批次不进所含物品的 NBT/组件。
- 不为每个库位建方块实体，不做每 tick 全扫描。
- 不手改生成的结构/配方 JSON。
- 不跑全量 `gradlew test`，逐模块跑 `tools/test-modules.ps1`。