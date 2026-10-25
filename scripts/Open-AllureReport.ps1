[CmdletBinding()]
param([Parameter(Mandatory=$true)][string]$ReportDirectory)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path -Parent $PSScriptRoot
$report=(Resolve-Path -LiteralPath $ReportDirectory).Path
if(!(Test-Path -LiteralPath (Join-Path $report 'index.html'))) {throw 'No generated Allure report was found.'}
# Match Plugin_ERP: Allure Classic 2.31.0 running on Java.
$allureHome=Join-Path $projectRoot '.allure/allure-2.31.0'
if(!(Test-Path -LiteralPath (Join-Path $allureHome 'lib/allure-commandline-2.31.0.jar'))) {
    throw 'Run mvn allure:report first to install Allure Classic 2.31.0.'
}
$java=if($env:JAVA_HOME -and (Test-Path -LiteralPath "$env:JAVA_HOME/bin/java.exe")) {
    "$env:JAVA_HOME/bin/java.exe"
} else {(Get-Command java.exe -ErrorAction Stop).Source}
$logs=Split-Path -Parent $report
$server=Start-Process -FilePath $java -ArgumentList @('-cp',('"'+$allureHome+'/lib/*"'),
    'io.qameta.allure.CommandLine','open','--host','127.0.0.1',('"'+$report+'"')) `
    -WorkingDirectory $logs -WindowStyle Hidden -PassThru `
    -RedirectStandardOutput (Join-Path $logs 'allure-server.log') `
    -RedirectStandardError (Join-Path $logs 'allure-server-error.log')
try {
    $watch=[Diagnostics.Stopwatch]::StartNew()
    while($watch.Elapsed.TotalSeconds -lt 60) {
        if($server.HasExited) {throw 'Allure server exited; see allure-server-error.log.'}
        $log=Get-Content -LiteralPath (Join-Path $logs 'allure-server.log') -Raw -ErrorAction SilentlyContinue
        if($log -match '(http://(?:localhost|127\.0\.0\.1):\d+/?)') {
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
