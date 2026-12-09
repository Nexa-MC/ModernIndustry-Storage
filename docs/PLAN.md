# MI: Storage 总体开发计划

> 版本 1.0 · 2026-12-09 · 依据《MI: Storage 仓储设计稿》与 MI Core MVP 完成状态
> 配套文件：`docs/PLAN-NOW.md`（立即开工工作包 WP0–WP4）

## 1. 定位与边界

MI: Storage 是 MI Core 的**独立衍生模组**（独立仓库 / jar，硬前置 `mi`），覆盖专业物品仓储与大型流体气体储存。
让仓储成为需要设计的工业系统：**容量、吞吐、存取时间**三项指标相互制约。

**不做**：无限存储网络、一键全局搜索、自动合成请求、内置 WMS 策略（入库分配/拣选路径/补货规则全部由玩家用物流布局或 PLC 程序决定）。
**归属划分**：Core 保留原版容器 + 单体流体储罐 + 库存读取接口；Storage 负责工业箱体、货架、立体仓库、料仓/筒仓、堆场、仓储物流设备、仓储信息系统、储罐场/球罐/低温罐/气柜。

## 2. 基线与依赖状态

| 项 | 状态 |
|---|---|
| 技术栈 | MC 1.21.1 · NeoForge 21.1.268 · Java 21 · Mojmap+Parchment 2024.11.17 · MDG 2.0.149 · Gradle 9.2.1 |
| mi-api | **0.2.0 已发布**，坐标 `io.github.muxue1230.mi:mi-api:0.2.0`（`publishToMavenLocal`），POM 无依赖 |
| Core MVP | **已完成**：全设施、发电链/电网/传动轴/齿轮箱、管道泵阀、Core `fluid_tank`、基础控制器+传感器+数据线缆、传送带/分拣器/机械臂、LINK 站间模式、世界生成、59 GameTest |
| S0 接口 | ✅ inventory / plc / storage / port 契约与限速 / 流体状态(压力·纯度) / 排队掉落 / 单位常量 / WearView / DataLabeled |
| PLC 本体 | ❌ 未做。基础控制器只执行 START/STOP/VALVE/SIGNAL，**不分发 PlcCommand** → S2b 阻塞 |
| GUI 框架 / 空间式·组合式框架 / 网络包同步 | ❌ Core 未做 → Storage 自建 GUI、自做洪水填充、自注册 payload |
| 管网压差流量 / 保温·加热 | ❌ 压力仅用于耐压判定 → 罐体物理自算；**低温流体走 Core 普通管道会冻结堵管** |

## 3. 里程碑与放行条件

| 阶段 | 范围 | 放行条件 |
|---|---|---|
| **S0** | 仓库骨架、S0 验收测试、核心数据模型 | **G0**：仅凭发布构件编译通过；五件套 GameTest 全绿；数据模型单测过 |
| **S1**（T1–T2，**可独立发布**） | 工业箱、托盘/物料笼、托盘货架、叉车、辊筒线、堆场、料仓+振动器、码垛/拆垛、分拣器、称重扫描、标签 | **G1**：无 PLC 完整出入库闭环；货架满载性能达标；存读档一致；拆除掉落风暴分 tick 不卡 |
| **S2a**（T3+信息） | 筒仓、驶入式/重力货架、常压罐+防火堤、气柜、库位数据库/汇总表、DataLabeled/传感器接入、LOC_* 注册+单测 | **G2a**：基础控制器规则「读库存→启停设施」闭环；罐区规则仅成型/变动校验 |
| **S2b** | LOC_* 世界内执行、事件推 PLC | **G2b**：Core PLC 执行器到位后接通 |
| **S3**（T4–T5） | 立体仓库（堆垛机/单双深）、料箱穿梭库、冷库、危险品库、球罐、低温罐、AGV | **G3**：2 万库位性能；空闲休眠验证；双深移库无死锁；物品守恒 |

> S2 拆 a/b 的原因：PLC 本体未开工，但数据网络+传感器+InventoryApi 已能支撑规则级自动化，避免整阶段被卡死。

## 4. 设施与阶段映射

| 设施 | 时代 | 阶段 | 关键约束 |
|---|---|---|---|
| 工业箱（铁/钢/不锈钢） | T1 | S1 | 单方块 54/81/108 堆；单物品锁定格 |
| 物料笼与托盘 | T1 | S1 | 可放置物品；托盘 16 堆 / 笼 27 堆；**一托一物** |
| 托盘货架 | T1 | S1 | 多方块可加段；每库位 1 托盘；叉车或人工 |
| 散料堆场 | T1 | S1 | 标桩圈地；1 m³ = 4 堆；雨淋湿度**配置默认关** |
| 料仓 + 振动器 | T2 | S1 | 3×3×6 ≈200 m³；顶进底出；结拱堵塞 |
| 辊筒输送线 / 托盘叉车 | T1 | S1 | 单方块输送（LINK 站链）；叉车为可驾驶实体 |
| 码垛机/拆垛机、分拣器、称重台/扫描门 | T2 | S1 | 散件↔整托；托盘级分拣；读内容与标签产信号 |
| 筒仓 | T3 | S2a | 直径 5–9、高 8–24；通风（Food 可选） |
| 驶入式/重力货架 | T3 | S2a | 高密度；FIFO/LIFO 由结构决定 |
| 常压立式储罐 | T2 | S2a | 100–3000 m³；**防火堤**否则泄漏外溢 |
| 气柜 | T3 | S2a | 500–5000 m³；恒压削峰 |
| 仓储信息系统 | T2–T5 | S1→S2a | 标签/扫描器→库位数据库/汇总表 |
| 自动化立体仓库 | T4 | S3 | 1000–20000 库位；巷道 1–8、长 8–40、高 6–32；堆垛机为**控制器渲染动件非实体**，按存取次数磨损；FIFO 队列 ≤16 |
| 料箱穿梭库 | T4 | S3 | 500–5000 料箱；穿梭车+提升机 |
| 冷库 / 危险品库 | T4 | S3 | 围护封闭空间；成型时**洪水填充 ≤16384 格**，之后只监听围护变化 |
| 球罐 | T4 | S3 | 直径 9–15；压力上限+安全阀，超压按 Core 规则损毁 |
| 低温储罐 | T4 | S3 | 200–2000 m³；持续蒸发损耗，需再液化或保冷耗能 |
| AGV | T5 | S3 | 实体+地面导引标记；路线任务由 PLC 下达 |

## 5. 架构与工程规约

### 5.1 仓库与模块
```
mi-storage/            独立仓库
├─ mi-storage/         vanilla-only 逻辑模块（只 import mi-api + 原版 MC）
└─ mi-storage-neoforge/ 加载器胶水：注册、能力、payload、BER、GUI、GameTest、打包
```
依赖单向；逻辑模块用 MDG Vanilla 模式（`neoFormVersion`），为二期 Fabric 留路。
**禁止 import 任何 Core 实现包**（`mi.core` / `mi.logistics` / `mi.machines` …）。

### 5.2 API 接入点（经 `MiApi` 取实现）
| 用途 | 入口 |
|---|---|
| 注册设施逻辑 | `MiApi.structures().registerLogicType(id, factory)` |
| 整库库存暴露 | `MiApi.inventory().registerProvider(priority>0, provider)` |
| PLC 指令 | `MiApi.plc().registerCommand(cmd)`；计费 `PlcApi.inventoryCost(slots)` |
| 存储条件/事件 | `MiApi.storage().registerCondition(...)` / `fire(StorageEvent)` |
| 装模标记 | `MiApi.Internal.markStorageInstalled()` |
| 端口识别 | 方块实现 `PortBlock`；BE 实现 `ItemEndpoint`/`FluidEndpoint` + `PortRateLimit.Limited` |
| 数据网络 | BE 实现 `DataLabeled` + `DataPointProvider` |
| 磨损 | 逻辑实现 `WearView.Provider` |
| 拆除掉落 | `DropSink.itemQueued(stack)` |

### 5.3 数据与数值规约
- 内部整数定点：**0.1 K / Pa / J / mB / tick**；JSON 写摄氏、bar。换算走 `Units`（`CUBIC_METER_MB=1000`、`STANDARD_STACK=64`、`INGOT_MB=144`、`ATMOSPHERE_PA`）。
- 结构定义 `data/mi_storage/mi/structure/*.json`，容量/吞吐/速度/耗能写 `parameters`；配方 `mi:process`。
- **数值改生成脚本再重跑，不手改生成的 JSON**（照 Core `gen_mvp.py`/`balance_check.py`/`gen_manual.py` 规约）。
- 数值三档（原始 / MI 平衡 / 自定义）覆盖容量、吞吐、存取速度、耗能。
- 复用 Core 配置键，不另起一套：`ports.itemsPerTick=64`、`ports.fluidPerTick=1000`、`drops.stacksPerTick=8`、`plc.scanPeriodTicks=10`、`plc.budgetPerScan=1024`。
- 批次存托盘登记簿，**不写进所含物品 NBT/组件**；满托物品只带托盘 UUID。

### 5.4 性能红线
1. 库位内容存控制器索引，**不为每库位建方块实体**；2 万库位仍只有 1 个控制器 tick。
2. 控制器只在有任务时 tick，空闲 `ctx.idle()` 休眠，由端口或 PLC 唤醒。
3. 不做每 tick 全扫描：结构校验仅成型/成员变动；库房体积校验仅围护变动。
4. 保留物品→数量+库位列表的**汇总表**，存取时增量更新。
5. 客户端只同步视野内库位「有无托盘 + 物品图标」，不同步数量批次；远距离简化模型。
6. 区块未加载不运行、库存不变；跨区块以控制器所在区块为准。
7. 拆除库存全掉，合并满堆 + 分 tick 生成。

### 5.5 守恒与安全
**守恒不变量**：任意操作序列下「库位 + 在途 + 端口」总量不变。
必须覆盖四条路径：双深移库、任务取消、结构失效、控制器破坏。

## 6. 兼容与联动
- 存取端口经 `Capabilities.ItemHandler.BLOCK` / `FluidHandler.BLOCK` 暴露（**C0**），其他模组物流可直接对接，吞吐受端口上限约束。
- 与 AE2 / Refined Storage 只做 C0/C1 端口对接，**不做网络互通**，不限制共存。
- 可选联动（对方安装才启用）：Food（冷库/筒仓温控通风）、Chemistry（危险品分区、危险流体类别）、Nuclear（屏蔽库位）、Guns/Artillery（弹药库）、Infrastructure（大型机械存取堆场）、Aviation/Aerospace（料箱配送）。

## 7. 风险与待决

| # | 项 | 处理 |
|---|---|---|
| 1 | PLC 执行器缺失（S2b 阻塞） | issue #1 追问：PLC 本体排期，或基础控制器先加 `CALL` 动作分发 PlcCommand |
| 2 | `DropSink.fluid` 不带压力/纯度 | 追问是否加 `TemperedFluid` 重载；罐区拆除语义暂按 Core 现行 |
| 3 | 低温流体走 Core 管道冻结 | 低温罐直连端口或自带保温输送（S3 设计约束） |
| 4 | GUI 全自建 | S1 工作量已计入；尽早定屏幕基类复用 |
| 5 | 2 万库位上限（设计稿待确认 #6） | WP2 先做基准，G3 按结果定上限 |
| 6 | 满托物品数据载体 | 按 UUID 组件 + 中央登记簿实现；评审若改只动 PalletRegistry 边界 |
| 7 | API pre-1.0 可破坏 | 锁 0.2.0，升级对 `CHANGELOG-api.md`；接口缺口提 issue 不改 Core |

## 8. 派发与验收规约（dsh）
- **粒度**：一个工作包 WP = 一个 PR；WP 内「测试先行 → 实现 → 验收」三步回报。
- **DoD**：代码合并 + 对应测试全绿 + 不破坏既有测试 + 更新 CHANGELOG/README + 数值经生成脚本。
- **验证**：逐模块 `gradlew :mi-storage:test`、`:mi-storage-neoforge:runGameTestServer`（Gradle 9.2.1 全量 test 会卡，用 `tools/test-modules.ps1`）。
- **禁止**：改 Core 仓库；import Core 实现包；手改生成 JSON；每库位建 BE；内置 WMS 策略；混装托盘。

## 9. 文档与工具链
`docs/PLAN.md`（本件）、`docs/PLAN-NOW.md`、`CHANGELOG.md`、`tools/gen_storage.py`（结构/配方/资产生成）、`tools/test-modules.ps1`、平衡核对与手册生成（照 Core 规约，S1 末补齐）。