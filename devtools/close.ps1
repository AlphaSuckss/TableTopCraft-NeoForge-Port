# Closes one of this project's dev clients by asking its window to close (like clicking X).
param([string]$Run = "client")
$pattern = "\\" + $Run + "RunVmArgs\.txt"
$proc = Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object { $_.CommandLine -match "ttc-neoforge" -and $_.CommandLine -match $pattern } | Select-Object -First 1
if (-not $proc) { Write-Output "no $Run process"; exit 0 }
(Get-Process -Id $proc.ProcessId).CloseMainWindow() | Out-Null
Write-Output "closing $Run ($($proc.ProcessId))"
