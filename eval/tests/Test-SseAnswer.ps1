$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot '../scripts/sse-answer.ps1')

function Assert-That([bool]$Condition, [string]$Message) {
    if (-not $Condition) { throw $Message }
}

function ConvertTo-TestSse([object[]]$Events) {
    ($Events | ForEach-Object { 'data: ' + (ConvertTo-Json -InputObject $_ -Depth 10 -Compress) }) -join (([string][char]10) * 2)
}

$progress = @{ type='Text'; content='先查询业务数据。' }
$start = @{ type='ToolStart'; toolCallId='fixture-sql'; toolName='executeSql'; arguments='{}' }
$end = @{ type='ToolEnd'; toolCallId='fixture-sql'; toolName='executeSql'; result='fixture rows' }
$complete = @{ type='Complete'; sessionId=123; conversationId='s8-json-fixture' }
$cases = @(
    '{"base_amount":0,"current_amount":9.98,"growth_rate_pct":null,"reason_code":"zero_baseline"}'
    '{"rows":[{"kind":"payment","record_id":86,"user_id":20},{"kind":"rental","record_id":1297,"user_id":20}]}'
)

foreach ($object in $cases) {
    $tail = @{ type='Text'; content=$object }
    $marker = @{ type='FinalAnswer'; content=$object }
    $raw = ConvertTo-TestSse @($progress, $start, $end, $tail, $marker, $complete)
    $events = @(ConvertFrom-SseText $raw)
    $legacy = Get-SseAnswer $events
    $json = Get-SseAnswer $events -JsonAnswer
    Assert-That ($events.Count -eq 6) 'The original events and final marker must all be retained'
    Assert-That ($events[1].toolCallId -ceq $events[2].toolCallId) 'Tool correlation was lost'
    Assert-That ($events[-1].sessionId -eq 123) 'Trace session link was lost'
    Assert-That ($legacy.Answer -ceq ($progress.content+$object)) 'Ordinary text collection changed'
    Assert-That ($json.Valid -and $json.Answer -ceq $object) 'JSON answer includes progress text or lost final values'
}
foreach ($invalid in @('[]','{} {}','text {}','{} text')) {
    $events = @(ConvertFrom-SseText (ConvertTo-TestSse @($progress, @{type='FinalAnswer';content=$invalid}, $complete)))
    $answer = Get-SseAnswer $events -JsonAnswer
    Assert-That (-not $answer.Valid -and $answer.Answer -eq '') 'Invalid final content unexpectedly passed'
}
$marker = @{ type='FinalAnswer'; content='{}' }
foreach ($events in @(
    ,@($progress, $start, $end)
    ,@($progress, $start, $end, @{type='Paused'})
    ,@($progress, $start, $end, @{type='Error';message='interrupted'})
    ,@($progress, $marker, $marker, $complete)
    ,@($progress, $marker)
)) {
    $answer = Get-SseAnswer @(ConvertFrom-SseText (ConvertTo-TestSse $events)) -JsonAnswer
    Assert-That (-not $answer.Valid -and $answer.Answer -eq '') 'Interrupted or ambiguous stream published a final answer'
}

$listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,0)
$listener.Start()
$port = $listener.LocalEndpoint.Port
$prefix = (ConvertTo-TestSse @($progress, $start, $end)) + (([string][char]10)*2)
$job = Start-ThreadJob -ArgumentList $listener,$prefix -ScriptBlock {
    param($Server,[string]$Body)
    $connection = $Server.AcceptTcpClient()
    try {
        $stream = $connection.GetStream()
        $reader = [IO.StreamReader]::new($stream, [Text.Encoding]::ASCII, $false, 1024, $true)
        $length = 0
        while ($line = $reader.ReadLine()) {
            if ($line -match '^Content-Length:\s*(\d+)$') { $length = [int]$Matches[1] }
        }
        for ($i=0; $i -lt $length; $i++) { $null = $reader.Read() }
        $bytes = [Text.Encoding]::UTF8.GetBytes($Body)
        $break = [string][char]13+[char]10
        $header = "HTTP/1.1 200 OK$break" + "Content-Type: text/event-stream$break" +
            "Content-Length: $($bytes.Length+16)$break" + "Connection: close$break$break"
        $stream.Write([Text.Encoding]::ASCII.GetBytes($header))
        $stream.Write($bytes)
        $stream.Flush()
    } finally {
        $connection.Dispose()
    }
}
try {
    $capture = Receive-JsonAnswerSse -Uri "http://127.0.0.1:$port/fixture" -Body '{}' -SessionToken 'fixture' -TimeoutSeconds 5
    Assert-That ($capture.Interrupted -and $capture.Raw -ceq $prefix) 'An interrupted transport did not keep the received SSE'
    $events = @(ConvertFrom-SseText $capture.Raw)
    Assert-That ($events.Count -eq 3 -and $events[-1].toolCallId -ceq 'fixture-sql') 'Received tool evidence was lost'
    Assert-That (-not (Get-SseAnswer $events -JsonAnswer -Interrupted).Valid) 'A broken transport produced a final answer'
} finally {
    $listener.Stop()
    $job | Stop-Job
    $job | Remove-Job
}
Write-Output 'SSE fixture checks passed (two business cases, legacy output, invalid answers, protocol and transport interruption, tool and session evidence).'
