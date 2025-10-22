@echo off
echo Starting Neighborhood Event Management System...
echo.

echo Starting Backend (Spring Boot)...
start "NEMS Backend" cmd /k "cd backend && mvn spring-boot:run"

echo Waiting for backend to start...
timeout /t 10 /nobreak > nul

echo Starting Frontend (React)...
start "NEMS Frontend" cmd /k "cd frontend && npm start"

echo.
echo Both services are starting...
echo Backend will be available at: http://localhost:8080
echo Frontend will be available at: http://localhost:3000
echo.
echo Default login credentials:
echo Admin: admin/admin123
echo Manager: manager/manager123
echo Organizer: organizer/organizer123
echo Resident: resident/resident123
echo.
pause