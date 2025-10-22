@echo off
echo ========================================
echo  NEMS Setup and Installation Script
echo ========================================
echo.

echo Checking prerequisites...

:: Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher
    pause
    exit /b 1
)
echo ✓ Java is installed

:: Check Node.js
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Node.js is not installed or not in PATH
    echo Please install Node.js 16 or higher
    pause
    exit /b 1
)
echo ✓ Node.js is installed

:: Check Maven
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)
echo ✓ Maven is installed

echo.
echo Installing frontend dependencies...
cd frontend
call npm install
if %errorlevel% neq 0 (
    echo ERROR: Failed to install frontend dependencies
    pause
    exit /b 1
)
echo ✓ Frontend dependencies installed

cd ..
echo.
echo Installing backend dependencies...
cd backend
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo ERROR: Failed to install backend dependencies
    pause
    exit /b 1
)
echo ✓ Backend dependencies installed

cd ..
echo.
echo ========================================
echo  Setup completed successfully!
echo ========================================
echo.
echo Next steps:
echo 1. Make sure MySQL is running
echo 2. Create database 'neighborhood_events'
echo 3. Update database credentials in backend/src/main/resources/application.properties
echo 4. Run start.bat to start the application
echo.
echo Default login credentials:
echo - Admin: admin/admin123
echo - Manager: manager/manager123
echo - Organizer: organizer/organizer123
echo - Resident: resident/resident123
echo.
pause