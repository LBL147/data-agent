# Runs the selected business cases through the existing S1 runner.
[CmdletBinding()]
param(
    [string]$CaseFile = (Join-Path $PSScriptRoot '../datasets/business/cases.jsonl'),
    [string[]]$CaseId,
    [ValidateRange(1, 1000)][int]$Limit = 8,
    [string]$BaseUrl = 'http://127.0.0.1:8889',
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$OutputRoot,
    [ValidateRange(5, 1800)][int]$WallTimeSeconds = 180,
    [switch]$JsonAnswer
)

$ErrorActionPreference = 'Stop'
$casePath = (Resolve-Path -LiteralPath $CaseFile).Path
$cases = @(Get-Content -LiteralPath $casePath -Encoding utf8 |
    Where-Object { -not [string]::IsNullOrWhiteSpace($_) } |
    ForEach-Object { $_ | ConvertFrom-Json -Depth 24 })
if ($CaseId) {
    $selected = @($cases | Where-Object { $_.case_id -cin $CaseId })
    if ($selected.Count -ne $CaseId.Count) { throw 'Unknown or duplicate CaseId.' }
} else {
    $selected = @($cases | Select-Object -First $Limit)
}
$sampleIds = @($selected | ForEach-Object { [string]$_.sample_id })
if ($selected.Count -eq 0 -or @($sampleIds | Select-Object -Unique).Count -ne $selected.Count) {
    throw 'Select at least one case with a unique sample_id.'
}
foreach ($id in $sampleIds) {
    if ($id -cnotmatch '^[a-z0-9][a-z0-9_-]*$') { throw "Invalid sample_id: $id" }
}

$unsupported = @($selected | Where-Object { $_.runner -and $_.runner -ne 's1' })
if ($unsupported.Count) {
    $routes = $unsupported | ForEach-Object { "$($_.case_id) ($($_.runner))" }
    throw ('Use the case-specific setup and checks for these cases: ' + ($routes -join ', '))
}

if (-not $OutputRoot) {
    $batchId = 'S5-business-' + (Get-Date -Format 'yyyyMMdd-HHmmss-ffff')
    $OutputRoot = Join-Path (Join-Path $PSScriptRoot '../runs') $batchId
}
$batchRoot = [IO.Path]::GetFullPath($OutputRoot)
if (Test-Path -LiteralPath $batchRoot) { throw "Batch output already exists: $batchRoot" }
[void][IO.Directory]::CreateDirectory($batchRoot)
$batch = [ordered]@{
    cases = @($selected | ForEach-Object { [ordered]@{ case_id = $_.case_id; sample_id = $_.sample_id } })
    base_url = $BaseUrl
    wall_time_seconds = $WallTimeSeconds
}
$batch | ConvertTo-Json -Depth 8 | Set-Content -LiteralPath (Join-Path $batchRoot 'batch.json') -Encoding utf8
Write-Host "BUSINESS_BATCH=$batchRoot"

$runner = Join-Path $PSScriptRoot 'run-eval.ps1'
foreach ($case in $selected) {
    $caseRoot = Join-Path $batchRoot $case.sample_id
    [void][IO.Directory]::CreateDirectory($caseRoot)
    $runnerArgs = @(
        '-NoProfile', '-NonInteractive', '-File', $runner,
        '-CaseFile', $casePath, '-CaseId', $case.sample_id,
        '-OutputRoot', $caseRoot, '-BaseUrl', $BaseUrl,
        '-WallTimeSeconds', $WallTimeSeconds, '-BusinessEvidence'
    )
    if ($JavaHome) { $runnerArgs += @('-JavaHome', $JavaHome) }
    if ($JsonAnswer) { $runnerArgs += '-JsonAnswer' }
    Write-Host "RUNNING $($case.sample_id)"
    & pwsh @runnerArgs *> (Join-Path $caseRoot 'runner.log')
    $runnerExitCode = $LASTEXITCODE
    Write-Host "FINISHED $($case.sample_id) exit=$runnerExitCode"
}

& python (Join-Path $PSScriptRoot 'score-business.py') --cases $casePath --batch $batchRoot
exit $LASTEXITCODE
