@echo off
chcp 65001 >nul
rem ============================================================
rem  宿舍管理系统 —— 一键启动前端（Vue 3 + Element Plus）
rem  2026-09-22 由 Hermes 生成
rem  本机 Node 是解压版放在 D:\Apps\node-v22.20.0-win-x64，
rem  但系统 PATH 要等重开窗口才生效，所以这里显式再设一遍。
rem  前端 dev server 默认 8080，会把 /api 代理到后端 9091（见 vue.config.js）
rem  首次运行会自动 npm install（已配好淘宝镜像，几分钟）
rem ============================================================
setlocal
set "PATH=D:\Apps\node-v22.20.0-win-x64;%PATH%"
cd /d "%~dp0vue"

if not exist "node_modules" (
    echo [1/2] node_modules 不存在，先安装依赖（阿里/淘宝镜像，几分钟）...
    call npm install --registry=https://registry.npmmirror.com
    if errorlevel 1 (
        echo 依赖安装失败，把上面的报错发我
        pause
        exit /b 1
    )
) else (
    echo [1/2] 依赖已存在，跳过 npm install
)

echo.
echo [2/2] 启动前端 dev server（关窗口 = 停止）
echo       前端: http://localhost:8080
echo       后端: http://localhost:9091  ^(要先跑 run-backend.bat^)
echo.
call npm run serve
pause
