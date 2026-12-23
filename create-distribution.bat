@echo off
title Create Distribution Package
color 0B

echo.
echo ====================================================
echo      CREATE DISTRIBUTION PACKAGE
echo ====================================================
echo.

set DIST_DIR=GrievanceApp-Distribution
set TIMESTAMP=%date:~-4,4%%date:~-10,2%%date:~-7,2%_%time:~0,2%%time:~3,2%%time:~6,2%
set TIMESTAMP=%TIMESTAMP: =0%
set ZIP_NAME=GrievanceApp-v1.0-%TIMESTAMP%.zip

echo Creating distribution package...
echo.

:: Clean up old distribution folder
if exist "%DIST_DIR%" (
    echo [1/6] Cleaning old distribution folder...
    rd /s /q "%DIST_DIR%"
) else (
    echo [1/6] No previous distribution found.
)

:: Create distribution directory structure
echo [2/6] Creating directory structure...
mkdir "%DIST_DIR%"
mkdir "%DIST_DIR%\src"
mkdir "%DIST_DIR%\lib"

:: Copy source files
echo [3/6] Copying source files...
copy "src\GrievanceRedressalApp.java" "%DIST_DIR%\src\" >nul

:: Copy compiled classes
echo [4/6] Copying compiled classes...
copy "src\*.class" "%DIST_DIR%\src\" >nul 2>&1

mkdir "%DIST_DIR%\src\web"
copy "src\web\*" "%DIST_DIR%\src\web\" >nul
copy "run-desktop.bat" "%DIST_DIR%\" >nul
copy "run-web.bat" "%DIST_DIR%\" >nul
copy "run-hybrid.bat" "%DIST_DIR%\" >nul

:: Copy library files
echo [5/6] Copying libraries...
copy "lib\*" "%DIST_DIR%\lib\" >nul

:: Copy essential files
echo [6/6] Copying application files...
copy "run-grievance-hidden.vbs" "%DIST_DIR%\" >nul
copy "run-grievance.bat" "%DIST_DIR%\" >nul
copy "app-icon.ico" "%DIST_DIR%\" >nul 2>&1
copy "install.bat" "%DIST_DIR%\" >nul
copy "uninstall.bat" "%DIST_DIR%\" >nul
copy "README_USERS.txt" "%DIST_DIR%\README.txt" >nul
copy "INSTALLATION_GUIDE.md" "%DIST_DIR%\" >nul

:: Create fresh database (without old data)
echo.
echo Creating fresh database...
if exist "grievance.db" (
    copy "grievance.db" "%DIST_DIR%\grievance.db" >nul
    echo [OK] Sample database included.
) else (
    echo [INFO] No database file found. Will be created on first run.
)

:: Create distribution info file
echo Creating distribution info...
(
echo Grievance Redressal Application - Distribution Package
echo ======================================================
echo.
echo Build Date: %date% %time%
echo Version: 1.0
echo.
echo Contents:
echo - Application source code
echo - Compiled Java classes
echo - SQLite JDBC driver
echo - Installation scripts
echo - User documentation
echo.
echo Installation:
echo 1. Extract all files to a folder
echo 2. Run install.bat
echo 3. Follow on-screen instructions
echo.
echo For manual installation, see INSTALLATION_GUIDE.md
echo.
echo System Requirements:
echo - Windows 7/8/10/11
echo - Java 8 or higher
echo - 100 MB disk space
echo.
echo Default Credentials:
echo Student: ID=S001, Password=pass123
echo Admin: ID=ADMIN, Password=admin123
echo.
) > "%DIST_DIR%\DISTRIBUTION_INFO.txt"

:: Create quick start batch file
(
echo @echo off
echo echo Starting Grievance Redressal Application...
echo echo.
echo echo If this is your first time:
echo echo 1. Make sure Java is installed
echo echo 2. Run install.bat for full installation
echo echo.
echo echo Login Credentials:
echo echo Student: S001 / pass123
echo echo Admin: ADMIN / admin123
echo echo.
echo pause
echo start "" "run-grievance-hidden.vbs"
) > "%DIST_DIR%\QUICK_START.bat"

echo.
echo ====================================================
echo     DISTRIBUTION PACKAGE CREATED SUCCESSFULLY!
echo ====================================================
echo.
echo Location: %DIST_DIR%
echo.
echo Contents:
dir /b "%DIST_DIR%"
echo.

:: Offer to create ZIP file
set /p CREATE_ZIP="Do you want to create a ZIP file? (Y/N): "
if /i "%CREATE_ZIP%"=="Y" (
    echo.
    echo Creating ZIP file...
    
    :: Check if PowerShell is available
    powershell -Command "Compress-Archive -Path '%DIST_DIR%\*' -DestinationPath '%ZIP_NAME%' -Force" 2>nul
    
    if %errorLevel% equ 0 (
        echo [OK] ZIP file created: %ZIP_NAME%
        echo.
        echo File size:
        dir "%ZIP_NAME%" | find "%ZIP_NAME%"
    ) else (
        echo [INFO] Could not create ZIP automatically.
        echo Please manually compress the '%DIST_DIR%' folder.
    )
)

echo.
echo ====================================================
echo NEXT STEPS:
echo ====================================================
echo.
echo 1. Test the package by running install.bat from the distribution folder
echo 2. Verify the application launches correctly
echo 3. Share the ZIP file or folder with students
echo.
echo Distribution Methods:
echo - USB drive
echo - Email (if size permits)
echo - Network share
echo - Cloud storage (Google Drive, OneDrive, etc.)
echo - Institution's portal
echo.
pause
