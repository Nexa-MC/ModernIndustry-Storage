# Changelog

## 0.0.1-s0

### 解阻
- 从 Core fat jar `modern-industry-neoforge-0.0.1-mvp.jar` 抽取 `libs/mi-api-0.2.0.jar`；
  `javap -constants` 确认 `MiConstants.API_VERSION = "0.2.0"`，`jar tf` 确认条目全部位于
  `io/github/muxue1230/mi/api/`（另有 `META-INF/MANIFEST.MF`）。
- 构建改用 `compileOnly rootProject.files('libs/mi-api-0.2.0.jar')`，不再依赖 mavenLocal。
- `syncMiJar` 改为从 `libs/` 同步 Core fat jar。

### WP0
- 两模块骨架：`mi-storage`（vanilla 逻辑）+ `mi-storage-neoforge`（胶水）。
- **版本偏离**：本机 `maven.neoforged.net` 不可达，只能使用本地 Gradle 缓存中已有的
  `neo_version=21.1.251` 与 `net.neoforged.moddev=2.0.148`（计划书原为 21.1.268 / 2.0.149）。
  `neoform_version` 与计划一致（`1.21.1-20240808.144430`）。
- `MiStorage.init()` 注册：`mi_storage:rack` 逻辑类型、InventoryProvider(10)、
  `mi_storage:frozen` 条件、`mi_storage:loc_query` PLC 指令。
- `neoforge.mods.toml` 硬依赖 `mi`（required, ordering=AFTER）。

### 已知阻塞（未解）
- `runClient` / `runGameTestServer` 无法启动：MDG 需要
  `net.neoforged:neoforge:21.1.251:moddev-config` 这个 artifact，本地缓存没有，
  而 `maven.neoforged.net`（195.181.172.3/6）在 TCP 层被 reset，取不到。
  待办：恢复该域名可达，或用本地 maven 镜像伪造该 artifact（见 `docs/PREP-NOTES.md`）。

## G0 验收记录（2026-12-10）

`gradlew :mi-storage-neoforge:runGameTestServer` → **All 6 required tests passed :)**

```
[22:26:17] [Server thread/INFO] [minecraft/GameTestServer]: 6 tests are now running at position 9945956, -59, -5618363!
[22:26:17] [Server thread/INFO] [minecraft/GameTestServer]: ========= 6 GAME TESTS COMPLETE IN 846.8 ms ======================
[22:26:17] [Server thread/INFO] [minecraft/GameTestServer]: All 6 required tests passed :)
BUILD SUCCESSFUL in 3m 58s
```

环境：NeoForge 21.1.268（dev 工具链），Core `modern-industry-neoforge-0.0.1-mvp.jar`，
mi-api 0.2.0（从 Core fat jar 抽取）。

测试落点：`@GameTestHolder("mi_storage")` + `@PrefixGameTestTemplate(false)`，
模板 `mi_storage:empty`（`NbtIo.writeCompressed` 生成的 1×1×1 全空气结构）。

`access_port` 已用 `DeferredRegister.Blocks` 正式注册，测试取注册实例的 BlockState；
`PortRateLimit.perTick(2)` 的 burst 实为 40（n*20），W1 据此断言「投入 50 吃 40 退 10」。
## WP0 收尾：gradlew runClient 取证（2026-12-11）

`gradlew syncMiJar :mi-storage-neoforge:runClient` 经 Gradle 路径启动客户端并进入世界：

```
[01:44:26] [modloading-worker-0/INFO] [mi_storage/]: [mi_storage] Core API 可用性: structures=true inventory=true plc=true materials=true
[01:44:26] [modloading-worker-0/INFO] [mi_storage/]: [mi_storage] 注册完成, storage().installed()=true
[01:45:15] [Server thread/INFO] [MinecraftServer/]: Preparing start region for dimension minecraft:overworld
[01:45:16] [Server thread/INFO] [MinecraftServer/]: Dev joined the game
```

进世界用的是 `--quickPlaySingleplayer smoke`，世界由同一次开发会话的服务端存档复制到
`run/saves/smoke`；取证完成后已把临时 programArgument 撤回，仓库里不留这个开关。

已知无害告警：`mi_storage:access_port` 没有 blockstate/model，客户端只打印
`missing model for variant` 警告，不会崩。占位资产按计划留到 WP3/WP4。