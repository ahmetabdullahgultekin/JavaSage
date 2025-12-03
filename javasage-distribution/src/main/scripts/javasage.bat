@echo off
REM JavaSage - AI-Powered Java Code Documentation Tool
REM
REM Usage: javasage [options] <command> [command-options]
REM
REM For help: javasage --help
REM

setlocal enabledelayedexpansion

REM Resolve script location
set "SCRIPT_DIR=%~dp0"
set "JAVASAGE_HOME=%SCRIPT_DIR%.."

REM Java options
if not defined JAVA_OPTS set "JAVA_OPTS=-Xmx1g"

REM Check for Java
if defined JAVA_HOME (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_CMD=java"
)

REM Verify Java is available
where "%JAVA_CMD%" >nul 2>nul
if errorlevel 1 (
    echo Error: Java not found. Please install Java 17 or later.
    echo You can also set JAVA_HOME environment variable.
    exit /b 1
)

REM Build classpath
set "CLASSPATH="
for %%j in ("%JAVASAGE_HOME%\lib\*.jar") do (
    if "!CLASSPATH!"=="" (
        set "CLASSPATH=%%j"
    ) else (
        set "CLASSPATH=!CLASSPATH!;%%j"
    )
)

REM Set config location if not specified
if not defined JAVASAGE_CONFIG (
    if exist ".\javasage.yaml" (
        set "JAVASAGE_CONFIG=.\javasage.yaml"
    ) else if exist "%JAVASAGE_HOME%\config\javasage.yaml" (
        set "JAVASAGE_CONFIG=%JAVASAGE_HOME%\config\javasage.yaml"
    )
)

REM Run JavaSage
"%JAVA_CMD%" %JAVA_OPTS% ^
    -cp "%CLASSPATH%" ^
    -Djavasage.home="%JAVASAGE_HOME%" ^
    -Djavasage.config="%JAVASAGE_CONFIG%" ^
    io.javasage.cli.JavaSageCli %*

endlocal
