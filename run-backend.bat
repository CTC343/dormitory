@echo off
chcp 65001 >nul
rem ============================================================
rem  宿舍管理系统 —— 一键启动后端（Spring Boot + MySQL）
rem  2026-09-22 由 Hermes 生成
rem  为什么需要这个 bat：
rem    1) 项目 pom 声明 java.version=11，本机默认 JAVA_HOME 是 JDK 21（跑不起来）
rem    2) 本机没有独立安装 Maven，用的是 IDEA 自带的 Maven
rem  双击即可；停止 = 关掉这个窗口 或 Ctrl+C
rem  数据库：MySQL 8.4.11  D:\mysql（服务 MySQL84），库名 dormitory
rem ============================================================
setlocal
set "JAVA_HOME=D:\Apps\Eclipse Adoptium\jdk-11.0.32.1+1"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MAVEN=D:\IDEA\IntelliJ IDEA 2024.3.7.1\plugins\maven\lib\maven3\bin\mvn.cmd"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8"

cd /d "%~dp0Dormitory_business"
echo ============================================
echo  JAVA_HOME = %JAVA_HOME%
echo  项目目录  = %CD%
echo  启动地址  = http://localhost:9091
echo  账号      = admin / manager1 / stu001 ，密码都是 123456
echo ============================================
echo.
"%MAVEN%" -B spring-boot:run
echo.
echo ---- 后端已退出。若上面有报错，把报错发我 ----
pause
