@echo off
echo ========================================
echo WMC Backend Compilation Test
echo ========================================

echo.
echo Step 1: Cleaning project...
call mvn clean

echo.
echo Step 2: Compiling project...
call mvn compile

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo SUCCESS! Compilation completed.
    echo ========================================
    echo.
    echo Step 3: Building project...
    call mvn package -DskipTests
    
    if %ERRORLEVEL% EQU 0 (
        echo.
        echo ========================================
        echo SUCCESS! Build completed.
        echo ========================================
        echo.
        echo You can now run: mvn spring-boot:run
    ) else (
        echo.
        echo ========================================
        echo BUILD FAILED!
        echo ========================================
    )
) else (
    echo.
    echo ========================================
    echo COMPILATION FAILED!
    echo ========================================
    echo.
    echo Please check the error messages above.
)

pause
