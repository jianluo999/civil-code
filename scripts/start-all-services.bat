@echo off
REM 民法典生活游戏 - 微服务启动脚本
REM 用于在Windows环境下启动所有微服务和前端开发服务器

title 民法典生活游戏 - 服务启动器

echo ========================================
echo   民法典生活游戏 - 微服务启动脚本
echo ========================================
echo.

REM 设置工作目录
cd /d "%~dp0"

echo 正在启动API网关服务 (端口: 8080)...
echo 请稍候，服务启动中...
cd ..
cd civil-code-gateway
start "API网关服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动用户服务 (端口: 8081)...
echo 请稍候，服务启动中...
cd civil-code-user-service
start "用户服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动场景服务 (端口: 8082)...
echo 请稍候，服务启动中...
cd civil-code-scenario-service
start "场景服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动案例服务 (端口: 8087)...
echo 请稍候，服务启动中...
cd civil-code-case-service
start "案例服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动学习服务 (端口: 8086)...
echo 请稍候，服务启动中...
cd civil-code-learning-service
start "学习服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动法律服务 (端口: 8085)...
echo 请稍候，服务启动中...
cd civil-code-legal-service
start "法律服务" cmd /k "mvn spring-boot:run"
cd ..

timeout /t 15 /nobreak >nul
echo.

echo 正在启动前端开发服务器 (端口: 3000)...
echo 请稍候，服务启动中...
cd civil-code-frontend
start "前端开发服务器" cmd /k "npm run dev"
cd ..

echo.
echo ========================================
echo 所有服务启动命令已执行!
echo ========================================
echo 服务访问地址:
echo   前端应用: http://localhost:3000
echo   API网关: http://localhost:8080
echo   用户服务: http://localhost:8081
echo   场景服务: http://localhost:8082
echo   案例服务: http://localhost:8087
echo   学习服务: http://localhost:8086
echo   法律服务: http://localhost:8085
echo ========================================
echo 请检查各个服务窗口确保启动成功
echo.

pause