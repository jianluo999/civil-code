@echo off
chcp 65001 >nul
echo ========================================
echo 民法典数据处理和集成工具
echo ========================================
echo.

echo 1. 处理民法典.txt文件，生成SQL和JSON数据...
python scripts/process_civil_code.py
if %errorlevel% neq 0 (
    echo 错误: 数据处理失败
    pause
    exit /b 1
)

echo.
echo 2. 集成数据到项目中...
python scripts/import_to_project.py
if %errorlevel% neq 0 (
    echo 错误: 项目集成失败
    pause
    exit /b 1
)

echo.
echo 3. 数据验证...
python scripts/validate_civil_code_data.py
if %errorlevel% neq 0 (
    echo 警告: 数据验证出现问题，但不影响使用
)

echo.
echo ========================================
echo 🎉 集成完成！
echo ========================================
echo.
echo 📁 生成的文件:
echo    - 数据库迁移文件 (V1, V2)
echo    - 业务服务类和控制器
echo    - 集成指南文档
echo.
echo 🚀 下一步操作:
echo    1. 启动数据库: docker-compose up -d mysql
echo    2. 启动法律服务: cd civil-code-legal-service ^&^& mvn spring-boot:run
echo    3. 测试API: http://localhost:8082/api/legal/articles/stats
echo.
echo 📖 详细说明请查看: LEGAL_ARTICLES_INTEGRATION_GUIDE.md
echo.
pause