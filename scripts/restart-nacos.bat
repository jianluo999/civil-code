@echo off
echo ====================================
echo 民法典生活游戏 - Nacos服务重启脚本
echo ====================================

echo 1. 停止Nacos容器...
docker-compose stop nacos

echo 2. 移除Nacos容器...
docker-compose rm -f nacos

echo 3. 清理Nacos数据...
docker volume rm civil-code_nacos_data 2>nul
docker volume rm civil-code_nacos_logs 2>nul

echo 4. 重新创建并启动Nacos容器...
docker-compose up -d nacos

echo 5. 等待服务启动...
timeout /t 10 >nul

echo 6. 检查Nacos状态...
docker-compose ps nacos

echo 7. 查看启动日志...
docker-compose logs -f nacos

echo ====================================
echo Nacos重启完成！
echo 管理界面: http://localhost:8848/nacos
echo 用户名: nacos  密码: nacos
echo ====================================
pause