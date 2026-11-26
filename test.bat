@echo off
setlocal enabledelayedexpansion
pushd "%~dp0"

set "JAVAC_CMD=javac"
set "JAVA_CMD=java"
if exist "%~dp0..\.tools\jdk-21\bin\javac.exe" (
    set "JAVAC_CMD=%~dp0..\.tools\jdk-21\bin\javac.exe"
    set "JAVA_CMD=%~dp0..\.tools\jdk-21\bin\java.exe"
) else if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)

call "%~dp0build.bat"
if errorlevel 1 (
    popd
    exit /b 1
)

if exist "%~dp0bin-test" rmdir /s /q "%~dp0bin-test"
mkdir "%~dp0bin-test"
if exist "%~dp0sources-test.txt" del "%~dp0sources-test.txt"

for /r "%~dp0test" %%f in (*.java) do (
    set "p=%%f"
    set "p=!p:\=/!"
    echo "!p!">> "%~dp0sources-test.txt"
)

"%JAVAC_CMD%" -encoding UTF-8 -cp "%~dp0bin;%~dp0lib\*" -d "%~dp0bin-test" @"%~dp0sources-test.txt"
set "TEST_COMPILE_ERR=%errorlevel%"
if exist "%~dp0sources-test.txt" del "%~dp0sources-test.txt"
if not "%TEST_COMPILE_ERR%"=="0" (
    echo [ERRO] Falha na compilacao dos testes.
    popd
    exit /b %TEST_COMPILE_ERR%
)

"%JAVA_CMD%" -cp "%~dp0bin;%~dp0bin-test;%~dp0lib\*" br.ufc.cinetrinta.ExecutorTestesCineTrinta
if errorlevel 1 (
    popd
    exit /b 1
)

"%JAVA_CMD%" -cp "%~dp0bin;%~dp0bin-test;%~dp0lib\*" br.ufc.cinetrinta.TesteIntegracaoInterfaceSwing
if errorlevel 1 (
    popd
    exit /b 1
)

echo [OK] Todos os testes unitarios e de UI passaram.
popd
