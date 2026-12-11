<#
  gen-placeholder-assets.ps1 — 生成占位美术资源（blockstate / model / 16x16 贴图 / lang）。
  功能优先：先保证资产齐全、模型不缺失、GUI 可用；真美术后期覆盖同名 PNG 即可。
  重跑安全（覆盖写）。
#>
$ErrorActionPreference = 'Stop'
$repo = Split-Path $PSScriptRoot -Parent
$assets = Join-Path $repo 'mi-storage-neoforge\src\main\resources\assets\mi_storage'
foreach ($d in 'blockstates', 'models\block', 'models\item', 'textures\block', 'lang') {
    New-Item -ItemType Directory -Force (Join-Path $assets $d) | Out-Null
}
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Write-Json($relPath, $obj) {
    [System.IO.File]::WriteAllText((Join-Path $assets $relPath), ($obj | ConvertTo-Json -Depth 8), $utf8)
}

# ---------- 贴图 ----------
Add-Type -AssemblyName System.Drawing

function New-PlaceholderTexture($file, $baseColor, $accentColor) {
    $bmp = New-Object System.Drawing.Bitmap 16, 16
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear([System.Drawing.ColorTranslator]::FromHtml($baseColor))
    $accent = [System.Drawing.ColorTranslator]::FromHtml($accentColor)
    $pen = New-Object System.Drawing.Pen($accent, 1)
    $g.DrawRectangle($pen, 0, 0, 15, 15)
    $g.DrawLine($pen, 3, 3, 12, 12)
    $g.DrawLine($pen, 12, 3, 3, 12)
    $g.Dispose()
    $pen.Dispose()
    $bmp.Save((Join-Path $assets "textures\block\$file"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

New-PlaceholderTexture 'access_port.png' '#4A6B8A' '#9FC2E0'
New-PlaceholderTexture 'industrial_crate_iron.png' '#8A8A8A' '#D8D8D8'
New-PlaceholderTexture 'industrial_crate_steel.png' '#6E7B85' '#C3D2DC'
New-PlaceholderTexture 'industrial_crate_stainless.png' '#A8B4BC' '#F0F6FA'
New-PlaceholderTexture 'pallet.png' '#8B6B4A' '#D9B98C'
New-PlaceholderTexture 'cage.png' '#5E6B52' '#B7C9A5'
New-PlaceholderTexture 'rack_controller.png' '#4F5B66' '#B8C6D2'
New-PlaceholderTexture 'rack_bay.png' '#5A6570' '#C7D3DE'

# ---------- 模型 ----------
$blocks = @(
    @{ name = 'access_port'; tex = 'access_port' },
    @{ name = 'industrial_crate_iron'; tex = 'industrial_crate_iron' },
    @{ name = 'industrial_crate_steel'; tex = 'industrial_crate_steel' },
    @{ name = 'industrial_crate_stainless'; tex = 'industrial_crate_stainless' },
    @{ name = 'pallet'; tex = 'pallet' },
    @{ name = 'cage'; tex = 'cage' },
    @{ name = 'rack_controller'; tex = 'rack_controller' },
    @{ name = 'rack_bay'; tex = 'rack_bay' }
)

foreach ($b in $blocks) {
    Write-Json "models\block\$($b.name).json" ([ordered]@{
        parent   = 'minecraft:block/cube_all'
        textures = [ordered]@{ all = "mi_storage:block/$($b.tex)" }
    })
    Write-Json "models\item\$($b.name).json" ([ordered]@{
        parent = "mi_storage:block/$($b.name)"
    })
}

# ---------- blockstate ----------
# 存取口有 input 布尔变体
Write-Json 'blockstates\access_port.json' ([ordered]@{
    variants = [ordered]@{
        'input=true'  = [ordered]@{ model = 'mi_storage:block/access_port' }
        'input=false' = [ordered]@{ model = 'mi_storage:block/access_port' }
    }
})

foreach ($name in 'industrial_crate_iron', 'industrial_crate_steel', 'industrial_crate_stainless', 'pallet', 'cage', 'rack_controller', 'rack_bay') {
    Write-Json "blockstates\$name.json" ([ordered]@{
        variants = [ordered]@{ '' = [ordered]@{ model = "mi_storage:block/$name" } }
    })
}

# ---------- lang ----------
$en = [ordered]@{
    'block.mi_storage.access_port'               = 'Access Port'
    'block.mi_storage.industrial_crate_iron'      = 'Industrial Crate (Iron)'
    'block.mi_storage.industrial_crate_steel'     = 'Industrial Crate (Steel)'
    'block.mi_storage.industrial_crate_stainless' = 'Industrial Crate (Stainless)'
    'container.mi_storage.industrial_crate'       = 'Industrial Crate'
    'mi_storage.lock.hint'                        = 'Empty-hand click a slot to lock/unlock it'
    'block.mi_storage.pallet'                     = 'Pallet'
    'block.mi_storage.cage'                       = 'Material Cage'
    'block.mi_storage.rack_controller'            = 'Pallet Rack Controller'
    'block.mi_storage.rack_bay'                   = 'Pallet Rack Bay'
    'item.mi_storage.pallet.filled'               = 'Pallet (%s)'
    'reason.mi_storage.structure_broken'          = 'Structure broken'
}
$zh = [ordered]@{
    'block.mi_storage.access_port'               = '存取口'
    'block.mi_storage.industrial_crate_iron'      = '工业箱（铁）'
    'block.mi_storage.industrial_crate_steel'     = '工业箱（钢）'
    'block.mi_storage.industrial_crate_stainless' = '工业箱（不锈钢）'
    'container.mi_storage.industrial_crate'       = '工业箱'
    'mi_storage.lock.hint'                        = '空手点击槽位可锁定/解锁该格'
    'block.mi_storage.pallet'                     = '托盘'
    'block.mi_storage.cage'                       = '物料笼'
    'block.mi_storage.rack_controller'            = '托盘货架控制器'
    'block.mi_storage.rack_bay'                   = '托盘货架段'
    'item.mi_storage.pallet.filled'               = '托盘（%s）'
    'reason.mi_storage.structure_broken'          = '结构已损坏'
}
Write-Json 'lang\en_us.json' $en
Write-Json 'lang\zh_cn.json' $zh

Write-Output "占位资产已生成: $assets"
Get-ChildItem $assets -Recurse -File | Select-Object @{n='rel';e={$_.FullName.Replace($assets + '\','')}},Length | Format-Table -AutoSize