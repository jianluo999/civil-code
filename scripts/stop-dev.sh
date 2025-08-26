#!/bin/bash

# 民法典生活游戏 - 开发环境停止脚本
# 如法官休庭般有序关闭各项服务

echo "🏛️ 民法典生活游戏 - 开发环境停止"
echo "=================================="

echo "🛑 停止基础服务..."
docker-compose down

echo "🧹 清理资源..."
docker system prune -f

echo ""
echo "✅ 开发环境已停止"
echo "💤 所有服务已安全关闭"
echo ""
echo "⚖️ 正义永不停歇，期待下次相见！"