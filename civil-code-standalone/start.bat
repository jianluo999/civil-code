@echo off
chcp 65001 >nul
echo.
echo ========================================
echo    民法典单机学习系统 启动器
echo ========================================
echo.
echo 正在启动民法典学习系统...
echo.

REM 检查是否存在Python环境
python --version >nul 2>&1
if %errorlevel% == 0 (
    echo 检测到Python环境，使用Python启动本地服务器...
    echo 访问地址: http://localhost:8000
    echo 按 Ctrl+C 停止服务器
    echo.
    python -m http.server 8000
) else (
    REM 检查是否存在Node.js环境
    node --version >nul 2>&1
    if %errorlevel% == 0 (
        echo 检测到Node.js环境，使用Node.js启动本地服务器...
        echo 访问地址: http://localhost:8000
        echo 按 Ctrl+C 停止服务器
        echo.
        npx serve -p 8000 .
    ) else (
        echo 未检测到Python或Node.js环境
        echo 正在直接打开HTML文件...
        echo.
        start index.html
        echo 如果浏览器未自动打开，请手动双击 index.html 文件
    )
)

echo.
echo 系统启动完成！
echo.
pause