#!/bin/bash

echo "========================================"
echo "    民法典单机学习系统 启动器"
echo "========================================"
echo ""
echo "正在启动民法典学习系统..."
echo ""

# 检查是否存在Python环境
if command -v python3 &> /dev/null; then
    echo "检测到Python3环境，使用Python启动本地服务器..."
    echo "访问地址: http://localhost:8000"
    echo "按 Ctrl+C 停止服务器"
    echo ""
    python3 -m http.server 8000
elif command -v python &> /dev/null; then
    echo "检测到Python环境，使用Python启动本地服务器..."
    echo "访问地址: http://localhost:8000"
    echo "按 Ctrl+C 停止服务器"
    echo ""
    python -m http.server 8000
elif command -v node &> /dev/null; then
    echo "检测到Node.js环境，使用Node.js启动本地服务器..."
    echo "访问地址: http://localhost:8000"
    echo "按 Ctrl+C 停止服务器"
    echo ""
    npx serve -p 8000 .
else
    echo "未检测到Python或Node.js环境"
    echo "正在尝试直接打开HTML文件..."
    echo ""
    
    # 尝试在不同系统中打开浏览器
    if command -v xdg-open &> /dev/null; then
        xdg-open index.html
    elif command -v open &> /dev/null; then
        open index.html
    else
        echo "请手动打开 index.html 文件"
    fi
    
    echo "如果浏览器未自动打开，请手动双击 index.html 文件"
fi

echo ""
echo "系统启动完成！"
echo ""