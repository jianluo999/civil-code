# Civil Code Game - Service Startup Script
# Set console encoding to UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  Civil Code Game - Service Startup" -ForegroundColor Green  
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

# Create logs directory
$logDir = "$PSScriptRoot\..\logs"
if (!(Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

Write-Host "Starting all services..." -ForegroundColor Cyan
Write-Host "Log files will be saved to: $logDir" -ForegroundColor Yellow
Write-Host ""

# Start Gateway Service
Write-Host "Starting Gateway Service (Port: 8080)..." -ForegroundColor Yellow
$gatewayLog = "$logDir\gateway.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-gateway" -WindowStyle Hidden -RedirectStandardOutput $gatewayLog -RedirectStandardError "$logDir\gateway-error.log"
Write-Host "  Log file: $gatewayLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start User Service
Write-Host "Starting User Service (Port: 8081)..." -ForegroundColor Yellow
$userLog = "$logDir\user.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-user-service" -WindowStyle Hidden -RedirectStandardOutput $userLog -RedirectStandardError "$logDir\user-error.log"
Write-Host "  Log file: $userLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start Scenario Service
Write-Host "Starting Scenario Service (Port: 8082)..." -ForegroundColor Yellow
$scenarioLog = "$logDir\scenario.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-scenario-service" -WindowStyle Hidden -RedirectStandardOutput $scenarioLog -RedirectStandardError "$logDir\scenario-error.log"
Write-Host "  Log file: $scenarioLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start Case Service
Write-Host "Starting Case Service (Port: 8087)..." -ForegroundColor Yellow
$caseLog = "$logDir\case.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-case-service" -WindowStyle Hidden -RedirectStandardOutput $caseLog -RedirectStandardError "$logDir\case-error.log"
Write-Host "  Log file: $caseLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start Learning Service
Write-Host "Starting Learning Service (Port: 8086)..." -ForegroundColor Yellow
$learningLog = "$logDir\learning.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-learning-service" -WindowStyle Hidden -RedirectStandardOutput $learningLog -RedirectStandardError "$logDir\learning-error.log"
Write-Host "  Log file: $learningLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start Legal Service
Write-Host "Starting Legal Service (Port: 8085)..." -ForegroundColor Yellow
$legalLog = "$logDir\legal.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-legal-service" -WindowStyle Hidden -RedirectStandardOutput $legalLog -RedirectStandardError "$logDir\legal-error.log"
Write-Host "  Log file: $legalLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# Start Frontend Server
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Starting Frontend Server (Port: 3000)..." -ForegroundColor Yellow
$frontendLog = "$logDir\frontend.log"
Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -WindowStyle Hidden -RedirectStandardOutput $frontendLog -RedirectStandardError "$logDir\frontend-error.log"
Write-Host "  Log file: $frontendLog" -ForegroundColor Gray

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Startup Complete!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host "  Frontend: http://localhost:3000" -ForegroundColor Cyan
Write-Host "  Gateway:  http://localhost:8080" -ForegroundColor Cyan
Write-Host "  User:     http://localhost:8081" -ForegroundColor Cyan
Write-Host "  Scenario: http://localhost:8082" -ForegroundColor Cyan
Write-Host "  Case:     http://localhost:8087" -ForegroundColor Cyan
Write-Host "  Learning: http://localhost:8086" -ForegroundColor Cyan
Write-Host "  Legal:    http://localhost:8085" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Green

Write-Host ""
Write-Host "Log viewing commands:" -ForegroundColor Cyan
Write-Host "  Gateway:  Get-Content '$gatewayLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  User:     Get-Content '$userLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  Scenario: Get-Content '$scenarioLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  Frontend: Get-Content '$frontendLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host ""
Write-Host "Open log directory: explorer '$logDir'" -ForegroundColor Yellow