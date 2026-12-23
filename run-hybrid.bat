@echo off
title Grievance System - Hybrid Mode
color 0B
echo.
echo ════════════════════════════════════════════════════════
echo      GRIEVANCE SYSTEM - HYBRID MODE (CHOOSE)
echo ════════════════════════════════════════════════════════
echo.
cd /d "%~dp0src"
java -cp ".;..\lib\*" GrievanceHybridLauncher
