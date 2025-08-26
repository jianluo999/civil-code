#!/bin/bash

# 民法典生活游戏 - 前端启动脚本
# 同时启动PC端和移动端前端服务

echo "🖥️📱 民法典生活游戏 - 双端前端启动"
echo "======================================="

# 检查Node.js是否安装
if ! command -v node &> /dev/null; then
    echo "❌ Node.js未安装，请先安装Node.js"
    exit 1
fi

# 检查npm是否安装
if ! command -v npm &> /dev/null; then
    echo "❌ npm未安装，请先安装npm"
    exit 1
fi

echo "📦 安装依赖..."

# 安装PC端依赖
echo "🖥️ 安装PC端依赖..."
cd civil-code-frontend
if [ ! -d "node_modules" ]; then
    npm install
fi
cd ..

# 安装移动端依赖
echo "📱 安装移动端依赖..."
cd civil-code-mobile
if [ ! -d "node_modules" ]; then
    npm install
fi
cd ..

echo "🚀 启动前端服务..."

# 启动PC端（后台运行）
echo "🖥️ 启动PC端前端服务..."
cd civil-code-frontend
npm run dev &
PC_PID=$!
cd ..

# 等待PC端启动
sleep 3

# 启动移动端（后台运行）
echo "📱 启动移动端前端服务..."
cd civil-code-mobile
npm run dev &
MOBILE_PID=$!
cd ..

# 等待移动端启动
sleep 3

echo ""
echo "✅ 双端前端服务启动成功！"
echo ""
echo "🌐 访问地址："
echo "  - PC端:     http://localhost:3000"
echo "  - 移动端:   http://localhost:3001"
echo ""
echo "📱 移动端最佳体验："
echo "  - 在浏览器中按F12打开开发者工具"
echo "  - 点击设备模拟器图标切换到移动端视图"
echo "  - 或直接在手机浏览器中访问"
echo ""
echo "🛑 停止服务："
echo "  - 按 Ctrl+C 停止脚本"
echo "  - 或运行: kill $PC_PID $MOBILE_PID"
echo ""
echo "⚖️ 愿正义与您同在，法律伴您左右！"

# 等待用户中断
wait