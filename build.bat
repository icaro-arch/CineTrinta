@echo off
setlocal enabledelayedexpansion

set "JAVAC_CMD=javac"
if exist "%~dp0..\.tools\jdk-21\bin\javac.exe" (
    set "JAVAC_CMD=%~dp0..\.tools\jdk-21\bin\javac.exe"
) else if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
)

if exist "%~dp0bin" rmdir /s /q "%~dp0bin"
mkdir "%~dp0bin"
if exist "%~dp0sources.txt" del "%~dp0sources.txt"

for /r "%~dp0src" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> "%~dp0sources.txt"
)

if not exist "%~dp0sources.txt" (
    echo [ERRO] Nenhum arquivo .java encontrado em src\.
    exit /b 1
)

"%JAVAC_CMD%" -encoding UTF-8 -cp "%~dp0lib\*" -d "%~dp0bin" @"%~dp0sources.txt"
set "COMPILE_ERR=%errorlevel%"
if exist "%~dp0sources.txt" del "%~dp0sources.txt"

if not "%COMPILE_ERR%"=="0" (
    echo [ERRO] Falha na compilacao.
    exit /b %COMPILE_ERR%
)
echo [OK] Compilacao concluida em bin\
