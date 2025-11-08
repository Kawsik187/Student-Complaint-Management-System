# Complaint Management System for Students

This repository contains a hybrid Java application: an embedded web server (student-facing UI) and a Swing desktop administrative client. Students can register, log in, submit complaints, and track status. Administrators can review, update, and export complaints.

## Quickstart (Windows PowerShell)

1. Compile (non-interactive):

```powershell
Set-Location 'C:\Users\kawsi\IdeaProjects\javagrievance'
cmd.exe /c "set NO_PAUSE=1 & .\compile-all.bat"
```

2. Run the web server:

```powershell
.\run-web.bat
```

3. Run the desktop admin app:

```powershell
.\run-desktop.bat
```

4. Open the student UI in a browser: http://localhost:8080

## Recommended GitHub upload steps

Option A — using GitHub CLI (`gh`) (easiest):

```powershell
cd C:\Users\kawsi\IdeaProjects\javagrievance
git init
git add .
git commit -m "Initial commit: Complaint Management System for Students"
gh auth login            # if not already authenticated
gh repo create my-repo --public --source=. --remote=origin --push
```

Option B — manual (HTTPS or SSH):

```powershell
cd C:\Users\kawsi\IdeaProjects\javagrievance
git init
git add .
git commit -m "Initial commit: Complaint Management System for Students"
# create a new repo on GitHub via the website, then:
git branch -M main
git remote add origin https://github.com/<your-username>/<repo-name>.git
git push -u origin main
```

Notes:
- Do not commit `grievance.db` — it is listed in `.gitignore`.
- If pushing over HTTPS, you'll need Git credentials or a Personal Access Token (PAT). For SSH, set up an SSH key and add it to GitHub.

## Next steps I can do for you
- Create the remote repo using `gh` if you give me the desired repo name (I cannot authenticate for you). 
- Run the Git commands locally here if you authorize me to run terminal commands (I will not be able to push without your credentials).
