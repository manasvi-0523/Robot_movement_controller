@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 exit /b 1
if not exist out\fonts mkdir out\fonts
xcopy /Y /Q resources\fonts\* out\fonts\ >nul
echo Build successful.
