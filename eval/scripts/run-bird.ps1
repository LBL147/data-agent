[CmdletBinding(DefaultParameterSetName = 'Answer')]
param(
    [Parameter(Mandatory = $true, ParameterSetName = 'Answer')][int]$QuestionId,
    [Parameter(ParameterSetName = 'Answer')][ValidateSet('agent','baseline')][string]$Mode,
    [Parameter(ParameterSetName = 'Answer')][switch]$S9,
    [Parameter(ParameterSetName = 'Answer')][string]$ResumeFrom,
    [Parameter(Mandatory = $true, ParameterSetName = 'Verify')][string]$RunPath,
    [Parameter(ParameterSetName = 'Verify')][switch]$CheckCompleteRead,
    [Parameter(ParameterSetName = 'Verify')][switch]$CheckComparator,
    [string]$PasswordFile
)

$ErrorActionPreference = 'Stop'
if ($ResumeFrom -and !$S9) { throw 'Use -S9 with -ResumeFrom.' }
if ($S9 -and $Mode -eq 'baseline') { throw 'S9 uses agent mode.' }
if ($ResumeFrom) { $ResumeFrom = (Resolve-Path -LiteralPath $ResumeFrom).Path }
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$saved = @{}
Push-Location $repoRoot
try {
    foreach ($key in @('JAVA_HOME','PATH','BIRD_EVAL_TARGET_ID','BIRD_EVAL_JDBC_URL',
                        'BIRD_EVAL_DB_USER','BIRD_EVAL_DB_PASSWORD_FILE')) {
        $saved[$key] = [Environment]::GetEnvironmentVariable($key)
    }
    if (Test-Path -LiteralPath 'C:\Program Files\Java\jdk-21\bin\java.exe') {
        $env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
    }
    $env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH
    if ($PSCmdlet.ParameterSetName -eq 'Verify') {
        $run = (Get-Content -Raw -Encoding UTF8 -LiteralPath $RunPath | ConvertFrom-Json)
        $QuestionId = $run.question_id
    }
    $item = @(Get-Content -Encoding UTF8 'eval/datasets/bird/subset-20.jsonl' |
        ForEach-Object { $_ | ConvertFrom-Json } | Where-Object question_id -eq $QuestionId)
    if ($item.Count -ne 1) { throw "Expected one question with ID $QuestionId." }
    $db = $item[0].db_id
    switch ($db) {
        'student_club' { $prefix = 'BIRD_EVAL_STUDENT_CLUB'; $port = 13308 }
        'formula_1'    { $prefix = 'BIRD_EVAL_FORMULA1'; $port = 13307 }
        default { throw "Unknown BIRD target: $db" }
    }
    $targetId = $item[0].target_id
    $useSingle = $env:BIRD_EVAL_TARGET_ID -eq $targetId
    $url = [Environment]::GetEnvironmentVariable($prefix + '_JDBC_URL')
    if (!$url -and $useSingle) { $url = $env:BIRD_EVAL_JDBC_URL }
    if (!$url) { $url = "jdbc:mysql://127.0.0.1:$port/$($db)?allowPublicKeyRetrieval=true&useSSL=false" }
    if (!$PasswordFile) { $PasswordFile = [Environment]::GetEnvironmentVariable($prefix + '_DB_PASSWORD_FILE') }
    if (!$PasswordFile -and $useSingle) { $PasswordFile = $env:BIRD_EVAL_DB_PASSWORD_FILE }
    $env:BIRD_EVAL_TARGET_ID = $targetId
    $env:BIRD_EVAL_JDBC_URL = $url
    $env:BIRD_EVAL_DB_PASSWORD_FILE = $PasswordFile
    if (!$env:BIRD_EVAL_DB_USER) { $env:BIRD_EVAL_DB_USER = 'bird_ro' }

    if ($PSCmdlet.ParameterSetName -eq 'Verify') {
        $verifyArgs = @(
            '-Dtest=BirdVerifySqlIT'
            "-Dbird.run=$RunPath"
            "-Dbird.checkCompleteRead=$($CheckCompleteRead.IsPresent)"
            "-Dbird.checkComparator=$($CheckComparator.IsPresent)"
            'test'
        )
        if ($run.evaluation -eq 's9') { $verifyArgs = @('-Ps9-eval') + $verifyArgs }
        & mvn.cmd @verifyArgs
    } else {
        $answerArgs = @('-Dtest=BirdSingleQuestionIT', "-Dbird.question=$QuestionId")
        if ($Mode) { $answerArgs += "-Dbird.mode=$($Mode.ToLowerInvariant())" }
        if ($S9) { $answerArgs += @('-Ps9-eval', '-Dbird.s9=true') }
        if ($ResumeFrom) { $answerArgs += "-Dbird.resumeFrom=$ResumeFrom" }
        & mvn.cmd @answerArgs test
    }
    if ($LASTEXITCODE -ne 0) { throw "BIRD run failed. Check the run record and Maven output." }
} finally {
    foreach ($key in $saved.Keys) { [Environment]::SetEnvironmentVariable($key, $saved[$key]) }
    Pop-Location
}
