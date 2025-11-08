Set WshShell = CreateObject("WScript.Shell")
WshShell.Run chr(34) & "run-web.bat" & chr(34), 1
Set WshShell = Nothing
