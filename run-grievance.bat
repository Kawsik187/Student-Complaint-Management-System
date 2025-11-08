@echo off
cd /d "%~dp0"
cd src
start javaw -cp ".;../lib/*" GrievanceRedressalApp
