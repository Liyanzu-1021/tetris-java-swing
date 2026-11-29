@echo off
REM Launch the game
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0run.ps1" %*
