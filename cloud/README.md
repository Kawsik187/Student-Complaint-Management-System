# Campus Desk cloud setup

The hosted application uses a new Turso database. The Swing app and local web launcher continue to use local SQLite. They do not sync with Turso.

1. **Turso** — Create a free libSQL database named `campus-desk` at [Turso](https://app.turso.tech/). Use a fresh database. Copy its URL and create a database-scoped read/write token. Keep the token private.
2. **Render** — [Import the Blueprint](https://render.com/deploy?repo=https://github.com/Kawsik187/Student-Complaint-Management-System) from `main`. Use [render.yaml](../render.yaml) at the repository root. It selects the Free Docker web service. Enter the three secrets below in Render. Once the service starts, check that `/healthz` responds with `{"ok":true}` and copy the public HTTPS origin.
3. **Vercel** — [Import the repository](https://vercel.com/new) on the Hobby plan for a personal demo. Select **Other** and set Root Directory to `src/web`. Set `RENDER_ORIGIN` to the actual Render service URL before deploying. [vercel.ts](../src/web/vercel.ts) builds only the three static assets and forwards `/api/*` to Render.
4. **Check the live workflow** — Register a test student on the Vercel URL, submit a case, and sign out. Sign in as `ADMIN` using the Render password, update the case, then sign back in as the student to verify the response. Restart the backend and confirm the case survives a new login.

| Render secret | Value |
| --- | --- |
| `TURSO_DATABASE_URL` | Database URL ending in `.turso.io` |
| `TURSO_AUTH_TOKEN` | Database token with write access |
| `ADMIN_PASSWORD` | Unique random password of at least 16 characters |

Keep all three secrets in Render only. The server initializes the schema during startup. Sessions expire after eight hours or a server restart. Use sample data for this demo. Free services may take time to wake up.

## Local verification

From the repository root with JDK 17, the local SQLite dependencies in `lib/` and Gson 2.13.2 in `lib/gson.jar`, run the following commands in PowerShell. The fixture uses a temporary SQLite file, with no cloud credentials.

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -cp "lib/*" -d build src/GrievanceRedressalApp.java src/GrievanceWebServer.java cloud/*.java tests/*.java
java -cp "build;src;lib/*" WorkflowTest
java -cp "build;src;lib/*" TursoWorkflowTest
```
