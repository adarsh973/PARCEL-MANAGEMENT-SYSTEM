@echo off
echo Starting Parcel Management Application...
echo.
echo Java Version:
java -version
echo.
echo Checking if Maven is available...
where mvn >nul 2>&1
if %errorlevel% == 0 (
    echo Maven found, running application...
    mvn spring-boot:run
) else (
    echo Maven not found in PATH
    echo Please install Maven or use an IDE to run the application
    echo.
    echo Alternative: Use your IDE to run ParcelManagementApplication.java
)
pause