@echo off
REM ============================================================================
REM Singleton Pattern Demo - Startup Script
REM ============================================================================
REM
REM This script compiles and runs the University Management System demo
REM showing 5 Singleton Pattern implementations.
REM
REM Usage: Run this file to compile and run the demo
REM ============================================================================

echo.
echo ╔════════════════════════════════════════════════════════════════════╗
echo ║    SINGLETON PATTERN DEMO - UNIVERSITY MANAGEMENT SYSTEM          ║
echo ║                  Compile and Run Script                            ║
echo ╚════════════════════════════════════════════════════════════════════╝
echo.

REM Get the project directory
cd /d "%~dp0" || (
    echo ERROR: Could not change to project directory
    pause
    exit /b 1
)

echo [1/3] Checking Java compiler...
javac -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java compiler (javac) not found
    echo Please ensure Java JDK is installed and in PATH
    pause
    exit /b 1
)
echo ✓ Java compiler found

echo.
echo [2/3] Compiling source files...
if not exist target\classes mkdir target\classes

javac -source 8 -target 8 -d target\classes ^
  src\main\java\com\sasi\universitymanagementsystem\singleton\*.java ^
  src\main\java\com\sasi\universitymanagementsystem\demo\*.java 2>nul

if errorlevel 1 (
    echo ERROR: Compilation failed
    echo Running with full error output...
    javac -source 8 -target 8 -d target\classes ^
      src\main\java\com\sasi\universitymanagementsystem\singleton\*.java ^
      src\main\java\com\sasi\universitymanagementsystem\demo\*.java
    pause
    exit /b 1
)
echo ✓ Compilation successful

echo.
echo [3/3] Running the demo...
echo.

REM Run the demo
java -cp target\classes com.sasi.universitymanagementsystem.demo.SingletonDemo

if errorlevel 1 (
    echo.
    echo ERROR: Demo execution failed
    pause
    exit /b 1
)

echo.
echo ╔════════════════════════════════════════════════════════════════════╗
echo ║                    DEMO COMPLETED SUCCESSFULLY                    ║
echo ╚════════════════════════════════════════════════════════════════════╝
echo.
echo Next steps:
echo   1. Read SINGLETON_DEMO_README.md for complete documentation
echo   2. Check QUICK_REFERENCE.txt for presentation talking points
echo   3. Review source files in src/main/java/com/sasi/universitymanagementsystem/
echo.
pause

