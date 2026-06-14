@echo off
echo === Building Personal Finance ^& Investment Advisor ===

mkdir out 2>nul

dir /s /b src\*.java > sources.txt

javac -d out @sources.txt
if errorlevel 1 (
  echo Compilation FAILED!
  pause
  exit /b 1
)

echo Compilation successful!

echo Main-Class: com.finance.Main > manifest.txt
jar cfm FinanceAdvisor.jar manifest.txt -C out .

echo JAR created: FinanceAdvisor.jar
echo.
echo To run: java -jar FinanceAdvisor.jar
del sources.txt manifest.txt
pause
