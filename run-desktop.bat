@echo off
cd /d %~dp0
if not exist data mkdir data
mvn javafx:run
pause
