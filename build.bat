@echo off
echo Starting Build...
mvn clean package
if %errorlevel% neq 0 (
    echo.
    echo BUILD FAILED!
    echo Please check the error messages above.
    pause
    exit /b %errorlevel%
)
echo.
echo Build Successful.
pause
