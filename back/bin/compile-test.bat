@echo off
echo Testing compilation...
echo.

cd /d "C:\Users\anura\Downloads\parcel-prp-backend"

echo Checking if Maven is available...
where mvn >nul 2>&1
if %errorlevel% == 0 (
    echo Maven found, compiling project...
    mvn clean compile
    if %errorlevel% == 0 (
        echo.
        echo ✅ COMPILATION SUCCESSFUL!
        echo.
        echo Starting application...
        mvn spring-boot:run
    ) else (
        echo.
        echo ❌ COMPILATION FAILED!
        echo Check the errors above.
    )
) else (
    echo Maven not found in PATH
    echo Please install Maven or use an IDE to compile and run
)

pause