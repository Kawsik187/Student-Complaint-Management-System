@echo off
echo Converting PNG to ICO for Windows shortcut...

REM Check if ImageMagick or other converter is available
where magick >nul 2>nul
if %errorlevel% equ 0 (
    magick app-icon.png -define icon:auto-resize=256,128,64,48,32,16 app-icon.ico
    echo Icon converted successfully!
) else (
    echo ImageMagick not found. Using PNG directly.
    echo Note: For best results, you can manually convert app-icon.png to .ico format
    echo using an online converter like https://convertio.co/png-ico/
)

REM Update the shortcut with the icon
    powershell -Command "$DesktopPath = [Environment]::GetFolderPath('Desktop'); $WshShell = New-Object -ComObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut(\"$DesktopPath\Complaint Management System.lnk\"); $Shortcut.TargetPath = '%CD%\GrievanceRedressalApp.bat'; $Shortcut.WorkingDirectory = '%CD%'; if (Test-Path '%CD%\app-icon.ico') { $Shortcut.IconLocation = '%CD%\app-icon.ico' } else { $Shortcut.IconLocation = '%CD%\app-icon.png' }; $Shortcut.Description = 'Complaint Management System for Students'; $Shortcut.Save(); Write-Host 'Desktop shortcut updated!' -ForegroundColor Green"

pause
