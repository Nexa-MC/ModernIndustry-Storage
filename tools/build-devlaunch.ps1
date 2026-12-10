<#
  build-devlaunch.ps1 — 在本机重建 net.neoforged:DevLaunch:1.0.2 并放进离线镜像。

  背景：本机 maven.neoforged.net 被 DNS 污染 + TLS RST，取不到 DevLaunch 制品；
  而 DevLaunch 是 MDG run 任务的启动器，缺它 runClient / runGameTestServer 全部无法启动。

  DevLaunch 本体是 neoforged/DevLaunch 的单个 Java 文件（Apache-2.0），无任何依赖，
  所以直接从 GitHub 取源码用 javac 现编，产出等价的 jar 放进本地 maven 镜像。
  仅用于本机 dev 运行；发布/CI 环境应当用官方制品。
#>
param(
    [string]$Ref     = 'main',
    [string]$Version = '1.0.2'
)

$ErrorActionPreference = 'Stop'
$jdk    = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
$repo   = Split-Path $PSScriptRoot -Parent
$tmp    = Join-Path $repo 'build\devlaunch-src'
$outDir = Join-Path $repo "gradle\local-repo\net\neoforged\DevLaunch\$Version"

New-Item -ItemType Directory -Force $tmp, $outDir | Out-Null

$token = $null
$tokenFile = 'F:\6\token.md'
if (Test-Path $tokenFile) { $token = (Get-Content $tokenFile -Raw).Trim() }

$headers = @{ 'User-Agent' = 'mi-storage-build'; Accept = 'application/vnd.github+json' }
if ($token) { $headers['Authorization'] = "token $token" }

$api = "https://api.github.com/repos/neoforged/DevLaunch/contents/src/main/java/net/neoforged/devlaunch/Main.java?ref=$Ref"
Write-Output "拉取 DevLaunch 源码 ($Ref)..."
$meta = Invoke-RestMethod -Uri $api -Headers $headers -TimeoutSec 30
$code = [System.Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($meta.content))

$srcFile = Join-Path $tmp 'Main.java'
[System.IO.File]::WriteAllText($srcFile, $code, (New-Object System.Text.UTF8Encoding($false)))

$classes = Join-Path $tmp 'classes'
if (Test-Path $classes) { Remove-Item $classes -Recurse -Force }
New-Item -ItemType Directory -Force $classes | Out-Null
& (Join-Path $jdk 'bin\javac.exe') --release 17 -d $classes $srcFile
if ($LASTEXITCODE -ne 0) { throw 'javac 失败' }

$jar = Join-Path $outDir "DevLaunch-$Version.jar"
if (Test-Path $jar) { Remove-Item $jar -Force }
& (Join-Path $jdk 'bin\jar.exe') cfM $jar -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar 失败' }

$pom = @"
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
  <modelVersion>4.0.0</modelVersion>
  <groupId>net.neoforged</groupId>
  <artifactId>DevLaunch</artifactId>
  <version>$Version</version>
  <packaging>jar</packaging>
  <name>DevLaunch</name>
  <description>Locally built from neoforged/DevLaunch (Apache-2.0), ref=$Ref</description>
</project>
"@
[System.IO.File]::WriteAllText((Join-Path $outDir "DevLaunch-$Version.pom"), $pom, (New-Object System.Text.UTF8Encoding($false)))

Write-Output "已生成:"
Get-ChildItem $outDir | Select-Object Name, Length | Format-Table -AutoSize