@echo off
cd /d "%~dp0"
if exist RoboticsMovementController.jar (
    java -jar RoboticsMovementController.jar
) else (
    if not exist out\robotics\ui\RobotDashboard.class call build.bat
    if errorlevel 1 exit /b 1
    java -cp out robotics.ui.RobotDashboard
)
