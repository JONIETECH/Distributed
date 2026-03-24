@echo off
REM Batch script to compile all Java files
echo Compiling Java files...
cd /d "%~dp0src"
javac *.java
if %ERRORLEVEL% EQU 0 (
    echo.
    echo Compilation successful!
    echo.
    echo To run the project:
    echo 1. Open a terminal and run: java SequencerServer
    echo 2. In other terminals, run: java TestSequencer TestGroup localhost 1099 "Instance-N"
) else (
    echo Compilation failed!
)
pause

