@echo off
chcp 65001 >nul
echo ========================================
echo 民法典数据处理和导入工具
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
echo 2. 数据处理完成，生成的文件:
echo    - scripts/output/civil_code_articles.sql
echo    - scripts/output/civil_code_articles.json
echo    - scripts/output/processing_report.txt
echo.

set /p import_choice="是否要导入数据到数据库? (y/N): "
if /i "%import_choice%"=="y" (
    echo.
    echo 3. 开始导入数据到数据库...
    python scripts/import_civil_code_data.py
    if %errorlevel% neq 0 (
        echo 错误: 数据导入失败
        pause
        exit /b 1
    )
) else (
    echo.
    echo 跳过数据库导入步骤
    echo 你可以稍后运行以下命令导入数据:
    echo python scripts/import_civil_code_data.py
)

echo.
echo ========================================
echo 处理完成!
echo ========================================
pause