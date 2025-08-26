# 民法典生活游戏 - 微服务启动脚本

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  民法典生活游戏 - 微服务启动脚本" -ForegroundColor Green  
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

Write-Host "开始启动所有服务..." -ForegroundColor Cyan
Write-Host "所有服务将在后台运行，不显示窗口" -ForegroundColor Yellow
Write-Host ""

# 启动API网关服务
Write-Host "正在启动 API网关服务 (端口: 8080)..." -ForegroundColor Yellow
try {
    $gateway = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-gateway" -WindowStyle Hidden -PassThru
    Write-Host "API网关服务已启动 (PID: $($gateway.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动API网关服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动用户服务
Write-Host "正在启动 用户服务 (端口: 8081)..." -ForegroundColor Yellow
try {
    $user = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-user-service" -WindowStyle Hidden -PassThru
    Write-Host "用户服务已启动 (PID: $($user.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动用户服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动场景服务
Write-Host "正在启动 场景服务 (端口: 8082)..." -ForegroundColor Yellow
try {
    $scenario = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-scenario-service" -WindowStyle Hidden -PassThru
    Write-Host "场景服务已启动 (PID: $($scenario.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动场景服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动案例服务
Write-Host "正在启动 案例服务 (端口: 8087)..." -ForegroundColor Yellow
try {
    $case = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-case-service" -WindowStyle Hidden -PassThru
    Write-Host "案例服务已启动 (PID: $($case.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动案例服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动学习服务
Write-Host "正在启动 学习服务 (端口: 8086)..." -ForegroundColor Yellow
try {
    $learning = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-learning-service" -WindowStyle Hidden -PassThru
    Write-Host "学习服务已启动 (PID: $($learning.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动学习服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动法律服务
Write-Host "正在启动 法律服务 (端口: 8085)..." -ForegroundColor Yellow
try {
    $legal = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\..\civil-code-legal-service" -WindowStyle Hidden -PassThru
    Write-Host "法律服务已启动 (PID: $($legal.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动法律服务失败" -ForegroundColor Red
}
Start-Sleep -Seconds 3

# 启动前端服务器
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "正在启动 前端开发服务器 (端口: 3000)..." -ForegroundColor Yellow
try {
    $frontend = Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -WindowStyle Hidden -PassThru
    Write-Host "前端服务器已启动 (PID: $($frontend.Id))" -ForegroundColor Green
}
catch {
    Write-Host "启动前端服务器失败" -ForegroundColor Red
}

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
Write-Host "提示: 所有服务已在后台启动，不会显示黑窗口" -ForegroundColor Yellow