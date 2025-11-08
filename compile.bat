@echo off
echo Compiling Grievance Redressal Application...
javac -cp ".;lib\sqlite-jdbc-3.46.1.0.jar" -d . src\GrievanceRedressalApp.java
if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
) else (
    echo Compilation failed!
    pause
)
