[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][string]$ResultsDirectory,
    [string]$OutputPath=(Join-Path (Split-Path -Parent $PSScriptRoot) 'docs/RESULTS_AR.md')
)
$ErrorActionPreference='Stop'
$source=(Resolve-Path -LiteralPath $ResultsDirectory).Path
$latest=@{}
Get-ChildItem -LiteralPath $source -Filter '*-result.json' -File | ForEach-Object {
    $result=Get-Content -LiteralPath $_.FullName -Raw -Encoding UTF8 | ConvertFrom-Json
    if($result.fullName -like 'EduPro.Tests.*' -and $result.fullName -notlike 'EduPro.Tests.BaseTest.*') {
        if(!$latest.ContainsKey($result.fullName) -or $result.start -gt $latest[$result.fullName].start) {$latest[$result.fullName]=$result}
    }
}
if($latest.Count -eq 0) {throw 'No UI test results were found in the selected run.'}
$labels=@{passed='ناجح';failed='فشل تحقق';broken='خطأ أثناء التنفيذ';skipped='متجاوز';unknown='غير محدد'}
$lines=[System.Collections.Generic.List[string]]::new()
$lines.Add('# نتائج التشغيل الفعلية')
$lines.Add('')
$lines.Add("مصدر الأدلة: ``$source``. تاريخ إنشاء التقرير: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz').")
$lines.Add('')
$lines.Add('هذه نتائج الحالات الموجودة في التشغيل المحدد فقط؛ لا تشمل تلقائيًا حالات لم تُشغّل. الخطأ أو التجاوز لا يُحسب نجاحًا. راجع أيضًا أخطاء Before/After في سجل Maven؛ نجاح جسم الحالة لا يلغي فشل التنظيف.')
$lines.Add('')
$lines.Add('| الحالة | العدد |')
$lines.Add('|---|---:|')
foreach($status in @('passed','failed','broken','skipped','unknown')) {
    $count=@($latest.Values | Where-Object {$_.status -eq $status}).Count
    $lines.Add("| $($labels[$status]) | $count |")
}
$lines.Add('')
$lines.Add('| الاختبار | النتيجة | سبب الفشل أو التجاوز |')
$lines.Add('|---|---|---|')
foreach($key in @($latest.Keys | Sort-Object)) {
    $result=$latest[$key]
    $reason=''
    if($result.status -ne 'passed' -and $result.statusDetails.message) {
        $reason=($result.statusDetails.message -split "`r?`n")[0].Replace('|','/')
    }
    $lines.Add("| ``$key`` | $($labels[$result.status]) | $reason |")
}
$lines.Add('')
$lines.Add('الحدود المعروفة موضحة في `APP_OBSERVATIONS_AR.md`. إعادة تشغيل الحالة لاحقًا لا تغير أدلة التشغيل الأصلي؛ احتفظ بمجلد كل تشغيل للمراجعة.')
[System.IO.File]::WriteAllLines([System.IO.Path]::GetFullPath($OutputPath),$lines,[System.Text.UTF8Encoding]::new($false))
Write-Host "Results written: $OutputPath"
