# 逐模块跑测试（不要用全量 gradlew test：Gradle 9.2.1 收尾会卡住）
$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
Set-Location (Split-Path $PSScriptRoot -Parent)

$gradle = '.\gradlew.bat'
$extra = @()
if ($env:MI_STORAGE_OFFLINE -ne '0') { $extra += '--offline' }

Write-Output '== mi-storage :test =='
& $gradle @extra --console=plain :mi-storage:test
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Output '== mi-storage-neoforge :build =='
& $gradle @extra --console=plain :mi-storage-neoforge:build
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Output '== done =='