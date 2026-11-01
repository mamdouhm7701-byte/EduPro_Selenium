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
    [string]$CaseIds,
    [ValidateRange(1,8)][int]$Workers=2
)
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$false
if($Headed -and $Headless) {throw 'Choose either Headed or Headless.'}
$projectRoot=Split-Path -Parent $PSScriptRoot
$authorizedClasses=[System.Collections.Generic.List[string]]::new()
function Read-SuiteClasses([string]$File) {
    $readerSettings=[System.Xml.XmlReaderSettings]::new()
    $readerSettings.DtdProcessing=[System.Xml.DtdProcessing]::Ignore
    $reader=[System.Xml.XmlReader]::Create($File,$readerSettings)
    try {$xml=[System.Xml.XmlDocument]::new();$xml.Load($reader)} finally {$reader.Dispose()}
    foreach($node in $xml.SelectNodes('//class')) {$authorizedClasses.Add($node.GetAttribute('name'))}
    foreach($node in $xml.SelectNodes('//suite-file')) {Read-SuiteClasses (Join-Path (Split-Path -Parent $File) $node.GetAttribute('path'))}
}
Read-SuiteClasses (Join-Path $projectRoot 'src/test/resources/full-testng.xml')
$allowedTests=@($authorizedClasses | ForEach-Object {$_.Split('.')[-1]})
if($Test) {
    foreach($selector in $Test.Split(',')) {
        $selectedClass=$selector.Trim().Split('#')[0].Split('.')[-1]
        if($selectedClass -notin $allowedTests) {throw "Test '$selectedClass' is outside full-testng.xml authorized scope."}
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
        if($Test) {
            $selected=[ordered]@{}
            foreach($selector in $Test.Split(',')) {
                $parts=$selector.Trim().Split('#')
                if($parts.Count -gt 2) {throw "Invalid selector: $selector"}
                $shortName=$parts[0].Split('.')[-1]
                $className=@($authorizedClasses | Where-Object {$_.Split('.')[-1] -eq $shortName})
                if($className.Count -ne 1) {throw "Ambiguous test class: $shortName"}
                $name=$className[0]
                $methods=if($parts.Count -eq 2) {@($parts[1].Split('+'))} else {@('*')}
                if($methods | Where-Object {$_ -ne '*' -and $_ -notmatch '^[A-Za-z_][A-Za-z0-9_]*$'}) {
                    throw 'Use exact method names separated by +.'
                }
                if(!$selected.Contains($name)) {$selected[$name]=@()}
                $selected[$name]+=$methods
            }
            $classes=@($selected.Keys)
            $classXml=($classes | ForEach-Object {
                $methods=@($selected[$_] | Select-Object -Unique)
                $methodXml=if('*' -in $methods) {''} else {
                    '<methods>'+(($methods | ForEach-Object {'<include name="'+$_+'"/>'}) -join '')+'</methods>'
                }
                '<class name="'+$_+'">'+$methodXml+'</class>'
            }) -join "`n"
        } else {
            $authorizedClasses.Clear()
            Read-SuiteClasses (Join-Path $projectRoot "src/test/resources/$Suite-testng.xml")
            $classes=@($authorizedClasses | Select-Object -Unique)
            if(!$classes.Count) {throw 'The selected suite contains no test classes.'}
            $classXml=($classes | ForEach-Object {'<class name="'+[System.Security.SecurityElement]::Escape($_)+'"/>'}) -join "`n"
        }
        $groupXml=($Groups.Split(',') | ForEach-Object {'<include name="'+[System.Security.SecurityElement]::Escape($_.Trim())+'"/>'}) -join ''
        $suitePath=Join-Path $runRoot 'effective-testng.xml'
        $suiteXml='<suite name="EduPro selected scope" parallel="classes" thread-count="'+$Workers+'" configfailurepolicy="continue"><test name="'+$runName+'"><groups><run>'+$groupXml+'</run></groups><classes>'+$classXml+'</classes></test></suite>'
        [System.IO.File]::WriteAllText($suitePath,$suiteXml,[System.Text.UTF8Encoding]::new($false))
        $arguments+="-Dsurefire.suiteXmlFiles=$suitePath"
        @{suite=$Suite;selection=$Test;caseIds=$CaseIds;workers=$Workers;parallel='classes';groups=$Groups;classes=$classes} | ConvertTo-Json -Depth 4 | Set-Content (Join-Path $runRoot 'execution.json') -Encoding UTF8
    }
    if($CaseIds) {$arguments+="-Dedupro.caseIds=$CaseIds"}
    if($Headed) {$arguments+='-Dedupro.headless=false'}
    if($Headless) {$arguments+='-Dedupro.headless=true'}
    if($Browser) {$arguments+="-Dedupro.browser=$Browser"}
    if($RemoteUrl) {$arguments+="-Dedupro.remoteUrl=$RemoteUrl"}
    $arguments+='test'
    $sourceFiles=@(Get-ChildItem src,config -Recurse -File | Where-Object {$_.Name -ne 'application.local.properties'}) + @(Get-Item pom.xml,scripts/Run-Tests.ps1)
    $manifest=@{baseCommit=(& git rev-parse HEAD);files=@($sourceFiles | ForEach-Object {@{path=$_.FullName.Substring($projectRoot.Length+1);sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}})}
    $manifest | ConvertTo-Json -Depth 4 | Set-Content (Join-Path $runRoot 'source-manifest.json') -Encoding UTF8
    @{state='running';started=$runStarted.ToString('o')} | ConvertTo-Json | Set-Content (Join-Path $runRoot 'completion.json') -Encoding UTF8
    & mvn @arguments 2>&1 | Tee-Object -FilePath (Join-Path $runRoot 'maven.log')
    $result=$LASTEXITCODE
    @{state='completed';started=$runStarted.ToString('o');finished=(Get-Date).ToString('o');exitCode=$result} | ConvertTo-Json | Set-Content (Join-Path $runRoot 'completion.json') -Encoding UTF8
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
