# Campus Desk

Students submit and track complaints. Administrators review cases and respond through the desktop app or web portal. Both use the same SQLite database at `src/grievance.db`.

## Windows setup

Install **JDK 17** and place these JARs in the project's `lib/` folder if missing.

- [SQLite JDBC 3.46.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar)
- [SLF4J API 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar)
- [SLF4J Simple 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar)

From the project root in PowerShell, compile and start the desktop app.

```powershell
.\compile.bat
.\run-desktop.bat
```

To start the web portal on this computer only, run the following command and open [http://127.0.0.1:8080](http://127.0.0.1:8080). Press **Ctrl+C** to stop it.

```powershell
java "-Dgrievance.host=127.0.0.1" "-Dgrievance.db=src/grievance.db" -cp "src;lib/*" GrievanceWebServer
```

## Demo accounts

| Role | ID | Password |
| --- | --- | --- |
| Administrator | `ADMIN` | `admin123` |
| Student | `S001` | `pass123` |

The desktop app creates the sample student only when the student table is empty. You can also register a new student.

**Keep demos local.** The administrator password is hard-coded, and the web and hybrid launchers listen on all network interfaces by default.
