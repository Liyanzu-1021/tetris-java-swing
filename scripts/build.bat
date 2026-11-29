@echo off
REM Build main and test sources via PowerShell
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1" %*
