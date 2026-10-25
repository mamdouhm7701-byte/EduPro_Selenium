[CmdletBinding()]
param(
    [ValidateSet('local','full','general-codes','school-data','items','human-resources','employee-movements','invoices','purchases','stores','inventory','financial-movements')]
    [string]$Suite='local',
    [switch]$Headed,
    [switch]$NoReport,
    [string]$Test,
    [ValidateRange(1,4)][int]$Workers=2
)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$false
$projectRoot=Split-Path -Parent $PSScriptRoot
$runId=Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$runName=if($Test) {'selected'} else {$Suite}
$runRoot=Join-Path $projectRoot "target/runs/$runId-$runName"
New-Item -ItemType Directory -Path $runRoot -Force | Out-Null
Push-Location -LiteralPath $projectRoot
try {
    $arguments=@('--batch-mode','--no-transfer-progress',"-Dallure.results.directory=$runRoot/allure-results")
    if($Suite -ne 'local') {
        $arguments+='-Plive'
        if($Test) {$arguments+=@("-Dtest=$Test",'-Dparallel=classes',"-DthreadCount=$Workers")}
        else {$arguments+="-Dsurefire.suiteXmlFiles=src/test/resources/$Suite-testng.xml"}
    }
    if($Headed) {$arguments+='-Dedupro.headless=false'}
    $arguments+='test'
    & mvn @arguments 2>&1 | Tee-Object -FilePath (Join-Path $runRoot 'maven.log')
    $result=$LASTEXITCODE
    if(Test-Path -LiteralPath 'target/surefire-reports') {
        Copy-Item -LiteralPath 'target/surefire-reports' -Destination (Join-Path $runRoot 'surefire-reports') -Recurse
    }
    Write-Host "Run evidence: $runRoot"
    if(!$NoReport) {
        try {
            $reportDirectory=Join-Path $runRoot 'allure-report'
            & mvn --batch-mode --no-transfer-progress "-Dallure.results.directory=$runRoot/allure-results" "-Dallure.report.directory=$reportDirectory" allure:report 2>&1 |
                Tee-Object -FilePath (Join-Path $runRoot 'allure-generation.log')
            if($LASTEXITCODE -ne 0) {throw 'Allure report generation failed; see allure-generation.log.'}
            & (Join-Path $PSScriptRoot 'Open-AllureReport.ps1') -ReportDirectory $reportDirectory
        } catch {
            Write-Warning "Tests finished, but the report could not be opened: $_"
            if($result -eq 0) {$result=1}
        }
    }
    exit $result
} finally {Pop-Location}
