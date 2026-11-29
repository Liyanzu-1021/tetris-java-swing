#Requires -Version 5.1
<#
    编译主源码与测试源码。
    产物：
      out/classes      主程序
      out/test-classes 测试程序
#>
$ErrorActionPreference = "Continue"

$root = Split-Path -Parent $PSScriptRoot
$mainSource = Join-Path $root "src\main\java"
$testSource = Join-Path $root "src\test\java"
$mainOut = Join-Path $root "out\classes"
$testOut = Join-Path $root "out\test-classes"

Remove-Item $mainOut, $testOut -Recurse -Force -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $mainOut, $testOut | Out-Null

$mainFiles = Get-ChildItem $mainSource -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$testFiles = Get-ChildItem $testSource -Recurse -Filter *.java | ForEach-Object { $_.FullName }

Write-Host "[build] 编译主源码（$($mainFiles.Count) 个文件）..."
& javac -encoding UTF-8 --release 17 -Xlint:all -d $mainOut $mainFiles
if ($LASTEXITCODE -ne 0) {
    throw "主源码编译失败"
}

Write-Host "[build] 编译测试源码（$($testFiles.Count) 个文件）..."
& javac -encoding UTF-8 --release 17 -Xlint:all -cp $mainOut -d $testOut $testFiles
if ($LASTEXITCODE -ne 0) {
    throw "测试源码编译失败"
}

Write-Host "[build] 完成：$mainOut"
