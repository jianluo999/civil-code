@echo off
chcp 65001 >nul

REM 民法典生活游戏 - Windows前端启动脚本
REM 同时启动PC端和移动端前端服务

echo 🖥️📱 民法典生活游戏 - 双端前端启动
echo =======================================

REM 检查Node.js是否安装
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Node.js未安装，请先安装Node.js
    pause
    exit /b 1
)

REM 检查npm是否安装
npm --version >nul 2>&1
if errorlevel 1 (
    echo ❌ npm未安装，请先安装npm
    pause
    exit /b 1
)

echo 📦 安装依赖...

REM 安装PC端依赖
echo 🖥️ 安装PC端依赖...
cd civil-code-frontend
if not exist "node_modules" (
    npm install
)
cd ..

REM 安装移动端依赖
echo 📱 安装移动端依赖...
cd civil-code-mobile
if not exist "node_modules" (
    npm install
)
cd ..

echo 🚀 启动前端服务...

REM 启动PC端（后台运行）
echo 🖥️ 启动PC端前端服务...
start "PC端前端" cmd /c "cd civil-code-frontend && npm run dev"

REM 等待PC端启动
timeout /t 3 /nobreak >nul

REM 启动移动端（后台运行）
echo 📱 启动移动端前端服务...
start "移动端前端" cmd /c "cd civil-code-mobile && npm run dev"

REM 等待移动端启动
timeout /t 3 /nobreak >nul

echo.
echo ✅ 双端前端服务启动成功！
echo.
echo 🌐 访问地址：
echo   - PC端:     http://localhost:3000
echo   - 移动端:   http://localhost:3001
echo.
echo 📱 移动端最佳体验：
echo   - 在浏览器中按F12打开开发者工具
echo   - 点击设备模拟器图标切换到移动端视图
echo   - 或直接在手机浏览器中访问
echo.
echo ⚖️ 愿正义与您同在，法律伴您左右！
echo.
pause