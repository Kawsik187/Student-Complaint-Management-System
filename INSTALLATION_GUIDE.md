# Grievance Redressal Application - Installation Guide

## 📋 Table of Contents
1. [Windows PC Installation](#windows-pc-installation)
2. [Mobile Installation (Android)](#mobile-installation-android)
3. [System Requirements](#system-requirements)
4. [Troubleshooting](#troubleshooting)

---

## 💻 Windows PC Installation

### Prerequisites
- **Java Runtime Environment (JRE) 8 or higher**
- **Windows 7/8/10/11**
- **Minimum 100 MB free disk space**

### Option 1: Simple Installation Package (Recommended)

#### Step 1: Download the Package
Download `GrievanceApp-Installer.zip` from the distribution link provided by your institution.

#### Step 2: Extract Files
1. Right-click the downloaded ZIP file
2. Select "Extract All..."
3. Choose a destination folder (e.g., `C:\GrievanceApp`)
4. Click "Extract"

#### Step 3: Run the Application
1. Navigate to the extracted folder
2. Double-click `GrievanceApp.exe` or `run-grievance-hidden.vbs`
3. The application will launch without showing a console window

#### Step 4: Create Desktop Shortcut (Optional)
1. Right-click on `run-grievance-hidden.vbs`
2. Select "Send to" → "Desktop (create shortcut)"
3. Rename the shortcut to "Complaint Management System"

### Option 2: Manual Installation

#### Step 1: Install Java
1. Download Java from: https://www.oracle.com/java/technologies/downloads/
2. Or use OpenJDK: https://adoptium.net/
3. Run the installer and follow the prompts
4. Verify installation:
   - Open Command Prompt (cmd)
   - Type: `java -version`
   - You should see Java version information

#### Step 2: Copy Application Files
Copy these files/folders to the target PC:
```
GrievanceApp/
├── src/
│   └── GrievanceRedressalApp.java
├── lib/
│   └── sqlite-jdbc-3.46.1.3.jar
├── grievance.db
├── app-icon.ico
├── run-grievance-hidden.vbs
├── run-grievance.bat
└── *.class files
```

#### Step 3: Test the Installation
1. Double-click `run-grievance-hidden.vbs`
2. The login screen should appear
3. Test with sample credentials:
   - **Student**: ID: `S001`, Password: `pass123`
   - **Admin**: ID: `ADMIN`, Password: `admin123`

---

## 📱 Mobile Installation (Android)

### Important Note
This is a **Java Swing desktop application** designed for Windows. To make it work on mobile devices, you have **three options**:

### Option 1: Convert to Android App (Recommended for Production)

You'll need to recreate the app as a native Android application. This requires:

**Technology Stack:**
- Android Studio
- Java/Kotlin for Android
- SQLite for Android
- Material Design UI components

**Estimated Development Time:** 2-4 weeks

**Basic Steps:**
1. Install Android Studio
2. Create new Android project
3. Implement the same functionality:
   - Student registration/login
   - Complaint submission
   - Admin panel
   - SQLite database
4. Build APK file
5. Distribute to students

### Option 2: Web-Based Version (Cross-Platform Solution)

Convert the application to a web app accessible from any device:

**Technology Stack:**
- Backend: Spring Boot (Java), Node.js, or Python Flask
- Frontend: React, Angular, or Vue.js
- Database: MySQL, PostgreSQL, or SQLite
- Hosting: AWS, Azure, or Heroku

**Benefits:**
- Works on PC, mobile, tablets
- No installation required
- Centralized database
- Easy updates

**Basic Architecture:**
```
Students/Admin → Web Browser → Server → Database
```

### Option 3: Remote Desktop Access (Quick Solution)

Students can access the PC application from mobile using:

**Microsoft Remote Desktop:**
1. Install "Microsoft Remote Desktop" app from Play Store/App Store
2. Enable Remote Desktop on the host PC
3. Connect from mobile device
4. Use the app as if on PC

**Chrome Remote Desktop:**
1. Install Chrome Remote Desktop on PC and mobile
2. Set up remote access
3. Connect and use the application

---

## 📦 Creating a Distribution Package

### For Windows PC Distribution

#### Step 1: Create Distribution Folder
```batch
mkdir GrievanceApp-Distribution
cd GrievanceApp-Distribution
```

#### Step 2: Copy Required Files
Copy these essential files:
- All `.class` files
- `lib/` folder with SQLite JDBC driver
- `grievance.db` (or create fresh empty database)
- `run-grievance-hidden.vbs`
- `run-grievance.bat`
- `app-icon.ico`
- `README.txt` (user instructions)

#### Step 3: Create README.txt
Include basic instructions:
```
GRIEVANCE REDRESSAL APPLICATION
===============================

REQUIREMENTS:
- Java 8 or higher must be installed
- Windows operating system

TO RUN:
1. Double-click "run-grievance-hidden.vbs"
2. Login with your credentials

DEFAULT ACCOUNTS:
- Student: ID: S001, Password: pass123
- Admin: ID: ADMIN, Password: admin123

SUPPORT:
Contact your IT department for assistance.
```

#### Step 4: Create Installer Script (Optional)
Create `install.bat`:
```batch
@echo off
echo Installing Grievance Redressal Application...
echo.

:: Create installation directory
set INSTALL_DIR=%ProgramFiles%\GrievanceApp
mkdir "%INSTALL_DIR%" 2>nul

:: Copy files
xcopy /E /I /Y "." "%INSTALL_DIR%"

:: Create desktop shortcut
powershell -Command "$WshShell = New-Object -ComObject WScript.Shell; $Shortcut = $WshShell.CreateShortcut('%USERPROFILE%\Desktop\Complaint Management System.lnk'); $Shortcut.TargetPath = '%INSTALL_DIR%\run-grievance-hidden.vbs'; $Shortcut.IconLocation = '%INSTALL_DIR%\app-icon.ico'; $Shortcut.Save()"

echo.
echo Installation complete!
echo Desktop shortcut created.
echo.
pause
```

#### Step 5: Compress for Distribution
1. Select all files in the distribution folder
2. Right-click → "Send to" → "Compressed (zipped) folder"
3. Name it: `GrievanceApp-Installer.zip`

---

## 🔧 System Requirements

### Windows PC
- **OS:** Windows 7/8/10/11 (32-bit or 64-bit)
- **Java:** JRE 8 or higher
- **RAM:** Minimum 512 MB (1 GB recommended)
- **Disk Space:** 100 MB free space
- **Display:** 1024x768 minimum resolution

### Android Mobile (If Converting)
- **OS:** Android 8.0 (Oreo) or higher
- **RAM:** Minimum 2 GB
- **Disk Space:** 50 MB free space
- **Internet:** Optional (for cloud sync)

---

## 🐛 Troubleshooting

### Windows PC Issues

#### "Java is not recognized as an internal or external command"
**Solution:**
1. Install Java JRE from https://www.java.com/
2. Add Java to system PATH
3. Restart computer

#### "Application won't start"
**Solution:**
1. Right-click `run-grievance.bat` → "Run as administrator"
2. Check if `lib/sqlite-jdbc-3.46.1.3.jar` exists
3. Verify all `.class` files are present

#### "Database error"
**Solution:**
1. Delete `grievance.db` file
2. Restart application (it will create a new database)

#### "Window is too small/large"
**Solution:**
- The application auto-sizes to your screen
- If issues persist, check display scaling settings

### Mobile Access Issues

#### "Can't connect via Remote Desktop"
**Solution:**
1. Verify Remote Desktop is enabled on host PC
2. Check firewall settings
3. Ensure both devices are on same network or use VPN

#### "App is too small on mobile screen"
**Solution:**
- Use landscape orientation
- Pinch to zoom in remote desktop apps
- Consider web-based version for better mobile experience

---

## 📞 Support & Distribution

### For IT Administrators

#### Network Deployment
1. Copy application folder to network share
2. Create Group Policy to deploy desktop shortcut
3. Ensure all PCs have Java installed
4. Configure central database location (optional)

#### Bulk Installation Script
```powershell
# Deploy to multiple PCs
$computers = Get-Content "computers.txt"
foreach ($computer in $computers) {
    Copy-Item "\\server\GrievanceApp" "\\$computer\C$\Program Files\" -Recurse
}
```

### For Students

#### Quick Installation Checklist
- [ ] Java is installed (`java -version` in cmd)
- [ ] Application files extracted
- [ ] Double-click `run-grievance-hidden.vbs`
- [ ] Login screen appears
- [ ] Can submit and view complaints

---

## 🔄 Updates & Maintenance

### Updating the Application
1. Replace `.class` files with new versions
2. Update `GrievanceRedressalApp.java` if source is included
3. Keep `grievance.db` intact (preserves user data)
4. Restart the application

### Backing Up Data
The database file `grievance.db` contains all user data:
- Copy `grievance.db` to a safe location regularly
- Use Windows backup or cloud storage
- Restore by replacing the file

---

## 📧 Contact & Support

For technical assistance:
- **Email:** it-support@university.edu
- **Phone:** +1 (XXX) XXX-XXXX
- **Help Desk:** Room XXX, Main Building

---

**Version:** 1.0  
**Last Updated:** November 5, 2025  
**Developer:** IT Department
