# 简单启动脚本
Write-Host "启动民法典生活游戏服务..." -ForegroundColor Green

# 启动网关
Write-Host "启动网关服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-gateway" -WindowStyle Hidden
Start-Sleep 3

# 启动用户服务
Write-Host "启动用户服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-user-service" -WindowStyle Hidden
Start-Sleep 3

# 启动场景服务
Write-Host "启动场景服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-scenario-service" -WindowStyle Hidden
Start-Sleep 3

# 启动案例服务
Write-Host "启动案例服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-case-service" -WindowStyle Hidden
Start-Sleep 3

# 启动学习服务
Write-Host "启动学习服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-learning-service" -WindowStyle Hidden
Start-Sleep 3

# 启动法律服务
Write-Host "启动法律服务..." -ForegroundColor Yellow
Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-legal-service" -WindowStyle Hidden
Start-Sleep 3

# 启动前端
Write-Host "启动前端服务..." -ForegroundColor Yellow
Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -WindowStyle Hidden

Write-Host "所有服务已启动完成!" -ForegroundColor Green
Write-Host "前端地址: http://localhost:3000" -ForegroundColor Cyan
Write-Host "网关地址: http://localhost:8080" -ForegroundColor Cyan