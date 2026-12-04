function ConvertFrom-SseText {
    param([string]$Raw)
    foreach ($block in [regex]::Split($Raw, "\r?\n\r?\n")) {
        $dataLines = @(
            foreach ($line in [regex]::Split($block, "\r?\n")) {
                if ($line -match '^data:\s?(.*)$') { $Matches[1] }
            }
        )
        if ($dataLines.Count -eq 0) { continue }
        try {
            ($dataLines -join [char]10) | ConvertFrom-Json -Depth 50
        } catch {
            # A partial record does not invalidate the data already received.
        }
    }
}

function Test-SseJsonObject {
    param([string]$Text)
    try {
        $document = [System.Text.Json.JsonDocument]::Parse($Text)
        try {
            return $document.RootElement.ValueKind -eq [System.Text.Json.JsonValueKind]::Object
        } finally {
            $document.Dispose()
        }
    } catch {
        return $false
    }
}

function Get-SseAnswer {
    param([object[]]$Events, [switch]$JsonAnswer, [switch]$Interrupted)
    if (-not $JsonAnswer) {
        $responseText = -join @($Events | Where-Object type -CEQ 'Text' | ForEach-Object { [string]$_.content })
        return [pscustomobject]@{ Answer=$responseText; Valid=$true }
    }
    $completed = @($Events | Where-Object type -CEQ 'Complete')
    $final = @($Events | Where-Object type -CEQ 'FinalAnswer')
    $errors = @($Events | Where-Object { $_.type -cin @('Error','Paused','FinalAnswerError') })
    if (-not $Interrupted -and $completed.Count -eq 1 -and $final.Count -eq 1 -and $errors.Count -eq 0 -and
        $Events[-1].type -ceq 'Complete' -and $Events[-2].type -ceq 'FinalAnswer' -and
        $final[0].content -is [string] -and (Test-SseJsonObject $final[0].content)) {
        return [pscustomobject]@{ Answer=$final[0].content; Valid=$true }
    }
    return [pscustomobject]@{ Answer=''; Valid=$false }
}

function Receive-JsonAnswerSse {
    param([uri]$Uri, [string]$Body, [string]$SessionToken, [int]$TimeoutSeconds)
    $client = [System.Net.Http.HttpClient]::new()
    $timeout = [System.Threading.CancellationTokenSource]::new([TimeSpan]::FromSeconds($TimeoutSeconds))
    $request = [System.Net.Http.HttpRequestMessage]::new([System.Net.Http.HttpMethod]::Post, $Uri)
    $request.Content = [System.Net.Http.StringContent]::new($Body, [Text.Encoding]::UTF8, 'application/json')
    $null = $request.Headers.TryAddWithoutValidation('satoken', $SessionToken)
    $buffer = [IO.MemoryStream]::new()
    $status = 0
    $response = $null
    $interrupted = $false
    try {
        $response = $client.SendAsync($request, [System.Net.Http.HttpCompletionOption]::ResponseHeadersRead, $timeout.Token).
            GetAwaiter().GetResult()
        $status = [int]$response.StatusCode
        $stream = $response.Content.ReadAsStreamAsync($timeout.Token).GetAwaiter().GetResult()
        $stream.CopyToAsync($buffer, $timeout.Token).GetAwaiter().GetResult()
    } catch {
        $interrupted = $true
    } finally {
        if ($null -ne $response) { $response.Dispose() }
        $request.Dispose()
        $client.Dispose()
        $timeout.Dispose()
    }
    try {
        [pscustomobject]@{
            StatusCode = $status
            Raw = [Text.Encoding]::UTF8.GetString($buffer.ToArray())
            Interrupted = $interrupted
        }
    } finally {
        $buffer.Dispose()
    }
}
