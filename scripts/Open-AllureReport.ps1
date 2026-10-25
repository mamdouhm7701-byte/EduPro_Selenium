[CmdletBinding()]
param([Parameter(Mandatory=$true)][string]$ReportDirectory)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
$report=(Resolve-Path -LiteralPath $ReportDirectory).Path
if(!(Test-Path -LiteralPath (Join-Path $report 'index.html'))) {throw 'No generated Allure report was found.'}
# Maven installs these runtimes locally; no global Node.js or Allure is required.
$node=Get-ChildItem -Path "$projectRoot/.allure/node-*/node.exe" -File |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
$cli=Get-ChildItem -Path "$projectRoot/.allure/allure-*/node_modules/allure/cli.js" -File |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
if(!$node -or !$cli) {throw 'Run mvn allure:report first to install the local Allure runtime.'}
$logs=Split-Path -Parent $report
# Allure resolves its report argument against cwd, so use the report folder's parent.
$server=Start-Process -FilePath $node.FullName -ArgumentList @(('"'+$cli.FullName+'"'),'open',('"'+(Split-Path -Leaf $report)+'"')) `
    -WorkingDirectory $logs -WindowStyle Hidden -PassThru `
    -RedirectStandardOutput (Join-Path $logs 'allure-server.log') `
    -RedirectStandardError (Join-Path $logs 'allure-server-error.log')
try {
    $watch=[Diagnostics.Stopwatch]::StartNew()
    while($watch.Elapsed.TotalSeconds -lt 60) {
        if($server.HasExited) {throw 'Allure server exited; see allure-server-error.log.'}
        $log=Get-Content -LiteralPath (Join-Path $logs 'allure-server.log') -Raw -ErrorAction SilentlyContinue
        if($log -match 'Allure is running on (http://localhost:\d+)') {
            $url=$Matches[1]
            @{pid=$server.Id;url=$url;report=$report} | ConvertTo-Json |
                Set-Content -LiteralPath (Join-Path $logs 'allure-server.json') -Encoding UTF8
            Write-Host "Allure opened: $url"
            Write-Host "Close the report server when finished: Stop-Process -Id $($server.Id)"
            return
        }
        Start-Sleep -Milliseconds 250
    }
    throw 'Allure server did not become ready within 60 seconds.'
} catch {
    if(!$server.HasExited) {Stop-Process -Id $server.Id -ErrorAction SilentlyContinue}
    throw
}
