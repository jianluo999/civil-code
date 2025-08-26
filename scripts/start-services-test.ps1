# 民法典生活游戏 - 微服务启动脚本 (测试版)
# 设置控制台编码为UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  民法典生活游戏 - 微服务启动脚本 (测试版)" -ForegroundColor Green  
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

# 创建日志目录
$logDir = "$PSScriptRoot\..\logs"
if (!(Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir -Force | Out-Null
}

Write-Host "开始启动所有服务..." -ForegroundColor Cyan
Write-Host "日志文件将保存在: $logDir" -ForegroundColor Yellow
Write-Host ""

# 启动API网关服务
Write-Host "启动 API网关服务 (端口: 8080)..." -ForegroundColor Yellow
$gatewayLog = "$logDir\gateway.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-gateway" -WindowStyle Hidden -RedirectStandardOutput $gatewayLog -RedirectStandardError "$logDir\gateway-error.log"
Write-Host "  日志文件: $gatewayLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动用户服务
Write-Host "启动 用户服务 (端口: 8081)..." -ForegroundColor Yellow
$userLog = "$logDir\user.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-user-service" -WindowStyle Hidden -RedirectStandardOutput $userLog -RedirectStandardError "$logDir\user-error.log"
Write-Host "  日志文件: $userLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动场景服务
Write-Host "启动 场景服务 (端口: 8082)..." -ForegroundColor Yellow
$scenarioLog = "$logDir\scenario.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-scenario-service" -WindowStyle Hidden -RedirectStandardOutput $scenarioLog -RedirectStandardError "$logDir\scenario-error.log"
Write-Host "  日志文件: $scenarioLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动案例服务
Write-Host "启动 案例服务 (端口: 8087)..." -ForegroundColor Yellow
$caseLog = "$logDir\case.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-case-service" -WindowStyle Hidden -RedirectStandardOutput $caseLog -RedirectStandardError "$logDir\case-error.log"
Write-Host "  日志文件: $caseLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动学习服务
Write-Host "启动 学习服务 (端口: 8086)..." -ForegroundColor Yellow
$learningLog = "$logDir\learning.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-learning-service" -WindowStyle Hidden -RedirectStandardOutput $learningLog -RedirectStandardError "$logDir\learning-error.log"
Write-Host "  日志文件: $learningLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动法律服务
Write-Host "启动 法律服务 (端口: 8085)..." -ForegroundColor Yellow
$legalLog = "$logDir\legal.log"
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-legal-service" -WindowStyle Hidden -RedirectStandardOutput $legalLog -RedirectStandardError "$logDir\legal-error.log"
Write-Host "  日志文件: $legalLog" -ForegroundColor Gray
Start-Sleep -Seconds 3

# 启动前端服务器
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "启动 前端开发服务器 (端口: 3000)..." -ForegroundColor Yellow
$frontendLog = "$logDir\frontend.log"
Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -WindowStyle Hidden -RedirectStandardOutput $frontendLog -RedirectStandardError "$logDir\frontend-error.log"
Write-Host "  日志文件: $frontendLog" -ForegroundColor Gray

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "启动完成!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host "服务地址:" -ForegroundColor Cyan
Write-Host "  前端应用: http://localhost:3000" -ForegroundColor Cyan
Write-Host "  API网关: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  用户服务: http://localhost:8081" -ForegroundColor Cyan
Write-Host "  场景服务: http://localhost:8082" -ForegroundColor Cyan
Write-Host "  案例服务: http://localhost:8087" -ForegroundColor Cyan
Write-Host "  学习服务: http://localhost:8086" -ForegroundColor Cyan
Write-Host "  法律服务: http://localhost:8085" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Green

Write-Host ""
Write-Host "日志查看命令:" -ForegroundColor Cyan
Write-Host "  查看网关日志: Get-Content '$gatewayLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  查看用户服务日志: Get-Content '$userLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  查看场景服务日志: Get-Content '$scenarioLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host "  查看前端日志: Get-Content '$frontendLog' -Tail 50 -Wait" -ForegroundColor Gray
Write-Host ""
Write-Host "或者直接打开日志目录: explorer '$logDir'" -ForegroundColor Yellow