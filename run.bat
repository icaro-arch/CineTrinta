@echo off
setlocal
pushd "%~dp0"

set "JAVA_CMD=java"
if exist "%~dp0..\.tools\jdk-21\bin\java.exe" (
    set "JAVA_CMD=%~dp0..\.tools\jdk-21\bin\java.exe"
) else if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" (
    set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
)

call "%~dp0build.bat"
if errorlevel 1 (
    popd
    exit /b 1
)

"%JAVA_CMD%" -cp "%~dp0bin;%~dp0lib\*" br.ufc.cinetrinta.main.Main
set "ERR=%errorlevel%"
popd
exit /b %ERR%
