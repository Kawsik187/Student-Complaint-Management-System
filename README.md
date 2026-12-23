# Campus Desk

A student complaint management system for the web and Windows. Students submit issues, track each case by reference number, and read department responses. Administrators review the queue, update case statuses, and export filtered reports.

[**Open web portal**](https://campus-desk-jpx6ub5cg-kawsik07-8343s-projects.vercel.app/) · [**Open backend**](https://campus-desk-api-l6dx.onrender.com/) · [API health check](https://campus-desk-api-l6dx.onrender.com/healthz) · [Deployment guide](cloud/README.md)

> The Vercel deployment requires Vercel sign-in. You can also [open Campus Desk directly on Render](https://campus-desk-api-l6dx.onrender.com/) without a Vercel account.

## Architecture

| Component | Technology | Hosting |
| --- | --- | --- |
| [Web frontend](src/web/) | HTML, CSS, JavaScript | [Vercel](https://campus-desk-jpx6ub5cg-kawsik07-8343s-projects.vercel.app/) |
| [Backend API](src/GrievanceWebServer.java) | Java 17, embedded HTTP server, Docker | [Render](https://campus-desk-api-l6dx.onrender.com/) |
| [Cloud storage](cloud/TursoStore.java) | libSQL over HTTPS | Turso |
| [Desktop app](src/GrievanceRedressalApp.java) | Java Swing, SQLite JDBC | Windows |

Vercel forwards `/api/*` requests to Render. The hosted backend stores records in Turso. The desktop app and local web server share `src/grievance.db` when launched as shown below. Local records do not sync with Turso.

## Run locally on Windows

Install **JDK 17** and place the following JARs in the project’s `lib/` directory.

- [SQLite JDBC 3.46.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar)
- [SLF4J API 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar)
- [SLF4J Simple 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar)

From the project root in PowerShell, compile the application and launch the desktop client.

```powershell
.\compile.bat
.\run-desktop.bat
```

To run the web portal on this computer only, start the server and open [localhost:8080](http://127.0.0.1:8080/). Press **Ctrl+C** to stop it.

```powershell
java "-Dgrievance.host=127.0.0.1" "-Dgrievance.db=src/grievance.db" -cp "src;lib/*" GrievanceWebServer
```

### Local demo accounts

| Role | Account ID | Password |
| --- | --- | --- |
| Student | `S001` | `pass123` |
| Administrator | `ADMIN` | `admin123` |

The desktop app creates the sample student when the student table is empty. The hosted service uses a separate administrator password configured in Render.
