[CmdletBinding()]
param(
    [ValidateSet('local','full','general-codes','school-data','items','human-resources','employee-movements','invoices','financial-movements')]
    [string]$Suite='local',
    [switch]$Headed,
    [switch]$Headless,
    [ValidateSet('edge','chrome')][string]$Browser,
    [string]$Groups='ui',
    [string]$RemoteUrl,
    [switch]$NoReport,
    [string]$Test,
    [ValidateRange(1,8)][int]$Workers=2
)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$false
if($Headed -and $Headless) {throw 'Choose either Headed or Headless.'}
$projectRoot=Split-Path -Parent $PSScriptRoot
if($Test) {
    $allowedTests=Get-ChildItem -LiteralPath (Join-Path $projectRoot 'src/test/java/EduPro/Tests') -Recurse -Filter '*Test.java' |
        Where-Object {$_.FullName -notmatch '[\\/](Purchases|Stores|Inventory)[\\/]' -and $_.BaseName -ne 'TemporaryVoucherTest'} |
        ForEach-Object {$_.BaseName}
    foreach($selector in $Test.Split(',')) {
        $selectedClass=$selector.Trim().Split('#')[0].Split('.')[-1]
        if($selectedClass -notin $allowedTests) {throw "Test class '$selectedClass' is outside the current scope or is not an explicit class name. Use -Suite full for the authorized scope."}
    }
}
$runId=Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$runStarted=Get-Date
$runName=if($Test) {'selected'} else {$Suite}
$runRoot=Join-Path $projectRoot "target/runs/$runId-$runName"
New-Item -ItemType Directory -Path $runRoot -Force | Out-Null
Push-Location -LiteralPath $projectRoot
try {
    $arguments=@('--batch-mode','--no-transfer-progress',"-Dallure.results.directory=$runRoot/allure-results")
    if($Suite -ne 'local' -or $Test) {
        $arguments+='-Plive'
        $arguments+="-Dtest.groups=$Groups"
        if($Test) {$arguments+=@("-Dtest=$Test",'-Dparallel=classes',"-DthreadCount=$Workers")}
        else {
            $selectedClasses=[System.Collections.Generic.List[string]]::new()
            function Read-SuiteClasses([string]$File) {
                $readerSettings=[System.Xml.XmlReaderSettings]::new()
                $readerSettings.DtdProcessing=[System.Xml.DtdProcessing]::Ignore
                $reader=[System.Xml.XmlReader]::Create($File,$readerSettings)
                try {$xml=[System.Xml.XmlDocument]::new();$xml.Load($reader)} finally {$reader.Dispose()}
                foreach($node in $xml.SelectNodes('//class')) {$selectedClasses.Add($node.GetAttribute('name'))}
                foreach($node in $xml.SelectNodes('//suite-file')) {Read-SuiteClasses (Join-Path (Split-Path -Parent $File) $node.GetAttribute('path'))}
            }
            Read-SuiteClasses (Join-Path $projectRoot "src/test/resources/$Suite-testng.xml")
            $classes=@($selectedClasses | Select-Object -Unique)
            if(!$classes.Count) {throw 'The selected suite contains no test classes.'}
            $classXml=($classes | ForEach-Object {'<class name="'+[System.Security.SecurityElement]::Escape($_)+'"/>'}) -join "`n"
            $groupXml=($Groups.Split(',') | ForEach-Object {'<include name="'+[System.Security.SecurityElement]::Escape($_.Trim())+'"/>'}) -join ''
            $suitePath=Join-Path $runRoot 'effective-testng.xml'
            $suiteXml='<suite name="EduPro selected scope" parallel="classes" thread-count="'+$Workers+'" configfailurepolicy="continue"><test name="'+$Suite+'"><groups><run>'+$groupXml+'</run></groups><classes>'+$classXml+'</classes></test></suite>'
            [System.IO.File]::WriteAllText($suitePath,$suiteXml,[System.Text.UTF8Encoding]::new($false))
            $arguments+="-Dsurefire.suiteXmlFiles=$suitePath"
            @{suite=$Suite;workers=$Workers;parallel='classes';groups=$Groups;classes=$classes} | ConvertTo-Json -Depth 4 | Set-Content (Join-Path $runRoot 'execution.json') -Encoding UTF8
        }
    }
    if($Headed) {$arguments+='-Dedupro.headless=false'}
    if($Headless) {$arguments+='-Dedupro.headless=true'}
    if($Browser) {$arguments+="-Dedupro.browser=$Browser"}
    if($RemoteUrl) {$arguments+="-Dedupro.remoteUrl=$RemoteUrl"}
    $arguments+='test'
    & mvn @arguments 2>&1 | Tee-Object -FilePath (Join-Path $runRoot 'maven.log')
    $result=$LASTEXITCODE
    if(Test-Path -LiteralPath 'target/surefire-reports') {
        $surefireDestination=Join-Path $runRoot 'surefire-reports'
        New-Item -ItemType Directory -Path $surefireDestination -Force | Out-Null
        Get-ChildItem -LiteralPath 'target/surefire-reports' -File |
            Where-Object {$_.LastWriteTime -ge $runStarted} |
            ForEach-Object {Copy-Item -LiteralPath $_.FullName -Destination $surefireDestination}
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
