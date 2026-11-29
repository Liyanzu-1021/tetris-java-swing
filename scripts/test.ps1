#Requires -Version 5.1
<#
    编译并运行全部单元测试（零依赖，不引入 JUnit）。
#>
$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

$classPath = (Join-Path $root "out\classes") + ";" + (Join-Path $root "out\test-classes")
& java "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" `
    -cp $classPath com.tetris.test.TestRunner
exit $LASTEXITCODE
