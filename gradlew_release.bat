@echo off
setlocal EnableExtensions

cd /d "%~dp0"

if /i "%~1"=="-h" goto :usage
if /i "%~1"=="--help" goto :usage
if "%~1"=="/?" goto :usage

if not defined GRADLE_OPTS set "GRADLE_OPTS=-Xmx128m -XX:+UseSerialGC"

if exist "%~dp0keystore.properties" (
    echo [Release] keystore.properties detected.
) else (
    echo [Release] keystore.properties not found. Falling back to debug signing.
)

set "TARGET_TASKS=%*"
if "%TARGET_TASKS%"=="" set "TARGET_TASKS=assembleRelease"

echo [Release] Running: gradlew.bat %TARGET_TASKS% --no-daemon
call "%~dp0gradlew.bat" %TARGET_TASKS% --no-daemon
set "EXIT_CODE=%ERRORLEVEL%"

if not "%EXIT_CODE%"=="0" (
    echo [Release] Build failed with exit code %EXIT_CODE%.
    exit /b %EXIT_CODE%
)

if exist "%~dp0app\build\outputs\apk\release\app-release.apk" (
    echo [Release] APK: %~dp0app\build\outputs\apk\release\app-release.apk
)
if exist "%~dp0app\build\outputs\bundle\release\app-release.aab" (
    echo [Release] AAB: %~dp0app\build\outputs\bundle\release\app-release.aab
)

exit /b 0

:usage
echo Usage: gradlew_release.bat [gradle-tasks...]
echo.
echo Examples:
echo   gradlew_release.bat                Build Release APK (assembleRelease)
echo   gradlew_release.bat bundleRelease  Build Google Play AAB (bundleRelease)
echo   gradlew_release.bat installRelease Build and install Release APK to device/emulator
exit /b 0
