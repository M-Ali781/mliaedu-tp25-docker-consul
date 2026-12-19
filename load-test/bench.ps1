# Mesure des 3 endpoints : RestTemplate / Feign / WebClient
# Usage : .\bench.ps1 [-BaseUrl http://localhost:8088] [-Iterations 50]
param(
    [string]$BaseUrl = "http://localhost:8088",
    [int]$Iterations = 50,
    [long]$ClientId = 1
)

$rows = @()
foreach ($kind in 'rest', 'feign', 'webclient') {
    $url = "$BaseUrl/api/clients/$ClientId/car/$kind"
    1..5 | ForEach-Object { Invoke-WebRequest $url -UseBasicParsing | Out-Null }

    $times = @()
    for ($i = 0; $i -lt $Iterations; $i++) {
        $sw = [System.Diagnostics.Stopwatch]::StartNew()
        Invoke-WebRequest $url -UseBasicParsing | Out-Null
        $sw.Stop()
        $times += $sw.Elapsed.TotalMilliseconds
    }
    $sorted = $times | Sort-Object
    $rows += [pscustomobject]@{
        Client  = $kind
        Moyenne = [math]::Round((($times | Measure-Object -Average).Average), 1)
        P95     = [math]::Round($sorted[[int]([Math]::Ceiling($sorted.Count * 0.95) - 1)], 1)
        Min     = [math]::Round($sorted[0], 1)
        Max     = [math]::Round($sorted[-1], 1)
    }
}

$rows | Format-Table -AutoSize
