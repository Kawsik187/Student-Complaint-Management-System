# PowerShell script to run Complaint Management System
Write-Host "Starting Complaint Management System with SQLite Database..." -ForegroundColor Green
java -cp ".;lib\sqlite-jdbc-3.46.1.0.jar;lib\slf4j-api-2.0.9.jar;lib\slf4j-simple-2.0.9.jar" GrievanceRedressalApp
