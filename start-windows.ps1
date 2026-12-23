[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"
$serviceName = "mariadb"

docker compose up -d --build

$deadline = (Get-Date).AddSeconds(60)
$foundLines = @()

while ((Get-Date) -lt $deadline) {
    $logs = docker compose logs --no-color $serviceName 2>&1
    $lineMatch = ($logs | Select-String -Pattern "KONTO ADMIN:.*" | Select-Object -Last 1)

    if ($lineMatch) {
        $idx = [array]::IndexOf($logs, $lineMatch.Line)
        $start = [Math]::Max(0, $idx - 2)
        $end = [Math]::Min($logs.Count - 1, $idx + 2)
        $foundLines = $logs[$start..$end]
        break
    }

    Start-Sleep -Seconds 1
}

if ($foundLines.Count -gt 0) {
    Write-Host ""
    $foundLines | ForEach-Object { Write-Host $_ }
    Write-Host ""
} else {
    Write-Warning "Nie wykryto nowego hasla admina w logach '$serviceName' (baza uprzednio zainicjalizowana)."
}