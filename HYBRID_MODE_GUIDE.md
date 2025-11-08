# 🚀 Hybrid Mode Guide - Desktop + Web Version

## 📋 Overview

Your Complaint Management System for Students now supports **BOTH** desktop and web modes simultaneously!

### ✨ What This Means:
- **Desktop App**: Full-featured Windows application (for admins)
- **Web Version**: Browser-based access on localhost (for students)
- **Same Database**: Both modes share the same SQLite database
- **No Code Conversion**: Original desktop code remains untouched!

---

## 🎯 Three Running Modes

### Mode 1: Desktop Only
```batch
run-desktop.bat
or
run-desktop-hidden.vbs
```
- Traditional Windows application
- Full admin features
- No web access

### Mode 2: Web Server Only  
```batch
run-web.bat
or
run-web-hidden.vbs
```
- Web server on http://localhost:8080
- Students access via browser
- Works on mobile devices (same network)

### Mode 3: Hybrid (Both)
```batch
run-hybrid.bat
or
run-hybrid-hidden.vbs
```
- Shows dialog to choose mode
- Can run both simultaneously
- **RECOMMENDED for campus deployment**

---

## 🔧 Setup Instructions

### Step 1: Compile Everything
```batch
compile-all.bat
```

This compiles:
- ✅ GrievanceRedressalApp.java (Desktop)
- ✅ GrievanceWebServer.java (Web Server)
- ✅ GrievanceHybridLauncher.java (Launcher)

### Step 2: Choose Your Mode

#### For Admin Use (Desktop):
```batch
run-desktop.bat
```

#### For Student Web Access:
```batch
run-web.bat
```
Then students open: **http://localhost:8080**

#### For Both (Recommended):
```batch
run-hybrid.bat
```
A dialog appears - choose your preference!

---

## 🌐 Web Server Access

### Local Access (Same Computer):
```
http://localhost:8080
```

### Network Access (Other Devices):

1. **Find Your IP Address:**
```batch
ipconfig
```
Look for "IPv4 Address" (e.g., 192.168.1.100)

2. **Students Access From:**
```
http://192.168.1.100:8080
```

3. **Supported Devices:**
- ✅ Windows PCs
- ✅ Mac computers
- ✅ Android phones/tablets
- ✅ iPhones/iPads
- ✅ Linux machines
- ✅ Any device with a web browser!

---

## 📱 Mobile Device Access

### On Same Wi-Fi Network:

**Step 1:** Run the web server on your PC
```batch
run-web.bat
```

**Step 2:** Find your PC's IP address
```batch
ipconfig
```
Example: `192.168.1.100`

**Step 3:** On mobile device:
1. Open any browser (Chrome, Safari, Firefox)
2. Go to: `http://192.168.1.100:8080`
3. Login and submit complaints!

### Features Available on Mobile:
- ✅ Student registration
- ✅ Login/Logout
- ✅ Submit new complaints
- ✅ View complaint status
- ✅ Track all complaints
- ✅ Responsive design (mobile-friendly)

---

## 🖥️ Desktop + Web Simultaneously

### Perfect Setup for Campus:

**On Admin PC:**
```batch
run-hybrid.bat → Choose "Both (Desktop + Web)"
```

**What Happens:**
1. Desktop app opens (admin uses this)
2. Web server starts on port 8080
3. Students access via browser
4. Both share same database!

**Example Workflow:**
```
Admin PC (Desktop App)        Students (Web Browser)
       ↓                              ↓
  [Desktop UI]                  [http://localhost:8080]
       ↓                              ↓
       └──────────→ [grievance.db] ←──────────┘
                     (Shared Database)
```

---

## 🎓 Web Interface Features

### For Students:

#### Home Page (`/`)
- Welcome screen
- Login button
- Register button
- Feature overview

#### Login Page (`/login`)
- Student ID input
- Password input
- Secure authentication

#### Registration (`/register`)
- Student ID
- Full Name
- Email
- Department
- Contact Number
- Password

#### Student Dashboard (`/student-dashboard`)
- View all your complaints
- Status tracking (Pending/In Progress/Resolved)
- Submit new complaint button
- Logout option

#### Submit Complaint (`/submit-complaint`)
- Title
- Category (Academic, Infrastructure, etc.)
- Priority (Low/Medium/High)
- Detailed description
- Instant submission

---

## 🔐 Security Features

### Session Management:
- ✅ Secure session cookies
- ✅ Auto-logout on browser close
- ✅ Session-based authentication

### Password Security:
- ✅ SHA-256 hashing (same as desktop)
- ✅ No plain text storage

### Access Control:
- ✅ Students see only their complaints
- ✅ Login required for all operations

---

## 🎨 Web Design Highlights

### Modern UI:
- Gradient backgrounds
- Card-based layouts
- Hover effects
- Responsive design

### Color Scheme:
- Primary: Purple gradient (#667eea → #764ba2)
- Success: Green (#46cc71)
- Info: Blue (#3498db)
- Clean white cards

### Mobile-Friendly:
- Adapts to screen size
- Touch-friendly buttons
- Easy navigation

---

## 🛠️ Troubleshooting

### Web Server Won't Start

**Error:** "Address already in use"  
**Solution:** Port 8080 is busy
```batch
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill the process (use PID from above)
taskkill /PID [PID] /F
```

### Can't Access from Mobile

**Problem:** Mobile can't connect to http://[IP]:8080  
**Solutions:**
1. Check firewall - allow port 8080
```batch
netsh advfirewall firewall add rule name="Grievance Web" dir=in action=allow protocol=TCP localport=8080
```

2. Verify same Wi-Fi network
3. Ping PC from mobile to test connectivity

### Database Locked Error

**Problem:** "Database is locked"  
**Solution:** Close one instance
- Don't run multiple instances of desktop + web on same database
- Use hybrid mode instead

### Login Fails on Web

**Problem:** Can't login with correct credentials  
**Solutions:**
1. Check if student exists in database
2. Use desktop app to verify account
3. Try registering a new account

---

## 📊 Comparison: Desktop vs Web

| Feature | Desktop App | Web Version |
|---------|-------------|-------------|
| **UI** | Full Swing GUI | HTML/CSS/JS |
| **Access** | Local PC only | Any device with browser |
| **Mobile Support** | ❌ No | ✅ Yes |
| **Admin Features** | ✅ Full | ❌ Limited |
| **Installation** | Required | None (just URL) |
| **Offline** | ✅ Yes | ❌ No (needs server) |
| **Performance** | Excellent | Good |
| **Best For** | Admins | Students |

---

## 🚀 Deployment Scenarios

### Scenario 1: Lab/Classroom
```
1. Install on one PC
2. Run: run-web.bat
3. Share IP address with students
4. Students access from their devices
```

### Scenario 2: Campus Network
```
1. Install on server
2. Run: run-hybrid.bat → Both
3. Admin uses desktop
4. Share: http://[server-ip]:8080 campus-wide
5. All students can access
```

### Scenario 3: Kiosk Mode
```
1. Install on multiple PCs
2. Run: run-web-hidden.vbs (auto-start)
3. Browser opens automatically
4. Students walk up and use
```

### Scenario 4: Home Access (Remote Desktop)
```
1. Run: run-hybrid.bat → Both
2. Enable Remote Desktop
3. Students connect remotely
4. Use either desktop or web interface
```

---

## 📁 File Structure

```
javagrievance/
├── src/
│   ├── GrievanceRedressalApp.java      (Desktop app)
│   ├── GrievanceWebServer.java         (Web server)
│   └── GrievanceHybridLauncher.java    (Launcher)
├── lib/
│   └── sqlite-jdbc-3.46.1.3.jar        (Database driver)
├── grievance.db                         (Shared database)
│
├── compile-all.bat                      (Compile everything)
│
├── run-desktop.bat                      (Desktop only)
├── run-desktop-hidden.vbs               (Desktop silent)
│
├── run-web.bat                          (Web only)
├── run-web-hidden.vbs                   (Web silent)
│
├── run-hybrid.bat                       (Choose mode)
└── run-hybrid-hidden.vbs                (Hybrid silent)
```

---

## 🔄 Update Process

### To Update the Application:

1. **Modify Code:**
   - Edit `GrievanceRedressalApp.java` (desktop features)
   - Edit `GrievanceWebServer.java` (web features)

2. **Recompile:**
```batch
compile-all.bat
```

3. **Restart:**
   - Close running instances
   - Launch again with your preferred mode

4. **Database Persists:**
   - All student data preserved
   - No data loss on updates

---

## 💡 Tips & Best Practices

### For Administrators:

✅ **Use Hybrid Mode**
   - Run both desktop + web
   - Best of both worlds

✅ **Backup Database**
```batch
copy grievance.db grievance-backup-%date%.db
```

✅ **Monitor Web Access**
   - Check console for login attempts
   - Track complaint submissions

✅ **Firewall Configuration**
   - Allow port 8080 for network access
   - Or use different port (modify code)

### For Students:

✅ **Bookmark URL**
   - Save: http://[server-ip]:8080
   - Quick access anytime

✅ **Mobile-Friendly**
   - Use landscape mode for better view
   - Add to home screen (mobile)

✅ **Logout When Done**
   - Secure your session
   - Prevents unauthorized access

---

## 📞 Support

### Common Questions:

**Q: Can I change the port from 8080?**  
A: Yes! Edit `GrievanceWebServer.java`, line 13:
```java
private static final int PORT = 8080; // Change this
```

**Q: Can admin features work on web?**  
A: Currently no. Web version is for students only.  
   Admins should use desktop app.

**Q: Does web version need internet?**  
A: No! Works on local network only.  
   No internet required.

**Q: Can I host this on the internet?**  
A: Not recommended for production.  
   Use proper web framework (Spring Boot) for internet hosting.

**Q: Maximum concurrent users?**  
A: Around 20-30 simultaneous users.  
   For larger scale, consider web framework.

---

## ✅ Quick Start Checklist

### First Time Setup:
- [ ] Compile all files: `compile-all.bat`
- [ ] Test desktop: `run-desktop.bat`
- [ ] Test web: `run-web.bat` → Open http://localhost:8080
- [ ] Test hybrid: `run-hybrid.bat` → Choose mode
- [ ] Configure firewall (if needed)
- [ ] Share URL with students

### Daily Use:
- [ ] Admin: Run `run-hybrid.bat` → Choose "Both"
- [ ] Students: Open http://[server-ip]:8080
- [ ] Monitor database: Check `grievance.db` size
- [ ] Backup database weekly

---

## 🎉 Congratulations!

You now have a **fully functional hybrid system**:
- ✅ Desktop app for administrators
- ✅ Web access for students  
- ✅ Mobile-friendly interface
- ✅ No code conversion needed
- ✅ Shared database
- ✅ Easy deployment

**Happy grievance tracking! 🚀**
