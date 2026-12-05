$ErrorActionPreference = 'Stop'
$statePath = Join-Path $PSScriptRoot 'logs\public\processes.json'
if (!(Test-Path -LiteralPath $statePath)) { Write-Output 'No public services recorded.'; exit 0 }
$state = Get-Content -LiteralPath $statePath -Raw | ConvertFrom-Json
foreach ($entry in $state) {
    $running = Get-Process -Id $entry.id -ErrorAction SilentlyContinue
    if ($running -and $running.StartTime.ToUniversalTime().Ticks.ToString() -eq $entry.started) {
        Stop-Process -Id $running.Id
    }
}
Remove-Item -LiteralPath $statePath
$urlPath = Join-Path $PSScriptRoot 'logs\public\public-url.txt'
if (Test-Path -LiteralPath $urlPath) { Remove-Item -LiteralPath $urlPath }
Write-Output 'Public gateway and tunnel stopped. Local backend and frontend remain running.'
