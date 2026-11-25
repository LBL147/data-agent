<#
.SYNOPSIS
  从 agentx_trace 只读导出一次运行包的归一化 trace。

.DESCRIPTION
  读取 RunRecord 与 preflight.json，要求 trace 保存健康检查已通过；
  按 conversation_id 查询 agentx_trace，写出 trace.jsonl、tool-events.jsonl
  和 trace-export.json。不保存原始 input_data/output_data，只保存引用与哈希。
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$RunDir,
    [string]$OutputDir = '',
    [string]$PreflightFile = '',
    [string]$JavaHome = $env:JAVA_HOME,
    [int]$TimeoutSec = 20
)

$ErrorActionPreference = 'Stop'
$scriptDir = $PSScriptRoot
$repoRoot = (Resolve-Path (Join-Path $scriptDir '..\..')).Path
$resolvedRunDir = (Resolve-Path -LiteralPath $RunDir).Path
$resolvedOutputDir = if ([string]::IsNullOrWhiteSpace($OutputDir)) {
    Join-Path $resolvedRunDir 'trace-export'
} elseif ([System.IO.Path]::IsPathRooted($OutputDir)) {
    [System.IO.Path]::GetFullPath($OutputDir)
} else {
    [System.IO.Path]::GetFullPath((Join-Path (Get-Location).Path $OutputDir))
}
New-Item -ItemType Directory -Path $resolvedOutputDir -Force | Out-Null

$recordPath = Join-Path $resolvedRunDir 'run-record.json'
$preflightPath = if ([string]::IsNullOrWhiteSpace($PreflightFile)) {
    Join-Path $resolvedRunDir 'preflight.json'
} else {
    (Resolve-Path -LiteralPath $PreflightFile).Path
}
$tracePath = Join-Path $resolvedOutputDir 'trace.jsonl'
$toolEventsPath = Join-Path $resolvedOutputDir 'tool-events.jsonl'
$summaryPath = Join-Path $resolvedOutputDir 'trace-export.json'
$toolSchemaPath = Join-Path $repoRoot 'eval\schemas\tool-event.schema.json'
$traceTempPath = Join-Path $resolvedOutputDir ".trace.$PID.tmp"
$toolTempPath = Join-Path $resolvedOutputDir ".tool-events.$PID.tmp"

$status = 'BLOCKED'
$reason = ''
$runId = $null
$attemptId = $null
$conversationId = $null
$sessionId = $null
$preflightStatus = $null
$preflightHealth = $null
$saveHealthOk = $false
$queryOk = $false
$schemaOk = $false
$traceWritten = $false
$traceSpans = @()
$toolEvents = @()

function Add-Reason {
    param([string]$Message)
    if ([string]::IsNullOrWhiteSpace($script:reason)) {
        $script:reason = $Message
    }
}

function ConvertFrom-Base64OrNull {
    param([string]$Value)
    if ($Value -eq '~' -or [string]::IsNullOrWhiteSpace($Value)) {
        return $null
    }
    return [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String($Value))
}

function Get-DbConfig {
    $yamlPath = Join-Path $repoRoot 'src\main\resources\application.yml'
    $lines = Get-Content -LiteralPath $yamlPath
    $url = (($lines | Where-Object { $_ -match '^\s{4}url:\s*jdbc:mysql' } | Select-Object -First 1) -replace '^\s{4}url:\s*', '').Trim()
    $user = (($lines | Where-Object { $_ -match '^\s{4}username:' } | Select-Object -First 1) -replace '^\s{4}username:\s*', '').Trim()
    $pass = (($lines | Where-Object { $_ -match '^\s{4}password:' } | Select-Object -First 1) -replace '^\s{4}password:\s*', '').Trim()
    if (-not $url -or -not $user -or -not $pass) {
        throw '无法从 application.yml 读取数据源连接信息。'
    }
    return [pscustomobject]@{
        Url      = $url
        User     = $user
        Password = $pass.Trim("'").Trim('"')
    }
}

function Find-MySqlDriver {
    $candidates = @(
        'C:\maven\repository\com\mysql\mysql-connector-j\8.0.33\mysql-connector-j-8.0.33.jar',
        (Join-Path $env:USERPROFILE '.m2\repository\com\mysql\mysql-connector-j\8.0.33\mysql-connector-j-8.0.33.jar')
    )
    foreach ($candidate in $candidates) {
        if (Test-Path -LiteralPath $candidate) { return $candidate }
    }
    $found = Get-ChildItem 'C:\maven\repository\com\mysql\mysql-connector-j' -Recurse -Filter 'mysql-connector-j-*.jar' -ErrorAction SilentlyContinue |
        Sort-Object Name | Select-Object -Last 1
    if ($found) { return $found.FullName }
    throw '未找到 mysql-connector-j JAR。'
}

function Get-JShellPath {
    param([string]$JdkHome)
    if (-not [string]::IsNullOrWhiteSpace($JdkHome)) {
        $candidate = Join-Path $JdkHome 'bin\jshell.exe'
        if (Test-Path -LiteralPath $candidate) { return $candidate }
    }
    $command = Get-Command jshell.exe -ErrorAction SilentlyContinue
    if ($command) { return $command.Source }
    throw '未找到 jshell.exe；请设置 -JavaHome 指向 JDK 21。'
}

function Assert-Jdk21 {
    param([string]$JdkHome)
    if ([string]::IsNullOrWhiteSpace($JdkHome)) {
        $javaCommand = Get-Command java.exe -ErrorAction SilentlyContinue
        if (-not $javaCommand) { throw '未找到 java.exe；请设置 -JavaHome 指向 JDK 21。' }
        $JdkHome = Split-Path (Split-Path $javaCommand.Source -Parent) -Parent
    }
    $version = (& (Join-Path $JdkHome 'bin\java.exe') -version 2>&1 | Out-String)
    if ($version -notmatch 'version "21\.') {
        throw "当前 Java 不是 JDK 21：$version"
    }
    return $JdkHome
}

function Write-JsonLines {
    param([string]$Path, $Items)
    $lines = @()
    foreach ($item in @($Items)) {
        $lines += ($item | ConvertTo-Json -Depth 30 -Compress)
    }
    Set-Content -LiteralPath $Path -Value ($lines -join "`n") -Encoding utf8
}

function Test-ToolEventSchema {
    param([string]$Path)
    $python = Get-Command python.exe -ErrorAction SilentlyContinue
    if (-not $python) {
        $python = Get-Command python -ErrorAction SilentlyContinue
    }
    if (-not $python) {
        return @('python.exe not found; cannot validate ToolEvent schema')
    }
    $py = @'
import json, sys
from pathlib import Path
from jsonschema import Draft202012Validator
path = Path(sys.argv[1])
schema = json.loads(Path(sys.argv[2]).read_text(encoding="utf-8"))
validator = Draft202012Validator(schema)
errors = []
for line_no, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
    if not line.strip():
        continue
    try:
        validator.validate(json.loads(line))
    except Exception as exc:
        errors.append(f"line {line_no}: {type(exc).__name__}: {exc}")
print(json.dumps(errors, ensure_ascii=False))
'@
    $output = $py | & $python.Source - $Path $toolSchemaPath 2>&1
    $jsonLine = @($output | Where-Object { ([string]$_).TrimStart().StartsWith('[') } | Select-Object -Last 1)
    if ($jsonLine.Count -eq 0) {
        return @("schema validator failed: $($output -join ' ')")
    }
    try {
        return @($jsonLine[0] | ConvertFrom-Json)
    } catch {
        return @("schema validator output parse failed: $($jsonLine[0])")
    }
}

try {
    if (-not (Test-Path -LiteralPath $recordPath)) {
        throw "找不到 RunRecord：$recordPath"
    }
    $record = Get-Content -Raw -LiteralPath $recordPath | ConvertFrom-Json -Depth 30
    $runId = [string]$record.run_id
    $attemptId = [string]$record.attempt_id
    $conversationId = [string]$record.session.conversation_id
    if ([string]::IsNullOrWhiteSpace($runId) -or
        [string]::IsNullOrWhiteSpace($attemptId) -or
        [string]::IsNullOrWhiteSpace($conversationId)) {
        throw 'RunRecord 缺少 run_id、attempt_id 或 conversation_id。'
    }
    $rawSessionId = $record.session.session_id
    $sessionId = if ($null -ne $rawSessionId -and [string]$rawSessionId -match '^\d+$') {
        [long]$rawSessionId
    } else {
        $null
    }

    if (-not (Test-Path -LiteralPath $preflightPath)) {
        throw "找不到保存健康证据：$preflightPath"
    }
    $preflight = Get-Content -Raw -LiteralPath $preflightPath | ConvertFrom-Json -Depth 30
    $preflightStatus = [string]$preflight.status
    $preflightHealth = $preflight.trace_health
    $saveHealthOk = ($preflightStatus -eq 'PASS') -and
        ($preflight.checks.trace_health_http_200 -eq $true) -and
        ($preflight.checks.trace_health_body_contract -eq $true) -and
        ($preflight.checks.trace_probe_up -eq $true) -and
        ($preflight.checks.trace_write_probe_pass -eq $true) -and
        ($preflight.checks.trace_rollback_verified -eq $true) -and
        ($preflightHealth.http_status -eq 200) -and
        ($preflightHealth.body_code -eq 200) -and
        ($preflightHealth.success -eq $true) -and
        ([string]$preflightHealth.status -eq 'UP') -and
        ([string]$preflightHealth.write_probe -eq 'PASS') -and
        ($preflightHealth.rollback_verified -eq $true)
    if (-not $saveHealthOk) {
        throw "保存故障检查未通过：preflight=$preflightStatus。"
    }

    $javaHomeResolved = Assert-Jdk21 $JavaHome
    $jShellPath = Get-JShellPath $javaHomeResolved
    $mysqlDriver = Find-MySqlDriver
    $db = Get-DbConfig
    $env:EXPORT_DB_URL = $db.Url
    $env:EXPORT_DB_USER = $db.User
    $env:EXPORT_DB_PASS = $db.Password
    $env:EXPORT_CONV_ID = $conversationId

    $traceScript = @"
import java.sql.*;
import java.security.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
String b64(String s) { return s == null ? "~" : Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
String sha(String s) throws Exception { return s == null ? "" : HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))); }
try (var c = DriverManager.getConnection(System.getenv("EXPORT_DB_URL"), System.getenv("EXPORT_DB_USER"), System.getenv("EXPORT_DB_PASS"));
     var ps = c.prepareStatement("SELECT id, span_type, tool_name, tool_call_id, success, duration_ms, round, created_at, input_data, output_data, error_message FROM agentx_trace WHERE conversation_id=? ORDER BY created_at, round, id")) {
  ps.setString(1, System.getenv("EXPORT_CONV_ID"));
  ps.setQueryTimeout($TimeoutSec);
  try (var rs = ps.executeQuery()) {
    while (rs.next()) {
      var ts = rs.getTimestamp("created_at");
      System.out.println("EVAL_EXPORT_TRACE|" + rs.getLong("id") + "|" + rs.getString("span_type") + "|"
        + b64(rs.getString("tool_name")) + "|" + b64(rs.getString("tool_call_id")) + "|"
        + rs.getInt("success") + "|" + rs.getLong("duration_ms") + "|" + rs.getInt("round") + "|"
        + (ts == null ? "" : ts.toInstant().toString()) + "|" + sha(rs.getString("input_data")) + "|"
        + sha(rs.getString("output_data")) + "|" + b64(rs.getString("error_message")));
    }
  }
  System.out.println("EVAL_EXPORT_TRACE_DONE");
} catch (Exception e) {
  var message = String.valueOf(e.getMessage());
  var dbUrl = System.getenv("EXPORT_DB_URL");
  var dbPass = System.getenv("EXPORT_DB_PASS");
  if (dbUrl != null && !dbUrl.isEmpty()) message = message.replace(dbUrl, "<db-url>");
  if (dbPass != null && !dbPass.isEmpty()) message = message.replace(dbPass, "<redacted>");
  System.out.println("EVAL_EXPORT_TRACE_ERROR|" + e.getClass().getSimpleName() + "|" + b64(message));
}
/exit
"@
    try {
        $output = $traceScript | & $jShellPath --class-path $mysqlDriver 2>&1
    } finally {
        Remove-Item Env:EXPORT_DB_URL -ErrorAction SilentlyContinue
        Remove-Item Env:EXPORT_DB_USER -ErrorAction SilentlyContinue
        Remove-Item Env:EXPORT_DB_PASS -ErrorAction SilentlyContinue
        Remove-Item Env:EXPORT_CONV_ID -ErrorAction SilentlyContinue
    }

    $rows = @()
    $queryError = $null
    foreach ($line in (($output -join "`n") -split "`r?`n")) {
        if ($line -match 'EVAL_EXPORT_TRACE_ERROR\|([^|]+)\|([A-Za-z0-9+/=]+)$') {
            $queryError = "$($Matches[1]): $(ConvertFrom-Base64OrNull $Matches[2])"
            continue
        }
        if ($line -match 'EVAL_EXPORT_TRACE\|(.+)$') {
            $parts = $Matches[1] -split '\|', 11
            if ($parts.Count -eq 11) {
                $rows += [pscustomobject]@{
                    trace_id     = [long]$parts[0]
                    span_type    = [string]$parts[1]
                    tool_name    = ConvertFrom-Base64OrNull $parts[2]
                    tool_call_id = ConvertFrom-Base64OrNull $parts[3]
                    success      = [int]$parts[4]
                    duration_ms  = [long]$parts[5]
                    round        = [int]$parts[6]
                    created_at   = [string]$parts[7]
                    input_sha256 = [string]$parts[8]
                    output_sha256 = [string]$parts[9]
                    error_message = ConvertFrom-Base64OrNull $parts[10]
                }
            }
        }
    }
    if ($null -ne $queryError) {
        throw "agentx_trace 查询失败：$queryError"
    }
    $queryOk = (($output -join "`n") -match 'EVAL_EXPORT_TRACE_DONE')
    if (-not $queryOk) {
        throw "agentx_trace 查询未正常完成：$(@($output | Select-Object -Last 3) -join ' | ')"
    }
    if ($rows.Count -eq 0) {
        throw "conversationId=$conversationId 未查询到 trace span。"
    }

    $dbLlmCount = @($rows | Where-Object { $_.span_type -eq 'LLM' }).Count
    $dbToolCount = @($rows | Where-Object { $_.span_type -eq 'TOOL' }).Count
    $dbErrorCount = @($rows | Where-Object { $_.success -ne 1 }).Count
    $recordLlmCount = [int]$record.trace.llm_count
    $recordToolCount = [int]$record.trace.tool_count
    $recordErrorCount = [int]$record.trace.error_count
    if ($dbLlmCount -ne $recordLlmCount -or
        $dbToolCount -ne $recordToolCount -or
        $dbErrorCount -ne $recordErrorCount) {
        throw "导出计数与 RunRecord 不一致：DB LLM=$dbLlmCount TOOL=$dbToolCount errors=$dbErrorCount；" +
            "Record LLM=$recordLlmCount TOOL=$recordToolCount errors=$recordErrorCount。"
    }

    foreach ($row in $rows) {
        $inputRef = "agentx_trace:$($row.trace_id).input_data"
        $outputRef = "agentx_trace:$($row.trace_id).output_data"
        $traceSpan = [ordered]@{
            schema_version  = 's1.trace-span.v1'
            run_id          = $runId
            attempt_id      = $attemptId
            trace_id        = $row.trace_id
            conversation_id = $conversationId
            session_id      = $sessionId
            span_type       = $row.span_type
            tool_name       = $row.tool_name
            tool_call_id    = $row.tool_call_id
            success         = ($row.success -eq 1)
            duration_ms     = $row.duration_ms
            round           = $row.round
            created_at      = $row.created_at
            input_ref       = $inputRef
            output_ref      = $outputRef
        }
        if (-not [string]::IsNullOrWhiteSpace($row.input_sha256)) {
            $traceSpan.input_sha256 = $row.input_sha256
        }
        if (-not [string]::IsNullOrWhiteSpace($row.output_sha256)) {
            $traceSpan.output_sha256 = $row.output_sha256
        }
        if ($null -ne $row.error_message) {
            $traceSpan.error_message = $row.error_message
        }
        $traceSpans += $traceSpan

        if ($row.span_type -eq 'TOOL') {
            $toolEvent = [ordered]@{
                schema_version  = 's1.tool-event.v1'
                run_id          = $runId
                attempt_id      = $attemptId
                trace_id        = $row.trace_id
                conversation_id = $conversationId
                session_id      = $sessionId
                round           = $row.round
                span_type       = 'TOOL'
                tool_name       = $row.tool_name
                tool_call_id    = $row.tool_call_id
                success         = ($row.success -eq 1)
                duration_ms     = $row.duration_ms
                created_at      = $row.created_at
                input_ref       = $inputRef
                output_ref      = $outputRef
                source          = 'agentx_trace'
            }
            if (-not [string]::IsNullOrWhiteSpace($row.input_sha256)) {
                $toolEvent.input_sha256 = $row.input_sha256
            }
            if (-not [string]::IsNullOrWhiteSpace($row.output_sha256)) {
                $toolEvent.output_sha256 = $row.output_sha256
            }
            if ($null -ne $row.error_message) {
                $toolEvent.error_message = $row.error_message
            }
            $toolEvents += $toolEvent
        }
    }

    Write-JsonLines $traceTempPath $traceSpans
    Write-JsonLines $toolTempPath $toolEvents
    $schemaErrors = @(Test-ToolEventSchema $toolTempPath)
    if ($schemaErrors.Count -gt 0) {
        throw "ToolEvent Schema 校验失败：$($schemaErrors -join ' | ')"
    }
    $schemaOk = $true

    [System.IO.File]::Move($traceTempPath, $tracePath, $true)
    [System.IO.File]::Move($toolTempPath, $toolEventsPath, $true)
    $traceWritten = $true
    $status = 'PASS'
} catch {
    Add-Reason $_.Exception.Message
    if ($status -ne 'PASS') {
        $status = 'BLOCKED'
    }
} finally {
    if (Test-Path -LiteralPath $traceTempPath) {
        Remove-Item -LiteralPath $traceTempPath -Force -ErrorAction SilentlyContinue
    }
    if (Test-Path -LiteralPath $toolTempPath) {
        Remove-Item -LiteralPath $toolTempPath -Force -ErrorAction SilentlyContinue
    }
}

$traceSha256 = if ($traceWritten -and (Test-Path -LiteralPath $tracePath)) {
    (Get-FileHash -Algorithm SHA256 -LiteralPath $tracePath).Hash
} else {
    $null
}
$toolEventsSha256 = if ($traceWritten -and (Test-Path -LiteralPath $toolEventsPath)) {
    (Get-FileHash -Algorithm SHA256 -LiteralPath $toolEventsPath).Hash
} else {
    $null
}
$summary = [ordered]@{
    schema_version = 's1.trace-export.v1'
    status         = $status
    exported_at    = (Get-Date).ToString('o')
    run_id         = $runId
    attempt_id     = $attemptId
    conversation_id = $conversationId
    session_id     = $sessionId
    preflight_file = $preflightPath
    preflight_status = $preflightStatus
    save_health_ok = $saveHealthOk
    save_health    = $preflightHealth
    query_ok       = $queryOk
    schema_ok      = $schemaOk
    trace_count    = $traceSpans.Count
    llm_count      = @($traceSpans | Where-Object { $_.span_type -eq 'LLM' }).Count
    tool_count     = $toolEvents.Count
    error_count    = @($traceSpans | Where-Object { -not $_.success }).Count
    trace_file     = if ($traceWritten) { 'trace.jsonl' } else { $null }
    tool_events_file = if ($traceWritten) { 'tool-events.jsonl' } else { $null }
    trace_sha256   = $traceSha256
    tool_events_sha256 = $toolEventsSha256
    reason         = $reason
}
$summary | ConvertTo-Json -Depth 30 | Set-Content -LiteralPath $summaryPath -Encoding utf8

$summary | ConvertTo-Json -Depth 30
Write-Host "EXPORT_STATUS=$status"
Write-Host "EXPORT_SUMMARY=$summaryPath"
if ($traceWritten) {
    Write-Host "TRACE_FILE=$tracePath"
    Write-Host "TOOL_EVENTS=$toolEventsPath"
}

if ($status -eq 'PASS') {
    exit 0
}
exit 2
