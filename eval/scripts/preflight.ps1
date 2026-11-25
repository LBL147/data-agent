<#
.SYNOPSIS
  S1 启动前预检：环境、admin 登录与 trace 写入健康检查。

.DESCRIPTION
  只读预检，不执行样本、不写业务数据、不执行 DDL。
  trace 健康接口非 200 或响应契约不满足时，整体返回 BLOCKED。
#>
[CmdletBinding()]
param(
    [string]$BaseUrl = 'http://127.0.0.1:8889',
    [string]$Username = 'admin',
    [string]$Password = $env:DODO_SMOKE_PASSWORD,
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$OutputPath = '',
    [int]$TimeoutSec = 20
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$BaseUrl = $BaseUrl.TrimEnd('/')
$jarPath = Join-Path $repoRoot 'target\dodo-agentx-0.0.1-SNAPSHOT.jar'
$script:reason = ''
$token = $null
$identity = $null
$traceHealth = $null

$checks = [ordered]@{
    jdk21                      = $false
    jar_present                = $false
    login_http_200             = $false
    login_body_code_200        = $false
    token_received             = $false
    admin_role                 = $false
    trace_health_http_200      = $false
    trace_health_body_contract = $false
    trace_probe_up             = $false
    trace_write_probe_pass     = $false
    trace_rollback_verified    = $false
}

function Add-Reason {
    param([string]$Message)
    if ([string]::IsNullOrWhiteSpace($script:reason)) {
        $script:reason = $Message
    }
}

try {
    if ([string]::IsNullOrWhiteSpace($Password)) {
        Add-Reason '缺少测试账号密码：请使用 -Password 或环境变量 DODO_SMOKE_PASSWORD。'
    }

    if (-not [string]::IsNullOrWhiteSpace($JavaHome)) {
        $javaExe = Join-Path $JavaHome 'bin\java.exe'
        if (Test-Path -LiteralPath $javaExe) {
            $javaVersionOutput = (& $javaExe -version 2>&1 | Out-String).Trim()
            $javaVersionMatch = [regex]::Match($javaVersionOutput, 'version "([^"]+)"')
            if ($javaVersionMatch.Success -and $javaVersionMatch.Groups[1].Value -match '^21\.') {
                $checks.jdk21 = $true
            } else {
                Add-Reason "JDK 版本不是 21：$javaVersionOutput"
            }
        } else {
            Add-Reason "找不到 Java 可执行文件：$javaExe"
        }
    } else {
        Add-Reason '缺少 JAVA_HOME 或 -JavaHome。'
    }

    if (Test-Path -LiteralPath $jarPath) {
        $checks.jar_present = $true
    } else {
        Add-Reason "找不到运行 JAR：$jarPath"
    }

    if (-not [string]::IsNullOrWhiteSpace($Password)) {
        try {
            $loginBody = @{ username = $Username; password = $Password } | ConvertTo-Json -Compress
            $loginResponse = Invoke-WebRequest -Uri "$BaseUrl/auth/login" -Method Post `
                -ContentType 'application/json' -Body $loginBody `
                -TimeoutSec $TimeoutSec -SkipHttpErrorCheck
            $loginStatus = [int]$loginResponse.StatusCode
            $checks.login_http_200 = ($loginStatus -eq 200)
            if (-not $checks.login_http_200) {
                Add-Reason "登录接口返回 HTTP $loginStatus。"
            }

            $loginJson = $null
            if (-not [string]::IsNullOrWhiteSpace([string]$loginResponse.Content)) {
                try {
                    $loginJson = $loginResponse.Content | ConvertFrom-Json -Depth 20
                } catch {
                    Add-Reason "登录响应不是合法 JSON：$($_.Exception.Message)"
                }
            }

            if ($null -ne $loginJson) {
                $loginBodyCode = if ($null -ne $loginJson.code) { [int]$loginJson.code } else { 0 }
                $checks.login_body_code_200 = ($loginBodyCode -eq 200)
                if (-not $checks.login_body_code_200) {
                    Add-Reason "登录业务码不是 200：$loginBodyCode"
                }

                $token = [string]$loginJson.data.token
                $checks.token_received = -not [string]::IsNullOrWhiteSpace($token)
                if (-not $checks.token_received) {
                    Add-Reason '登录成功响应中没有 token。'
                }

                if ($null -ne $loginJson.data) {
                    $rawUserId = $loginJson.data.id
                    $userId = if ($null -ne $rawUserId -and [string]$rawUserId -match '^\d+$') {
                        [long]$rawUserId
                    } else {
                        $rawUserId
                    }
                    $roleCodes = @($loginJson.data.roles | ForEach-Object { [string]$_.code })
                    $checks.admin_role = ($roleCodes -contains 'admin')
                    if (-not $checks.admin_role) {
                        Add-Reason '登录用户不具备 admin 角色。'
                    }
                    $identity = [ordered]@{
                        user_id    = $userId
                        username   = [string]$loginJson.data.username
                        data_scope = [string]$loginJson.data.dataScope
                        roles      = $roleCodes
                    }
                }
            }
        } catch {
            Add-Reason "登录请求失败：$($_.Exception.Message)"
        }
    }

    if ($checks.token_received) {
        try {
            $healthResponse = Invoke-WebRequest -Uri "$BaseUrl/api/eval/health/trace" -Method Get `
                -Headers @{ satoken = $token } -TimeoutSec $TimeoutSec -SkipHttpErrorCheck
            $healthStatus = [int]$healthResponse.StatusCode
            $healthCacheControl = @($healthResponse.Headers['Cache-Control']) -join ', '
            $checks.trace_health_http_200 = ($healthStatus -eq 200)
            if (-not $checks.trace_health_http_200) {
                Add-Reason "trace 健康检查返回 HTTP $healthStatus，判 BLOCKED。"
            }

            $healthJson = $null
            if (-not [string]::IsNullOrWhiteSpace([string]$healthResponse.Content)) {
                try {
                    $healthJson = $healthResponse.Content | ConvertFrom-Json -Depth 20
                } catch {
                    Add-Reason "trace 健康检查响应不是合法 JSON：$($_.Exception.Message)"
                }
            }

            if ($null -ne $healthJson) {
                $healthBodyCode = if ($null -ne $healthJson.code) { [int]$healthJson.code } else { 0 }
                $healthBodySuccess = ($healthJson.success -eq $true)
                $healthData = $healthJson.data
                $traceHealth = [ordered]@{
                    http_status       = $healthStatus
                    body_code         = $healthBodyCode
                    success           = $healthBodySuccess
                    status            = if ($null -ne $healthData) { [string]$healthData.status } else { '' }
                    write_probe       = if ($null -ne $healthData) { [string]$healthData.writeProbe } else { '' }
                    rollback_verified = if ($null -ne $healthData) { [bool]$healthData.rollbackVerified } else { $false }
                    latency_ms        = if ($null -ne $healthData) { [long]$healthData.latencyMs } else { 0 }
                    error_code        = if ($null -ne $healthData -and $null -ne $healthData.errorCode) { [string]$healthData.errorCode } else { $null }
                    cache_control     = $healthCacheControl
                }

                $checks.trace_health_body_contract = ($healthBodyCode -eq 200 -and $healthBodySuccess)
                $checks.trace_probe_up = ($traceHealth.status -eq 'UP')
                $checks.trace_write_probe_pass = ($traceHealth.write_probe -eq 'PASS')
                $checks.trace_rollback_verified = ($traceHealth.rollback_verified -eq $true)

                if (-not $checks.trace_health_body_contract) {
                    Add-Reason 'trace 健康检查 HTTP 200，但业务码或 success 字段不符合契约。'
                }
                if (-not $checks.trace_probe_up) {
                    Add-Reason "trace 健康检查状态不是 UP：$($traceHealth.status)"
                }
                if (-not $checks.trace_write_probe_pass) {
                    Add-Reason "trace 写入探针未通过：$($traceHealth.write_probe)"
                }
                if (-not $checks.trace_rollback_verified) {
                    Add-Reason 'trace 探针回滚未被验证。'
                }
            } else {
                Add-Reason 'trace 健康检查未返回可解析的 JSON。'
            }
        } catch {
            Add-Reason "trace 健康检查请求失败：$($_.Exception.Message)"
        }
    }
} catch {
    Add-Reason "预检异常：$($_.Exception.Message)"
} finally {
    if (-not [string]::IsNullOrWhiteSpace($token)) {
        try {
            Invoke-WebRequest -Uri "$BaseUrl/auth/logout" -Method Post `
                -Headers @{ satoken = $token } -TimeoutSec 5 -SkipHttpErrorCheck | Out-Null
        } catch {
            # 清理失败不改变已经确认的预检结论。
        }
    }
}

$failedChecks = @($checks.GetEnumerator() |
    Where-Object { -not $_.Value } |
    ForEach-Object { $_.Key })
$status = if ($failedChecks.Count -eq 0) { 'PASS' } else { 'BLOCKED' }
if ($failedChecks.Count -gt 0 -and [string]::IsNullOrWhiteSpace($script:reason)) {
    $script:reason = '以下预检项未通过：' + ($failedChecks -join ', ')
}

$result = [ordered]@{
    schema_version = 's1.preflight.v1'
    status         = $status
    checked_at     = (Get-Date).ToString('o')
    base_url       = $BaseUrl
    checks         = $checks
    failed_checks  = $failedChecks
    reason         = $script:reason
    identity       = $identity
    trace_health   = $traceHealth
}

if (-not [string]::IsNullOrWhiteSpace($OutputPath)) {
    try {
        $resolvedOutputPath = if ([System.IO.Path]::IsPathRooted($OutputPath)) {
            [System.IO.Path]::GetFullPath($OutputPath)
        } else {
            [System.IO.Path]::GetFullPath(
                (Join-Path (Get-Location).Path $OutputPath))
        }
        $outputParent = Split-Path -Parent $resolvedOutputPath
        if (-not [string]::IsNullOrWhiteSpace($outputParent)) {
            New-Item -ItemType Directory -Path $outputParent -Force | Out-Null
        }
        $result | ConvertTo-Json -Depth 20 | Set-Content -LiteralPath $resolvedOutputPath -Encoding utf8
    } catch {
        $status = 'BLOCKED'
        $result.status = $status
        $result.reason = "无法写入预检结果：$($_.Exception.Message)"
    }
}

$result | ConvertTo-Json -Depth 20
Write-Host "PREFLIGHT_STATUS=$status"
if (-not [string]::IsNullOrWhiteSpace($OutputPath)) {
    Write-Host "PREFLIGHT_FILE=$OutputPath"
}

if ($status -eq 'PASS') {
    exit 0
}
exit 2
