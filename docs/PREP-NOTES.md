# 环境事实与本机坑位（2026-12）

## 1. 工作区路径
DSH 会话工作区曾配成 `F:\6\ModernIndustry_Storge`（少一个 a），该目录不存在，
导致所有命令以 `spawn ... ENOENT` 失败。真实目录是 `F:\6\ModernIndustry_Storage`，
仓库根在本目录（`docs/` 所在层）。

## 2. 网络
| 目标 | 状态 |
|---|---|
| `repo1.maven.org` | 200 |
| `plugins.gradle.org` | 200 |
| `services.gradle.org` | 200（但 gradle-wrapper 首次下载曾报 PKIX 证书链错误） |
| `piston-meta.mojang.com` | 200 |
| `resources.download.minecraft.net` | OK（assets 3890 个文件 / 790 MiB 已下载） |
| **`maven.neoforged.net`** | **TCP reset（195.181.172.3 / .6），全部方式失败** |

## 3. 版本锁定
只能用本地 Gradle 缓存里已存在的版本：
- `neo_version=21.1.251`（计划书 21.1.268 未缓存）
- `net.neoforged.moddev=2.0.148`（计划书 2.0.149 未缓存）
- `neoform_version=1.21.1-20240808.144430`（与计划一致）

## 4. Gradle wrapper
`services.gradle.org` 下载不通，已把本机 `F:\6\gradle\gradle-9.2.1` 打包成
`~/.gradle/wrapper/dists/gradle-9.2.1-bin/2t0n5ozlw9xmuyvbp7dnzaxug/gradle-9.2.1-bin.zip`
（用 `jar cfM` 打包，条目必须是正斜杠，否则 wrapper 解压报 FileNotFoundException）。
注意：用 `Compress-Archive` 打出来的 zip 用反斜杠，wrapper 解不了。

## 5. 硬阻塞：DevLaunch（已缩小到 1 个）
`runClient` / `runGameTestServer` 在 MDG 2.x 下需要 `net.neoforged:DevLaunch:1.0.2`，
该制品只在 `maven.neoforged.net`，本机取不到。

### 已经解决的：moddev-config.json
`neoforge-21.1.251-userdev.jar` 内 `config.json` 与官方
`neoforge-21.1.251-moddev-config.json` **字节完全相同**
（size 10239，sha1 `149df27f78f13a44d969edde89ea5658c69ef293`，与 `.module` 里记录的一致）。
做法：
1. 建 `gradle/local-repo/net/neoforged/neoforge/21.1.251/`，把缓存里的 `.pom` / `.module` /
   `userdev.jar` / `sources.jar` / `universal.jar` 复制进去，再把 userdev 里的 `config.json`
   改名为 `neoforge-21.1.251-moddev-config.json` 放进去；
2. 根 `build.gradle` 的 `subprojects` 里用 `afterEvaluate` 把这个仓库 **插到 repositories 的第 0 位**
   （带 content filter 只匹配 `net.neoforged`），否则 Gradle 会沿用缓存里记录的原仓库 URL 去 HEAD。

插到第 0 位这一步是关键：只是普通 `repositories { maven {...} }` 追加在后面时，
Gradle 仍然去访问 maven.neoforged.net。

### 还缺的
- `net.neoforged:DevLaunch:1.0.2`（jar + pom）→ 放 `%USERPROFILE%\.m2\repository\net\neoforged\DevLaunch\1.0.2\`
- 可能还需要 `net.neoforged:testframework:21.1.251`（gametest 跑起来才知道）
- 官方 URL **没有** `devlaunch` 这一段：
  `https://maven.neoforged.net/releases/net/neoforged/DevLaunch/1.0.2/DevLaunch-1.0.2.pom`

## 6. GameTest 接线
- `mi-storage-neoforge` 新增 `gametest` 源集，跑 `runGameTestServer` 时用
  `sourceSet = sourceSets.gametest`；
- `@GameTestHolder("mi_storage")` 来自 **NeoForge 本体**
  （`net.neoforged.neoforge.gametest.GameTestHolder`，在 neoforge universal jar 里），
  不需要 `testframework` 制品；
- 模板用 `mi_storage:empty`，对应
  `mi-storage-neoforge/src/main/resources/data/mi_storage/structure/empty.nbt`
  （手写的 gzip NBT：size=[1,1,1]，palette=air，blocks/entities 为空）；
- 发布 jar 时记得删掉 `tasks.named('jar')` 里 `from(sourceSets.gametest.output)` 那行。

## 7. 其它
- PowerShell 5.1 的 `Set-Content -Encoding UTF8` 会写 BOM，Gradle groovy 解析
  报 `Unexpected character: ''`。本仓库所有文本文件已改为 UTF-8 无 BOM。
- 本机 JDK：`C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot`。
- 客户端实例：`F:\.minecraft\versions\mi-1.21.1-NeoForge_21.1.268`，
  用 `build-args.ps1` 生成 argfile 后可直接 `java @dsh-launch.args` 启动（绕过 PCL）。
  注意 version json 里带 os 规则，`-XstartOnFirstThread` 之类必须按 rules 过滤，
  classpath 还要去重（gson 等会被重复列出，否则 UnionFileSystem 抛 Duplicate key）。
## 8. DevLaunch：已自助解决（本地重建）
`maven.neoforged.net` 的 DNS 被污染成 Facebook 网段、真 IP 195.181.172.3 的 TLS 握手被 RST，
`curl --resolve` 也拿不到。但 **DevLaunch 本身只有一个 Java 文件且无依赖**（Apache-2.0，
仓库 `neoforged/DevLaunch`，`src/main/java/net/neoforged/devlaunch/Main.java`），
而 `api.github.com` 在这台机器上是通的（PowerShell 走 .NET TLS，不受 schannel 吊销检查影响）。

做法见 `tools/build-devlaunch.ps1`：从 GitHub Contents API 取源码 → `javac --release 17` →
打进 `gradle/local-repo/net/neoforged/DevLaunch/1.0.2/`（本地镜像对 `net.neoforged` 有 content filter
且排在 repositories 第 0 位，Gradle 会用它）。

结果：MDG 的 run harness 正常启动，不再卡 DevLaunch。

## 9. 新的硬阻塞：NeoForge 版本对不上（Core 要 21.1.268）
harness 起来后立刻暴露真问题：

```
[FATAL] [ne.ne.fm.ModLoader/CORE]: Error during pre-loading phase:
        Mod mi requires neoforge 21.1.268 or above
```

Core fat jar 的 `META-INF/neoforge.mods.toml` 里写死：

```toml
[[dependencies.mi]]
    modId="neoforge"
    type="required"
    versionRange="[21.1.268,)"
```

而 dev 环境只能用缓存里的 `21.1.251`。也就是说 dev 工具链必须升到 21.1.268，
需要 `maven.neoforged.net` 上这 6 个文件：

```
net/neoforged/neoforge/21.1.268/
  neoforge-21.1.268.pom
  neoforge-21.1.268.module
  neoforge-21.1.268-userdev.jar
  neoforge-21.1.268-sources.jar
  neoforge-21.1.268-universal.jar
  neoforge-21.1.268-moddev-config.json
```

拿到后放 `gradle/local-repo/net/neoforged/neoforge/21.1.268/`，把 `gradle.properties` 的
`neo_version` 改成 `21.1.268` 即可（moddev-config.json 可以从 userdev jar 里解出的
`config.json` 复制，sha 与官方一致，做法同第 5 节）。
## 10. mi-api 0.2.0 → 0.3.0（包 A）

- 依赖改成坐标：`io.github.muxue1230.mi:mi-api:0.3.0`（compileOnly + testImplementation），
  `libs/mi-api-0.2.0.jar` 已删除，`files()` 依赖一并删掉。
- 仓库：`https://raw.githubusercontent.com/Nexa-MC/ModernIndustry/maven` 已写进 build.gradle。
- **本机限制**：Java 侧对 raw.githubusercontent.com 报 `PKIX path building failed`（证书链），
  Gradle 直接拉不到。已把该坐标的 pom/jar/module 下到 `gradle/local-repo`，并在离线镜像的
  content filter 里加上 `io.github.muxue1230.mi`；镜像本来就排在 repositories 第 0 位。
  换到网络正常的机器时，去掉本地镜像也能正常解析。
- 回归：`:mi-storage:test` 21 绿、`runGameTestServer` 11 绿，业务代码零改动。