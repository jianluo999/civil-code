# 民法典生活游戏 - 微服务启动脚本
# 用于在Windows环境下启动所有微服务和前端开发服务器

Write-Host "=========================================" -ForegroundColor Green
Write-Host "  民法典生活游戏 - 微服务启动脚本" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

# 定义服务信息
$services = @(
    @{ Name = "API网关服务"; Path = "civil-code-gateway"; Port = 8080 },
    @{ Name = "用户服务"; Path = "civil-code-user-service"; Port = 8081 },
    @{ Name = "场景服务"; Path = "civil-code-scenario-service"; Port = 8082 },
    @{ Name = "案例服务"; Path = "civil-code-case-service"; Port = 8087 },
    @{ Name = "学习服务"; Path = "civil-code-learning-service"; Port = 8086 },
    @{ Name = "法律服务"; Path = "civil-code-legal-service"; Port = 8085 }
)

# 检查端口是否被占用
function Check-Port {
    param([int]$Port)
    $listening = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue
    return $listening -ne $null
}

# 启动服务函数
function Start-Service {
    param(
        [string]$ServiceName,
        [string]$ServicePath,
        [int]$Port
    )
    
    Write-Host "正在启动 $ServiceName (端口: $Port)..." -ForegroundColor Yellow
    
    # 检查端口是否被占用
    if (Check-Port -Port $Port) {
        Write-Host "错误: 端口 $Port 已被占用，无法启动 $ServiceName" -ForegroundColor Red
        return $false
    }
    
    # 启动服务
    try {
        Set-Location -Path "$PSScriptRoot\..\$ServicePath"
        mvn spring-boot:run
        Write-Host "$ServiceName 启动成功!" -ForegroundColor Green
        return $true
    }
    catch {
        Write-Host "启动 $ServiceName 失败: $_" -ForegroundColor Red
        return $false
    }
}

# 启动前端开发服务器
function Start-Frontend {
    Write-Host "正在启动前端开发服务器..." -ForegroundColor Yellow
    
    try {
        Set-Location -Path "$PSScriptRoot\..\civil-code-frontend"
        npm run dev
        Write-Host "前端开发服务器启动成功!" -ForegroundColor Green
        return $true
    }
    catch {
        Write-Host "启动前端开发服务器失败: $_" -ForegroundColor Red
        return $false
    }
}

# 主程序
try {
    Write-Host "开始启动所有服务..." -ForegroundColor Cyan
    Write-Host ""
    
    # 依次启动后端服务
    foreach ($service in $services) {
        $success = Start-Service -ServiceName $service.Name -ServicePath $service.Path -Port $service.Port
        if (-not $success) {
            Write-Host "服务启动中断!" -ForegroundColor Red
            exit 1
        }
        Write-Host ""
        Start-Sleep -Seconds 10  # 等待服务完全启动
    }
    
    # 启动前端开发服务器
    Write-Host "=========================================" -ForegroundColor Green
    Write-Host "正在启动前端开发服务器..." -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Green
    Start-Frontend
    
    Write-Host ""
    Write-Host "=========================================" -ForegroundColor Green
    Write-Host "所有服务启动完成!" -ForegroundColor Green
    Write-Host "=========================================" -ForegroundColor Green
    Write-Host "服务访问地址:" -ForegroundColor Cyan
    Write-Host "  前端应用: http://localhost:3000" -ForegroundColor Cyan
    Write-Host "  API网关: http://localhost:8080" -ForegroundColor Cyan
    Write-Host "  用户服务: http://localhost:8081" -ForegroundColor Cyan
    Write-Host "  场景服务: http://localhost:8082" -ForegroundColor Cyan
    Write-Host "  案例服务: http://localhost:8087" -ForegroundColor Cyan
    Write-Host "  学习服务: http://localhost:8086" -ForegroundColor Cyan
    Write-Host "  法律服务: http://localhost:8085" -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Green
}
catch {
    Write-Host "启动过程中发生错误: $_" -ForegroundColor Red
    exit 1
}
finally {
    Set-Location -Path $PSScriptRoot
}