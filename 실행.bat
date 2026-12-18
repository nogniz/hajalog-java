@echo off
rem HajaLog launcher for Windows. Double-click this file.
rem Keep it in the same folder as hajalog.jar. Requires Java 17 or later.
cd /d "%~dp0"

where java > nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java was not found. Please install JDK 17 or later and try again.
    echo         Download: https://adoptium.net/
    pause
    exit /b 1
)

if exist "hajalog.jar" (
    java -jar "hajalog.jar"
) else if exist "build\libs\hajalog.jar" (
    java -jar "build\libs\hajalog.jar"
) else (
    echo hajalog.jar not found. Running from source with Gradle. The first run may take 1-2 minutes.
    call gradlew.bat run
)
if errorlevel 1 pause
