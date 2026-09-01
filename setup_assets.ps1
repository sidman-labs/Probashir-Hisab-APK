# ============================================================
#  setup_assets.ps1 - ProbashirHisab Android project assets:
#   1. Download Gradle wrapper (gradlew, gradlew.bat, jar)
#   2. Generate launcher icons (adaptive + legacy all densities)
#   3. Copy splash image (drawable-nodpi)
#   4. Play Store graphics (512x512 icon + 1024x500 feature graphic)
#
#  Run from CMD:
#    powershell -ExecutionPolicy Bypass -File "C:\xampp\htdocs\probashir_hisab\ProbashirHisabApp\setup_assets.ps1"
# ============================================================

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing

$Proj      = "C:\xampp\htdocs\probashir_hisab\ProbashirHisabApp"
$Res       = Join-Path $Proj "app\src\main\res"
$IconSrc   = "C:\xampp\htdocs\probashir_hisab\ic_launcher_image.png"
$SplashSrc = "C:\xampp\htdocs\probashir_hisab\ic_splash_image.png"

Write-Host "==> 1/4  Downloading Gradle wrapper..." -ForegroundColor Cyan

# ---- Gradle wrapper 8.9 (official Gradle v8.9.0 tag on GitHub) ----
$wrapDir = Join-Path $Proj "gradle\wrapper"
New-Item -ItemType Directory -Force $wrapDir | Out-Null

$wrapperProps = @(
    "distributionBase=GRADLE_USER_HOME",
    "distributionPath=wrapper/dists",
    "distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip",
    "networkTimeout=10000",
    "validateDistributionUrl=true",
    "zipStoreBase=GRADLE_USER_HOME",
    "zipStorePath=wrapper/dists"
)
Set-Content -LiteralPath (Join-Path $wrapDir "gradle-wrapper.properties") -Value $wrapperProps -Encoding Ascii

$base = "https://raw.githubusercontent.com/gradle/gradle/v8.9.0"
foreach ($f in @("gradlew", "gradlew.bat")) {
    Invoke-WebRequest -Uri "$base/$f" -OutFile (Join-Path $Proj $f) -UseBasicParsing
    Write-Host "      downloaded $f"
}
Invoke-WebRequest -Uri "$base/gradle/wrapper/gradle-wrapper.jar" -OutFile (Join-Path $wrapDir "gradle-wrapper.jar") -UseBasicParsing
Write-Host "      downloaded gradle-wrapper.jar"

Write-Host "==> 2/4  Generating launcher icons..." -ForegroundColor Cyan

# ---- Helper: resize image and save as PNG ----
function Save-Resized([string]$src, [string]$dst, [int]$w, [int]$h) {
    $img = [System.Drawing.Image]::FromFile($src)
    $bmp = New-Object System.Drawing.Bitmap -ArgumentList $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.DrawImage($img, 0, 0, $w, $h)
    $bmp.Save($dst, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose(); $img.Dispose()
}

# ---- Helper: adaptive foreground (icon centered in 432x432, 66% safe zone) ----
function Save-AdaptiveForeground([string]$src, [string]$dst) {
    $size = 432
    $content = [int]($size * 0.66)
    $off = [int](($size - $content) / 2)
    $img = [System.Drawing.Image]::FromFile($src)
    $bmp = New-Object System.Drawing.Bitmap -ArgumentList $size, $size
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.DrawImage($img, $off, $off, $content, $content)
    $bmp.Save($dst, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose(); $img.Dispose()
}

# ---- Helper: round icon (circle mask, corners transparent) ----
function Save-RoundIcon([string]$src, [string]$dst, [int]$size) {
    $img = [System.Drawing.Image]::FromFile($src)
    $bmp = New-Object System.Drawing.Bitmap -ArgumentList $size, $size
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($img, 0, 0, $size, $size)
    $g.Dispose()

    $rect = New-Object System.Drawing.Rectangle -ArgumentList 0, 0, $size, $size
    $flags = [System.Drawing.Imaging.ImageLockMode]::ReadWrite
    $fmt = [System.Drawing.Imaging.PixelFormat]::Format32bppArgb
    $lb = $bmp.LockBits($rect, $flags, $fmt)
    $bytes = New-Object byte[] -ArgumentList ($lb.Stride * $size)
    [System.Runtime.InteropServices.Marshal]::Copy($lb.Scan0, $bytes, 0, $bytes.Length)
    $r = $size / 2.0
    for ($y = 0; $y -lt $size; $y++) {
        for ($x = 0; $x -lt $size; $x++) {
            $dx = $x - $r + 0.5; $dy = $y - $r + 0.5
            if (($dx * $dx + $dy * $dy) -gt ($r * $r)) {
                $idx = $y * $lb.Stride + $x * 4 + 3
                $bytes[$idx] = 0
            }
        }
    }
    [System.Runtime.InteropServices.Marshal]::Copy($bytes, 0, $lb.Scan0, $bytes.Length)
    $bmp.UnlockBits($lb)
    $bmp.Save($dst, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose(); $img.Dispose()
}

# Adaptive foreground (Android 8+)
New-Item -ItemType Directory -Force (Join-Path $Res "drawable") | Out-Null
Save-AdaptiveForeground $IconSrc (Join-Path $Res "drawable\ic_launcher_foreground.png")
Write-Host "      drawable/ic_launcher_foreground.png (432x432)"

# Legacy icons - all densities (Android 7 and below)
$densities = @{
    "mipmap-mdpi"    = 48
    "mipmap-hdpi"    = 72
    "mipmap-xhdpi"   = 96
    "mipmap-xxhdpi"  = 144
    "mipmap-xxxhdpi" = 192
}
foreach ($d in $densities.Keys) {
    $dir = Join-Path $Res $d
    New-Item -ItemType Directory -Force $dir | Out-Null
    $px = $densities[$d]
    Save-Resized $IconSrc (Join-Path $dir "ic_launcher.png") $px $px
    Save-RoundIcon $IconSrc (Join-Path $dir "ic_launcher_round.png") $px
    Write-Host "      $d\ic_launcher.png + ic_launcher_round.png (${px}px)"
}

Write-Host "==> 3/4  Copying splash image..." -ForegroundColor Cyan

New-Item -ItemType Directory -Force (Join-Path $Res "drawable-nodpi") | Out-Null
Copy-Item $SplashSrc (Join-Path $Res "drawable-nodpi\splash_image.png") -Force
Write-Host "      drawable-nodpi/splash_image.png (1080x1920)"

Write-Host "==> 4/4  Creating Play Store graphics..." -ForegroundColor Cyan

$psDir = Join-Path $Proj "play-store"
New-Item -ItemType Directory -Force $psDir | Out-Null

# 512x512 high-res icon (Play Store)
Save-Resized $IconSrc (Join-Path $psDir "icon-512.png") 512 512
Write-Host "      play-store/icon-512.png"

# 1024x500 feature graphic - navy gradient + centered icon
$fw = 1024; $fh = 500
$fg = New-Object System.Drawing.Bitmap -ArgumentList $fw, $fh
$g = [System.Drawing.Graphics]::FromImage($fg)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$rect2 = New-Object System.Drawing.Rectangle -ArgumentList 0, 0, $fw, $fh
$c1 = [System.Drawing.Color]::FromArgb(255, 13, 71, 161)
$c2 = [System.Drawing.Color]::FromArgb(255, 0, 96, 100)
$mode = [System.Drawing.Drawing2D.LinearGradientMode]::ForwardDiagonal
$brush = New-Object System.Drawing.Drawing2D.LinearGradientBrush -ArgumentList $rect2, $c1, $c2, $mode
$g.FillRectangle($brush, $rect2)

# Centered icon
$iconSize = 300
$iconBmp = New-Object System.Drawing.Bitmap -ArgumentList $iconSize, $iconSize
$g2 = [System.Drawing.Graphics]::FromImage($iconBmp)
$g2.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
$g2.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$srcImg = [System.Drawing.Image]::FromFile($IconSrc)
$g2.DrawImage($srcImg, 0, 0, $iconSize, $iconSize)
$g2.Dispose()
$g.DrawImage($iconBmp, [int](($fw - $iconSize) / 2), [int](($fh - $iconSize) / 2))
$g.Dispose(); $srcImg.Dispose()
$fg.Save((Join-Path $psDir "feature-graphic.png"), [System.Drawing.Imaging.ImageFormat]::Png)
Write-Host "      play-store/feature-graphic.png (1024x500)"

# Success message
Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host "  All assets created successfully!  [OK]" -ForegroundColor Green
Write-Host "==============================================" -ForegroundColor Green
Write-Host ""
Write-Host "Now open this project in Android Studio:" -ForegroundColor Yellow
Write-Host "  $Proj"
Write-Host ""
