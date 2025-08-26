@echo off
setlocal EnableExtensions EnableDelayedExpansion
chcp 65001 >nul

rem 民法典生活游戏 - 数据库连接测试和初始化脚本 (Windows版)
rem 如法官检验证据般严谨地测试每一个数据库连接

echo 民法典生活游戏 - 数据库连接测试和初始化
echo ==================================================
echo.

rem 配置变量
set MYSQL_HOST=localhost
set MYSQL_PORT=3307
set MYSQL_USER=civilcode
set MYSQL_PASSWORD=civilcode123
set MYSQL_DATABASE=civil_code_game

set MONGODB_HOST=localhost
set MONGODB_PORT=27018
set MONGODB_USER=civilcode
set MONGODB_PASSWORD=civilcode123

set REDIS_HOST=localhost
set REDIS_PORT=6380
set REDIS_PASSWORD=civilcode123

set NEO4J_HOST=localhost
set NEO4J_PORT=7688
set NEO4J_USER=neo4j
set NEO4J_PASSWORD=civilcode123

set ELASTICSEARCH_HOST=localhost
set ELASTICSEARCH_PORT=9201

rem 检查工具是否安装
echo 检查必要工具...

where mysql >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ MySQL客户端未安装，请安装 MySQL Client
    pause
    exit /b 1
)

where curl >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ curl未安装，请安装curl
    pause
    exit /b 1
)

echo ✅ 工具检查完成
echo.

rem 测试MySQL连接
echo 📊 测试MySQL数据库连接...
mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% -e "SELECT 1;" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ MySQL连接成功
    
    rem 检查数据库是否存在
    mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% -e "USE %MYSQL_DATABASE%;" >nul 2>&1
    if %errorlevel% equ 0 (
        echo ✅ 数据库 %MYSQL_DATABASE% 存在
        
        rem 检查表数量
        for /f "usebackq tokens=* delims=" %%i in (`mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = '%MYSQL_DATABASE%';"`) do set "table_count=%%i"
        echo 📈 数据库表数量: !table_count!
        
        rem 列出所有表
        if !table_count! gtr 0 (
            echo 📋 数据库表列表:
            for /f "usebackq tokens=* delims=" %%i in (`mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% -N -e "SELECT table_name FROM information_schema.tables WHERE table_schema = '%MYSQL_DATABASE%';"`) do (
                echo   - %%i
            )
        )
    ) else (
        echo ❌ 数据库 %MYSQL_DATABASE% 不存在
    )
) else (
    echo ❌ MySQL连接失败
)
echo.

rem 测试Redis连接
echo 🔴 测试Redis数据库连接...
where redis-cli >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Redis客户端未安装，跳过Redis测试
) else (
    redis-cli -h %REDIS_HOST% -p %REDIS_PORT% -a %REDIS_PASSWORD% ping >nul 2>&1
    if %errorlevel% equ 0 (
        echo ✅ Redis连接成功
        
        rem 获取Redis信息
        echo 📊 Redis信息:
        for /f "tokens=* delims=" %%i in ('redis-cli -h %REDIS_HOST% -p %REDIS_PORT% -a %REDIS_PASSWORD% info server ^| findstr "redis_version"') do (
            echo   %%i
        )
    ) else (
        echo ❌ Redis连接失败
    )
)
echo.

rem 测试Elasticsearch连接
echo 🔍 测试Elasticsearch连接...
curl -s --connect-timeout 10 --max-time 15 -o nul -w "%%{http_code}" "http://%ELASTICSEARCH_HOST%:%ELASTICSEARCH_PORT%" >temp_es_code.txt 2>nul
set /p es_code=<temp_es_code.txt
del temp_es_code.txt >nul 2>&1
if "!es_code!"=="200" (
    echo ✅ Elasticsearch连接成功
    echo 📊 Elasticsearch信息: HTTP 200 OK
) else (
    echo ❌ Elasticsearch连接失败 (HTTP: !es_code!)
)
echo.

rem 测试Neo4j连接
echo 🕸️  测试Neo4j数据库连接...
curl -s --connect-timeout 10 --max-time 15 -u "%NEO4J_USER%:%NEO4J_PASSWORD%" -H "Content-Type: application/json" -d "{\"statements\":[{\"statement\":\"RETURN 1 as result\"}]}" -o nul -w "%%{http_code}" "http://%NEO4J_HOST%:7475/db/system/tx/commit" >temp_neo_code.txt 2>nul
set /p neo_code=<temp_neo_code.txt
del temp_neo_code.txt >nul 2>&1
if "!neo_code!"=="200" (
    echo ✅ Neo4j连接成功
    echo 📊 Neo4j信息: HTTP 200 OK
) else (
    echo ❌ Neo4j连接失败 (HTTP: !neo_code!)
)
echo.

rem 初始化数据库（如果指定了参数）
if "%1"=="--init" goto init_db
if "%1"=="-i" goto init_db
goto report

:init_db
echo 🔧 开始数据库初始化...
echo 📊 初始化MySQL数据库结构...

rem 执行用户服务的迁移脚本
if exist "civil-code-user-service\src\main\resources\db\migration\V1__Create_user_tables.sql" (
    echo   执行用户表创建脚本...
    mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% %MYSQL_DATABASE% < "civil-code-user-service\src\main\resources\db\migration\V1__Create_user_tables.sql" 2>nul || echo   ⚠️  用户表可能已存在
)

rem 执行初始数据脚本
if exist "civil-code-user-service\src\main\resources\db\migration\V2__Insert_initial_data.sql" (
    echo   执行初始数据插入脚本...
    mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% %MYSQL_DATABASE% < "civil-code-user-service\src\main\resources\db\migration\V2__Insert_initial_data.sql" 2>nul || echo   ⚠️  初始数据可能已存在
)

rem 执行学习服务迁移脚本
if exist "civil-code-learning-service\src\main\resources\db\migration\V1__Create_learning_tables.sql" (
    echo   执行学习表创建脚本...
    mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% %MYSQL_DATABASE% < "civil-code-learning-service\src\main\resources\db\migration\V1__Create_learning_tables.sql" 2>nul || echo   ⚠️  学习表可能已存在
)

echo ✅ 数据库初始化完成
echo.

:report
echo 📋 数据库连接测试报告
echo ========================
echo.

rem 重新测试并生成报告
mysql -h %MYSQL_HOST% -P %MYSQL_PORT% -u %MYSQL_USER% -p%MYSQL_PASSWORD% -e "SELECT 1;" >nul 2>&1
if %errorlevel% equ 0 (echo ✅ MySQL: 连接正常) else (echo ❌ MySQL: 连接失败)

where redis-cli >nul 2>&1 && (redis-cli -h %REDIS_HOST% -p %REDIS_PORT% -a %REDIS_PASSWORD% ping >nul 2>&1 && echo ✅ Redis: 连接正常 || echo ❌ Redis: 连接失败) || echo ⚠️  Redis: 客户端未安装

curl -s --connect-timeout 5 --max-time 10 -o nul -w "%%{http_code}" "http://%ELASTICSEARCH_HOST%:%ELASTICSEARCH_PORT%" >temp_es_final.txt 2>nul
set /p es_final=<temp_es_final.txt
del temp_es_final.txt >nul 2>&1
if "!es_final!"=="200" (echo ✅ Elasticsearch: 连接正常) else (echo ❌ Elasticsearch: 连接失败)

curl -s --connect-timeout 5 --max-time 10 -u "%NEO4J_USER%:%NEO4J_PASSWORD%" -H "Content-Type: application/json" -d "{\"statements\":[{\"statement\":\"RETURN 1 as result\"}]}" -o nul -w "%%{http_code}" "http://%NEO4J_HOST%:7475/db/system/tx/commit" >temp_neo_final.txt 2>nul
set /p neo_final=<temp_neo_final.txt
del temp_neo_final.txt >nul 2>&1
if "!neo_final!"=="200" (echo ✅ Neo4j: 连接正常) else (echo ❌ Neo4j: 连接失败)

echo.
echo 📊 测试完成时间: %date% %time%
echo 🎯 如有连接失败，请检查Docker服务是否正常运行
echo.
echo 🎉 数据库连接测试完成！
echo 如需初始化数据库，请运行: %0 --init
echo.
pause