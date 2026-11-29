[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$ExportDirectory
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$schemaPath = Join-Path $repoRoot 'eval\datasets\bird\schema\mysql.json'
$subsetPath = Join-Path $repoRoot 'eval\datasets\bird\subset-20.jsonl'

$requiredEnvironment = @(
    'BIRD_EVAL_DB_USER',
    'BIRD_EVAL_FORMULA1_JDBC_URL',
    'BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE',
    'BIRD_EVAL_STUDENT_CLUB_JDBC_URL',
    'BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE'
)

foreach ($name in $requiredEnvironment) {
    $value = [Environment]::GetEnvironmentVariable($name, 'Process')
    if ([string]::IsNullOrWhiteSpace($value)) {
        throw "缺少环境变量：$name"
    }
}

if ($env:BIRD_EVAL_DB_USER -ne 'bird_ro') {
    throw 'BIRD_EVAL_DB_USER 必须为 bird_ro'
}

if ($env:BIRD_EVAL_FORMULA1_JDBC_URL -notmatch '^jdbc:mysql://127\.0\.0\.1:13307/formula_1(?:\?.*)?$') {
    throw 'BIRD_EVAL_FORMULA1_JDBC_URL 必须指向 127.0.0.1:13307/formula_1'
}

if ($env:BIRD_EVAL_STUDENT_CLUB_JDBC_URL -notmatch '^jdbc:mysql://127\.0\.0\.1:13308/student_club(?:\?.*)?$') {
    throw 'BIRD_EVAL_STUDENT_CLUB_JDBC_URL 必须指向 127.0.0.1:13308/student_club'
}

foreach ($passwordPath in @(
        $env:BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE,
        $env:BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE
    )) {
    if (-not (Test-Path -LiteralPath $passwordPath -PathType Leaf)) {
        throw "只读密码文件不存在：$passwordPath"
    }
}

foreach ($requiredFile in @($schemaPath, $subsetPath)) {
    if (-not (Test-Path -LiteralPath $requiredFile -PathType Leaf)) {
        throw "锁定输入文件不存在：$requiredFile"
    }
}

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw '找不到 mvn；请先把 Apache Maven 加入 PATH'
}

if ([string]::IsNullOrWhiteSpace($env:JAVA_HOME)) {
    throw '请先设置 JAVA_HOME 指向 JDK 21'
}

$javaExecutable = Join-Path $env:JAVA_HOME 'bin\java.exe'
if (-not (Test-Path -LiteralPath $javaExecutable -PathType Leaf)) {
    throw "JAVA_HOME 下找不到 java.exe：$env:JAVA_HOME"
}

$javaVersion = (& $javaExecutable -version 2>&1 | Out-String)
if ($javaVersion -notmatch 'version "21\.') {
    throw "Step 8.6b2 需要 JDK 21；当前 JAVA_HOME=$env:JAVA_HOME"
}

if ([IO.Path]::IsPathRooted($ExportDirectory)) {
    $resolvedExportDirectory = [IO.Path]::GetFullPath($ExportDirectory)
} else {
    $resolvedExportDirectory = [IO.Path]::GetFullPath(
        (Join-Path $repoRoot $ExportDirectory))
}

$artifactNames = @(
    'formula_1.snapshot.json',
    'student_club.snapshot.json',
    'bird-four-tools.schema.json',
    'subset-20.target-map.json',
    'precheck.json'
)

foreach ($artifactName in $artifactNames) {
    if (Test-Path -LiteralPath (Join-Path $resolvedExportDirectory $artifactName) `
            -PathType Leaf) {
        throw "目标目录已有产物，拒绝覆盖：$artifactName"
    }
}

$env:BIRD_EVAL_EXPORT_DIR = $resolvedExportDirectory

Write-Host "Step 8.6b2 真实双目标导出预检"
Write-Host "输出目录：$resolvedExportDirectory"
Write-Host "前提：SSH 隧道和两个只读密码文件由调用方准备；本脚本不建立隧道、不打印密码。"

Push-Location $repoRoot
try {
    & mvn '-Dtest=BirdEvaluationArtifactBundleJdbcSmokeTest' 'test'
    if ($LASTEXITCODE -ne 0) {
        throw "Maven 测试失败，退出码：$LASTEXITCODE"
    }
} finally {
    Pop-Location
}
