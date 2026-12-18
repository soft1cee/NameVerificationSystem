@echo off
title Name Verification System
where java >nul 2>nul
if errorlevel 1 (
  echo Java was not found. Install JDK 21 and try again.
  pause
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found.
  echo Open this folder in IntelliJ IDEA, import the Maven project, then run NameVerificationApplication.java.
  pause
  exit /b 1
)
mvn spring-boot:run
pause
