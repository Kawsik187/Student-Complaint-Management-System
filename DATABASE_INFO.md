# SQLite Database Integration

## Overview
The Grievance Redressal System now uses **SQLite** database for persistent data storage instead of text files.

## Database File
- **File Name**: `grievance.db`
- **Location**: Project root directory
- **Type**: SQLite 3 database

## Database Schema

### 1. Students Table
```sql
CREATE TABLE students (
    student_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL,
    department TEXT NOT NULL,
    contact_number TEXT NOT NULL,
    password_hash TEXT NOT NULL
)
```

### 2. Complaints Table
```sql
CREATE TABLE complaints (
    complaint_id TEXT PRIMARY KEY,
    student_id TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    category TEXT NOT NULL,
    assigned_department TEXT NOT NULL,
    status TEXT NOT NULL,
    submission_date TEXT NOT NULL,
    resolution_date TEXT,
    priority INTEGER NOT NULL,
    feedback TEXT,
    FOREIGN KEY(student_id) REFERENCES students(student_id)
)
```

### 3. Notifications Table
```sql
CREATE TABLE notifications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id TEXT NOT NULL,
    message TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    FOREIGN KEY(student_id) REFERENCES students(student_id)
)
```

## Dependencies

The application requires the following JAR files in the `lib/` directory:

1. **sqlite-jdbc-3.46.1.0.jar** - SQLite JDBC driver
2. **slf4j-api-2.0.9.jar** - SLF4J API for logging
3. **slf4j-simple-2.0.9.jar** - Simple SLF4J implementation

## How to Run

### Option 1: Using Batch Files (Windows)
```batch
# Compile the application
compile.bat

# Run the application
run.bat
```

### Option 2: Manual Commands

**Compile:**
```bash
javac -cp ".;lib\sqlite-jdbc-3.46.1.0.jar" -d . src\GrievanceRedressalApp.java
```

**Run:**
```bash
java -cp ".;lib\sqlite-jdbc-3.46.1.0.jar;lib\slf4j-api-2.0.9.jar;lib\slf4j-simple-2.0.9.jar" GrievanceRedressalApp
```

## Features

✅ **Persistent Storage** - All data is saved to the SQLite database
✅ **Automatic Tables Creation** - Tables are created automatically on first run
✅ **Data Integrity** - Foreign key constraints ensure data consistency
✅ **Transaction Support** - Database operations are properly managed
✅ **Graceful Shutdown** - Database connection closes properly when app exits

## Database Operations

### Students
- **Register**: INSERT new student records
- **Authenticate**: SELECT and verify password hash
- **Load**: SELECT all students on startup

### Complaints
- **Submit**: INSERT new complaint with auto-increment ID
- **Update Status**: UPDATE complaint status and feedback
- **View All**: SELECT all complaints (Admin)
- **View By Student**: SELECT complaints filtered by student_id

### Notifications
- **Send**: INSERT notification with timestamp
- **Get**: SELECT notifications for specific student

## Console Messages

The application logs database operations with emojis:
- ✅ Success messages (green checkmark)
- ❌ Error messages (red X)

Example output:
```
✅ Database initialized successfully!
✅ Loaded 3 students, 5 complaints from database
✅ Student registered: S004
✅ Complaint submitted: C006
✅ Complaint updated: C001
```

## Database Tools

You can view/edit the database using:
- [DB Browser for SQLite](https://sqlitebrowser.org/) (GUI)
- SQLite command line tool
- Any SQLite-compatible database viewer

## Migration from Text Files

The old text file system (`students.txt`, `complaints.txt`) is no longer used. If you had existing data:
1. The application will create a new empty database
2. You can manually migrate data if needed
3. Sample students (S001, S002, S003) are auto-created on first run

## Troubleshooting

**Error: ClassNotFoundException org.sqlite.JDBC**
- Ensure `sqlite-jdbc-3.46.1.0.jar` is in the `lib/` folder
- Check classpath includes the JAR file

**Error: NoClassDefFoundError org/slf4j/LoggerFactory**
- Ensure both SLF4J JAR files are in `lib/` folder
- Include them in the classpath when running

**Database locked error**
- Close all connections to the database
- Restart the application
- Only one instance should run at a time

## Backup

To backup your data:
1. Close the application
2. Copy `grievance.db` to a safe location
3. To restore, replace the database file with your backup

## Performance

SQLite provides excellent performance for this application:
- Fast reads and writes
- No server setup required
- Lightweight footprint
- ACID compliance
