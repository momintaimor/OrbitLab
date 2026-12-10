@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul || (echo Java 17 or newer is required. Put your JDK bin directory on PATH. & pause & exit /b 1)
java -jar "%~dp0OrbitLab-v2.0.jar" %*
if errorlevel 1 (pause & exit /b 1)
