@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
title RoutersApp - Install and Open

set "APK=%~dp0RoutersApp.apk"
if not exist "!APK!" set "APK=%~dp0app\build\outputs\apk\release\app-release.apk"
if not exist "!APK!" (
    echo [!] APK not found! Build the app first.
    pause
    exit /b 1
)

set "ADB="
if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
) else (
    where adb >nul 2>&1
    if !ERRORLEVEL! equ 0 set "ADB=adb"
)
if not defined ADB (
    echo [!] adb not found.
    pause
    exit /b 1
)

set "TARGET_SERIAL="
for /f "skip=1 tokens=1,2" %%A in ('"!ADB!" devices') do (
    if "%%B"=="device" (
        set "TARGET_SERIAL=%%A"
        goto install_and_open
    )
)
echo [!] No connected Android device found.
pause
exit /b 1

:install_and_open
echo [*] Installing !APK! on !TARGET_SERIAL!...
"!ADB!" -s "!TARGET_SERIAL!" install -r -d "!APK!"
if !ERRORLEVEL! neq 0 (
    echo [ERROR] Install failed.
    pause
    exit /b 1
)

echo [*] Launching RoutersApp on !TARGET_SERIAL!...
"!ADB!" -s "!TARGET_SERIAL!" shell am start -n com.example.routersapp/.MainActivity
echo [SUCCESS] Done.
