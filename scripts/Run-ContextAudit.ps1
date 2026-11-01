[CmdletBinding()]
param([switch]$Lists)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    $classpathFile = Join-Path $PWD 'target/context-audit-classpath.txt'
    & mvn -B -ntp test-compile dependency:build-classpath "-Dmdep.outputFile=$classpathFile"
    if ($LASTEXITCODE -ne 0) { throw 'Could not compile the project or resolve test dependencies.' }
    $separator = [IO.Path]::PathSeparator
    $classpath = @('target/classes', 'target/test-classes', (Get-Content $classpathFile -Raw).Trim()) -join $separator
    $auditArguments = if ($Lists) { @('--lists') } else { @() }
    & java '-Dedupro.timeoutSeconds=40' --class-path $classpath scripts/BranchContextAudit.java @auditArguments
    if ($LASTEXITCODE -ne 0) { throw 'The browser audit did not complete.' }
    $outputFile = if ($Lists) { 'target/screen-context-results.json' } else { 'target/branch-context-results.json' }
    $results = Get-Content $outputFile -Raw | ConvertFrom-Json
    $results | Select-Object branch, operation, year, expectedRowsFromScopedApi, visibleRows, pass, error | Format-Table
    if (!$results -or @($results | Where-Object { $_.pass -ne $true }).Count) { throw "Review $outputFile for incomplete or failed comparisons." }
} finally {
    Pop-Location
}
