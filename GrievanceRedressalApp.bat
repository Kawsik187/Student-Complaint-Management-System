@echo off
REM Grievance Redressal Application Launcher
REM Change to the application directory
cd /d "%~dp0"

REM Run the application
start "Grievance Redressal System" javaw -cp ".;lib\sqlite-jdbc-3.46.1.0.jar;lib\slf4j-api-2.0.9.jar;lib\slf4j-simple-2.0.9.jar" GrievanceRedressalApp

REM Close this command window immediately
exit
