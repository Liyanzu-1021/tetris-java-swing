@echo off
REM Build and run unit tests
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0test.ps1" %*
