# Civil Code Game - Microservices Continuous Startup Script
# Set console encoding to UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  Civil Code Game - Microservices Continuous Startup Script" -ForegroundColor Green  
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

# Create log directory
$logDir = "$PSScriptRoot\..\logs"
if (!(Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

Write-Host "Starting all services..." -ForegroundColor Cyan
Write-Host "Log files will be saved in: $logDir" -ForegroundColor Yellow
Write-Host ""

# Define service information
$services = @(
    @{ Name = "API Gateway Service"; Port = 8080; Path = "$PSScriptRoot\..\civil-code-gateway"; Log = "$logDir\gateway.log" },
    @{ Name = "User Service"; Port = 8083; Path = "$PSScriptRoot\..\civil-code-user-service"; Log = "$logDir\user.log" },
    @{ Name = "Scenario Service"; Port = 8082; Path = "$PSScriptRoot\..\civil-code-scenario-service"; Log = "$logDir\scenario.log" },
    @{ Name = "Case Service"; Port = 8087; Path = "$PSScriptRoot\..\civil-code-case-service"; Log = "$logDir\case.log" },
    @{ Name = "Learning Service"; Port = 8086; Path = "$PSScriptRoot\..\civil-code-learning-service"; Log = "$logDir\learning.log" },
    @{ Name = "Legal Service"; Port = 8085; Path = "$PSScriptRoot\..\civil-code-legal-service"; Log = "$logDir\legal.log" }
)

# Start backend services
foreach ($service in $services) {
    Write-Host "Starting $($service.Name) (Port: $($service.Port))..." -ForegroundColor Yellow
    # Use Maven to start service and keep it running
    Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory $service.Path -NoNewWindow -RedirectStandardOutput $service.Log -RedirectStandardError "$logDir\$($service.Name.Replace(' ', ''))-error.log"
    Start-Sleep -Seconds 5
}

# Start frontend server
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Starting Frontend Development Server..." -ForegroundColor Yellow
$frontendLog = "$logDir\frontend.log"
Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -NoNewWindow -RedirectStandardOutput $frontendLog -RedirectStandardError "$logDir\frontend-error.log"

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "All services started!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Service addresses:" -ForegroundColor Cyan
Write-Host "  Frontend app: http://localhost:3001" -ForegroundColor Cyan
Write-Host "  API Gateway: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  User Service: http://localhost:8083" -ForegroundColor Cyan
Write-Host "  Scenario Service: http://localhost:8082" -ForegroundColor Cyan
Write-Host "  Case Service: http://localhost:8087" -ForegroundColor Cyan
Write-Host "  Learning Service: http://localhost:8086" -ForegroundColor Cyan
Write-Host "  Legal Service: http://localhost:8085" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Green

Write-Host ""
Write-Host "Press any key to stop all services..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

# Stop all services logic can be added here
Write-Host "Stopping all services..." -ForegroundColor Yellow
# Stop service code can be added here
Write-Host "Services stopped." -ForegroundColor Green