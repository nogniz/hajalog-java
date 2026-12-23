@echo off
rem HajaLog launcher for Windows. Double-click this file.
rem Keep it in the same folder as hajalog.jar. Requires Java 17 or later.
cd /d "%~dp0"
setlocal

rem Look for Java 17+ in this order: PATH, JAVA_HOME, JDKs downloaded by IntelliJ,
rem common JDK install folders, and the runtime bundled with IntelliJ.
rem Only cmd built-in commands are used so it works even if PATH is unusual.
set "JAVA_EXE="
for /f "delims=" %%J in ('"%SystemRoot%\System32\where.exe" java 2^>nul') do call :check "%%J"
if defined JAVA_HOME call :check "%JAVA_HOME%\bin\java.exe"
for /d %%D in ("%USERPROFILE%\.jdks\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\Microsoft\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\Zulu\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\Amazon Corretto\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\Java\*") do call :check "%%~D\bin\java.exe"
for /d %%D in ("%ProgramFiles%\JetBrains\*") do call :check "%%~D\jbr\bin\java.exe"
for /d %%D in ("%LOCALAPPDATA%\Programs\*") do call :check "%%~D\jbr\bin\java.exe"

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
echo [ERROR] Java 17 or later was not found on this computer.
echo         Please install JDK 17 or later (for example Temurin 21) and try again.
echo         Download: https://adoptium.net/
pause
exit /b 1

:end
if errorlevel 1 pause
endlocal
exit /b

rem ------------------------------------------------------------------
rem :check "path\to\java.exe" - use it if it exists and is Java 17 or later
:check
if defined JAVA_EXE goto :eof
if not exist "%~1" goto :eof
set "JV="
set "JMAJOR=0"
set "JNUM=0"
set "JVFILE=%TEMP%\hajalog_java_version.txt"
"%~1" -version > "%JVFILE%" 2>&1
for /f "usebackq tokens=1-3" %%A in ("%JVFILE%") do if /i "%%B"=="version" if not defined JV set "JV=%%~C"
del "%JVFILE%" > nul 2>&1
if not defined JV goto :eof
for /f "tokens=1 delims=." %%M in ("%JV%") do set "JMAJOR=%%M"
if "%JMAJOR%"=="1" goto :eof
set /a JNUM=JMAJOR 2>nul
if %JNUM% GEQ 17 set "JAVA_EXE=%~1"
goto :eof
