# 🎓 Grievance Redressal Application - Complete Deployment Guide

## 📦 Package Contents

This package contains everything needed to deploy the Grievance Redressal Application to students' computers and mobile devices.

---

## 🚀 QUICK START - For Windows PC Installation

### For Students (Simplest Method):

1. **Download** the `GrievanceApp-Installer.zip` file
2. **Extract** all files to a folder
3. **Double-click** `install.bat`
4. **Follow** the on-screen instructions
5. **Launch** from desktop shortcut "Complaint Management System"

**Login Credentials:**
- Student: ID=`S001`, Password=`pass123`
- Admin: ID=`ADMIN`, Password=`admin123`

---

## 📚 Complete Documentation Files

### Installation & Setup
| File | Purpose |
|------|---------|
| `README_USERS.txt` | Quick start guide for end users |
| `INSTALLATION_GUIDE.md` | Comprehensive installation instructions |
| `MOBILE_DEPLOYMENT.md` | Mobile deployment options (Android/Web) |

### Scripts & Tools
| File | Purpose |
|------|---------|
| `install.bat` | Automatic installer for Windows |
| `uninstall.bat` | Complete uninstallation tool |
| `create-distribution.bat` | Create distribution package for sharing |
| `run-grievance-hidden.vbs` | Launch app without console window |
| `run-grievance.bat` | Alternative launcher (with console) |

### Documentation
| File | Purpose |
|------|---------|
| `DATABASE_INFO.md` | Database structure and SQL details |
| `DESKTOP_SETUP.md` | Desktop shortcut configuration |
| `CODE_INSPECTION_SETTINGS.md` | IDE settings documentation |

---

## 💻 Installation Methods Comparison

### Method 1: Automatic Installation (Recommended)
✅ **Easiest** - Just run `install.bat`  
✅ Creates desktop shortcut automatically  
✅ Sets up Start Menu entry  
✅ Perfect for non-technical users  

**Steps:**
```
1. Extract ZIP file
2. Run install.bat
3. Done!
```

### Method 2: Manual Installation
⚙️ **More control** - Manual file copying  
⚙️ Choose custom installation location  
⚙️ Good for network/portable installations  

**Steps:**
```
1. Copy folder to desired location
2. Double-click run-grievance-hidden.vbs
3. Create shortcuts manually if needed
```

### Method 3: Network Deployment
🏢 **For IT Admins** - Deploy to multiple PCs  
🏢 Centralized installation  
🏢 Group Policy integration  

**Steps:**
```
1. Copy to network share
2. Use install.bat in deployment script
3. Configure Group Policy for shortcuts
```

---

## 📱 Mobile Access Options

### Option 1: Remote Desktop (Quick & Easy)
**Time to setup:** 5 minutes  
**Best for:** Testing, temporary access  

**Tools:**
- Microsoft Remote Desktop
- Chrome Remote Desktop
- TeamViewer

**How it works:**
```
Student's Phone → Remote Desktop App → Your PC → Grievance App
```

### Option 2: Web Version (Recommended)
**Time to setup:** 3-6 weeks  
**Best for:** Production use, all platforms  

**Technologies:**
- Spring Boot backend
- React/Angular frontend
- Cloud hosting (Heroku/AWS)

**Benefits:**
- Works on ALL devices (PC, Mac, mobile, tablets)
- No installation needed
- Easy updates
- Access from anywhere

### Option 3: Native Android App
**Time to setup:** 2-4 weeks  
**Best for:** Best mobile experience  

**Technologies:**
- Android Studio
- Java/Kotlin
- Material Design

**Benefits:**
- Native mobile UI
- Offline support
- Best performance

**See:** `MOBILE_DEPLOYMENT.md` for detailed guides

---

## 🔧 System Requirements

### Windows PC
```
✓ Operating System: Windows 7/8/10/11
✓ Java: JRE 8 or higher
✓ RAM: 512 MB minimum (1 GB recommended)
✓ Disk Space: 100 MB
✓ Screen: 1024x768 minimum
```

### Java Installation
If Java is not installed:
1. Download from https://www.java.com/
2. Or use OpenJDK: https://adoptium.net/
3. Run installer
4. Restart computer

**Verify Java:**
```cmd
java -version
```

---

## 📤 Distribution Methods

### For Individual Students

#### Email Distribution
```
1. Create ZIP with create-distribution.bat
2. Upload to Google Drive/OneDrive
3. Share download link via email
4. Students download and extract
```

#### USB Distribution
```
1. Copy distribution folder to USB drive
2. Give USB to students
3. Students copy to their PC
4. Run install.bat
```

### For Bulk Deployment (IT Admins)

#### Network Share
```batch
# Place on network share
\\server\software\GrievanceApp\

# Students run from there
\\server\software\GrievanceApp\install.bat
```

#### Group Policy Deployment
```
1. Place installer on network share
2. Create GPO for software deployment
3. Assign to student computer OU
4. Automatic installation on login
```

---

## 🎯 Feature Overview

### For Students
```
✓ Register new account
✓ Submit grievances/complaints
✓ Track complaint status (Pending/In Progress/Resolved)
✓ View real-time notifications
✓ Export complaint history to CSV
✓ Provide feedback on resolutions
✓ Secure password authentication
```

### For Administrators
```
✓ View all complaints in dashboard
✓ Filter by Status/Priority/Category/Department
✓ Update complaint status
✓ Assign to departments
✓ Export comprehensive reports
✓ View statistics and analytics
✓ Delete inappropriate complaints
✓ Manage system-wide operations
```

### Categories Supported
```
• ACADEMIC - Courses, exams, grades
• INFRASTRUCTURE - Buildings, facilities
• HOSTEL - Accommodation issues
• LIBRARY - Books, access, services
• TRANSPORT - Bus, parking, commute
• CANTEEN - Food quality, hygiene
• SPORTS - Equipment, facilities
• ADMINISTRATIVE - Documentation, procedures
• FINANCIAL - Fees, scholarships, refunds
• OTHER - Miscellaneous concerns
```

---

## 🗄️ Data Management

### Database File: `grievance.db`
This SQLite database contains ALL application data:
- Student accounts
- Complaints
- Status updates
- Notifications

### Backup Strategy
```batch
# Manual backup
copy grievance.db grievance-backup-%date%.db

# Automatic backup (add to install.bat)
xcopy grievance.db backup\ /D /Y
```

### Fresh Installation
- Include sample `grievance.db` with demo data
- Or exclude it - app creates new database automatically

---

## 🔐 Security Features

### Password Security
```
✓ SHA-256 password hashing
✓ No plain text storage
✓ Secure authentication
```

### Access Control
```
✓ Role-based access (Student/Admin)
✓ Students see only their complaints
✓ Admins see all complaints
```

### Data Security
```
✓ Local SQLite database
✓ No internet required
✓ Data stays on local machine
```

---

## 🛠️ Troubleshooting

### Common Issues

#### "Java is not recognized..."
**Problem:** Java not installed or not in PATH  
**Solution:**
```
1. Install Java from https://www.java.com/
2. Restart computer
3. Run install.bat again
```

#### Application won't start
**Problem:** Missing files or permissions  
**Solution:**
```
1. Right-click run-grievance.bat → Run as administrator
2. Check if lib/sqlite-jdbc-3.46.1.3.jar exists
3. Verify all .class files are present
```

#### Database error
**Problem:** Corrupted database  
**Solution:**
```
1. Close application
2. Backup grievance.db (if needed)
3. Delete grievance.db
4. Restart app (creates fresh database)
```

#### Screen size issues
**Problem:** App too small/large  
**Solution:**
```
1. Application auto-adjusts to screen
2. Check Windows display scaling
3. Try different screen resolution
```

---

## 📊 Deployment Checklist

### Before Distribution
- [ ] Test on clean Windows PC
- [ ] Verify Java requirements
- [ ] Test install.bat script
- [ ] Check all documentation files included
- [ ] Test login with sample credentials
- [ ] Verify all features working
- [ ] Create distribution ZIP
- [ ] Test uninstall.bat

### Distribution Package Contents
- [ ] install.bat
- [ ] uninstall.bat
- [ ] run-grievance-hidden.vbs
- [ ] run-grievance.bat
- [ ] src/ folder with source code
- [ ] lib/ folder with SQLite driver
- [ ] All .class files
- [ ] grievance.db (optional)
- [ ] app-icon.ico
- [ ] README_USERS.txt
- [ ] INSTALLATION_GUIDE.md

### After Distribution
- [ ] Monitor for installation issues
- [ ] Collect user feedback
- [ ] Plan updates if needed
- [ ] Consider web version for mobile users
- [ ] Setup support channel

---

## 🎓 Training & Support

### For Students
**Training Materials:**
```
• README_USERS.txt - Quick reference
• Video tutorial (create if needed)
• FAQ document
• Live demo session
```

**Support Channels:**
```
• Email: grievance-support@university.edu
• Help desk: IT Department
• Phone: +1 (XXX) XXX-XXXX
• Office hours: Mon-Fri 9 AM - 5 PM
```

### For Administrators
**Admin Training:**
```
• System overview
• Complaint management workflow
• Report generation
• Database backup procedures
• Troubleshooting guide
```

---

## 🚀 Future Enhancements

### Phase 1 (Immediate)
- [ ] Deploy to all student PCs
- [ ] Setup support system
- [ ] Monitor usage and issues

### Phase 2 (Short-term)
- [ ] Create web-based version
- [ ] Mobile-friendly interface
- [ ] Cloud database option
- [ ] Email notifications

### Phase 3 (Long-term)
- [ ] Native Android app
- [ ] iOS app
- [ ] Advanced analytics
- [ ] Integration with student portal
- [ ] Multi-language support

---

## 📞 Contact Information

**Technical Support:**
```
Email: it-support@university.edu
Phone: +1 (XXX) XXX-XXXX
Office: IT Help Desk, Main Building
Hours: Monday - Friday, 9 AM - 5 PM
```

**Grievance Queries:**
```
Email: grievance@university.edu
Office: Student Affairs, Room XXX
Hours: Monday - Friday, 10 AM - 4 PM
```

**Developer:**
```
Project Repository: [GitHub URL]
Documentation: See all .md files
Version: 1.0
Last Updated: November 5, 2025
```

---

## 📋 Quick Reference

### File Structure
```
GrievanceApp/
├── src/
│   └── GrievanceRedressalApp.java    (Source code)
├── lib/
│   └── sqlite-jdbc-3.46.1.3.jar      (Database driver)
├── *.class files                      (Compiled Java)
├── grievance.db                       (SQLite database)
├── run-grievance-hidden.vbs          (Launch script)
├── run-grievance.bat                 (Alternative launcher)
├── install.bat                       (Installer)
├── uninstall.bat                     (Uninstaller)
├── app-icon.ico                      (Application icon)
└── README_USERS.txt                  (User guide)
```

### Command Summary
```batch
# Install application
install.bat

# Run application
run-grievance-hidden.vbs

# Uninstall application
uninstall.bat

# Create distribution package
create-distribution.bat

# Compile source code (if needed)
compile.bat
```

### Default Credentials
```
Student Demo Account:
  ID: S001
  Password: pass123

Administrator Account:
  ID: ADMIN
  Password: admin123
```

---

## ✅ Success Metrics

Track these metrics to measure deployment success:
```
• Number of successful installations
• Daily active users
• Complaints submitted
• Average resolution time
• User satisfaction ratings
• System uptime
• Support ticket volume
```

---

## 📝 License & Terms

```
This application is developed for educational purposes.
Use within institution only.
Do not redistribute without permission.
Contact IT department for licensing questions.
```

---

**🎉 You're Ready to Deploy!**

Follow the steps in this guide, and your students will be using the Grievance Redressal Application in no time. For any questions or issues, refer to the documentation files or contact the support team.

**Good luck with your deployment! 🚀**
