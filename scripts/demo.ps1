#Requires -Version 5.1
<#
    生成文档截图（离屏渲染，可在无显示器的 CI 环境运行）。
#>
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Push-Location $root
try {
    & java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
        -cp (Join-Path $root "out\classes") com.tetris.app.Main --demo @args
} finally {
    Pop-Location
}
