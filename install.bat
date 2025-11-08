@echo off
title Grievance Redressal Application - Installer
color 0A

echo.
echo ====================================================
echo    GRIEVANCE REDRESSAL APPLICATION - INSTALLER
echo ====================================================
echo.

:: Check for admin privileges
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [WARNING] Running without administrator privileges.
    echo Some features may not work properly.
    echo Right-click and select "Run as administrator" for full installation.
    echo.
    timeout /t 3
)

:: Set installation directory
set INSTALL_DIR=%USERPROFILE%\GrievanceApp
echo Installation Directory: %INSTALL_DIR%
echo.

:: Check if Java is installed
echo [1/5] Checking Java installation...
java -version >nul 2>&1
if %errorLevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH!
    echo.
    echo Please install Java from one of these sources:
    echo   - https://www.java.com/download/
    echo   - https://adoptium.net/
    echo.
    echo After installing Java, run this installer again.
    pause
    exit /b 1
)
echo [OK] Java is installed.
echo.

:: Create installation directory
echo [2/5] Creating installation directory...
if not exist "%INSTALL_DIR%" (
    mkdir "%INSTALL_DIR%"
    echo [OK] Directory created: %INSTALL_DIR%
) else (
    echo [INFO] Directory already exists: %INSTALL_DIR%
)
echo.

:: Copy files
echo [3/5] Copying application files...
xcopy /E /I /Y "src" "%INSTALL_DIR%\src" >nul
xcopy /E /I /Y "lib" "%INSTALL_DIR%\lib" >nul
copy /Y "*.class" "%INSTALL_DIR%\" >nul 2>&1
copy /Y "grievance.db" "%INSTALL_DIR%\" >nul 2>&1
copy /Y "run-grievance-hidden.vbs" "%INSTALL_DIR%\" >nul
copy /Y "run-grievance.bat" "%INSTALL_DIR%\" >nul
copy /Y "app-icon.ico" "%INSTALL_DIR%\" >nul 2>&1
copy /Y "INSTALLATION_GUIDE.md" "%INSTALL_DIR%\README.txt" >nul 2>&1
echo [OK] Files copied successfully.
echo.

:: Create desktop shortcut
echo [4/5] Creating desktop shortcut...
    powershell -Command "$WshShell = New-Object -ComObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%USERPROFILE%\Desktop\Complaint Management System.lnk'); $Shortcut.TargetPath = '%INSTALL_DIR%\run-grievance-hidden.vbs'; $Shortcut.IconLocation = '%INSTALL_DIR%\app-icon.ico'; $Shortcut.WorkingDirectory = '%INSTALL_DIR%'; $Shortcut.Description = 'Complaint Management System for Students'; $Shortcut.Save()" >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Desktop shortcut created.
) else (
    echo [WARNING] Could not create desktop shortcut automatically.
    echo You can create it manually by right-clicking run-grievance-hidden.vbs
)
echo.

:: Create start menu shortcut
echo [5/5] Creating Start Menu shortcut...
set START_MENU=%APPDATA%\Microsoft\Windows\Start Menu\Programs
if not exist "%START_MENU%\Complaint Management System" mkdir "%START_MENU%\Complaint Management System"
powershell -Command "$WshShell = New-Object -ComObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%START_MENU%\Complaint Management System\Complaint Management System.lnk'); $Shortcut.TargetPath = '%INSTALL_DIR%\run-grievance-hidden.vbs'; $Shortcut.IconLocation = '%INSTALL_DIR%\app-icon.ico'; $Shortcut.WorkingDirectory = '%INSTALL_DIR%'; $Shortcut.Description = 'Complaint Management System for Students'; $Shortcut.Save()" >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Start Menu shortcut created.
) else (
    echo [WARNING] Could not create Start Menu shortcut.
)
echo.

:: Installation complete
echo ====================================================
echo           INSTALLATION COMPLETED SUCCESSFULLY!
echo ====================================================
echo.
echo The application has been installed to:
echo   %INSTALL_DIR%
echo.
echo Desktop shortcut: "Complaint Management System"
echo Start Menu: All Programs ^> Complaint Management System
echo.
echo Default Login Credentials:
echo   Student: ID: S001, Password: pass123
echo   Admin:   ID: ADMIN, Password: admin123
echo.
echo To uninstall, simply delete:
echo   - %INSTALL_DIR%
echo   - Desktop shortcut
echo   - Start Menu shortcut
echo.
pause

:: Ask to launch application
echo.
set /p LAUNCH="Do you want to launch the application now? (Y/N): "
if /i "%LAUNCH%"=="Y" (
    cd "%INSTALL_DIR%"
    start "" "run-grievance-hidden.vbs"
)
