@echo off
cd /d "%~dp0"
where javac >nul 2>nul || set "PATH=C:\Program Files\Java\jdk-11.0.13\bin;%PATH%"
if exist out rmdir /s /q out
echo Compiling UC6...
javac -encoding UTF-8 -d out src\domain\*.java src\dao\*.java src\controller\*.java src\view\*.java src\devtest\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Send a screenshot of this window.
    pause
    exit /b 1
)
echo Starting UC6 demo...
java -cp out devtest.DemoApp
