# MI: Storage 立即开工计划（WP0–WP4）

> 版本 1.0 · 2026-12-09 · 派发对象：dsh
> 目标：达成 **G0**（S0 放行），并完成 S1 首批设施竖切。总计划见 `docs/PLAN.md`。
> 执行顺序：WP0 → WP1 →（G0 检查点）→ WP2 → WP3 / WP4（可并行）

> **执行记录（2026-12-10 · dsh）** —— 与正文冲突时以此为准，细节见 `docs/PREP-NOTES.md`：
> - **包名/groupId 已定格**：`io.github.wblnn.mistorage`（正文第 45 行「可按实际调整」到此为止，
>   不再变动）；命名空间仍为 `mi_storage`，`mod_id=mi_storage`。
> - **mi-api 依赖来源改了**：不再走 maven 坐标，改为
>   `compileOnly rootProject.files('libs/mi-api-0.2.0.jar')` —— 该 jar 从 Core fat jar 的
>   `io/github/muxue1230/mi/api` 包抽取，`javap -constants` 校验 `API_VERSION = "0.2.0"`。
>   因此 §0 里 `publishToMavenLocal` 的前置步骤**不再需要**，正文 §3/§4 中
>   `compileOnly "io.github.muxue1230.mi:mi-api:${mi_api_version}"` 的写法同样是历史方案。
> - **版本**：`neo_version=21.1.251`、`net.neoforged.moddev=2.0.148`
>   （本机无法访问 `maven.neoforged.net`，Gradle 缓存里只有这两个版本）；
>   `neoform_version=1.21.1-20240808.144430` 与正文一致。
> - **进度**：WP0 骨架、WP1 六个 GameTest 代码与 `mi_storage:empty` 模板已推送；
>   `runGameTestServer` 尚缺 `net.neoforged:DevLaunch:1.0.2`，运行验收待补。

## 0. 前置准备

Core 仓库（ assumed 位于 `../ModernIndustry`）执行：
```powershell
$env:JAVA_HOME = "<JDK21 路径>"
.\gradlew :mi-api:publishToMavenLocal :mi-neoforge:build
```
产物：`io.github.muxue1230.mi:mi-api:0.2.0` 进 mavenLocal；Core fat jar 在 `mi-neoforge/build/libs/`。

---

## WP0 · 仓库骨架与构建接线

**交付**：独立仓库 `mi-storage`，两模块，能编译、能进世界。

### 目录
```
mi-storage/
├─ settings.gradle
├─ build.gradle
├─ gradle.properties
├─ gradle/wrapper/…            (Gradle 9.2.1，从 Core 拷)
├─ tools/test-modules.ps1
├─ docs/PLAN.md  docs/PLAN-NOW.md  CHANGELOG.md
├─ mi-storage/
│  ├─ build.gradle
│  └─ src/main/java/io/github/wblnn/mistorage/
│     ├─ MiStorage.java
│     ├─ MiStorageIds.java
│     ├─ data/  logic/  port/  plc/  condition/
│  └─ src/test/java/…
│  └─ src/main/resources/data/mi_storage/mi/structure/
└─ mi-storage-neoforge/
   ├─ build.gradle
   └─ src/main/java/io/github/wblnn/mistorage/neoforge/MiStorageNeoForge.java
   └─ src/main/templates/META-INF/neoforge.mods.toml
   └─ src/gametest/java/…
```
> group `io.github.wblnn.mistorage` 可按实际调整，但**命名空间固定 `mi_storage`**。

### settings.gradle
```gradle
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven { url = 'https://maven.neoforged.net/releases' }
    }
}
plugins { id 'org.gradle.toolchains.foojay-resolver-convention' version '1.0.0' }
rootProject.name = 'mi-storage'
include 'mi-storage', 'mi-storage-neoforge'
```

### gradle.properties
```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=true
org.gradle.parallel=true
org.gradle.caching=true

minecraft_version=1.21.1
minecraft_version_range=[1.21.1]
neo_version=21.1.268
neoform_version=1.21.1-20240808.144430
loader_version_range=[1,)
parchment_minecraft_version=1.21.1
parchment_mappings_version=2024.11.17

mod_id=mi_storage
mod_name=MI: Storage
mod_license=All Rights Reserved
mod_version=0.0.1-s0
mod_group_id=io.github.wblnn.mistorage

mi_api_version=0.2.0
```

### build.gradle（根）
```gradle
plugins { id 'net.neoforged.moddev' version '2.0.149' apply false }

subprojects {
    apply plugin: 'java-library'
    apply plugin: 'net.neoforged.moddev'
    group = mod_group_id
    version = mod_version
    base { archivesName = project.name }
    java.toolchain.languageVersion = JavaLanguageVersion.of(21)
    repositories { mavenCentral(); mavenLocal() }
    tasks.withType(JavaCompile).configureEach {
        options.encoding = 'UTF-8'
        options.release = 21
    }
    dependencies {
        testImplementation platform('org.junit:junit-bom:5.11.4')
        testImplementation 'org.junit.jupiter:junit-jupiter'
        testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
    }
    tasks.named('test', Test) { useJUnitPlatform() }

    if (project.name != 'mi-storage-neoforge') {   // vanilla-only 逻辑模块
        neoForge {
            neoFormVersion = neoform_version
            parchment {
                mappingsVersion = parchment_mappings_version
                minecraftVersion = parchment_minecraft_version
            }
            addModdingDependenciesTo(sourceSets.test)
        }
    }
}
```

### mi-storage/build.gradle
```gradle
dependencies {
    compileOnly "io.github.muxue1230.mi:mi-api:${mi_api_version}"
    testImplementation "io.github.muxue1230.mi:mi-api:${mi_api_version}"
}
```

### mi-storage-neoforge/build.gradle
```gradle
base { archivesName = 'mi-storage-neoforge' }

neoForge {
    version = neo_version
    parchment {
        mappingsVersion = parchment_mappings_version
        minecraftVersion = parchment_minecraft_version
    }
    runs {
        client { client() }
        server { server(); programArgument '--nogui' }
        gameTestServer { type = 'gameTestServer' }
        configureEach {
            systemProperty 'neoforge.enabledGameTestNamespaces', 'mi_storage'
        }
    }
    mods {
        "${mod_id}" {
            sourceSet sourceSets.main
            sourceSet project(':mi-storage').sourceSets.main
        }
    }
}

dependencies {
    implementation project(':mi-storage')
    compileOnly "io.github.muxue1230.mi:mi-api:${mi_api_version}"
}

tasks.named('jar', Jar) {
    from(project(':mi-storage').sourceSets.main.output)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

// 运行期硬前置 Core：同步 Core fat jar 到 run/mods
tasks.register('syncMiJar', Copy) {
    from file('../ModernIndustry/mi-neoforge/build/libs')
    include 'modern-industry-neoforge-*.jar'
    into layout.projectDirectory.dir('run/mods')
}

var generateModMetadata = tasks.register('generateModMetadata', ProcessResources) {
    var replaceProperties = [
        minecraft_version: minecraft_version, minecraft_version_range: minecraft_version_range,
        neo_version: neo_version, loader_version_range: loader_version_range,
        mod_id: mod_id, mod_name: mod_name, mod_license: mod_license, mod_version: mod_version,
    ]
    inputs.properties replaceProperties
    expand replaceProperties
    from 'src/main/templates'
    into 'build/generated/sources/modMetadata'
}
sourceSets.main.resources.srcDir generateModMetadata
neoForge.ideSyncTask generateModMetadata
```

### neoforge.mods.toml（模板，依赖段必须含）
```toml
[[dependencies.${mod_id}]]
    modId="mi"
    type="required"
    versionRange="[0.0.1,)"
    ordering="AFTER"
    side="BOTH"
```

### 入口骨架
```java
// mi-storage 模块
public final class MiStorage {
    public static void init() {
        MiApi.structures().registerLogicType(MiStorageIds.id("rack"), RackLogic::new);
        MiApi.inventory().registerProvider(10, StorageInventoryProvider.INSTANCE);
        MiApi.storage().registerCondition(new FrozenCondition());
        MiApi.plc().registerCommand(new LocQueryCommand());
    }
}

// mi-storage-neoforge 模块
@Mod(MiStorageIds.MOD_ID)
public final class MiStorageNeoForge {
    public MiStorageNeoForge(IEventBus modBus) {
        // DeferredRegister：方块 / 方块实体 / 物品 / 数据组件（托盘 UUID）
        modBus.addListener(RegisterCapabilitiesEvent.class, this::onCapabilities);
        MiApi.Internal.markStorageInstalled();
        MiStorage.init();
    }
    private void onCapabilities(RegisterCapabilitiesEvent e) { /* 存取口暴露 ItemHandler */ }
}
```

**验收**
- [ ] `gradlew :mi-storage-neoforge:build` 产出 jar
- [ ] `gradlew syncMiJar :mi-storage-neoforge:runClient` 能进世界
- [ ] 世界内 `MiApi.storage().installed() == true`
- [ ] `tools/test-modules.ps1` 可逐模块跑测试

**禁止**：import Core 实现包；改 Core 仓库；全量 `gradlew test`。

---

## WP1 · S0 验收测试（G0 核心）

位置 `mi-storage-neoforge/src/gametest/java/…`，命名空间 `mi_storage`。

| 测试 | 内容 | 断言 |
|---|---|---|
| `rack_logic_forms` | 注册 `mi_storage:rack` 逻辑类型 + 结构 JSON，放置成型 | 成型成功；无任务时 `ctx.idle()`；拆控制器走 `DropSink.itemQueued`，掉落总量 == 原库存 |
| `access_port_rate_limit` | 存取口 BE 实现 `PortBlock` + `PortRateLimit.Limited` | 未成型时 insert/extract 拒绝；成型后 insert 受 `TokenBucket` 限速；`fixedRole` 按变体生效 |
| `reason_code_jammed` | `ctx.blocked(new ReasonCode(mi_storage:jammed))` | `ctx.reason()` 正确；`translationKey()=="mi.reason.mi_storage.jammed"` |
| `plc_loc_query_register` | `MiApi.plc().registerCommand(new LocQueryCommand())` | `command(id)` 可查；重复注册抛 `IllegalStateException`；stub ctx 预算足→DONE 写 out；`spend` 不足→PENDING 且 `state()` 保留进度；`PlcApi.inventoryCost(slots)` 计费正确 |
| `storage_condition_frozen` | 注册 `mi_storage:frozen` 条件 | `conditions()` 含它；`test(env ≤ -18°C)` 真 / 常温假；`fire(new StorageEvent(STORE,…))` → listener 收到 |
| `inventory_provider_reserve` | provider priority 10 返回整库视图 | `view()` 优先于单方块能力；`reserve` 返回 Optional；`available` 扣减预留；TTL 到期自动释放；`release(uuid)` 生效 |

**stub PlcContext**（测试夹具，预算读 `MiApi.plc()`，不写死）：
```java
final class TestPlcContext implements PlcContext {
    private int budget; private final CompoundTag state = new CompoundTag();
    TestPlcContext(ServerLevel lvl, BlockPos pos) { this.budget = MiApi.plc().budgetPerScan(); }
    public ServerLevel level() { … } public BlockPos plcPos() { … }
    public long gameTime() { … } public int budget() { return budget; }
    public boolean spend(int u) { if (u > budget) return false; budget -= u; return true; }
    public CompoundTag state() { return state; }
}
```

**验收**：`gradlew syncMiJar :mi-storage-neoforge:runGameTestServer` 六个全绿 → **G0 达成**（连同 WP0 编译、WP2 单测）。

---

## WP2 · 核心数据模型（纯逻辑，单测驱动）

包 `io.github.wblnn.mistorage.data`。

```java
public record Batch(long serial, ResourceLocation origin, long producedAt, PurityGrade purity) {}

public record PalletRecord(UUID id, Item item, int count, String label, Batch batch) {}

/** 中央托盘登记簿：满托物品只带 UUID 组件，内容在此，避免污染所含物品 NBT */
public final class PalletRegistry extends SavedData {
    public static PalletRegistry get(ServerLevel level);
    public @Nullable PalletRecord get(UUID id);
    public UUID create(Item item, int count, Batch batch);
    public void update(UUID id, PalletRecord rec);
    public void remove(UUID id);
}

/** 库位索引：物品/托盘调色板 + 变长整型数组，紧凑序列化；2 万库位体积可控 */
public final class LocationIndex {
    public int size();
    public @Nullable UUID get(int loc);
    public void set(int loc, @Nullable UUID pallet);
    public int occupied(); public int free();
    public CompoundTag save(); public void load(CompoundTag tag);
}

/** 汇总表：物品 → 数量 + 库位列表，存取时增量更新 */
public final class SummaryTable {
    public void add(Item item, int count, int loc);
    public void remove(Item item, int count, int loc);
    public long count(Item item);
    public IntList locations(Item item);
}
```

**规约**
- **一托一物**，不做混装；托盘 16 堆 / 物料笼 27 堆上限。
- 批次存登记簿，**不写进所含物品 NBT/组件**。
- 空托物品可堆叠；满托物品带 UUID 组件、不可堆叠。
- 库位状态：空闲 / 占用 / 预留 / 锁定。

**单测（必须全过）**
- [ ] `LocationIndex` 序列化往返一致（含 2 万库位用例）
- [ ] `SummaryTable` 与 `LocationIndex` 任意操作序列后一致
- [ ] **守恒不变量**：索引 + 在途 + 端口 总量恒定
- [ ] 2 万库位存档体积、加载耗时记录进 `docs/perf-baseline.md`（G3 基线）

---

## WP3 · 工业箱竖切（最简设施，先做）

单方块，铁 / 钢 / 不锈钢三档：**54 / 81 / 108 堆**。

- BE 存内容 + **单物品锁定格**；容量与锁定走配置三档。
- 暴露 `Capabilities.ItemHandler.BLOCK`（C0），吞吐受 `PortRateLimit` 约束（复用 `ports.itemsPerTick`）。
- 实现 `DataLabeled`（命名牌改名，供基础控制器规则按名字引用）。
- **自建 GUI**（Core 无 GUI 框架）：屏幕基类放 neoforge 模块，后续设施复用。

**验收 GameTest**
- [ ] 插入 / 取出正确；锁定格拒异种物品
- [ ] 满载存读档一致
- [ ] 拆除 `itemQueued` 掉落守恒
- [ ] 外部物流（漏斗 / Core 机械臂）可对接且受限速

---

## WP4 · 托盘 + 货架 + 存取口竖切（依赖 WP2）

### 托盘 / 物料笼
可放置物品；放置成方块承载 `PalletRecord`；拾取回物品带 UUID；容量 16 / 27 堆。

### 托盘货架
模块化可加段，每库位 1 托盘。结构 JSON 示例（放 `data/mi_storage/mi/structure/pallet_rack.json`）：
```json
{
  "kind": "modular",
  "logic": "mi_storage:rack",
  "controller": "mi_storage:rack_controller",
  "segment": { "block": "mi_storage:rack_bay", "min": 1, "max": 16 },
  "parameters": { "slots_per_segment": 8, "access_ticks": 20 }
}
```
- `RackLogic implements StructureLogic`：库位索引在控制器（WP2），**不为每库位建 BE**。
- 人工右键控制器存取；叉车后续 WP。
- 未接 PLC 时**仅顺序填充**，不内置其他策略。
- 控制器实现 `DataLabeled` + `DataPointProvider` + 经 `InventoryProvider`(priority 10) 暴露整库。

### 存取口
`PortBlock`（`portType`/`fixedRole`）+ BE 实现 `ItemEndpoint` + `PortRateLimit.Limited`；未成型关闭；接 Core 传送带 / 机械臂。

**验收 GameTest**
- [ ] 整托入库 → 出库闭环（无 PLC，顺序填充）
- [ ] 满载性能：记录每 tick 增量耗时
- [ ] 拆除全掉、合并满堆、分 tick 生成
- [ ] 跨区块：非控制器区块卸载时库存不变
- [ ] 空闲休眠：无任务时控制器不 tick，端口来料唤醒

---

## 接口速查（dsh 编码依据，mi-api 0.2.0）

```java
// 入口
MiApi.structures() / materials() / inventory() / plc() / storage();
MiApi.Internal.markStorageInstalled();

// 多方块
interface StructureLogic { void tick(StructureContext ctx, int dt);
    default void onFormed(ctx) / onSuspended(ctx,reason) / onDismantled(ctx,DropSink) ;
    default boolean useItem(ctx,stack,player); default int tickInterval(); save/load; }
interface StructureContext { level(); controllerPos(); structureId(); segmentCount();
    capabilities(); parameters(); ports(); ports(type,role); gameTime(); status(); reason();
    running(); idle(); blocked(ReasonCode); fault(ReasonCode); clearFault(); setActive(b); markDirty(); }
interface PortBlock { PortType portType(BlockState); default Optional<PortRole> fixedRole(BlockState); }
interface DropSink { void item(ItemStack); default void itemQueued(ItemStack); void fluid(Fluid,long,int); }
record ReasonCode(ResourceLocation id) { translationKey() = "mi.reason.<ns>.<path>"; }

// 端口
interface ItemEndpoint { ItemStack insert(ItemStack,boolean sim); ItemStack extract(Predicate,int,boolean sim); int count(Predicate); }
record PortRateLimit(long perTick,long burst) { UNLIMITED; static perTick(n);
    interface Limited { PortRateLimit rateLimit(); TokenBucket bucket(); } }
final class TokenBucket { long available(long gameTime); long take(long want,long gameTime); void setLimit(...); } // 懒补充、不存档

// 库存
interface InventoryView { int slots(); ItemStack get(int); default long count(Predicate); EMPTY; } // 仅当前 tick 有效，get 返回副本
interface InventoryProvider { @Nullable InventoryView view(ServerLevel,BlockPos,@Nullable Direction); }
interface InventoryApi { void registerProvider(int priority, InventoryProvider);   // Core 能力来源=0，Storage 用 >0
    InventoryView view(...); Optional<Reservation> reserve(level,pos,template,count,ttlTicks);
    boolean release(level,UUID); List<Reservation> reservations(level,pos); long available(level,pos,template); }

// PLC
interface PlcCommand { ResourceLocation id(); Status execute(PlcContext,CompoundTag args,CompoundTag out); } // DONE/PENDING/FAILED
interface PlcContext { level(); plcPos(); gameTime(); int budget(); boolean spend(int); CompoundTag state(); }
interface PlcApi { void registerCommand(PlcCommand); Optional<PlcCommand> command(id); commands();
    int scanPeriodTicks(); int budgetPerScan(); static int inventoryCost(long slotsScanned); }

// 仓储公共
final class StorageApi { boolean installed(); void registerCondition(StorageCondition); conditions();
    void addListener(StorageEvent.Listener); void fire(StorageEvent); }
interface StorageCondition { ResourceLocation id(); boolean appliesTo(ItemStack); boolean test(StorageEnvironment,ItemStack); }
record StorageEnvironment(int temperature /*0.1K*/, double humidity, Set<ResourceLocation> traits) { has(trait); }
record StorageEvent(Kind kind /*STORE|RETRIEVE*/, ServerLevel, BlockPos warehouse, ItemStack);

// 其他
interface DataLabeled { String label(); void setLabel(String); }
interface WearView { String name(); long capacity(); long damage(); isWornOut(); remaining();
    interface Provider { List<? extends WearView> wearParts(); } }
record TemperedFluid(Fluid,long amount,int temperature,long pressure,PurityGrade purity) { withAmount/withTemperature/withPressure/withPurity; mix(); }
Units.CUBIC_METER_MB=1000; STANDARD_STACK=64; ATMOSPHERE_PA; cubicMeters(); standardStacks(); energyFor(w,ticks);
```

---

## 验证命令与回报格式

```powershell
$env:JAVA_HOME = "<JDK21>"
.\gradlew :mi-storage:test                       # 逻辑模块单测
.\gradlew :mi-storage-neoforge:build             # 打包
.\gradlew syncMiJar :mi-storage-neoforge:runGameTestServer
```
> 勿跑全量 `gradlew test`（Gradle 9.2.1 收尾卡死），用 `tools/test-modules.ps1`。

**每个 WP 完成回报**：① 改动文件清单 ② 测试运行结果 ③ 验收勾选表 ④ 遇到的 API 缺口（提 issue，不改 Core）⑤ 下一步建议。

## 首条派发指令（可直接发给 dsh）

> 执行 **WP0 + WP1**，规格见 `docs/PLAN-NOW.md`。
> 1. 建 `mi-storage` 独立仓库：两模块（vanilla 逻辑 + neoforge 胶水）、MDG 2.0.149 vanilla 模式、`compileOnly io.github.muxue1230.mi:mi-api:0.2.0`、`syncMiJar` 任务、`neoforge.mods.toml` 硬依赖 `mi`（ordering=AFTER）。跑通 build 与 runClient，确认 `MiApi.storage().installed()==true`。
> 2. 写 WP1 六个 GameTest 并全绿，stub PlcContext 预算读 `MiApi.plc()` 不写死。
> 3. 遵守规约：逻辑模块只 import mi-api + 原版；不改 Core；不手改生成 JSON；逐模块跑测试。
> 完成后回报 G0 验收结果与 jar 路径，**不要自行开始 WP2**。

## 禁止事项（全程）
- 改 Core 仓库 / import Core 实现包
- 为每个库位建方块实体；每 tick 全扫描
- 内置 WMS 策略（未接 PLC 只允许顺序填充）
- 混装托盘；把批次写进所含物品 NBT
- 手改生成的结构/配方 JSON
- 全量 `gradlew test`