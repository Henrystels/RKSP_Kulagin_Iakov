@echo off
cd /d "%~dp0ingest-service"
mvn spring-boot:run
pause
