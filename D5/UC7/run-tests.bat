@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\domain\*.java src\dao\*.java src\controller\*.java src\view\*.java src\devtest\*.java
if errorlevel 1 exit /b 1
java -cp out devtest.ScenarioCheck
