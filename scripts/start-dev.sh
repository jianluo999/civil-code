#!/bin/bash

# 民法典生活游戏 - 开发环境启动脚本
# 如法官开庭般有序启动各项服务

echo "🏛️ 民法典生活游戏 - 开发环境启动"
echo "=================================="

# 检查Docker是否运行
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker未运行，请先启动Docker"
    exit 1
fi

echo "📦 启动基础服务..."
docker-compose up -d

echo "⏳ 等待基础服务启动完成..."
sleep 30

# 检查服务状态
echo "🔍 检查服务状态..."
docker-compose ps

echo ""
echo "🎯 服务访问地址："
echo "  - MySQL:        localhost:3306"
echo "  - MongoDB:      localhost:27017"
echo "  - Redis:        localhost:6379"
echo "  - Elasticsearch: localhost:9200"
echo "  - Kibana:       localhost:5601"
echo "  - Neo4j:        localhost:7474"
echo "  - MinIO:        localhost:9001"
echo "  - RabbitMQ:     localhost:15672"
echo "  - Nacos:        localhost:8848"
echo "  - Prometheus:   localhost:9090"
echo "  - Grafana:      localhost:3000"

echo ""
echo "🚀 基础服务启动完成！"
echo "💡 现在可以启动应用服务了"
echo ""
echo "启动命令："
echo "  cd civil-code-gateway && mvn spring-boot:run"
echo "  cd civil-code-user-service && mvn spring-boot:run"
echo "  cd civil-code-scenario-service && mvn spring-boot:run"
echo ""
echo "⚖️ 愿正义与您同在！"