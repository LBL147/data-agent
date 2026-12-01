[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][ValidatePattern('^[a-zA-Z0-9][a-zA-Z0-9_-]*$')][string]$RunId
)

$ErrorActionPreference = 'Stop'
$batchRoot = Join-Path (Join-Path $PSScriptRoot '../runs') $RunId
$manifest = Get-Content -LiteralPath (Join-Path $batchRoot 'batch.json') -Raw -Encoding utf8 | ConvertFrom-Json
$questionIds = @($manifest.question_ids)
$rows = @(Get-Content -LiteralPath (Join-Path $batchRoot 'results.jsonl') -Encoding utf8 | ForEach-Object { $_ | ConvertFrom-Json })
$modes = @('agent', 'baseline')
$terminalStatuses = @('completed', 'failed', 'timeout', 'unscored', 'blocked', 'no_prediction')

if ($manifest.run_id -cne $RunId -or $questionIds.Count -ne 20 -or @($questionIds | Sort-Object -Unique).Count -ne 20 -or $rows.Count -ne 40) {
    throw 'Expected the S4 manifest and 40 selected results covering 20 distinct questions.'
}

$byMode = @{ agent = @{}; baseline = @{} }
$runIds = [Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach ($row in $rows) {
    if ($modes -cnotcontains $row.mode -or $questionIds -notcontains $row.question_id -or $terminalStatuses -cnotcontains $row.status) {
        throw 'Found a result outside the expected groups, questions or terminal states.'
    }
    if ([string]::IsNullOrWhiteSpace($row.run_id) -or !$runIds.Add($row.run_id) -or $byMode[$row.mode].ContainsKey($row.question_id)) {
        throw "Duplicate or missing run ID or duplicate group/question result: $($row.mode) q$($row.question_id)."
    }
    if (!$row.PSObject.Properties['correct'] -or ($null -ne $row.correct -and $row.correct -isnot [bool])) {
        throw "Expected a boolean or null score: $($row.mode) q$($row.question_id)."
    }
    $executionSucceeded = $row.prediction_status -ceq 'success' -and $row.gold_status -ceq 'success'
    if (($row.status -ceq 'completed') -ne ($row.correct -is [bool]) -or
        ($row.correct -is [bool] -and !$executionSucceeded) -or
        ($null -eq $row.correct -and [string]::IsNullOrWhiteSpace($row.error))) {
        throw "Inconsistent verification status or missing reason: $($row.mode) q$($row.question_id)."
    }
    $byMode[$row.mode][$row.question_id] = $row
}

$categories = [ordered]@{ both_correct = 0; both_not_correct = 0; agent_only = 0; baseline_only = 0 }
$pairs = @(foreach ($questionId in $questionIds) {
    $a = $byMode.agent[$questionId]
    $b = $byMode.baseline[$questionId]
    if (!$a -or !$b -or $a.db_id -cne $b.db_id) {
        throw "Missing pair or database mismatch for q$questionId."
    }
    if ($a.correct -eq $true -and $b.correct -eq $true) {
        $category = 'both_correct'
    } elseif ($a.correct -eq $true) {
        $category = 'agent_only'
    } elseif ($b.correct -eq $true) {
        $category = 'baseline_only'
    } else {
        $category = 'both_not_correct'
    }
    $categories[$category]++
    $difference = $null
    if ($null -ne $a.answer_duration_ms -and $null -ne $b.answer_duration_ms) {
        $difference = $a.answer_duration_ms - $b.answer_duration_ms
    }
    [pscustomobject][ordered]@{
        question_id = $questionId
        db_id = $a.db_id
        category = $category
        agent_correct = $a.correct
        baseline_correct = $b.correct
        agent_status = $a.status
        baseline_status = $b.status
        agent_answer_ms = $a.answer_duration_ms
        baseline_answer_ms = $b.answer_duration_ms
        agent_minus_baseline_answer_ms = $difference
        agent_verification_ms = $a.verification_duration_ms
        baseline_verification_ms = $b.verification_duration_ms
        agent_result_path = $a.result_path
        baseline_result_path = $b.result_path
        agent_verification_path = $a.verification_path
        baseline_verification_path = $b.verification_path
    }
})

$groups = [ordered]@{}
foreach ($mode in $modes) {
    $group = @($rows | Where-Object mode -CEQ $mode)
    $answer = ($group | Measure-Object -Property answer_duration_ms -Sum).Sum
    $verification = ($group | Measure-Object -Property verification_duration_ms -Sum).Sum
    $runner = ($group | Measure-Object -Property duration_ms -Sum).Sum
    $counts = [ordered]@{}
    foreach ($status in $terminalStatuses) {
        $counts[$status] = @($group | Where-Object status -CEQ $status).Count
    }
    $groups[$mode] = [ordered]@{
        correct = @($group | Where-Object { $_.correct -eq $true }).Count
        denominator = 20
        incorrect = @($group | Where-Object { $_.correct -eq $false }).Count
        unscored = @($group | Where-Object { $null -eq $_.correct }).Count
        execution_success = @($group | Where-Object { $_.prediction_status -ceq 'success' -and $_.gold_status -ceq 'success' }).Count
        terminal_status_counts = $counts
        timed_answers = @($group | Where-Object { $null -ne $_.answer_duration_ms }).Count
        answer_ms = $answer
        verification_ms = $verification
        runner_plus_verification_ms = $runner + $verification
    }
}

$pairs | Export-Csv -LiteralPath (Join-Path $batchRoot 'pairs.csv') -NoTypeInformation -Encoding utf8
[ordered]@{
    run_id = $RunId
    comparator = $manifest.config.comparator
    groups = $groups
    pair_counts = $categories
    changed_questions = @($pairs | Where-Object { $_.category -in 'agent_only', 'baseline_only' } |
        Select-Object question_id, category, agent_answer_ms, baseline_answer_ms, agent_minus_baseline_answer_ms)
} | ConvertTo-Json -Depth 8
