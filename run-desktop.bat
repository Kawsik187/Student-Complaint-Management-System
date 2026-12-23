@echo off
title Complaint Management System - Desktop Mode
cd /d "%~dp0src"
start javaw -cp ".;..\lib\*" GrievanceRedressalApp
