@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
title RoutersApp - Build, Install and Launch

if exist "C:\Program Files\Android\Android Studio\jbr" (
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    set "PATH=C:\Program Files\Android\Android Studio\jbr\bin;!PATH!"
) else if exist "%LOCALAPPDATA%\Android\Studio\jbr" (
    set "JAVA_HOME=%LOCALAPPDATA%\Android\Studio\jbr"
    set "PATH=%LOCALAPPDATA%\Android\Studio\jbr\bin;!PATH!"
)

echo [*] Building assembleRelease (R8 obfuscated)...
call "%~dp0gradlew.bat" assembleRelease --no-configuration-cache
if !ERRORLEVEL! neq 0 (
    echo [ERROR] Build failed!
    exit /b 1
)

copy /Y "%~dp0app\build\outputs\apk\release\app-release.apk" "%~dp0RoutersApp.apk" >nul
call "%~dp0InstallAndOpen.bat"
