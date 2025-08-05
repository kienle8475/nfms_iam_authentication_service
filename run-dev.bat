@echo off
echo Starting IAM Authentication Service with DEV profile...
echo.

REM Set Spring profile to dev
set SPRING_PROFILES_ACTIVE=dev

REM Run with Maven
mvn spring-boot:run -Dspring-boot.run.profiles=dev

pause 