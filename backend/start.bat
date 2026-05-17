@echo off
echo 正在检查并释放8002端口...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8002"') do (
    echo 杀死进程 %%a
    taskkill /f /pid %%a
)
timeout /t 2 /nobreak >nul
echo 启动后端服务（端口8002）...
if not exist "target" (
    echo 正在编译项目...
    mvn clean package -DskipTests
)
java -jar target/dispatch-system-1.0.0.jar
pause
