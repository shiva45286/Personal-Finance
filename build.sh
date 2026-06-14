#!/bin/bash
echo "=== Building Personal Finance & Investment Advisor ==="

# Create output dirs
mkdir -p out

# Find all Java files
find src -name "*.java" > sources.txt

# Compile
javac -d out @sources.txt
if [ $? -ne 0 ]; then
  echo "Compilation FAILED!"
  exit 1
fi

echo "Compilation successful!"

# Create JAR with manifest
echo "Main-Class: com.finance.Main" > manifest.txt
jar cfm FinanceAdvisor.jar manifest.txt -C out .

echo "JAR created: FinanceAdvisor.jar"
echo ""
echo "To run: java -jar FinanceAdvisor.jar"
rm -f sources.txt manifest.txt
