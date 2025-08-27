@echo off
echo ========================================
echo 民法典生活游戏 - 后端服务启动脚本
echo ========================================
echo.

echo [1/7] 启动网关服务...
cd civil-code-gateway
start "网关服务" cmd /k "mvn spring-boot:run"
cd ..

echo [2/7] 启动用户服务...
cd civil-code-user-service
start "用户服务" cmd /k "mvn spring-boot:run"
cd ..

echo [3/7] 启动场景服务...
cd civil-code-scenario-service
start "场景服务" cmd /k "mvn spring-boot:run"
cd ..

echo [4/7] 启动案例服务...
cd civil-code-case-service
start "案例服务" cmd /k "mvn spring-boot:run"
cd ..

echo [5/7] 启动学习服务...
cd civil-code-learning-service
start "学习服务" cmd /k "mvn spring-boot:run"
cd ..

echo [6/7] 启动法律服务...
cd civil-code-legal-service
start "法律服务" cmd /k "mvn spring-boot:run"
cd ..

echo [7/7] 等待所有服务启动...
timeout /t 30 /nobreak > nul

echo.
echo ========================================
echo 后端服务启动完成！
echo ========================================
echo 网关服务: http://localhost:8080
echo 用户服务: http://localhost:8081
echo 场景服务: http://localhost:8082
echo 案例服务: http://localhost:8087
echo 学习服务: http://localhost:8086
echo 法律服务: http://localhost:8085
echo ========================================
echo.
echo 现在可以正常使用诉讼模拟等功能了！
echo.
pause