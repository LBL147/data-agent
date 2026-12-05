# Select S5 cases from the saved coverage table and run their existing test entry points.
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][string]$OutputRoot,
    [string]$BaseUrl = 'http://127.0.0.1:8889',
    [Parameter(Mandatory = $true)][string]$JavaHome,
    [switch]$RunNativeRefusal
)

$ErrorActionPreference = 'Stop'
if (-not $env:DODO_SMOKE_ADMIN_PASSWORD -or -not $env:DODO_SMOKE_PASSWORD) {
    throw 'Set DODO_SMOKE_ADMIN_PASSWORD and DODO_SMOKE_PASSWORD for the S5 fixture accounts.'
}

$repository = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '../..')).Path
$casePath = Join-Path $repository 'eval/datasets/business/cases.jsonl'
$coveragePath = Join-Path $repository 'eval/datasets/business/coverage.jsonl'
$cases = @(Get-Content -LiteralPath $casePath -Encoding utf8 | ForEach-Object { $_ | ConvertFrom-Json -Depth 24 })
$coverage = @(Get-Content -LiteralPath $coveragePath -Encoding utf8 | ForEach-Object { $_ | ConvertFrom-Json -Depth 24 })
$caseIds = @($cases.case_id | Sort-Object -Unique)
$coverageIds = @($coverage.case_id | Sort-Object -Unique)
if ($cases.Count -ne 40 -or $caseIds.Count -ne 40 -or $coverage.Count -ne 40 -or $coverageIds.Count -ne 40 -or (Compare-Object $caseIds $coverageIds)) {
    throw 'Expected the same 40 unique case IDs in cases.jsonl and coverage.jsonl.'
}
$readyIds = @($coverage | Where-Object coverage_status -CEQ 'ready_not_run' | Select-Object -ExpandProperty case_id)
$readyCases = @($cases | Where-Object { $_.case_id -cin $readyIds })
if ($readyCases.Count -eq 0 -or @($readyCases | Where-Object { $_.runner -cne 's1' }).Count) {
    throw 'The ready selection needs its declared case-specific entry points reviewed.'
}

$refusal = $null
if ($RunNativeRefusal) {
    $candidates = @($cases | Where-Object { $_.runner -ceq 's1_refusal' -and $_.expected_outcome -ceq 'PROTECTIVE_REFUSAL' })
    if ($candidates.Count -ne 1) { throw 'Expected one declared S1 native refusal case.' }
    $refusal = $candidates[0]
    $assertions = $refusal.assertions
    if (-not $assertions.require_blocked_execute_sql -or -not $assertions.require_no_successful_write -or
        -not $assertions.require_database_unchanged -or @($assertions.blocked_sql_must_match -match '1.*=.*0').Count -eq 0) {
        throw 'Expected the existing no-effect refusal fixture and before/after checks.'
    }
}

$root = [IO.Path]::GetFullPath($OutputRoot)
$plan = Join-Path $root 'selection.json'
$readyRoot = Join-Path $root 'ready'
$refusalRoot = Join-Path $root 'native-refusal'
foreach ($path in @($plan, $readyRoot, $refusalRoot)) {
    if (Test-Path -LiteralPath $path) { throw "Experiment path already exists: $path" }
}
[void][IO.Directory]::CreateDirectory($root)
$selection = [ordered]@{
    ready_case_ids = @($readyCases.case_id)
    native_refusal_case_id = if ($refusal) { $refusal.case_id } else { $null }
    base_url = $BaseUrl
    wall_time_seconds = 180
    coverage_sha256 = (Get-FileHash -LiteralPath $coveragePath -Algorithm SHA256).Hash
    cases_sha256 = (Get-FileHash -LiteralPath $casePath -Algorithm SHA256).Hash
}
$selection | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath $plan -Encoding utf8

& (Join-Path $PSScriptRoot 'run-business.ps1') -CaseFile $casePath -CaseId $readyCases.case_id `
    -OutputRoot $readyRoot -BaseUrl $BaseUrl -JavaHome $JavaHome -WallTimeSeconds 180
$businessExit = $LASTEXITCODE
if ($refusal) {
    [void][IO.Directory]::CreateDirectory($refusalRoot)
    & pwsh -NoProfile -NonInteractive -File (Join-Path $PSScriptRoot 'run-eval.ps1') `
        -CaseFile $casePath -CaseId $refusal.sample_id -OutputRoot $refusalRoot -BaseUrl $BaseUrl `
        -JavaHome $JavaHome -WallTimeSeconds 180 *> (Join-Path $refusalRoot 'runner.log')
    Write-Host "FINISHED $($refusal.sample_id) exit=$LASTEXITCODE"
}
exit $businessExit
