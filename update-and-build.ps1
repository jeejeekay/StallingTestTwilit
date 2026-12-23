# Gets the newest code from GitHub and builds the jar on this PC with Java 17.
#   .\update-and-build.ps1                     -> jar in .\jars
#   .\update-and-build.ps1 -Mods "<folder>"    -> also puts it in that mods folder (replacing the old one)
# Put this file alone in an empty folder: the code goes into .\1.20.1 next to it.
param([string]$Mods = "", [switch]$NoPause)
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$code = Join-Path $here "1.20.1"
Start-Transcript -Path (Join-Path $here "update-and-build.log") | Out-Null
try {
    if (-not (Test-Path (Join-Path $code ".git"))) { cmd /c "git clone --depth 1 https://github.com/jeejeekay/StallingTestTwilit.git `"$code`" 2>&1" }
    else { cmd /c "git -C `"$code`" pull --ff-only 2>&1" }
    if ($LASTEXITCODE -ne 0) { throw "git failed (see above)" }
    Push-Location $code
    # --no-daemon: a Gradle daemon left running would keep this script waiting for ever when its output goes to a file
    try { cmd /c "gradlew.bat build collectNeeded --no-daemon --console=plain 2>&1" } finally { Pop-Location }
    if ($LASTEXITCODE -ne 0) { throw "the build failed (see above)" }
    $jars = Join-Path $here "jars"
    New-Item -ItemType Directory -Force $jars | Out-Null
    $jar = Get-ChildItem (Join-Path $code "build\libs\forlornfossil-*.jar") | Sort-Object LastWriteTime | Select-Object -Last 1
    Copy-Item $jar.FullName $jars -Force
    if ($Mods) {
        Get-ChildItem $Mods -Filter "forlornfossil-*.jar" | Remove-Item
        Copy-Item $jar.FullName $Mods -Force
        # the mods it needs, each only if no version of it is there yet
        foreach ($n in @(@("ad-astra-*", "ad-astra-*.jar", "ad_astra*.jar"), @("botarium-*", "botarium-*.jar"), @("resourceful-lib-*", "resourceful-lib-*.jar", "resourcefullib-*.jar"), @("resourceful-config-*", "resourceful-config-*.jar", "resourcefulconfig-*.jar"))) {
            $have = $n[1..($n.Length - 1)] | ForEach-Object { Get-ChildItem $Mods -Filter $_ }
            if (-not $have) { Get-ChildItem (Join-Path $code "build\needed") -Filter ($n[0] + ".jar") | Copy-Item -Destination $Mods }
        }
    }
    Write-Host "Done: $($jar.Name)" -ForegroundColor Green
} catch { Write-Host "FAILED: $_" -ForegroundColor Red }
Stop-Transcript | Out-Null
if (-not $NoPause) { Read-Host "Press Enter to close" }
