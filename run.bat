@echo off
rem Compiles the Java files and starts U PARK.  Double-click this file.
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
  echo.
  echo Compile failed. Make sure the JDK is installed ^(java 17 or newer^).
  pause
  exit /b 1
)
del sources.txt
echo.
java -cp out upark.Main
pause
