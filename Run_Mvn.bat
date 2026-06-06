@echo off
cd /d "%~dp0"
echo در حال اجرای سرویس Javalin روی پورت 7000...
mvn exec:java
pause