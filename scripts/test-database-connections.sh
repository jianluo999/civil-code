#!/bin/bash

# 民法典生活游戏 - 数据库连接测试和初始化脚本
# 如法官检验证据般严谨地测试每一个数据库连接

set -e

echo "🏛️ 民法典生活游戏 - 数据库连接测试和初始化 🏛️"
echo "=================================================="

# 配置变量
MYSQL_HOST="localhost"
MYSQL_PORT="3307"
MYSQL_USER="civilcode"
MYSQL_PASSWORD="civilcode123"
MYSQL_DATABASE="civil_code_game"

MONGODB_HOST="localhost"
MONGODB_PORT="27018"
MONGODB_USER="civilcode"
MONGODB_PASSWORD="civilcode123"

REDIS_HOST="localhost"
REDIS_PORT="6380"
REDIS_PASSWORD="civilcode123"

NEO4J_HOST="localhost"
NEO4J_PORT="7688"
NEO4J_USER="neo4j"
NEO4J_PASSWORD="civilcode123"

ELASTICSEARCH_HOST="localhost"
ELASTICSEARCH_PORT="9201"

# 检查工具是否安装
check_tools() {
    echo "📋 检查必要工具..."
    
    if ! command -v mysql &> /dev/null; then
        echo "❌ MySQL客户端未安装，请安装 mysql-client"
        exit 1
    fi
    
    if ! command -v mongosh &> /dev/null && ! command -v mongo &> /dev/null; then
        echo "⚠️  MongoDB客户端未安装，跳过MongoDB测试"
        SKIP_MONGODB=true
    fi
    
    if ! command -v redis-cli &> /dev/null; then
        echo "⚠️  Redis客户端未安装，跳过Redis测试"
        SKIP_REDIS=true
    fi
    
    if ! command -v curl &> /dev/null; then
        echo "❌ curl未安装，请安装curl"
        exit 1
    fi
    
    echo "✅ 工具检查完成"
}

# 测试MySQL连接
test_mysql() {
    echo "📊 测试MySQL数据库连接..."
    
    # 测试连接
    if mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "SELECT 1;" &> /dev/null; then
        echo "✅ MySQL连接成功"
        
        # 检查数据库是否存在
        if mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -e "USE $MYSQL_DATABASE;" &> /dev/null; then
            echo "✅ 数据库 $MYSQL_DATABASE 存在"
            
            # 检查表数量
            table_count=$(mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -D $MYSQL_DATABASE -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '$MYSQL_DATABASE';")
            echo "📈 数据库表数量: $table_count"
            
            # 列出所有表
            if [ "$table_count" -gt 0 ]; then
                echo "📋 数据库表列表:"
                mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD -D $MYSQL_DATABASE -N -e "SELECT table_name FROM information_schema.tables WHERE table_schema = '$MYSQL_DATABASE';" | while read table; do
                    echo "  - $table"
                done
            fi
        else
            echo "❌ 数据库 $MYSQL_DATABASE 不存在"
            return 1
        fi
    else
        echo "❌ MySQL连接失败"
        return 1
    fi
}

# 测试MongoDB连接
test_mongodb() {
    if [ "$SKIP_MONGODB" = true ]; then
        echo "⏭️  跳过MongoDB测试"
        return 0
    fi
    
    echo "🍃 测试MongoDB数据库连接..."
    
    # 尝试使用mongosh
    if command -v mongosh &> /dev/null; then
        MONGO_CMD="mongosh"
    else
        MONGO_CMD="mongo"
    fi
    
    # 测试连接
    if $MONGO_CMD --host $MONGODB_HOST:$MONGODB_PORT -u $MONGODB_USER -p $MONGODB_PASSWORD --authenticationDatabase admin --eval "db.runCommand('ping')" &> /dev/null; then
        echo "✅ MongoDB连接成功"
        
        # 列出数据库
        echo "📋 MongoDB数据库列表:"
        $MONGO_CMD --host $MONGODB_HOST:$MONGODB_PORT -u $MONGODB_USER -p $MONGODB_PASSWORD --authenticationDatabase admin --quiet --eval "db.adminCommand('listDatabases').databases.forEach(function(db) { print('  - ' + db.name); })"
        
        # 检查场景数据库
        echo "📊 检查场景数据库集合:"
        $MONGO_CMD --host $MONGODB_HOST:$MONGODB_PORT -u $MONGODB_USER -p $MONGODB_PASSWORD --authenticationDatabase admin civil_code_scenarios --quiet --eval "db.getCollectionNames().forEach(function(col) { print('  - ' + col); })" 2>/dev/null || echo "  暂无集合"
    else
        echo "❌ MongoDB连接失败"
        return 1
    fi
}

# 测试Redis连接
test_redis() {
    if [ "$SKIP_REDIS" = true ]; then
        echo "⏭️  跳过Redis测试"
        return 0
    fi
    
    echo "🔴 测试Redis数据库连接..."
    
    # 测试连接
    if redis-cli -h $REDIS_HOST -p $REDIS_PORT -a $REDIS_PASSWORD ping | grep -q "PONG"; then
        echo "✅ Redis连接成功"
        
        # 获取Redis信息
        echo "📊 Redis信息:"
        redis-cli -h $REDIS_HOST -p $REDIS_PORT -a $REDIS_PASSWORD info server | grep "redis_version" | head -1
        
        # 检查数据库使用情况
        echo "📈 数据库使用情况:"
        for db in {0..15}; do
            keys_count=$(redis-cli -h $REDIS_HOST -p $REDIS_PORT -a $REDIS_PASSWORD -n $db dbsize 2>/dev/null || echo "0")
            if [ "$keys_count" != "0" ]; then
                echo "  - DB$db: $keys_count keys"
            fi
        done
    else
        echo "❌ Redis连接失败"
        return 1
    fi
}

# 测试Elasticsearch连接
test_elasticsearch() {
    echo "🔍 测试Elasticsearch连接..."
    
    # 测试连接
    if curl -s "http://$ELASTICSEARCH_HOST:$ELASTICSEARCH_PORT" > /dev/null; then
        echo "✅ Elasticsearch连接成功"
        
        # 获取集群信息
        echo "📊 Elasticsearch信息:"
        curl -s "http://$ELASTICSEARCH_HOST:$ELASTICSEARCH_PORT" | jq -r '.version.number' 2>/dev/null || echo "  版本信息获取失败"
        
        # 检查索引
        echo "📋 索引列表:"
        curl -s "http://$ELASTICSEARCH_HOST:$ELASTICSEARCH_PORT/_cat/indices?v" 2>/dev/null | head -10 || echo "  暂无索引"
    else
        echo "❌ Elasticsearch连接失败"
        return 1
    fi
}

# 测试Neo4j连接
test_neo4j() {
    echo "🕸️  测试Neo4j数据库连接..."
    
    # 测试HTTP接口
    if curl -s -u "$NEO4J_USER:$NEO4J_PASSWORD" "http://$NEO4J_HOST:7475/db/system/tx/commit" \
        -H "Content-Type: application/json" \
        -d '{"statements":[{"statement":"RETURN 1 as result"}]}' > /dev/null; then
        echo "✅ Neo4j连接成功"
        
        # 获取数据库信息
        echo "📊 Neo4j信息:"
        curl -s -u "$NEO4J_USER:$NEO4J_PASSWORD" "http://$NEO4J_HOST:7475/db/system/tx/commit" \
            -H "Content-Type: application/json" \
            -d '{"statements":[{"statement":"CALL dbms.components() YIELD versions UNWIND versions as version RETURN version"}]}' \
            | jq -r '.results[0].data[0].row[0]' 2>/dev/null || echo "  版本信息获取失败"
        
        # 检查节点数量
        echo "📈 数据库统计:"
        result=$(curl -s -u "$NEO4J_USER:$NEO4J_PASSWORD" "http://$NEO4J_HOST:7475/db/neo4j/tx/commit" \
            -H "Content-Type: application/json" \
            -d '{"statements":[{"statement":"MATCH (n) RETURN count(n) as nodeCount"}]}' \
            | jq -r '.results[0].data[0].row[0]' 2>/dev/null || echo "0")
        echo "  - 节点数量: $result"
    else
        echo "❌ Neo4j连接失败"
        return 1
    fi
}

# 初始化数据库
init_databases() {
    echo "🔧 开始数据库初始化..."
    
    # 初始化MySQL数据库
    echo "📊 初始化MySQL数据库结构..."
    
    # 执行用户服务的迁移脚本
    if [ -f "civil-code-user-service/src/main/resources/db/migration/V1__Create_user_tables.sql" ]; then
        echo "  执行用户表创建脚本..."
        mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < "civil-code-user-service/src/main/resources/db/migration/V1__Create_user_tables.sql" || echo "  ⚠️  用户表可能已存在"
    fi
    
    # 执行初始数据脚本
    if [ -f "civil-code-user-service/src/main/resources/db/migration/V2__Insert_initial_data.sql" ]; then
        echo "  执行初始数据插入脚本..."
        mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < "civil-code-user-service/src/main/resources/db/migration/V2__Insert_initial_data.sql" || echo "  ⚠️  初始数据可能已存在"
    fi
    
    # 执行学习服务迁移脚本
    if [ -f "civil-code-learning-service/src/main/resources/db/migration/V1__Create_learning_tables.sql" ]; then
        echo "  执行学习表创建脚本..."
        mysql -h $MYSQL_HOST -P $MYSQL_PORT -u $MYSQL_USER -p$MYSQL_PASSWORD $MYSQL_DATABASE < "civil-code-learning-service/src/main/resources/db/migration/V1__Create_learning_tables.sql" || echo "  ⚠️  学习表可能已存在"
    fi
    
    echo "✅ 数据库初始化完成"
}

# 生成测试报告
generate_report() {
    echo ""
    echo "📋 数据库连接测试报告"
    echo "========================"
    
    test_mysql && echo "✅ MySQL: 连接正常" || echo "❌ MySQL: 连接失败"
    test_mongodb && echo "✅ MongoDB: 连接正常" || echo "❌ MongoDB: 连接失败"
    test_redis && echo "✅ Redis: 连接正常" || echo "❌ Redis: 连接失败"
    test_elasticsearch && echo "✅ Elasticsearch: 连接正常" || echo "❌ Elasticsearch: 连接失败"
    test_neo4j && echo "✅ Neo4j: 连接正常" || echo "❌ Neo4j: 连接失败"
    
    echo ""
    echo "📊 测试完成时间: $(date '+%Y-%m-%d %H:%M:%S')"
    echo "🎯 如有连接失败，请检查Docker服务是否正常运行"
}

# 主执行流程
main() {
    echo "开始执行数据库连接测试..."
    echo ""
    
    check_tools
    echo ""
    
    # 测试所有数据库连接
    test_mysql
    echo ""
    
    test_mongodb
    echo ""
    
    test_redis
    echo ""
    
    test_elasticsearch
    echo ""
    
    test_neo4j
    echo ""
    
    # 初始化数据库（如果需要）
    if [ "$1" = "--init" ] || [ "$1" = "-i" ]; then
        init_databases
        echo ""
    fi
    
    # 生成测试报告
    generate_report
    
    echo ""
    echo "🎉 数据库连接测试完成！"
    echo "如需初始化数据库，请运行: $0 --init"
}

# 执行主程序
main "$@"