@echo off
rem HajaLog launcher for Windows. Double-click this file.
rem Keep it in the same folder as hajalog.jar. Requires Java 17 or later.
cd /d "%~dp0"
setlocal

rem 1) java on PATH
set "JAVA_EXE="
where java > nul 2>&1
if not errorlevel 1 set "JAVA_EXE=java"

rem 2) JAVA_HOME
if not defined JAVA_EXE if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"

rem 3) JDKs downloaded by IntelliJ, common JDK installs, IntelliJ bundled runtime
if not defined JAVA_EXE for /d %%D in ("%USERPROFILE%\.jdks\*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\Microsoft\jdk-*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\Zulu\*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\Amazon Corretto\*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\JetBrains\*") do if not defined JAVA_EXE if exist "%%~D\jbr\bin\java.exe" set "JAVA_EXE=%%~D\jbr\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%LOCALAPPDATA%\Programs\*") do if not defined JAVA_EXE if exist "%%~D\jbr\bin\java.exe" set "JAVA_EXE=%%~D\jbr\bin\java.exe"
if not defined JAVA_EXE for /d %%D in ("%ProgramFiles%\Java\jdk-*") do if not defined JAVA_EXE if exist "%%~D\bin\java.exe" set "JAVA_EXE=%%~D\bin\java.exe"

if not defined JAVA_EXE goto nojava

echo Using Java: %JAVA_EXE%
if exist "hajalog.jar" goto runjar
if exist "build\libs\hajalog.jar" goto runbuilt
echo hajalog.jar not found. Running from source with Gradle. The first run may take 1-2 minutes.
call gradlew.bat run
goto end

:runjar
"%JAVA_EXE%" -jar "hajalog.jar"
goto end

:runbuilt
"%JAVA_EXE%" -jar "build\libs\hajalog.jar"
goto end

:nojava
echo [ERROR] Java was not found. Please install JDK 17 or later and try again.
echo         Download: https://adoptium.net/
pause
exit /b 1

:end
if errorlevel 1 pause
endlocal
