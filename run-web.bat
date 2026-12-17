@echo off
cd /d %~dp0
if not exist data mkdir data
mvn spring-boot:run
pause
