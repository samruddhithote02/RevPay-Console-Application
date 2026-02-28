@echo off
echo ===== Running JUnit Tests =====
call mvn clean test
if %ERRORLEVEL% NEQ 0 (
    echo Tests failed or Maven error occurred!
    pause
    exit /b 1
)
echo.
echo ===== Tests Completed =====
echo.
pause
