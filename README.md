# Campus Desk

Campus Desk helps students submit complaints, track cases by reference number, and read department responses on the web or Windows. Administrators review complaints, update case statuses, and export filtered reports.

[**Open web portal**](https://campus-desk-jpx6ub5cg-kawsik07-8343s-projects.vercel.app/) · [**Open backend**](https://campus-desk-api-l6dx.onrender.com/) · [API health check](https://campus-desk-api-l6dx.onrender.com/healthz) · [Deployment guide](cloud/README.md)

> The Vercel deployment requires Vercel sign-in. You can also [open Campus Desk directly on Render](https://campus-desk-api-l6dx.onrender.com/) without a Vercel account.

## Install on Windows

[**Download Campus Desk for Windows (64-bit, 41 MB)**](https://github.com/Kawsik187/campus-desk/raw/refs/heads/main/dist/CampusDesk-Setup.exe)

Run `CampusDesk-Setup.exe`, then open **Campus Desk** from the Start menu or desktop. The installer includes Java. Windows may show an unknown publisher warning because the installer is unsigned.

## Architecture

| Component | Technology | Hosting |
| --- | --- | --- |
| [Web frontend](src/web/) | HTML, CSS, JavaScript | [Vercel](https://campus-desk-jpx6ub5cg-kawsik07-8343s-projects.vercel.app/) |
| [Backend API](src/GrievanceWebServer.java) | Java 17, embedded HTTP server, Docker | [Render](https://campus-desk-api-l6dx.onrender.com/) |
| [Cloud storage](cloud/TursoStore.java) | libSQL over HTTPS | Turso |
| [Desktop app](src/GrievanceRedressalApp.java) | Java Swing, SQLite JDBC | Windows |

Vercel forwards `/api/*` requests to Render. The hosted backend stores records in Turso. The desktop app and local web server share `src/grievance.db` when launched as shown below. Local records do not sync with Turso.

## Run from source on Windows

Install **JDK 17** and place the following JARs in the project’s `lib/` directory.

- [SQLite JDBC 3.46.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar)
- [SLF4J API 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar)
- [SLF4J Simple 2.0.9](https://repo.maven.apache.org/maven2/org/slf4j/slf4j-simple/2.0.9/slf4j-simple-2.0.9.jar)

Open PowerShell in the project root and compile the application.

```powershell
.\compile.bat
```

### Desktop app

```powershell
.\run-desktop.bat
```

### Web portal

Start the local server, then open [localhost:8080](http://127.0.0.1:8080/). Press **Ctrl+C** to stop the server.

```powershell
java "-Dgrievance.host=127.0.0.1" "-Dgrievance.db=src/grievance.db" -cp "src;lib/*" GrievanceWebServer
```
