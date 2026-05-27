# PowerShell E2E test for report upload/download (expects services on localhost:8082)
param(
    [string]$FilePath = "./sample-report.pdf"
)
if (!(Test-Path $FilePath)) {
    Write-Error "File not found: $FilePath"
    exit 2
}
$base = 'http://localhost:8082'
$loginBody = @{ email = 'patient@example.com'; password = 'password123' } | ConvertTo-Json
$resp = Invoke-RestMethod -Uri "$base/login" -Method Post -Body $loginBody -ContentType 'application/json'
$token = $resp.token
if (-not $token) { Write-Error 'Failed to get token'; exit 3 }
Write-Host 'Token obtained'
$headers = @{ Authorization = "Bearer $token" }
# Upload
$form = @{ file = Get-Item $FilePath }
$upload = Invoke-RestMethod -Uri "$base/reports/upload" -Method Post -Headers $headers -InFile $FilePath -ContentType 'multipart/form-data'
Write-Host "Upload response: " ($upload | ConvertTo-Json -Depth 5)
$id = $upload.id
if (-not $id) { Write-Error 'Upload did not return id'; exit 4 }
# Get download metadata
$download = Invoke-RestMethod -Uri "$base/reports/download/$id" -Method Get -Headers $headers
$downloadUrl = $download.downloadUrl
if ($downloadUrl -and $downloadUrl.StartsWith('http')) {
    Invoke-WebRequest -Uri $downloadUrl -OutFile 'downloaded-file'
    Write-Host "Downloaded to downloaded-file"
} else {
    Write-Error 'Invalid download URL'
    exit 5
}
Write-Host 'E2E test completed successfully'
