# Build and run Kotlin Terminal Tetris without an IDE.
#
#   powershell -ExecutionPolicy Bypass -File src\tetris\build-and-run.ps1
#   powershell -ExecutionPolicy Bypass -File src\tetris\build-and-run.ps1 --selftest
#
# The script looks for the Kotlin compiler in this order: KOTLINC environment
# variable, kotlinc from PATH, kotlinc bundled with IntelliJ IDEA.
# Compiled classes go to <project>\out\tetris.
#
# NOTE: this file is intentionally ASCII-only: Windows PowerShell 5.1 reads
# .ps1 files without a BOM as ANSI, and non-ASCII text breaks parsing.

param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$AppArgs
)

$ErrorActionPreference = 'Stop'

$sourceDir = $PSScriptRoot
$projectDir = Split-Path (Split-Path $sourceDir -Parent) -Parent
$outDir = Join-Path $projectDir 'out\tetris'

function Find-Kotlinc {
    if ($env:KOTLINC -and (Test-Path $env:KOTLINC)) { return $env:KOTLINC }

    $fromPath = Get-Command kotlinc.bat -ErrorAction SilentlyContinue
    if ($fromPath) { return $fromPath.Source }

    $ideDirs = Get-ChildItem 'C:\Program Files\JetBrains' -Directory -ErrorAction SilentlyContinue
    foreach ($ide in $ideDirs) {
        $candidate = Join-Path $ide.FullName 'plugins\Kotlin\kotlinc\bin\kotlinc.bat'
        if (Test-Path $candidate) { return $candidate }
    }
    throw 'kotlinc not found. Install the Kotlin CLI or set the KOTLINC variable.'
}

function Find-KotlinStdlib([string]$kotlincPath) {
    $libDir = Join-Path (Split-Path (Split-Path $kotlincPath -Parent) -Parent) 'lib'
    $stdlib = Join-Path $libDir 'kotlin-stdlib.jar'
    if (Test-Path $stdlib) { return $stdlib }
    throw "kotlin-stdlib.jar not found next to the compiler: $libDir"
}

$kotlinc = Find-Kotlinc
$stdlib = Find-KotlinStdlib $kotlinc

Write-Host "Compiler : $kotlinc"
Write-Host "Sources  : $sourceDir"
Write-Host "Classes  : $outDir"
Write-Host 'Compiling...'

New-Item -ItemType Directory -Force -Path $outDir | Out-Null
& $kotlinc $sourceDir -jvm-target 1.8 -d $outDir
if ($LASTEXITCODE -ne 0) { throw "Compilation failed with code $LASTEXITCODE" }

Write-Host 'Running...'
& java '-cp' "$outDir;$stdlib" 'tetris.MainKt' @AppArgs
exit $LASTEXITCODE
