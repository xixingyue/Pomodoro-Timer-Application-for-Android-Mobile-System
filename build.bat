@echo off
setlocal
set GRADLE_HOME=%USERPROFILE%\.gradle\wrapper\dists\gradle-8.11.1-bin\gradle-8.11.1
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk

if not exist "%GRADLE_HOME%\bin\gradle.bat" (
    echo Gradle 8.11.1 not found at %GRADLE_HOME%
    echo Please run the initial setup first.
    exit /b 1
)

if not exist "%ANDROID_HOME%" (
    echo Android SDK not found at %ANDROID_HOME%
    exit /b 1
)

echo Building Tomato Clock...
call "%GRADLE_HOME%\bin\gradle.bat" assembleDebug %*
echo.
echo APK: app\build\outputs\apk\debug\app-debug.apk