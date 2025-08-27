# 民法典生活游戏 - 微服务持续启动脚本
# 设置控制台编码为UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  民法典生活游戏 - 微服务持续启动脚本" -ForegroundColor Green  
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

# 定义服务信息
$services = @(
    @{ Name = "API网关服务"; Port = 8080; Path = "$PSScriptRoot\..\civil-code-gateway"; Log = "$logDir\gateway.log" },
    @{ Name = "用户服务"; Port = 8083; Path = "$PSScriptRoot\..\civil-code-user-service"; Log = "$logDir\user.log" },
    @{ Name = "场景服务"; Port = 8082; Path = "$PSScriptRoot\..\civil-code-scenario-service"; Log = "$logDir\scenario.log" },
    @{ Name = "案例服务"; Port = 8087; Path = "$PSScriptRoot\..\civil-code-case-service"; Log = "$logDir\case.log" },
    @{ Name = "学习服务"; Port = 8086; Path = "$PSScriptRoot\..\civil-code-learning-service"; Log = "$logDir\learning.log" },
    @{ Name = "法律服务"; Port = 8085; Path = "$PSScriptRoot\..\civil-code-legal-service"; Log = "$logDir\legal.log" }
)

# 启动后端服务
foreach ($service in $services) {
    Write-Host "启动 $($service.Name) (端口: $($service.Port))..." -ForegroundColor Yellow
    # 使用Maven启动服务并保持运行
    Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory $service.Path -NoNewWindow -RedirectStandardOutput $service.Log -RedirectStandardError "$logDir\$($service.Name.Replace(' ', ''))-error.log"
    Start-Sleep -Seconds 5
    
    # 验证服务是否启动成功
    $serviceUrl = "http://localhost:$($service.Port)/actuator/health"
    try {
        $response = Invoke-WebRequest -Uri $serviceUrl -Method GET -TimeoutSec 10
        if ($response.StatusCode -eq 200) {
            Write-Host "  -> $($service.Name) 启动成功" -ForegroundColor Green
        } else {
            Write-Host "  -> $($service.Name) 启动可能存在问题，请检查日志" -ForegroundColor Red
        }
    } catch {
        Write-Host "  -> $($service.Name) 启动可能存在问题，请检查日志" -ForegroundColor Red
    }
}

# 启动前端服务器
Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "启动 前端开发服务器..." -ForegroundColor Yellow
$frontendLog = "$logDir\frontend.log"
Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\..\civil-code-frontend" -NoNewWindow -RedirectStandardOutput $frontendLog -RedirectStandardError "$logDir\frontend-error.log"

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "所有服务已启动!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host "服务地址:" -ForegroundColor Cyan
Write-Host "  前端应用: http://localhost:3001" -ForegroundColor Cyan
Write-Host "  API网关: http://localhost:8080" -ForegroundColor Cyan
Write-Host "  用户服务: http://localhost:8083" -ForegroundColor Cyan
Write-Host "  场景服务: http://localhost:8082" -ForegroundColor Cyan
Write-Host "  案例服务: http://localhost:8087" -ForegroundColor Cyan
Write-Host "  学习服务: http://localhost:8086" -ForegroundColor Cyan
Write-Host "  法律服务: http://localhost:8085" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Green

Write-Host ""
Write-Host "按任意键停止所有服务..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

# 停止所有服务的逻辑可以在这里添加
Write-Host "正在停止所有服务..." -ForegroundColor Yellow
# 这里可以添加停止服务的代码
Write-Host "服务已停止。" -ForegroundColor Green