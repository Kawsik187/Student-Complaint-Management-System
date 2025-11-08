╔══════════════════════════════════════════════════════════════════════╗
║                                                                      ║
║         COMPLAINT MANAGEMENT SYSTEM - QUICK START GUIDE              ║
║                       For Students & Staff                           ║
║                                                                      ║
╚══════════════════════════════════════════════════════════════════════╝

📋 SYSTEM REQUIREMENTS
══════════════════════
✓ Windows 7/8/10/11
✓ Java 8 or higher (Download from: https://www.java.com/)
✓ 100 MB free disk space
✓ Screen resolution: 1024x768 minimum


🚀 INSTALLATION METHODS
═══════════════════════

METHOD 1: AUTOMATIC INSTALLATION (EASIEST)
────────────────────────────────────────────
1. Double-click "install.bat"
2. Follow the on-screen instructions
3. Desktop shortcut will be created automatically
4. Launch from desktop or Start Menu


METHOD 2: MANUAL INSTALLATION
────────────────────────────────
1. Extract all files to a folder (e.g., C:\GrievanceApp)
2. Make sure Java is installed
3. Double-click "run-grievance-hidden.vbs" to run
4. Create shortcut manually if needed


💻 HOW TO RUN
═════════════
→ Double-click "Complaint Management System" icon on desktop
   OR
→ Run "run-grievance-hidden.vbs" from installation folder
   OR
→ Search "Complaint Management System" in Start Menu


🔑 DEFAULT LOGIN CREDENTIALS
════════════════════════════

STUDENT LOGIN:
├─ Student ID: S001
├─ Password: pass123
└─ (Use this to test student features)

ADMIN LOGIN:
├─ Admin ID: ADMIN
├─ Password: admin123
└─ (Full access to manage all complaints)


✨ FEATURES
══════════

FOR STUDENTS:
├─ Register new account
├─ Submit complaints/grievances
├─ Track complaint status
├─ View notifications
├─ Export complaint history
└─ Provide feedback on resolved complaints

FOR ADMINISTRATORS:
├─ View all complaints in one dashboard
├─ Filter by status/priority/category
├─ Update complaint status
├─ Assign to departments
├─ Export reports (CSV format)
├─ View statistics and analytics
└─ Delete inappropriate complaints


📱 MOBILE ACCESS
═══════════════

This is a Windows desktop application. For mobile access:

OPTION 1: Remote Desktop (Quick Solution)
   • Install "Microsoft Remote Desktop" app on your phone
   • Connect to the PC running this application
   • Use it as if you're on the PC

OPTION 2: Web Version (Future)
   • Contact IT department for web-based version
   • Access from any device with a browser

OPTION 3: Android App (Future)
   • Native Android app under development
   • Will be available on institution's app store


🔧 TROUBLESHOOTING
═══════════════════

PROBLEM: "Java is not recognized..."
SOLUTION:
   1. Install Java from https://www.java.com/
   2. Restart your computer
   3. Try running the application again

PROBLEM: Application won't start
SOLUTION:
   1. Right-click "run-grievance.bat" → Run as administrator
   2. Check if 'lib' folder exists with SQLite driver
   3. Make sure all .class files are present

PROBLEM: Database error
SOLUTION:
   1. Close the application
   2. Delete "grievance.db" file
   3. Restart (new database will be created)

PROBLEM: Forgot password
SOLUTION:
   • Students: Contact admin to reset
   • Admin: Default password is "admin123"

PROBLEM: Screen size issues
SOLUTION:
   • Application auto-adjusts to screen size
   • Try changing Windows display scaling
   • Minimize other windows for more space


📂 IMPORTANT FILES
═══════════════════

grievance.db ────────→ Database (all your data is here - BACKUP THIS!)
run-grievance-hidden.vbs ─→ Launch file (no console window)
run-grievance.bat ───→ Alternative launcher (with console)
lib/ ────────────────→ Required Java libraries
src/ ────────────────→ Source code
app-icon.ico ────────→ Application icon


💾 BACKING UP DATA
═══════════════════

YOUR DATA IS STORED IN: grievance.db

To backup:
   1. Close the application
   2. Copy "grievance.db" to a safe location
   3. To restore: replace the file with your backup


🗑️ UNINSTALLATION
═════════════════

AUTOMATIC:
   • Run "uninstall.bat" (if provided)

MANUAL:
   1. Delete installation folder (e.g., C:\GrievanceApp)
   2. Delete desktop shortcut
   3. Delete Start Menu shortcut from:
   %APPDATA%\Microsoft\Windows\Start Menu\Programs\Complaint Management System


📊 COMPLAINT CATEGORIES
═══════════════════════

• ACADEMIC ─────→ Course, exam, grading issues
• INFRASTRUCTURE ─→ Buildings, facilities, maintenance
• HOSTEL ───────→ Accommodation problems
• LIBRARY ──────→ Books, access, facilities
• TRANSPORT ────→ Bus, parking, commute issues
• CANTEEN ──────→ Food quality, hygiene, pricing
• SPORTS ───────→ Equipment, grounds, facilities
• ADMINISTRATIVE ─→ Documentation, procedures, staff
• FINANCIAL ────→ Fees, scholarships, refunds
• OTHER ────────→ Any other concerns


🎯 COMPLAINT STATUS
═══════════════════

PENDING ────────→ Just submitted, waiting for review
IN_PROGRESS ────→ Being worked on by department
RESOLVED ───────→ Issue has been fixed
CLOSED ─────────→ Marked as complete (with feedback)


⚡ QUICK TIPS
═════════════

✓ Be specific in complaint descriptions
✓ Select correct category for faster resolution
✓ Check notifications regularly for updates
✓ Provide feedback after resolution
✓ Export your complaint history for records
✓ Contact admin for urgent issues


📞 SUPPORT & CONTACT
════════════════════

Technical Issues:
   Email: it-support@university.edu
   Phone: +1 (XXX) XXX-XXXX
   Office: IT Help Desk, Main Building

Grievance Queries:
   Email: grievance@university.edu
   Office: Student Affairs, Room XXX


📚 ADDITIONAL RESOURCES
═══════════════════════

Full Documentation: INSTALLATION_GUIDE.md
Database Info: DATABASE_INFO.md
Icon Setup: DESKTOP_SETUP.md


⚖️ TERMS OF USE
═══════════════

• Use institutional credentials only
• Do not share your password
• Submit genuine grievances only
• Misuse may result in disciplinary action
• Data is stored locally and securely


═══════════════════════════════════════════════════════════════════

Version: 1.0
Last Updated: November 5, 2025
Developed by: IT Department

For the latest updates and information, contact your institution's
IT department or student affairs office.

═══════════════════════════════════════════════════════════════════
