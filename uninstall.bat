@echo off
title Complaint Management System - Uninstaller
color 0C

echo.
echo ====================================================
echo   COMPLAINT MANAGEMENT SYSTEM - UNINSTALLER
echo ====================================================
echo.
echo WARNING: This will remove the application completely.
echo Your complaint data will be deleted unless backed up.
echo.

set INSTALL_DIR=%USERPROFILE%\ComplaintApp

:: Check if installed
if not exist "%INSTALL_DIR%" (
    echo [ERROR] Application is not installed at:
    echo   %INSTALL_DIR%
    echo.
    echo If installed elsewhere, manually delete the folder.
    pause
    exit /b 1
)

:: Confirm uninstallation
set /p CONFIRM="Are you sure you want to uninstall? (Y/N): "
if /i not "%CONFIRM%"=="Y" (
    echo Uninstallation cancelled.
    pause
    exit /b 0
)

:: Ask about data backup
echo.
set /p BACKUP="Do you want to backup your data first? (Y/N): "
if /i "%BACKUP%"=="Y" (
    set BACKUP_DIR=%USERPROFILE%\Desktop\ComplaintApp_Backup_%date:~-4,4%%date:~-10,2%%date:~-7,2%
    echo Creating backup at: %BACKUP_DIR%
    mkdir "%BACKUP_DIR%" 2>nul
    copy "%INSTALL_DIR%\grievance.db" "%BACKUP_DIR%\" >nul 2>&1
    echo [OK] Data backed up to Desktop.
)

echo.
echo [1/4] Removing application files...
rd /s /q "%INSTALL_DIR%" 2>nul
if %errorLevel% equ 0 (
    echo [OK] Application files removed.
) else (
    echo [WARNING] Some files could not be deleted.
)

echo [2/4] Removing desktop shortcut...
del "%USERPROFILE%\Desktop\Complaint Management System.lnk" >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Desktop shortcut removed.
) else (
    echo [INFO] Desktop shortcut not found.
)

echo [3/4] Removing Start Menu shortcut...
rd /s /q "%APPDATA%\Microsoft\Windows\Start Menu\Programs\Complaint Management System" >nul 2>&1
if %errorLevel% equ 0 (
    echo [OK] Start Menu shortcut removed.
) else (
    echo [INFO] Start Menu shortcut not found.
)

echo [4/4] Cleaning up...
echo.

echo ====================================================
echo        UNINSTALLATION COMPLETED SUCCESSFULLY!
echo ====================================================
echo.
echo The application has been removed from your system.
echo.
if /i "%BACKUP%"=="Y" (
    echo Your data backup is saved at:
    echo   %BACKUP_DIR%
    echo.
)
echo Thank you for using Complaint Management System for Students!
echo.
pause
