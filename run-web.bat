@echo off
title Complaint Management System - Web Server Mode
color 0A
echo.
echo ════════════════════════════════════════════════════════
echo        COMPLAINT MANAGEMENT WEB SERVER - STARTING...
echo ════════════════════════════════════════════════════════
echo.
cd src
java -cp ".;..\lib\*" GrievanceWebServer
