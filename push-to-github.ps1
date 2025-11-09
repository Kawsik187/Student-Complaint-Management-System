# push-to-github.ps1
# Helper to initialize (if needed), commit and push this repository to GitHub
# Usage: Run this from the project root in PowerShell:
#   ./push-to-github.ps1

param(
    [string]$RemoteUrl = "https://github.com/Kawsik187/Student-Complaint-Management-System.git",
    [string]$Branch = "main",
    [string]$CommitMessage = "chore: update code — apply recent fixes and UI improvements"
)

function Write-ErrorAndExit($msg) {
    Write-Host "ERROR: $msg" -ForegroundColor Red
    exit 1
}

# Check for git
try {
    git --version > $null 2>&1
}
catch {
    Write-ErrorAndExit "Git is not installed or not in PATH. Install Git (https://git-scm.com/) and rerun this script."
}

# Ensure we're in project root (script location)
Set-Location -Path $PSScriptRoot

# Init git repo if missing
if (-not (Test-Path .git)) {
    Write-Host "No .git found — initializing a new repository..."
    git init || Write-ErrorAndExit "Failed to init git repository"
}

# Ensure user has configured name/email
$me = git config user.name
$meEmail = git config user.email
if (-not $me -or -not $meEmail) {
    Write-Host "Git user.name and/or user.email not configured. You can set them now (recommended)."
    $setName = Read-Host "Enter your name (leave empty to skip)"
    if ($setName -and $setName.Trim() -ne "") { git config user.name "$setName" }
    $setEmail = Read-Host "Enter your email (leave empty to skip)"
    if ($setEmail -and $setEmail.Trim() -ne "") { git config user.email "$setEmail" }
}

# Add remote if not present or ask to replace
$hasOrigin = $false
try {
    $url = git remote get-url origin 2>$null
    if ($url) { $hasOrigin = $true }
}
catch {
    $hasOrigin = $false
}

if (-not $hasOrigin) {
    Write-Host "No remote named 'origin' found. Setting remote to: $RemoteUrl"
    git remote add origin $RemoteUrl || Write-ErrorAndExit "Failed to add remote origin"
}
else {
    Write-Host "Found remote origin: $url"
    $resp = Read-Host "Keep existing origin? (Y/n)"
    if ($resp -eq "n" -or $resp -eq "N") {
        git remote remove origin
        git remote add origin $RemoteUrl || Write-ErrorAndExit "Failed to add remote origin"
        Write-Host "Remote origin set to $RemoteUrl"
    }
}

# Stage changes
git add -A || Write-ErrorAndExit "git add failed"

# Commit (if there are staged changes)
$diffIndex = git diff --cached --name-only
if ($diffIndex) {
    git commit -m "$CommitMessage" || Write-ErrorAndExit "git commit failed"
}
else {
    Write-Host "No changes to commit. Proceeding to push (if branch exists)."
}

# Ensure branch exists locally
try {
    git rev-parse --verify $Branch > $null 2>&1
}
catch {
    # Create branch and switch
    git checkout -b $Branch || Write-ErrorAndExit "Failed to create branch $Branch"
}

# Push
Write-Host "Pushing to origin/$Branch..."
try {
    git push -u origin $Branch
    Write-Host "Push completed. If authentication was required, you may have been prompted."
}
catch {
    Write-ErrorAndExit "git push failed. Check remote URL and credentials."
}

Write-Host "Done." -ForegroundColor Green
