@echo off
cd /d "%~dp0"
echo Enter: RobotID Name Type Distance Battery
if exist RoboticsMovementController.jar (
    java -cp RoboticsMovementController.jar robotics.controller.RobotController
) else (
    if not exist out\robotics\controller\RobotController.class call build.bat
    if errorlevel 1 exit /b 1
    java -cp out robotics.controller.RobotController
)
pause
