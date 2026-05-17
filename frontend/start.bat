@echo off
echo 正在检查并释放3002端口...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3002"') do (
    echo 杀死进程 %%a
    taskkill /f /pid %%a
)
timeout /t 2 /nobreak >nul
echo 启动前端服务（端口3002）...
if not exist "node_modules" (
    echo 正在安装依赖...
    npm install
)
npm run serve
pause
