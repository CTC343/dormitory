param(
    [string]$TunnelExe = 'D:\Codex\Projects\chat-platform\.local\tools\cloudflared.exe',
    [string]$NodeExe = 'D:\Apps\node-v22.20.0-win-x64\node.exe'
)
$ErrorActionPreference = 'Stop'
$projectPath = $PSScriptRoot
$runtimePath = Join-Path $projectPath 'logs\public'
New-Item -ItemType Directory -Path $runtimePath -Force | Out-Null
$statePath = Join-Path $runtimePath 'processes.json'
if (Test-Path -LiteralPath $statePath) {
    $oldState = Get-Content -LiteralPath $statePath -Raw | ConvertFrom-Json
    foreach ($entry in $oldState) {
        $running = Get-Process -Id $entry.id -ErrorAction SilentlyContinue
        if ($running -and $running.StartTime.ToUniversalTime().Ticks.ToString() -eq $entry.started) {
            throw 'Public services are already running. Run stop-public.ps1 before restarting.'
        }
    }
}
if (!(Test-Path -LiteralPath $TunnelExe)) { throw "Tunnel tool not found: $TunnelExe" }
if (!(Test-Path -LiteralPath $NodeExe)) { throw "Node not found: $NodeExe" }
if (!(Test-Path -LiteralPath (Join-Path $projectPath 'vue\dist\index.html'))) { throw 'Build the frontend first: run npm run build inside vue.' }
try {
    Invoke-WebRequest 'http://127.0.0.1:9091/stu/stuNum' -UseBasicParsing -TimeoutSec 5 | Out-Null
} catch {
    if (!$_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 401) { throw }
}
$spawned = @()
try {
    $gateway = Start-Process -FilePath $NodeExe -ArgumentList 'scripts/public-server.cjs' -WorkingDirectory $projectPath -WindowStyle Hidden -RedirectStandardOutput "$runtimePath\gateway.out.log" -RedirectStandardError "$runtimePath\gateway.err.log" -PassThru
    $spawned += $gateway
    Start-Sleep -Seconds 1
    if ($gateway.HasExited) { throw 'Public gateway exited; see logs/public/gateway.err.log.' }
    Invoke-WebRequest 'http://127.0.0.1:8088' -UseBasicParsing -TimeoutSec 5 | Out-Null
    $tunnel = Start-Process -FilePath $TunnelExe -ArgumentList 'tunnel --url http://127.0.0.1:8088 --no-autoupdate --protocol http2' -WorkingDirectory $projectPath -WindowStyle Hidden -RedirectStandardOutput "$runtimePath\tunnel.out.log" -RedirectStandardError "$runtimePath\tunnel.err.log" -PassThru
    $spawned += $tunnel
    $state = @($spawned | ForEach-Object { @{ id = $_.Id; started = $_.StartTime.ToUniversalTime().Ticks.ToString() } })
    ConvertTo-Json -InputObject $state | Set-Content -LiteralPath $statePath -Encoding utf8
    for ($attempt = 0; $attempt -lt 40; $attempt++) {
        if ($tunnel.HasExited) { throw 'Tunnel exited; see logs/public/tunnel.err.log.' }
        $logText = Get-Content -LiteralPath "$runtimePath\tunnel.err.log" -Raw -ErrorAction SilentlyContinue
        $publicUrl = ''
        if ($logText) { $publicUrl = [regex]::Match(($logText -join "`n"), 'https://[a-z0-9-]+\.trycloudflare\.com').Value }
        if ($publicUrl) {
            Set-Content -LiteralPath "$runtimePath\public-url.txt" -Value $publicUrl -Encoding utf8
            Write-Output $publicUrl
            exit 0
        }
        Start-Sleep -Seconds 1
    }
    throw 'Tunnel address was not ready in time; see logs/public/tunnel.err.log.'
} catch {
    foreach ($process in $spawned) { if (!$process.HasExited) { $process.Kill() } }
    throw
}
