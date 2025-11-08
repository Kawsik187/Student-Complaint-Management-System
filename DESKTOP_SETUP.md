# How to Create Desktop Shortcut for Grievance Redressal App

## Method 1: Quick Desktop Shortcut (Recommended)

### Steps:
1. Right-click on your Desktop
2. Select **New → Shortcut**
3. In "Type the location of the item", paste this:
   ```
   javaw -cp "c:\Users\kawsi\IdeaProjects\javagrievance;c:\Users\kawsi\IdeaProjects\javagrievance\lib\sqlite-jdbc-3.46.1.0.jar;c:\Users\kawsi\IdeaProjects\javagrievance\lib\slf4j-api-2.0.9.jar;c:\Users\kawsi\IdeaProjects\javagrievance\lib\slf4j-simple-2.0.9.jar" GrievanceRedressalApp
   ```
4. Click **Next**
5. Name it: **Grievance Redressal System**
6. Click **Finish**

### To Add an Icon:
1. Right-click the shortcut → **Properties**
2. Click **Change Icon**
3. Browse for any .ico file or use default Java icon
4. Click **OK**

---

## Method 2: Using the Batch File

### Steps:
1. Navigate to: `c:\Users\kawsi\IdeaProjects\javagrievance`
2. Find the file: **GrievanceRedressalApp.bat**
3. Right-click → **Send to → Desktop (create shortcut)**
4. Rename the desktop shortcut to: **Grievance Redressal System**

### To customize:
- Right-click shortcut → Properties
- Change icon if desired
- Click OK

---

## Method 3: Create Executable JAR (Most Professional)

Run this command to create a JAR file:

```batch
cd c:\Users\kawsi\IdeaProjects\javagrievance
jar cvfe GrievanceRedressal.jar GrievanceRedressalApp *.class lib\*.jar
```

Then create a shortcut:
- Target: `javaw -jar "c:\Users\kawsi\IdeaProjects\javagrievance\GrievanceRedressal.jar"`

---

## Method 4: Windows Executable (Advanced)

### Using Launch4j (Free tool):
1. Download Launch4j: https://launch4j.sourceforge.net/
2. Install and open Launch4j
3. Configure:
   - Output file: GrievanceRedressal.exe
   - Jar: GrievanceRedressal.jar
   - Icon: (optional .ico file)
4. Build
5. Create desktop shortcut to the .exe file

---

## Quick Start File Created!

I've created **GrievanceRedressalApp.bat** in your project folder.

### To use it:
1. Go to: `c:\Users\kawsi\IdeaProjects\javagrievance`
2. Double-click **GrievanceRedressalApp.bat**
3. Or create a desktop shortcut to this file

---

## Start Menu Integration

### To add to Start Menu:
1. Copy **GrievanceRedressalApp.bat** 
2. Paste to: `C:\ProgramData\Microsoft\Windows\Start Menu\Programs\`
3. It will appear in your Start Menu!

---

## Taskbar Pin

### To pin to Taskbar:
1. Run the application once
2. Right-click the running app on taskbar
3. Select **Pin to taskbar**

---

**Choose Method 1 or Method 2 for quickest setup!** 🚀
