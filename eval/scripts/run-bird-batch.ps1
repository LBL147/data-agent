[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)][ValidatePattern('^[a-zA-Z0-9][a-zA-Z0-9_-]*$')][string]$RunId,
    [string]$PilotAgentVerification,
    [string]$PilotBaselineVerification,
    [ValidateRange(0, 40)][int]$StopAfterNew = 0
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$environment = @{
    BIRD_EVAL_DB_USER = 'bird_ro'
    BIRD_EVAL_FORMULA1_JDBC_URL = 'jdbc:mysql://127.0.0.1:13307/formula_1?allowPublicKeyRetrieval=true&useSSL=false'
    BIRD_EVAL_STUDENT_CLUB_JDBC_URL = 'jdbc:mysql://127.0.0.1:13308/student_club?allowPublicKeyRetrieval=true&useSSL=false'
}
$saved = @{}
Push-Location $repoRoot
try {
    foreach ($name in @('JAVA_HOME','PATH') + @($environment.Keys)) {
        $saved[$name] = [Environment]::GetEnvironmentVariable($name)
    }
    if (Test-Path -LiteralPath 'C:\Program Files\Java\jdk-21\bin\java.exe') {
        $env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
    }
    $env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH
    foreach ($name in $environment.Keys) {
        if (![Environment]::GetEnvironmentVariable($name)) {
            [Environment]::SetEnvironmentVariable($name, $environment[$name])
        }
    }

    $batchArgs = @('-Dtest=BirdBatchIT', "-Dbird.batch.id=$RunId", "-Dbird.batch.stopAfterNew=$StopAfterNew")
    if ($PilotAgentVerification) { $batchArgs += "-Dbird.batch.pilot.agent=$PilotAgentVerification" }
    if ($PilotBaselineVerification) { $batchArgs += "-Dbird.batch.pilot.baseline=$PilotBaselineVerification" }
    & mvn.cmd @batchArgs test
    if ($LASTEXITCODE -ne 0) { throw 'BIRD batch stopped with an error. Check the run directory and Maven output.' }
} finally {
    foreach ($name in $saved.Keys) { [Environment]::SetEnvironmentVariable($name, $saved[$name]) }
    Pop-Location
}
