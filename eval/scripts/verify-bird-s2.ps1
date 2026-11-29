[CmdletBinding()]
param(
    [string]$RepoRoot = '',
    [string]$OutputPath = '',
    [switch]$SkipTamperTest
)

Set-StrictMode -Version 1.0
$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($RepoRoot)) {
    $RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
} else {
    $RepoRoot = (Resolve-Path -LiteralPath $RepoRoot).Path
}

if (-not (Test-Path -LiteralPath $RepoRoot -PathType Container)) {
    throw "仓库根目录不存在：$RepoRoot"
}

if ([string]::IsNullOrWhiteSpace($OutputPath)) {
    $OutputPath = Join-Path $RepoRoot 'eval\datasets\bird\verification\s2-install-check.json'
} elseif (-not [IO.Path]::IsPathRooted($OutputPath)) {
    $OutputPath = Join-Path $RepoRoot $OutputPath
}
$OutputPath = [IO.Path]::GetFullPath($OutputPath)

$expectedInputs = [ordered]@{
    'eval/datasets/bird/schema/mysql.json' = [ordered]@{
        size_bytes = 76862
        sha256 = '5B02CC1DCEF5D505687ED5E02964FE6C7708AA755E9ABC70A17A1243F858E0CE'
    }
    'eval/datasets/bird/subset-20.jsonl' = [ordered]@{
        size_bytes = 13979
        sha256 = 'D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12'
    }
    'eval/datasets/bird/annotations/mini_dev_mysql.jsonl' = [ordered]@{
        size_bytes = 474422
        sha256 = '4012F6AFBCBE12733E64AC563192FF80D87A2664D55F41FE55A3BC71E15CFDC6'
    }
}

$expectedMachineArtifacts = [ordered]@{
    'eval/datasets/bird/exports/formula_1.snapshot.json' = [ordered]@{
        size_bytes = 25585
        sha256 = '393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16'
    }
    'eval/datasets/bird/exports/student_club.snapshot.json' = [ordered]@{
        size_bytes = 15614
        sha256 = 'D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22'
    }
    'eval/datasets/bird/exports/bird-four-tools.schema.json' = [ordered]@{
        size_bytes = 2397
        sha256 = 'FC9673B97DE82AA951165C176AB7DD9D119DAA2352E81CC7174BFA1A199CD31A'
    }
    'eval/datasets/bird/exports/subset-20.target-map.json' = [ordered]@{
        size_bytes = 4150
        sha256 = '4FAF84E3D974D84B09DD0C8505DC8E4EB787DEE40F8C79B4A0561CD2881ACA49'
    }
    'eval/datasets/bird/exports/precheck.json' = [ordered]@{
        size_bytes = 3285
        sha256 = 'CA666696FFC3C85E43802D9DBD0445A4DBF3AC45D9CF398954B2CC01EB756477'
    }
}

$expectedHumanDocuments = [ordered]@{
    'eval/datasets/bird/exports/README.md' = [ordered]@{
        size_bytes = 7503
        sha256 = '98CB98AC58EEFCEEEB4BDA4F03C118ADD6447E32DA4E2DDF9145AEE64F2F3935'
    }
    'eval/datasets/bird/exports/precheck-report.md' = [ordered]@{
        size_bytes = 4274
        sha256 = '3C7F6B5991F26E7AA60784FD044C4DB77614EFC5FB1E5CC58B89E5A8AF2EEEE8'
    }
    'eval/reports/S2_STEP_8_6B2B.md' = [ordered]@{
        size_bytes = 12257
        sha256 = '40DF362A8A8CDB2A45D27A933D25478D45E0C89E1822FEDCE18BD5C53A40D2D8'
    }
}

$expectedSchemas = [ordered]@{
    formula_1 = [ordered]@{
        target_id = 'bird-mini-dev/formula_1'
        db_id = 'formula_1'
        catalog_id = 'bird-mini-dev'
        data_revision = 'minidev1024-20261026'
        engine_version = 'mysql-8.4.0'
        artifact_policy = 'metadata-plus-official-descriptions-and-target-samples-v1'
        schema_hash = '84c7cfed5c4d4bfbaa2352af994d9d0b257cf13fcf147c187f3cf825f6a31ded'
        table_count = 13
        column_count = 94
        foreign_key_count = 19
        described_field_count = 93
        fields_with_examples = 28
        example_value_count = 80
        snapshot_size_bytes = 25585
        snapshot_sha256 = '393FC8FD06D6A1AC36CD73682E62A4A26157511DEB06C79AB31E444DF1DDBE16'
        tables = @(
            'circuits',
            'constructorResults',
            'constructorStandings',
            'constructors',
            'driverStandings',
            'drivers',
            'lapTimes',
            'pitStops',
            'qualifying',
            'races',
            'results',
            'seasons',
            'status')
    }
    student_club = [ordered]@{
        target_id = 'bird-mini-dev/student_club'
        db_id = 'student_club'
        catalog_id = 'bird-mini-dev'
        data_revision = 'minidev1024-20261026'
        engine_version = 'mysql-8.4.0'
        artifact_policy = 'metadata-plus-official-descriptions-and-target-samples-v1'
        schema_hash = 'aa5ae70988fa63818ad53c70e3d4cb232de788f4c3bdffca6b8d69d7af9774d0'
        table_count = 8
        column_count = 48
        foreign_key_count = 8
        described_field_count = 48
        fields_with_examples = 37
        example_value_count = 106
        snapshot_size_bytes = 15614
        snapshot_sha256 = 'D53778F41221AB82EEA8B4325A1326A7EBC5F615F8C9948081E53D2866374E22'
        tables = @(
            'attendance',
            'budget',
            'event',
            'expense',
            'income',
            'major',
            'member',
            'zip_code')
    }
}

$script:checks = @()

function Add-Check {
    param(
        [string]$Id,
        [bool]$Passed,
        [string]$Detail
    )

    $script:checks += [ordered]@{
        id = $Id
        status = $(if ($Passed) { 'PASS' } else { 'FAIL' })
        detail = $Detail
    }
}

function Format-ResultDetail {
    param(
        [string[]]$Failures,
        [string]$SuccessDetail
    )

    if (@($Failures).Count -eq 0) {
        return $SuccessDetail
    }
    return ($Failures -join '；')
}

function Get-Sha256Hex {
    param([string]$Path)
    return (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToUpperInvariant()
}

function Get-ArrayCount {
    param($Value)
    if ($null -eq $Value) {
        return 0
    }
    return @($Value).Count
}

function Get-StringArray {
    param($Value)
    if ($null -eq $Value) {
        return @()
    }
    return @($Value |
            Where-Object { $null -ne $_ -and ([string]$_).Length -gt 0 } |
            ForEach-Object { [string]$_ })
}

function Test-SetEqual {
    param(
        [string[]]$Left,
        [string[]]$Right
    )

    $leftValues = @()
    if ($null -ne $Left) {
        $leftValues = @($Left | Sort-Object)
    }
    $rightValues = @()
    if ($null -ne $Right) {
        $rightValues = @($Right | Sort-Object)
    }
    if ($leftValues.Count -ne $rightValues.Count) {
        return $false
    }
    for ($i = 0; $i -lt $leftValues.Count; $i++) {
        if ($leftValues[$i] -cne $rightValues[$i]) {
            return $false
        }
    }
    return $true
}

function Read-JsonFile {
    param([string]$RelativePath)

    $absolutePath = Join-Path $RepoRoot $RelativePath
    if (-not (Test-Path -LiteralPath $absolutePath -PathType Leaf)) {
        throw "文件不存在：$RelativePath"
    }
    return (Get-Content -LiteralPath $absolutePath -Raw -Encoding utf8 | ConvertFrom-Json)
}

function Get-FileSetReport {
    param(
        [string]$CheckId,
        [string]$SuccessDetail,
        [System.Collections.Specialized.OrderedDictionary]$Expected
    )

    $failures = @()
    $items = @()
    foreach ($relativePath in $Expected.Keys) {
        $absolutePath = Join-Path $RepoRoot $relativePath
        if (-not (Test-Path -LiteralPath $absolutePath -PathType Leaf)) {
            $failures += "$relativePath：文件不存在"
            continue
        }

        $item = Get-Item -LiteralPath $absolutePath
        $hash = Get-Sha256Hex $absolutePath
        $items += [ordered]@{
            path = $relativePath
            size_bytes = [int64]$item.Length
            sha256 = $hash
        }

        $expectedFile = $Expected[$relativePath]
        if ([int64]$item.Length -ne [int64]$expectedFile.size_bytes) {
            $failures += "$relativePath：大小不匹配（expected=$($expectedFile.size_bytes), actual=$($item.Length)）"
        }
        if ($hash -ne [string]$expectedFile.sha256) {
            $failures += "$relativePath：SHA-256 不匹配"
        }
    }

    Add-Check $CheckId ($failures.Count -eq 0) (Format-ResultDetail $failures $SuccessDetail)
    return @($items)
}

function Get-SnapshotStructure {
    param($Snapshot)

    $schema = $Snapshot.schema
    $tableNames = @($schema.tables.PSObject.Properties.Name)
    $fields = @()
    foreach ($tableProperty in $schema.tables.PSObject.Properties) {
        foreach ($fieldProperty in $tableProperty.Value.fields.PSObject.Properties) {
            $fields += $fieldProperty.Value
        }
    }

    $described = @($fields | Where-Object {
            $null -ne $_.comment -and ([string]$_.comment).Trim().Length -gt 0
        }).Count
    $withExamples = @($fields | Where-Object {
            (Get-ArrayCount $_.examples) -gt 0
        }).Count
    $exampleValues = 0
    foreach ($field in $fields) {
        $exampleValues += Get-ArrayCount $field.examples
    }

    return [ordered]@{
        target_id = [string]$Snapshot.target_id
        db_id = [string]$Snapshot.db_id
        catalog_id = [string]$Snapshot.catalog_id
        data_revision = [string]$Snapshot.data_revision
        engine_version = [string]$Snapshot.engine_version
        artifact_policy = [string]$Snapshot.artifact_policy
        schema_hash = [string]$Snapshot.schema_hash
        schema_db_id = [string]$schema.db_id
        table_count = [int]$tableNames.Count
        column_count = [int]$fields.Count
        foreign_key_count = [int](Get-ArrayCount $schema.foreign_keys)
        described_field_count = [int]$described
        fields_with_examples = [int]$withExamples
        example_value_count = [int]$exampleValues
        table_names = @($tableNames | Sort-Object)
    }
}

function Invoke-TamperTest {
    param(
        [string]$RepositoryRoot,
        [string]$MainScriptPath
    )

    $targetRoot = [IO.Path]::GetFullPath((Join-Path $RepositoryRoot 'target'))
    if (-not (Test-Path -LiteralPath $targetRoot -PathType Container)) {
        New-Item -ItemType Directory -Path $targetRoot -Force | Out-Null
    }

    $tempRoot = [IO.Path]::GetFullPath((Join-Path $targetRoot (
                's2-step-8.7a-tamper-' + [Guid]::NewGuid().ToString('N'))))
    if (-not $tempRoot.StartsWith($targetRoot, [StringComparison]::OrdinalIgnoreCase)) {
        throw '临时校验目录越界'
    }
    New-Item -ItemType Directory -Path $tempRoot -Force | Out-Null

    $copyFiles = @()
    foreach ($relativePath in $expectedInputs.Keys) {
        $copyFiles += $relativePath
    }
    foreach ($relativePath in $expectedMachineArtifacts.Keys) {
        $copyFiles += $relativePath
    }
    foreach ($relativePath in $expectedHumanDocuments.Keys) {
        $copyFiles += $relativePath
    }

    $createdDirectories = @()
    foreach ($relativePath in $copyFiles) {
        $sourcePath = Join-Path $RepositoryRoot $relativePath
        $destinationPath = Join-Path $tempRoot $relativePath
        $destinationDirectory = Split-Path -Parent $destinationPath
        if (-not (Test-Path -LiteralPath $destinationDirectory -PathType Container)) {
            New-Item -ItemType Directory -Path $destinationDirectory -Force | Out-Null
        }
        $directoryToAdd = $destinationDirectory
        while ($directoryToAdd -and
                $directoryToAdd.StartsWith($tempRoot, [StringComparison]::OrdinalIgnoreCase) -and
                $directoryToAdd -ne $tempRoot) {
            if ($createdDirectories -notcontains $directoryToAdd) {
                $createdDirectories += $directoryToAdd
            }
            $directoryToAdd = Split-Path -Parent $directoryToAdd
        }
        Copy-Item -LiteralPath $sourcePath -Destination $destinationPath -Force
    }

    $tamperedRelativePath = 'eval/datasets/bird/exports/precheck.json'
    $tamperedPath = Join-Path $tempRoot $tamperedRelativePath
    [System.IO.File]::AppendAllText($tamperedPath, ' ')

    $childResultPath = Join-Path $tempRoot 'tamper-result.json'
    $childLogPath = Join-Path $targetRoot 's2-step-8.7a-tamper-child.log'
    $childOutput = @()
    $childExitCode = -1
    $childJson = $null

    $powerShellExecutable = Join-Path $PSHOME 'pwsh.exe'
    if (-not (Test-Path -LiteralPath $powerShellExecutable -PathType Leaf)) {
        $powerShellExecutable = Join-Path $PSHOME 'powershell.exe'
    }
    if (-not (Test-Path -LiteralPath $powerShellExecutable -PathType Leaf)) {
        throw '找不到用于篡改测试的 PowerShell 可执行文件'
    }

    try {
        $childOutput = & $powerShellExecutable `
            -NoProfile `
            -ExecutionPolicy Bypass `
            -File $MainScriptPath `
            -RepoRoot $tempRoot `
            -OutputPath $childResultPath `
            -SkipTamperTest 2>&1
        $childExitCode = $LASTEXITCODE
        if (Test-Path -LiteralPath $childResultPath -PathType Leaf) {
            $childJson = (Get-Content -LiteralPath $childResultPath -Raw -Encoding utf8 |
                    ConvertFrom-Json)
        }
    } catch {
        $childOutput += $_.Exception.Message
    }
    $childOutput | Set-Content -LiteralPath $childLogPath -Encoding utf8

    $failingChecks = @()
    if ($null -ne $childJson) {
        $failingChecks = @($childJson.checks |
                Where-Object { $_.status -eq 'FAIL' } |
                ForEach-Object { [string]$_.id })
    }
    $failingCheck = ''
    if ($failingChecks.Count -gt 0) {
        $failingCheck = $failingChecks[0]
    }
    $childStatus = 'MISSING'
    if ($null -ne $childJson) {
        $childStatus = [string]$childJson.status
    }

    $passed = ($childExitCode -ne 0) -and
        ($childStatus -eq 'FAIL') -and
        ($failingCheck -eq 'machine_artifacts.integrity')
    $detail = if ($passed) {
        "临时副本单字节篡改被拒绝；child_exit=$childExitCode；失败检查=$failingCheck"
    } else {
        "篡改未被正确拒绝；child_exit=$childExitCode；child_status=$childStatus；失败检查=$failingCheck"
    }

    $cleanupFailures = @()
    foreach ($relativePath in ($copyFiles + @('tamper-result.json'))) {
        $path = Join-Path $tempRoot $relativePath
        if (Test-Path -LiteralPath $path -PathType Leaf) {
            try {
                Remove-Item -LiteralPath $path -Force
            } catch {
                $cleanupFailures += $relativePath
            }
        }
    }

    $directoriesToRemove = @($createdDirectories | Sort-Object { $_.Length } -Descending)
    foreach ($directory in $directoriesToRemove) {
        if (Test-Path -LiteralPath $directory -PathType Container) {
            try {
                Remove-Item -LiteralPath $directory -Force
            } catch {
                $cleanupFailures += $directory
            }
        }
    }
    if (Test-Path -LiteralPath $tempRoot -PathType Container) {
        try {
            Remove-Item -LiteralPath $tempRoot -Force
        } catch {
            $cleanupFailures += $tempRoot
        }
    }

    $cleanupOk = ($cleanupFailures.Count -eq 0) -and
        (-not (Test-Path -LiteralPath $tempRoot))
    if (-not $cleanupOk) {
        $passed = $false
        $detail += '；临时文件清理失败'
    }

    $evidence = [ordered]@{
        status = $(if ($passed) { 'PASS' } else { 'FAIL' })
        tampered_file = $tamperedRelativePath
        method = 'append-one-space-byte'
        child_exit_code = $childExitCode
        child_status = $childStatus
        failing_checks = $failingChecks
        cleanup = [ordered]@{
            copied_files = $copyFiles.Count
            temp_directory_removed = (-not (Test-Path -LiteralPath $tempRoot))
            failures = $cleanupFailures
        }
    }
    $evidencePath = Join-Path $targetRoot 's2-step-8.7a-tamper.json'
    $evidenceJson = $evidence | ConvertTo-Json -Depth 10
    [System.IO.File]::WriteAllText(
        $evidencePath,
        $evidenceJson + "`n",
        (New-Object System.Text.UTF8Encoding($false)))

    return [ordered]@{
        status = $(if ($passed) { 'PASS' } else { 'FAIL' })
        detail = $detail
        tampered_file = $tamperedRelativePath
        method = 'append-one-space-byte'
        child_exit_code = $childExitCode
        child_status = $childStatus
        failing_check = $failingCheck
        cleanup_ok = $cleanupOk
    }
}

$inputs = Get-FileSetReport `
    -CheckId 'inputs.locked' `
    -SuccessDetail '3 个锁定输入的大小和 SHA-256 全部匹配' `
    -Expected $expectedInputs

$machineArtifacts = Get-FileSetReport `
    -CheckId 'machine_artifacts.integrity' `
    -SuccessDetail '5 份机器产物的大小和 SHA-256 全部匹配' `
    -Expected $expectedMachineArtifacts

$humanDocuments = Get-FileSetReport `
    -CheckId 'human_documents.integrity' `
    -SuccessDetail '3 份人类文档的大小和 SHA-256 全部匹配' `
    -Expected $expectedHumanDocuments

$precheck = $null
$precheckParseError = ''
try {
    $precheck = Read-JsonFile 'eval/datasets/bird/exports/precheck.json'
} catch {
    $precheckParseError = $_.Exception.Message
}

$precheckFailures = @()
if ($null -eq $precheck) {
    $precheckFailures += "无法解析 precheck.json：$precheckParseError"
} else {
    if ($precheck.ok -ne $true) {
        $precheckFailures += 'precheck.ok 不为 true'
    }
    $precheckCheckProperties = @($precheck.checks.PSObject.Properties)
    if ($precheckCheckProperties.Count -ne 11) {
        $precheckFailures += "precheck checks 数量为 $($precheckCheckProperties.Count)，期望 11"
    }
    $nonPassingChecks = @($precheckCheckProperties | Where-Object { $_.Value -ne 'PASS' })
    if ($nonPassingChecks.Count -ne 0) {
        $precheckFailures += "precheck 有 $($nonPassingChecks.Count) 项不是 PASS"
    }
    if ([int]$precheck.subset_row_count -ne 20) {
        $precheckFailures += "precheck.subset_row_count=$($precheck.subset_row_count)，期望 20"
    }
    if ([int]$precheck.subset_counts_by_db.formula_1 -ne 10 -or
            [int]$precheck.subset_counts_by_db.student_club -ne 10) {
        $precheckFailures += 'precheck 子集两库配额不是 10+10'
    }
    if (([string]$precheck.subset_sha256).ToUpperInvariant() -ne
            [string]$expectedInputs['eval/datasets/bird/subset-20.jsonl'].sha256) {
        $precheckFailures += 'precheck.subset_sha256 与锁定子集不一致'
    }
    $mismatchCount = 0
    if ($precheck.PSObject.Properties.Name -contains 'mismatches') {
        $mismatchCount = Get-ArrayCount $precheck.mismatches
    }
    if ($mismatchCount -ne 0) {
        $precheckFailures += "precheck mismatch 记录数为 $mismatchCount，期望 0"
    }
    if ((Get-ArrayCount $precheck.targets) -ne 2) {
        $precheckFailures += 'precheck.targets 数量不是 2'
    }
}
Add-Check 'precheck.result' ($precheckFailures.Count -eq 0) `
    (Format-ResultDetail $precheckFailures 'precheck.json 为 ok=true、11/11 PASS、20 题映射 10+10、无 mismatch')

$precheckSummary = [ordered]@{
    ok = $(if ($null -ne $precheck) { [bool]$precheck.ok } else { $false })
    checks_total = $(if ($null -ne $precheck) { @($precheck.checks.PSObject.Properties).Count } else { 0 })
    checks_passed = $(if ($null -ne $precheck) {
            @($precheck.checks.PSObject.Properties | Where-Object { $_.Value -eq 'PASS' }).Count
        } else { 0 })
    mismatch_records = $(if ($null -ne $precheck -and
            $precheck.PSObject.Properties.Name -contains 'mismatches') {
            Get-ArrayCount $precheck.mismatches
        } else { 0 })
    subset_row_count = $(if ($null -ne $precheck) { [int]$precheck.subset_row_count } else { 0 })
}

$subsetPath = Join-Path $RepoRoot 'eval/datasets/bird/subset-20.jsonl'
$subsetRows = @()
$subsetParseError = ''
try {
    $subsetRows = @(Get-Content -LiteralPath $subsetPath -Encoding utf8 |
            Where-Object { -not [string]::IsNullOrWhiteSpace($_) } |
            ForEach-Object { $_ | ConvertFrom-Json })
} catch {
    $subsetParseError = $_.Exception.Message
}

$subsetFailures = @()
$evidenceCount = 0
if ($subsetRows.Count -ne 20) {
    $subsetFailures += "子集行数为 $($subsetRows.Count)，期望 20"
}
$subsetQuestionIds = @($subsetRows | ForEach-Object { [int]$_.question_id })
if (@($subsetQuestionIds | Sort-Object -Unique).Count -ne 20) {
    $subsetFailures += '子集 question_id 不是 20 个唯一值'
}
$subsetFormula1Count = @($subsetRows | Where-Object { $_.db_id -eq 'formula_1' }).Count
$subsetStudentClubCount = @($subsetRows | Where-Object { $_.db_id -eq 'student_club' }).Count
if ($subsetFormula1Count -ne 10 -or $subsetStudentClubCount -ne 10) {
    $subsetFailures += "子集两库配额不是 10+10（actual=$subsetFormula1Count/$subsetStudentClubCount）"
}
foreach ($row in $subsetRows) {
    if ([string]$row.db_id -notin @('formula_1', 'student_club')) {
        $subsetFailures += "question_id=$($row.question_id) 的 db_id 非法"
    }
    $expectedTargetId = if ($row.db_id -eq 'formula_1') {
        'bird-mini-dev/formula_1'
    } elseif ($row.db_id -eq 'student_club') {
        'bird-mini-dev/student_club'
    } else {
        ''
    }
    if ([string]$row.target_id -ne $expectedTargetId) {
        $subsetFailures += "question_id=$($row.question_id) 的 target_id 与 db_id 不匹配"
    }
    if ([string]$row.difficulty -notin @('simple', 'moderate', 'challenging')) {
        $subsetFailures += "question_id=$($row.question_id) 的 difficulty 非法"
    }
    $hasEvidence = -not [string]::IsNullOrWhiteSpace([string]$row.evidence)
    if ($hasEvidence) {
        $evidenceCount++
    }
    if ([bool]$row.evidence_present -ne $hasEvidence) {
        $subsetFailures += "question_id=$($row.question_id) 的 evidence_present 与 evidence 不一致"
    }
    foreach ($forbiddenField in @('sql', 'gold_sql', 'reference_sql', 'answer')) {
        if ($row.PSObject.Properties.Name -contains $forbiddenField) {
            $subsetFailures += "question_id=$($row.question_id) 含禁止字段 $forbiddenField"
        }
    }
}
if ($evidenceCount -ne 14) {
    $subsetFailures += "非空 evidence 数量为 $evidenceCount，期望 14"
}
if (-not [string]::IsNullOrWhiteSpace($subsetParseError)) {
    $subsetFailures += "子集解析失败：$subsetParseError"
}
Add-Check 'subset.rows' ($subsetFailures.Count -eq 0) `
    (Format-ResultDetail $subsetFailures '20 行、两库各 10 题、题号唯一、14 条非空 evidence、无 SQL/gold 字段')

$difficultyChallenging = @($subsetRows | Where-Object { $_.difficulty -eq 'challenging' }).Count
$difficultyModerate = @($subsetRows | Where-Object { $_.difficulty -eq 'moderate' }).Count
$difficultySimple = @($subsetRows | Where-Object { $_.difficulty -eq 'simple' }).Count
$subsetSummary = [ordered]@{
    row_count = $subsetRows.Count
    counts_by_db = [ordered]@{
        formula_1 = $subsetFormula1Count
        student_club = $subsetStudentClubCount
    }
    unique_question_ids = @($subsetQuestionIds | Sort-Object -Unique).Count
    evidence_present = $evidenceCount
    evidence_empty = 20 - $evidenceCount
    difficulty = [ordered]@{
        challenging = $difficultyChallenging
        moderate = $difficultyModerate
        simple = $difficultySimple
    }
}

$schemaSnapshots = [ordered]@{}
$schemaParseFailures = @()
foreach ($dbId in @('formula_1', 'student_club')) {
    try {
        $schemaSnapshots[$dbId] = Read-JsonFile "eval/datasets/bird/exports/$dbId.snapshot.json"
    } catch {
        $schemaParseFailures += "$dbId：$($_.Exception.Message)"
    }
}
Add-Check 'schemas.parse' ($schemaParseFailures.Count -eq 0) `
    (Format-ResultDetail $schemaParseFailures '两个 Schema 快照均可解析')

$structures = [ordered]@{}
foreach ($dbId in @('formula_1', 'student_club')) {
    $expected = $expectedSchemas[$dbId]
    $snapshot = $schemaSnapshots[$dbId]
    $failures = @()
    $structure = $null

    if ($null -eq $snapshot) {
        $failures += '快照未解析'
    } else {
        $structure = Get-SnapshotStructure $snapshot
        $structures[$dbId] = $structure
        foreach ($propertyName in @(
                'target_id',
                'db_id',
                'catalog_id',
                'data_revision',
                'engine_version',
                'artifact_policy',
                'schema_hash',
                'table_count',
                'column_count',
                'foreign_key_count',
                'described_field_count',
                'fields_with_examples',
                'example_value_count')) {
            if ([string]$structure[$propertyName] -ne [string]$expected[$propertyName]) {
                $failures += "$propertyName 不匹配（expected=$($expected[$propertyName]), actual=$($structure[$propertyName])）"
            }
        }
        if ($structure.schema_db_id -ne $dbId) {
            $failures += "schema.db_id=$($structure.schema_db_id)，期望 $dbId"
        }
        if (-not (Test-SetEqual `
                    (Get-StringArray $expected.tables) `
                    (Get-StringArray $structure.table_names))) {
            $failures += '表集合与锁定值不一致'
        }
        if ($structure.schema_hash -notmatch '^[0-9a-f]{64}$') {
            $failures += 'schema_hash 不是 64 位小写十六进制'
        }

        $precheckTargets = @()
        if ($null -ne $precheck) {
            $precheckTargets = @($precheck.targets | Where-Object { $_.db_id -eq $dbId })
        }
        if ($precheckTargets.Count -ne 1) {
            $failures += "precheck 中 $dbId 目标数量为 $($precheckTargets.Count)，期望 1"
        } else {
            $precheckTarget = $precheckTargets[0]
            if ([string]$precheckTarget.target_id -ne [string]$expected.target_id) {
                $failures += 'precheck target_id 不匹配'
            }
            if (([string]$precheckTarget.schema_hash) -ne [string]$structure.schema_hash) {
                $failures += 'precheck schema_hash 与快照不一致'
            }
            foreach ($countProperty in @(
                    'table_count',
                    'column_count',
                    'foreign_key_count',
                    'described_field_count',
                    'fields_with_examples',
                    'example_value_count')) {
                if ([int]$precheckTarget.$countProperty -ne [int]$structure[$countProperty]) {
                    $failures += "precheck $countProperty 与快照不一致"
                }
            }
            if ([string]$precheckTarget.snapshot_file -ne "$dbId.snapshot.json") {
                $failures += 'precheck snapshot_file 不匹配'
            }
            if ([int64]$precheckTarget.snapshot_size_bytes -ne [int64]$expected.snapshot_size_bytes) {
                $failures += 'precheck snapshot_size_bytes 不匹配'
            }
            if (([string]$precheckTarget.snapshot_sha256).ToUpperInvariant() -ne
                    [string]$expected.snapshot_sha256) {
                $failures += 'precheck snapshot_sha256 不匹配'
            }
            if (-not (Test-SetEqual `
                        (Get-StringArray $precheckTarget.table_names) `
                        (Get-StringArray $structure.table_names))) {
                $failures += 'precheck table_names 与快照不一致'
            }
        }
    }

    if ($null -eq $structure) {
        $structures[$dbId] = [ordered]@{ schema_hash = ''; table_names = @() }
    }
    Add-Check "schemas.$dbId" ($failures.Count -eq 0) `
        (Format-ResultDetail $failures "$dbId 结构、计数、schema hash 和表集合全部匹配")
}

$crossTargetFailures = @()
if ($structures.Contains('formula_1') -and $structures.Contains('student_club')) {
    $formula1Structure = $structures['formula_1']
    $studentClubStructure = $structures['student_club']
    if ([string]$formula1Structure.schema_hash -eq [string]$studentClubStructure.schema_hash) {
        $crossTargetFailures += '两个目标 schema hash 相同'
    }
    $overlap = @($formula1Structure.table_names |
            Where-Object { $studentClubStructure.table_names -ccontains $_ })
    if ($overlap.Count -ne 0) {
        $crossTargetFailures += "两个目标存在交集表：$($overlap -join ', ')"
    }
} else {
    $crossTargetFailures += '缺少一个或两个目标的 Schema 结构'
}
Add-Check 'schemas.cross_target' ($crossTargetFailures.Count -eq 0) `
    (Format-ResultDetail $crossTargetFailures '两个目标 schema hash 不同、表集合不相交')

$toolSchema = $null
$toolSchemaParseError = ''
try {
    $toolSchema = Read-JsonFile 'eval/datasets/bird/exports/bird-four-tools.schema.json'
} catch {
    $toolSchemaParseError = $_.Exception.Message
}

$toolFailures = @()
$toolNames = @()
if ($null -eq $toolSchema) {
    $toolFailures += "无法解析四工具 Schema：$toolSchemaParseError"
} else {
    $toolNames = @($toolSchema.tools | ForEach-Object { [string]$_.name })
    if ([int]$toolSchema.tool_count -ne 4) {
        $toolFailures += "tool_count=$($toolSchema.tool_count)，期望 4"
    }
    if (-not (Test-SetEqual `
                (Get-StringArray @('describeTables', 'executeSql', 'listTables', 'validateSql')) `
                (Get-StringArray $toolNames))) {
        $toolFailures += '工具名称不是四个固定工具'
    }
    $allowedPropertiesByTool = @{
        'describeTables' = @('tableNames')
        'executeSql' = @('sql')
        'listTables' = @()
        'validateSql' = @('sql')
    }
    foreach ($tool in $toolSchema.tools) {
        $allowedProperties = $allowedPropertiesByTool[[string]$tool.name]
        if ($null -eq $allowedProperties) {
            $allowedProperties = @('__unknown__')
        }
        $actualProperties = @($tool.input_schema.properties.PSObject.Properties.Name)
        if (-not (Test-SetEqual `
                    (Get-StringArray $allowedProperties) `
                    (Get-StringArray $actualProperties))) {
            $toolFailures += "$($tool.name) 参数集合不符合固定契约"
        }
        if ($tool.input_schema.additionalProperties -ne $false) {
            $toolFailures += "$($tool.name) 未禁止 additionalProperties"
        }
    }

    $toolRawText = Get-Content -LiteralPath (
        Join-Path $RepoRoot 'eval/datasets/bird/exports/bird-four-tools.schema.json'
    ) -Raw -Encoding utf8
    foreach ($forbiddenName in @('userId', 'targetId', 'dbId', 'password', 'jdbcUrl')) {
        if ($toolRawText.IndexOf($forbiddenName, [StringComparison]::OrdinalIgnoreCase) -ge 0) {
            $toolFailures += "四工具 Schema 含禁止参数名 $forbiddenName"
        }
    }
}
Add-Check 'tool_schema.contract' ($toolFailures.Count -eq 0) `
    (Format-ResultDetail $toolFailures '四工具名称、参数集合和 additionalProperties 契约全部匹配')

$toolsSummary = [ordered]@{
    tool_count = $(if ($null -ne $toolSchema) { [int]$toolSchema.tool_count } else { 0 })
    names = @($toolNames | Sort-Object)
}

$targetMap = $null
$targetMapParseError = ''
try {
    $targetMap = Read-JsonFile 'eval/datasets/bird/exports/subset-20.target-map.json'
} catch {
    $targetMapParseError = $_.Exception.Message
}

$targetMapFailures = @()
$mapRows = @()
if ($null -eq $targetMap) {
    $targetMapFailures += "无法解析目标映射：$targetMapParseError"
} else {
    $mapRows = @($targetMap.rows)
    if ([int]$targetMap.row_count -ne 20) {
        $targetMapFailures += "row_count=$($targetMap.row_count)，期望 20"
    }
    if ($mapRows.Count -ne 20) {
        $targetMapFailures += "rows 数量为 $($mapRows.Count)，期望 20"
    }
    if ([int]$targetMap.counts_by_db.formula_1 -ne 10 -or
            [int]$targetMap.counts_by_db.student_club -ne 10) {
        $targetMapFailures += '目标映射两库配额不是 10+10'
    }
    if (([string]$targetMap.subset_sha256).ToUpperInvariant() -ne
            [string]$expectedInputs['eval/datasets/bird/subset-20.jsonl'].sha256) {
        $targetMapFailures += '目标映射 subset_sha256 与锁定子集不一致'
    }
    if ([int]$targetMap.subset_size_bytes -ne 13979) {
        $targetMapFailures += '目标映射 subset_size_bytes 不是 13,979'
    }

    $allowedMapFields = @('ordinal', 'question_id', 'db_id', 'target_id', 'difficulty', 'evidence_present')
    $ordinals = @()
    foreach ($row in $mapRows) {
        $extraFields = @($row.PSObject.Properties.Name |
                Where-Object { $allowedMapFields -notcontains $_ })
        if ($extraFields.Count -ne 0) {
            $targetMapFailures += "question_id=$($row.question_id) 含额外字段：$($extraFields -join ', ')"
        }
        foreach ($forbiddenField in @('question', 'evidence', 'sql', 'gold_sql', 'reference_sql', 'answer')) {
            if ($row.PSObject.Properties.Name -contains $forbiddenField) {
                $targetMapFailures += "question_id=$($row.question_id) 含禁止字段 $forbiddenField"
            }
        }
        $ordinals += [int]$row.ordinal
        $expectedTargetId = if ($row.db_id -eq 'formula_1') {
            'bird-mini-dev/formula_1'
        } elseif ($row.db_id -eq 'student_club') {
            'bird-mini-dev/student_club'
        } else {
            ''
        }
        if ([string]$row.target_id -ne $expectedTargetId) {
            $targetMapFailures += "question_id=$($row.question_id) 的 target_id 与 db_id 不匹配"
        }
        if ([string]$row.difficulty -notin @('simple', 'moderate', 'challenging')) {
            $targetMapFailures += "question_id=$($row.question_id) 的 difficulty 非法"
        }

        $matchingSubsetRows = @($subsetRows | Where-Object {
                [int]$_.question_id -eq [int]$row.question_id
            })
        if ($matchingSubsetRows.Count -ne 1) {
            $targetMapFailures += "question_id=$($row.question_id) 在子集中匹配数为 $($matchingSubsetRows.Count)"
        } else {
            $subsetRow = $matchingSubsetRows[0]
            foreach ($fieldName in @('db_id', 'target_id', 'difficulty', 'evidence_present')) {
                if ([string]$row.$fieldName -ne [string]$subsetRow.$fieldName) {
                    $targetMapFailures += "question_id=$($row.question_id) 的 $fieldName 与子集不一致"
                }
            }
        }
    }
    if (-not (Test-SetEqual `
                (Get-StringArray (1..20)) `
                (Get-StringArray $ordinals))) {
        $targetMapFailures += 'ordinal 不是 1..20 的唯一连续值'
    }
    $mapQuestionIds = @($mapRows | ForEach-Object { [int]$_.question_id })
    if (@($mapQuestionIds | Sort-Object -Unique).Count -ne 20) {
        $targetMapFailures += '目标映射 question_id 不是 20 个唯一值'
    }
}
Add-Check 'target_map.mapping' ($targetMapFailures.Count -eq 0) `
    (Format-ResultDetail $targetMapFailures '20 题安全路由映射完整，字段最小化，两库各 10 题，无题目/evidence/gold')

$artifactText = [ordered]@{}
foreach ($relativePath in $expectedMachineArtifacts.Keys) {
    $artifactText[$relativePath] = Get-Content -LiteralPath (
        Join-Path $RepoRoot $relativePath
    ) -Raw -Encoding utf8
}
$questionHits = 0
$evidenceHits = 0
foreach ($row in $subsetRows) {
    $questionText = [string]$row.question
    $evidenceText = [string]$row.evidence
    foreach ($relativePath in $expectedMachineArtifacts.Keys) {
        $content = [string]$artifactText[$relativePath]
        if (-not [string]::IsNullOrWhiteSpace($questionText) -and
                $content.IndexOf($questionText, [StringComparison]::Ordinal) -ge 0) {
            $questionHits++
        }
        if (-not [string]::IsNullOrWhiteSpace($evidenceText) -and
                $content.IndexOf($evidenceText, [StringComparison]::Ordinal) -ge 0) {
            $evidenceHits++
        }
    }
}
$leakCheckPassed = ($subsetRows.Count -eq 20) -and
    ($questionHits -eq 0) -and
    ($evidenceHits -eq 0)
Add-Check 'no_question_or_evidence_leak' $leakCheckPassed `
    "扫描 5 个机器产物；20 道题面命中 $questionHits，$evidenceCount 条 evidence 命中 $evidenceHits"

$sensitiveFiles = @()
foreach ($relativePath in $expectedMachineArtifacts.Keys) {
    $sensitiveFiles += $relativePath
}
foreach ($relativePath in $expectedHumanDocuments.Keys) {
    $sensitiveFiles += $relativePath
}
$sensitivePatterns = @(
    'jdbc:mysql',
    'BIRD_EVAL_',
    'bird_ro',
    '127\.0\.0\.1',
    '13307',
    '13308',
    'password',
    'passwd',
    'pwd=',
    'PRIVATE KEY')
$sensitiveHits = @()
foreach ($relativePath in $sensitiveFiles) {
    try {
        $content = Get-Content -LiteralPath (
            Join-Path $RepoRoot $relativePath
        ) -Raw -Encoding utf8
        foreach ($pattern in $sensitivePatterns) {
            if ($content -match $pattern) {
                $sensitiveHits += $relativePath
                break
            }
        }
    } catch {
        $sensitiveHits += "$relativePath(读取失败)"
    }
}
$sensitiveHits = @($sensitiveHits | Sort-Object -Unique)
Add-Check 'sensitive_scan' ($sensitiveHits.Count -eq 0) `
    (Format-ResultDetail @($sensitiveHits | ForEach-Object { "命中：$_" }) `
        "扫描 $($sensitiveFiles.Count) 个文件，连接、账号、密码和评测环境变量模式命中 0")

$tamperResult = [ordered]@{
    status = 'SKIPPED'
    detail = '未执行（内部子运行）'
}
if (-not $SkipTamperTest) {
    try {
        $tamperResult = Invoke-TamperTest `
            -RepositoryRoot $RepoRoot `
            -MainScriptPath $PSCommandPath
    } catch {
        $tamperResult = [ordered]@{
            status = 'FAIL'
            detail = "篡改测试异常：$($_.Exception.Message)"
            tampered_file = 'eval/datasets/bird/exports/precheck.json'
            method = 'append-one-space-byte'
            child_exit_code = -1
            child_status = 'ERROR'
            failing_check = ''
            cleanup_ok = $false
        }
    }
    Add-Check 'tamper_detection' ($tamperResult.status -eq 'PASS') $tamperResult.detail
}

$checks = @($script:checks)
$passedChecks = @($checks | Where-Object { $_.status -eq 'PASS' }).Count
$failedChecks = @($checks | Where-Object { $_.status -eq 'FAIL' }).Count
$overallOk = ($failedChecks -eq 0)

$result = [ordered]@{
    artifact_schema_version = 's2-bird-install-check-v1'
    verification_scope = 'offline-package-integrity-and-mapping; no database, ssh, docker, llm, or gold sql'
    status = $(if ($overallOk) { 'PASS' } else { 'FAIL' })
    ok = $overallOk
    summary = [ordered]@{
        checks_total = $checks.Count
        checks_passed = $passedChecks
        checks_failed = $failedChecks
        checks_skipped = 0
    }
    inputs = @($inputs)
    machine_artifacts = @($machineArtifacts)
    human_documents = @($humanDocuments)
    structures = $structures
    subset = $subsetSummary
    tools = $toolsSummary
    precheck = $precheckSummary
    tamper_test = $tamperResult
    checks = $checks
    notes = @(
        '本校验只验证离线交付包的字节完整性、结构、映射和安全字段；不证明数据库运行状态、BIRD 执行准确率或官方 EX。',
        'manifest.json 与三份人读文档已在 Step 8.7c 收口；本校验仍只验证离线交付包的字节完整性、结构、映射和安全字段。',
        'S2 已于 2026-11-29 由用户正式验收结案；本校验通过只覆盖离线交付包，不证明 BIRD 执行准确率或官方 EX。',
        '未连接 SSH/MySQL、未操作 Docker、未调用 LLM、未运行 BIRD 题目、未执行 gold SQL。'
    )
}

$outputDirectory = Split-Path -Parent $OutputPath
if (-not (Test-Path -LiteralPath $outputDirectory -PathType Container)) {
    New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
}

$json = $result | ConvertTo-Json -Depth 20
[System.IO.File]::WriteAllText(
    $OutputPath,
    $json + "`n",
    (New-Object System.Text.UTF8Encoding($false)))

Write-Host "S2 install check: $($result.status) ($passedChecks/$($checks.Count) checks passed)"
Write-Host "Output: $OutputPath"
if (-not $overallOk) {
    exit 1
}
