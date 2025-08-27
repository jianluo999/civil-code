@echo off
echo ========================================
echo 民法典生活游戏 - 前端启动脚本
echo ========================================
echo.

echo 正在启动前端开发服务器...
echo.

cd civil-code-frontend

echo 检查依赖...
if not exist node_modules (
    echo 正在安装依赖...
    npm install
    if errorlevel 1 (
        echo 依赖安装失败，请检查网络连接
        pause
        exit /b 1
    )
)

echo.
echo 启动开发服务器...
echo 前端地址: http://localhost:3000
echo API代理: http://localhost:8080
echo.

npm run dev

pause