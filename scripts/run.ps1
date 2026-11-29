#Requires -Version 5.1
<#
    启动游戏。
    示例：
      .\scripts\run.ps1
      .\scripts\run.ps1 --mute
      .\scripts\run.ps1 --seed 42 --data-dir .\out\data
#>
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$classPath = Join-Path $root "out\classes"
Push-Location $root
try {
    & java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
        -cp $classPath com.tetris.app.Main @args
} finally {
    Pop-Location
}
