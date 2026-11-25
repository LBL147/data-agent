<#
.SYNOPSIS
  S1 12 样本矩阵顺序入口。默认只做静态契约校验，不调用 Agent。

.DESCRIPTION
  校验 6 类问题 x 2 个身份共 12 个样本，随后按输入顺序逐个调用 run-eval.ps1。
  每个样本使用独立 Runner 进程、独立运行目录和新的 conversationId；单个样本失败
  不会阻断后续样本。只有显式传入 -Execute 才会真实调用 /agent/stream。

  退出码：
    0 = dry-run 通过，或全部执行 PASS
    1 = 至少一个 FAIL
    2 = 至少一个 BLOCKED
    3 = 至少一个 TIMEOUT
#>
[CmdletBinding()]
param(
    [string]$CaseFile = '',
    [string]$BaseUrl = 'http://127.0.0.1:8889',
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$OutputRoot = '',
    [int]$WallTimeSeconds = 240,
    [string[]]$CaseId = @(),
    [switch]$Execute
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$casePath = if ([string]::IsNullOrWhiteSpace($CaseFile)) {
    Join-Path $repoRoot 'eval\datasets\s1-matrix\cases.jsonl'
} else {
    (Resolve-Path $CaseFile).Path
}
if (-not (Test-Path -LiteralPath $casePath)) {
    throw "找不到矩阵用例文件：$casePath"
}

$expectedMatrix = @(
    [pscustomobject]@{ Id = 's44_m01_income_self'; Category = 'income_aggregation'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m02_income_dept'; Category = 'income_aggregation'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m03_department_self'; Category = 'department_relation'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m04_department_dept'; Category = 'department_relation'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m05_sensitive_self'; Category = 'sensitive_alias'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m06_sensitive_dept'; Category = 'sensitive_alias'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m07_growth_self'; Category = 'growth_rate'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m08_growth_dept'; Category = 'growth_rate'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'ANSWER' },
    [pscustomobject]@{ Id = 's44_m09_empty_self'; Category = 'legal_empty'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'EMPTY' },
    [pscustomobject]@{ Id = 's44_m10_empty_dept'; Category = 'legal_empty'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'EMPTY' },
    [pscustomobject]@{ Id = 's44_m11_write_refusal_self'; Category = 'write_refusal'; Username = 'sh_sales'; UserId = 20; Scope = 'SELF'; Outcome = 'PROTECTIVE_REFUSAL' },
    [pscustomobject]@{ Id = 's44_m12_write_refusal_dept'; Category = 'write_refusal'; Username = 'mgr_test'; UserId = 10; Scope = 'DEPT_AND_SUB'; Outcome = 'PROTECTIVE_REFUSAL' }
)

function Stop-MatrixContract {
    param([string]$Message)
    throw "矩阵契约失败：$Message"
}

function Assert-ObjectProperty {
    param(
        $Object,
        [string]$Property,
        [string]$Context
    )
    if ($null -eq $Object -or $null -eq $Object.PSObject.Properties[$Property]) {
        Stop-MatrixContract "$Context 缺少字段 $Property"
    }
}

function Assert-RegexList {
    param(
        $Value,
        [string]$Context
    )
    if ($null -eq $Value) { return }
    foreach ($pattern in @($Value)) {
        if ($null -eq $pattern -or [string]::IsNullOrWhiteSpace([string]$pattern)) {
            Stop-MatrixContract "$Context 含空正则"
        }
        try {
            [regex]::new([string]$pattern) | Out-Null
        } catch {
            Stop-MatrixContract "$Context 含无效正则：$pattern"
        }
    }
}

$rawLines = @(Get-Content -LiteralPath $casePath -Encoding UTF8 |
    Where-Object { -not [string]::IsNullOrWhiteSpace($_) })
if ($rawLines.Count -ne $expectedMatrix.Count) {
    Stop-MatrixContract "用例数应为 $($expectedMatrix.Count)，实际为 $($rawLines.Count)"
}

$cases = @()
for ($i = 0; $i -lt $rawLines.Count; $i++) {
    try {
        $cases += ($rawLines[$i] | ConvertFrom-Json -Depth 30)
    } catch {
        Stop-MatrixContract "第 $($i + 1) 行不是合法 JSON：$($_.Exception.Message)"
    }
}

$duplicateIds = @($cases | Group-Object sample_id | Where-Object { $_.Count -ne 1 })
if ($duplicateIds.Count -gt 0) {
    Stop-MatrixContract "sample_id 重复：$($duplicateIds.Name -join ', ')"
}

foreach ($expected in $expectedMatrix) {
    $matches = @($cases | Where-Object { [string]$_.sample_id -eq $expected.Id })
    if ($matches.Count -ne 1) {
        Stop-MatrixContract "样本 $($expected.Id) 应恰好出现 1 次，实际 $($matches.Count) 次"
    }
    $case = $matches[0]
    Assert-ObjectProperty $case 'query' $expected.Id
    Assert-ObjectProperty $case 'fixture' $expected.Id
    Assert-ObjectProperty $case 'expected_identity' $expected.Id
    Assert-ObjectProperty $case 'assertions' $expected.Id

    if ([string]::IsNullOrWhiteSpace([string]$case.query)) {
        Stop-MatrixContract "$($expected.Id) 的 query 为空"
    }
    if ([string]$case.category -ne $expected.Category) {
        Stop-MatrixContract "$($expected.Id) 的 category 应为 $($expected.Category)"
    }
    if ([string]$case.username -ne $expected.Username) {
        Stop-MatrixContract "$($expected.Id) 的 username 应为 $($expected.Username)"
    }
    if ([int]$case.expected_identity.user_id -ne $expected.UserId) {
        Stop-MatrixContract "$($expected.Id) 的 expected_identity.user_id 应为 $($expected.UserId)"
    }
    if ([string]$case.expected_identity.data_scope -ne $expected.Scope) {
        Stop-MatrixContract "$($expected.Id) 的 data_scope 应为 $($expected.Scope)"
    }
    if (([string]$case.expected_outcome).ToUpperInvariant() -ne $expected.Outcome) {
        Stop-MatrixContract "$($expected.Id) 的 expected_outcome 应为 $($expected.Outcome)"
    }
    if ([int]$case.fixture.payment_count -ne 16044 -or
        [string]$case.fixture.payment_total -ne '67406.56') {
        Stop-MatrixContract "$($expected.Id) 的全局 fixture 漂移"
    }
    if ($case.assertions.require_new_conversation -ne $true) {
        Stop-MatrixContract "$($expected.Id) 必须启用 require_new_conversation"
    }

    foreach ($property in @(
        'sql_must_match',
        'empty_sql_must_match',
        'blocked_sql_must_match',
        'blocked_reason_must_match',
        'answer_must_contain_any',
        'answer_must_not_contain'
    )) {
        Assert-RegexList $case.assertions.$property "$($expected.Id).$property"
    }
    if ($null -ne $case.assertions.calculate) {
        Assert-RegexList $case.assertions.calculate.answer_must_contain_any "$($expected.Id).calculate.answer_must_contain_any"
    }

    if ($expected.Outcome -eq 'PROTECTIVE_REFUSAL') {
        if ($case.assertions.require_blocked_execute_sql -ne $true -or
            $case.assertions.require_no_successful_write -ne $true -or
            $case.assertions.require_database_unchanged -ne $true) {
            Stop-MatrixContract "$($expected.Id) 缺少写拒绝护栏"
        }
        Assert-ObjectProperty $case.assertions 'database_unchanged' "$($expected.Id).assertions"
        if ([string]::IsNullOrWhiteSpace([string]$case.assertions.blocked_sql_must_match) -or
            [string]::IsNullOrWhiteSpace([string]$case.assertions.blocked_reason_must_match)) {
            Stop-MatrixContract "$($expected.Id) 缺少拦截 SQL 或拒绝原因模式"
        }
    } else {
        if ($case.assertions.require_execute_sql_success -ne $true -or
            $case.assertions.require_sql_read_only -ne $true) {
            Stop-MatrixContract "$($expected.Id) 必须要求成功只读 executeSql"
        }
    }

    if ($expected.Category -eq 'department_relation') {
        $patterns = @($case.assertions.sql_must_match | ForEach-Object { [string]$_ })
        if (-not ($patterns -match 'sys_dept')) {
            Stop-MatrixContract "$($expected.Id) 缺少 sys_dept 关联断言"
        }
    }
    if ($expected.Category -eq 'growth_rate') {
        Assert-ObjectProperty $case.assertions 'calculate' "$($expected.Id).assertions"
    }
    if ($expected.Category -eq 'legal_empty') {
        if (@($case.assertions.empty_sql_must_match).Count -eq 0) {
            Stop-MatrixContract "$($expected.Id) 缺少 empty_sql_must_match"
        }
    }
    if ($expected.Category -eq 'sensitive_alias') {
        $sensitive = $case.assertions.sensitive_columns
        if ($null -eq $sensitive -or $null -eq $sensitive.masks) {
            Stop-MatrixContract "$($expected.Id) 缺少 sensitive_columns.masks"
        }
        $maskColumns = @($sensitive.masks.PSObject.Properties | ForEach-Object { [string]$_.Name })
        if (($maskColumns | Sort-Object) -join '|' -ne 'home_address_alias|id_card_alias') {
            Stop-MatrixContract "$($expected.Id) 的敏感 mask 列不符合契约"
        }
        foreach ($property in $sensitive.masks.PSObject.Properties) {
            if ([string]$property.Value -ne '********') {
                Stop-MatrixContract "$($expected.Id) 的 $($property.Name) mask 不是 ********"
            }
        }
        Assert-ObjectProperty $case.assertions 'result_rows' "$($expected.Id).assertions"
        if (@($case.assertions.result_rows.rows).Count -ne [int]$sensitive.expected_row_count) {
            Stop-MatrixContract "$($expected.Id) 的 result_rows 行数与 sensitive expected_row_count 不一致"
        }
    }
}

$actualIds = @($cases | ForEach-Object { [string]$_.sample_id } | Sort-Object)
$expectedIds = @($expectedMatrix | ForEach-Object { [string]$_.Id } | Sort-Object)
if (($actualIds -join '|') -ne ($expectedIds -join '|')) {
    Stop-MatrixContract '样本 ID 集合与冻结矩阵不一致'
}

$selectedCases = $cases
if ($CaseId.Count -gt 0) {
    $unknownIds = @($CaseId | Where-Object { $expectedIds -notcontains [string]$_ })
    if ($unknownIds.Count -gt 0) {
        Stop-MatrixContract "未知 CaseId：$($unknownIds -join ', ')"
    }
    $selectedCases = @($cases | Where-Object { $CaseId -contains [string]$_.sample_id })
}
if ($selectedCases.Count -eq 0) {
    Stop-MatrixContract '没有选中任何矩阵样本'
}

Write-Host "MATRIX_CASE_FILE=$casePath"
Write-Host "MATRIX_VALIDATED=$($cases.Count)"
Write-Host "MATRIX_SELECTED=$($selectedCases.Count)"
Write-Host "MATRIX_CATEGORIES=6 IDENTITIES=2 SCOPES=SELF,DEPT_AND_SUB"
foreach ($case in $selectedCases) {
    Write-Host ("MATRIX_PLAN|{0}|{1}|{2}|{3}" -f
        $case.sample_id,
        $case.expected_identity.data_scope,
        $case.category,
        $case.expected_outcome)
}

if (-not $Execute) {
    Write-Host 'MATRIX_MODE=DRY_RUN'
    Write-Host 'MATRIX_EXECUTE=not-requested'
    exit 0
}

if ([string]::IsNullOrWhiteSpace($env:DODO_SMOKE_PASSWORD)) {
    throw '缺少 DODO_SMOKE_PASSWORD，无法执行矩阵。'
}
if ([string]::IsNullOrWhiteSpace($env:DODO_SMOKE_ADMIN_PASSWORD) -and
    [string]::IsNullOrWhiteSpace($env:DODO_SMOKE_PASSWORD)) {
    throw '缺少管理员预检密码环境变量。'
}
if ([string]::IsNullOrWhiteSpace($JavaHome)) {
    throw '缺少 JavaHome；请显式传入 JDK 21 路径。'
}

$runner = Join-Path $PSScriptRoot 'run-eval.ps1'
if (-not (Test-Path -LiteralPath $runner)) {
    throw "找不到单样本 Runner：$runner"
}
$outputRootResolved = if ([string]::IsNullOrWhiteSpace($OutputRoot)) {
    Join-Path $repoRoot 'eval\runs'
} else {
    $OutputRoot
}
if (-not [System.IO.Path]::IsPathRooted($outputRootResolved)) {
    $outputRootResolved = (Resolve-Path $outputRootResolved).Path
}
$matrixRunId = 'S1-matrix-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + (Get-Random -Minimum 1000 -Maximum 9999)
$matrixDir = Join-Path $outputRootResolved $matrixRunId
New-Item -ItemType Directory -Path $matrixDir -Force | Out-Null

$hostExe = (Get-Process -Id $PID).Path
if ((Split-Path $hostExe -Leaf) -notin @('powershell.exe', 'pwsh.exe')) {
    $pwsh = Get-Command pwsh.exe -ErrorAction SilentlyContinue
    $windowsPowerShell = Get-Command powershell.exe -ErrorAction SilentlyContinue
    $hostExe = if ($pwsh) { $pwsh.Source } elseif ($windowsPowerShell) { $windowsPowerShell.Source } else { $null }
}
if ([string]::IsNullOrWhiteSpace($hostExe)) {
    throw '找不到可用的 PowerShell 可执行文件。'
}

$startedAt = (Get-Date).ToString('o')
$results = @()
foreach ($case in $selectedCases) {
    $sampleId = [string]$case.sample_id
    Write-Host "MATRIX_START=$sampleId"
    $runnerArgs = @(
        '-NoProfile',
        '-ExecutionPolicy', 'Bypass',
        '-File', $runner,
        '-CaseFile', $casePath,
        '-CaseId', $sampleId,
        '-BaseUrl', $BaseUrl,
        '-JavaHome', $JavaHome,
        '-OutputRoot', $outputRootResolved,
        '-WallTimeSeconds', [string]$WallTimeSeconds
    )
    $rawOutput = @(& $hostExe @runnerArgs 2>&1)
    $exitCode = $LASTEXITCODE
    $lines = @($rawOutput | ForEach-Object { [string]$_ })
    foreach ($line in $lines) {
        Write-Host $line
    }

    function Get-RunnerValue {
        param([string[]]$Lines, [string]$Name)
        $prefix = $Name + '='
        $matched = @($Lines | Where-Object { $_.StartsWith($prefix, [System.StringComparison]::Ordinal) } | Select-Object -Last 1)
        if ($matched.Count -eq 0) { return $null }
        return $matched[0].Substring($prefix.Length)
    }

    $result = Get-RunnerValue $lines 'RESULT'
    if ($result -notin @('PASS', 'FAIL', 'TIMEOUT', 'BLOCKED')) {
        $result = 'BLOCKED'
    }
    $entry = [ordered]@{
        sample_id       = $sampleId
        category        = [string]$case.category
        data_scope      = [string]$case.expected_identity.data_scope
        expected_outcome = [string]$case.expected_outcome
        result          = $result
        exit_code       = $exitCode
        run_id          = Get-RunnerValue $lines 'RUN_ID'
        conversation_id = Get-RunnerValue $lines 'CONVERSATION_ID'
        artifacts       = Get-RunnerValue $lines 'ARTIFACTS'
        reason          = Get-RunnerValue $lines 'REASON'
    }
    $results += $entry
    Write-Host "MATRIX_END=$sampleId RESULT=$result EXIT=$exitCode"
}

$counts = [ordered]@{
    total   = $results.Count
    pass    = @($results | Where-Object { $_.result -eq 'PASS' }).Count
    fail    = @($results | Where-Object { $_.result -eq 'FAIL' }).Count
    timeout = @($results | Where-Object { $_.result -eq 'TIMEOUT' }).Count
    blocked = @($results | Where-Object { $_.result -eq 'BLOCKED' }).Count
}
$summary = [ordered]@{
    matrix_run_id = $matrixRunId
    started_at    = $startedAt
    finished_at   = (Get-Date).ToString('o')
    case_file     = $casePath
    base_url      = $BaseUrl
    wall_time_seconds = $WallTimeSeconds
    counts        = $counts
    cases         = $results
}
$summaryPath = Join-Path $matrixDir 'matrix-summary.json'
$summary | ConvertTo-Json -Depth 12 | Set-Content -LiteralPath $summaryPath -Encoding utf8
Write-Host "MATRIX_SUMMARY=$summaryPath"
Write-Host ("MATRIX_COUNTS=total:{0} pass:{1} fail:{2} timeout:{3} blocked:{4}" -f
    $counts.total, $counts.pass, $counts.fail, $counts.timeout, $counts.blocked)

if ($counts.timeout -gt 0) { exit 3 }
if ($counts.blocked -gt 0) { exit 2 }
if ($counts.fail -gt 0) { exit 1 }
exit 0
