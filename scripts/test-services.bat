@echo off
echo ====================================
echo 民法典生活游戏 - 服务连接测试脚本
echo ====================================

echo.
echo 1. 测试Nacos注册中心...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8848/nacos/' -UseBasicParsing -TimeoutSec 5; if($response.StatusCode -eq 200) { Write-Host '✅ Nacos服务正常 (http://localhost:8848/nacos/)' -ForegroundColor Green } else { Write-Host '❌ Nacos服务异常' -ForegroundColor Red } } catch { Write-Host '❌ Nacos连接失败' -ForegroundColor Red }"

echo.
echo 2. 测试MySQL数据库...
docker exec civil-code-mysql mysql -uroot -pcivilcode123 -e "SELECT 'MySQL连接成功' as status;" 2>nul && echo ✅ MySQL服务正常 (localhost:3307) || echo ❌ MySQL连接失败

echo.
echo 3. 测试Redis缓存...
docker exec civil-code-redis redis-cli -a civilcode123 ping 2>nul && echo ✅ Redis服务正常 (localhost:6380) || echo ❌ Redis连接失败

echo.
echo 4. 测试MongoDB...
docker exec civil-code-mongodb mongosh --quiet --eval "db.adminCommand('ping')" 2>nul && echo ✅ MongoDB服务正常 (localhost:27018) || echo ❌ MongoDB连接失败

echo.
echo 5. 测试Elasticsearch...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:9201/_cluster/health' -UseBasicParsing -TimeoutSec 5; Write-Host '✅ Elasticsearch服务正常 (http://localhost:9201)' -ForegroundColor Green } catch { Write-Host '❌ Elasticsearch连接失败' -ForegroundColor Red }"

echo.
echo 6. 测试RabbitMQ...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:15673/' -UseBasicParsing -TimeoutSec 5; Write-Host '✅ RabbitMQ服务正常 (http://localhost:15673)' -ForegroundColor Green } catch { Write-Host '❌ RabbitMQ连接失败' -ForegroundColor Red }"

echo.
echo 7. 测试MinIO...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:9003/' -UseBasicParsing -TimeoutSec 5; Write-Host '✅ MinIO服务正常 (http://localhost:9003)' -ForegroundColor Green } catch { Write-Host '❌ MinIO连接失败' -ForegroundColor Red }"

echo.
echo ====================================
echo 测试完成！
echo ====================================
echo.
echo 如果所有服务都正常，可以开始启动微服务应用
echo 如果有服务异常，请检查docker-compose状态：
echo   docker-compose ps
echo.
pause