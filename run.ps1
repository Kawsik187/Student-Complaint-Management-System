Push-Location "$PSScriptRoot\src"
try {
    java -cp ".;..\lib\*" GrievanceRedressalApp
} finally {
    Pop-Location
}
