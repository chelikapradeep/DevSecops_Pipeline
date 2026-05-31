$body = @{
    fullName = 'OTEL Test User'
    role = 'PATIENT'
    email = 'otel-test@example.com'
    password = 'Password123!'
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri 'http://localhost:8080/register' -Method Post -Body $body -ContentType 'application/json' -TimeoutSec 30
    Write-Output $response
    Write-Output 'STATUS: 200'
} catch {
    Write-Output 'REQUEST_FAILED'
    Write-Output $_.Exception.Message
    exit 1
}
