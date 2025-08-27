@echo off
echo ========================================
echo 民法典生活游戏 - 一键启动脚本
echo ========================================
echo.

echo [1/4] 启动基础服务 (Docker)...
docker-compose up -d
if %errorlevel% neq 0 (
    echo 错误: Docker服务启动失败，请检查Docker是否已安装并运行
    pause
    exit /b 1
)

echo [2/4] 等待服务启动完成...
timeout /t 10 /nobreak > nul

echo [3/4] 启动前端开发服务器...
cd civil-code-frontend
start "前端服务" cmd /k "npm run dev"
cd ..

echo [4/4] 启动移动端开发服务器...
cd civil-code-mobile
start "移动端服务" cmd /k "npm run dev"
cd ..

echo.
echo ========================================
echo 启动完成！
echo ========================================
echo PC端访问地址: http://localhost:3000
echo 移动端访问地址: http://localhost:3001
echo API网关地址: http://localhost:8080
echo Nacos控制台: http://localhost:8848/nacos
echo ========================================
echo.
echo 提示: 如需启动后端服务，请运行 start-backend.bat
echo.
pause