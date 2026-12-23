@echo off
title Compile Grievance System (Desktop + Web)
color 0B

echo.
echo ════════════════════════════════════════════════════════
echo   COMPILING GRIEVANCE REDRESSAL SYSTEM (HYBRID MODE)
echo ════════════════════════════════════════════════════════
echo.

cd /d "%~dp0src"

echo [1/3] Compiling main application...
javac -encoding UTF-8 -cp ".;..\lib\*" GrievanceRedressalApp.java
if %errorLevel% neq 0 (
    echo [ERROR] Failed to compile main application!
    pause
    exit /b 1
)
echo [OK] Main application compiled.

echo [2/3] Compiling web server...
javac -encoding UTF-8 -cp ".;..\lib\*" GrievanceWebServer.java
if %errorLevel% neq 0 (
    echo [ERROR] Failed to compile web server!
    pause
    exit /b 1
)
echo [OK] Web server compiled.

echo [3/3] Compiling hybrid launcher...
javac -encoding UTF-8 -cp ".;..\lib\*" GrievanceHybridLauncher.java
if %errorLevel% neq 0 (
    echo [ERROR] Failed to compile hybrid launcher!
    pause
    exit /b 1
)
echo [OK] Hybrid launcher compiled.

echo.
echo ════════════════════════════════════════════════════════
echo            COMPILATION COMPLETED SUCCESSFULLY!
echo ════════════════════════════════════════════════════════
echo.
echo Files compiled:
echo  ✓ GrievanceRedressalApp.java (Desktop UI)
echo  ✓ GrievanceWebServer.java (Web Server)
echo  ✓ GrievanceHybridLauncher.java (Launcher)
echo.
echo You can now run:
echo  • run-desktop.bat     - Desktop app only
echo  • run-web.bat         - Web server only  
echo  • run-hybrid.bat      - Both (Choose on startup)
echo.
rem Pause at the end for interactive use. When running non-interactively set NO_PAUSE=1
if not defined NO_PAUSE (
    pause
)
