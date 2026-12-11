# Generates all app icons from icon.png (square artwork, ideally 1024x1024 or larger).
# Usage (from the project root):
#   powershell -ExecutionPolicy Bypass -File tools\make-icons.ps1 [-Source icon.png]
# Writes:
#   app/src/main/res/mipmap-*/ic_launcher_foreground.png   adaptive launcher icon layer
#   app/src/main/res/values/ic_launcher_background.xml     adaptive icon background colour
#   app/src/main/res/drawable-nodpi/app_logo.png           logo shown in the app header
#   store/play-icon-512.png                                Google Play listing icon
param([string]$Source = "icon.png")

Add-Type -AssemblyName System.Drawing
$root = Split-Path -Parent $PSScriptRoot
$orig = [System.Drawing.Bitmap]::FromFile((Resolve-Path (Join-Path $root $Source)))

# Work on a 32-bit ARGB copy as a raw byte array (fast pixel access).
$W = $orig.Width; $H = $orig.Height
$src = New-Object System.Drawing.Bitmap($W, $H, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g0 = [System.Drawing.Graphics]::FromImage($src); $g0.DrawImage($orig, 0, 0, $W, $H); $g0.Dispose(); $orig.Dispose()
$rect = New-Object System.Drawing.Rectangle(0, 0, $W, $H)
$data = $src.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadWrite, $src.PixelFormat)
$stride = $data.Stride
$buf = New-Object byte[] ($stride * $H)
[System.Runtime.InteropServices.Marshal]::Copy($data.Scan0, $buf, 0, $buf.Length)

# 1. Flood-fill the near-white margin from the four corners and make it transparent,
#    so the rounded artwork sits cleanly on any background.
$seen = New-Object bool[] ($W * $H)
$queue = New-Object System.Collections.Generic.Queue[int]
foreach ($p in @(0, ($W - 1), (($H - 1) * $W), (($H - 1) * $W + $W - 1))) { $queue.Enqueue($p) }
while ($queue.Count -gt 0) {
    $p = $queue.Dequeue()
    if ($seen[$p]) { continue }
    $seen[$p] = $true
    $x = $p % $W; $y = [Math]::Floor($p / $W)
    $i = $y * $stride + $x * 4
    # B,G,R,A order; treat light, low-saturation pixels as margin
    if ($buf[$i] -lt 225 -or $buf[$i + 1] -lt 225 -or $buf[$i + 2] -lt 225) { continue }
    $buf[$i + 3] = 0
    if ($x -gt 0) { $queue.Enqueue($p - 1) }
    if ($x -lt $W - 1) { $queue.Enqueue($p + 1) }
    if ($y -gt 0) { $queue.Enqueue($p - $W) }
    if ($y -lt $H - 1) { $queue.Enqueue($p + $W) }
}

# 2. Bounding box of what is left (the artwork itself).
$minX = $W; $minY = $H; $maxX = 0; $maxY = 0
for ($y = 0; $y -lt $H; $y += 2) {
    $row = $y * $stride
    for ($x = 0; $x -lt $W; $x += 2) {
        if ($buf[$row + $x * 4 + 3] -gt 0) {
            if ($x -lt $minX) { $minX = $x }; if ($x -gt $maxX) { $maxX = $x }
            if ($y -lt $minY) { $minY = $y }; if ($y -gt $maxY) { $maxY = $y }
        }
    }
}
[System.Runtime.InteropServices.Marshal]::Copy($buf, 0, $data.Scan0, $buf.Length)
$src.UnlockBits($data)

$side = [Math]::Max($maxX - $minX, $maxY - $minY)
$crop = New-Object System.Drawing.Rectangle($minX, $minY, $side, $side)
# Artwork edge colour: used for the adaptive-icon background and the Play icon fill.
$edge = $src.GetPixel($minX + [int]($side * 0.04), $minY + [int]($side / 2))  # left edge of the blue frame
Write-Host "artwork box: $minX,$minY size $side"

function Save-Art([string]$path, [int]$size, [double]$artFraction, $fill) {
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    if ($fill) { $g.Clear($fill) } else { $g.Clear([System.Drawing.Color]::Transparent) }
    $art = [int]($size * $artFraction); $off = [int](($size - $art) / 2)
    $g.DrawImage($src, (New-Object System.Drawing.Rectangle($off, $off, $art, $art)), $crop, [System.Drawing.GraphicsUnit]::Pixel)
    New-Item -ItemType Directory -Force (Split-Path $path) | Out-Null
    $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    Write-Host "wrote $path"
}

$res = Join-Path $root "app\src\main\res"
# 3. Adaptive icon foreground: 108dp canvas, the launcher shows roughly the centre 72dp.
$densities = [ordered]@{ "mdpi" = 1; "hdpi" = 1.5; "xhdpi" = 2; "xxhdpi" = 3; "xxxhdpi" = 4 }
foreach ($d in $densities.Keys) {
    Save-Art (Join-Path $res "mipmap-$d\ic_launcher_foreground.png") ([int](108 * $densities[$d])) 0.72 $null
}
# 4. In-app header logo.
Save-Art (Join-Path $res "drawable-nodpi\app_logo.png") 384 1.0 $null
# 5. Google Play listing icon: 512x512, square, opaque (Play rounds the corners itself).
Save-Art (Join-Path $root "store\play-icon-512.png") 512 1.1 $edge

# 6. Background colour resource for the adaptive icon.
$hex = "#FF{0:X2}{1:X2}{2:X2}" -f $edge.R, $edge.G, $edge.B
$xml = "<?xml version=`"1.0`" encoding=`"utf-8`"?>`n<resources>`n    <color name=`"ic_launcher_background`">$hex</color>`n</resources>`n"
[System.IO.File]::WriteAllText((Join-Path $res "values\ic_launcher_background.xml"), $xml)
Write-Host "background colour $hex"
$src.Dispose()
