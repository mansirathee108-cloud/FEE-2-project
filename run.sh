#!/bin/bash
# Run script for Oakridge Server
# Compiles all Java files and runs the server with health check

set -e

echo "=== Oakridge Server Build & Run ==="

# Configuration
JAR="mariadb-java-client.jar"
SRC_DIR="src/main/java"
TEST_DIR="src/test/java"
OUT_DIR="out"
MAIN_CLASS="com.oakridge.OakridgeServer"
TEST_CLASS="com.oakridge.IntegrationTest"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Step 1: Check JAR exists
if [ ! -f "$JAR" ]; then
    echo -e "${RED}ERROR: $JAR not found!${NC}"
    exit 1
fi

# Step 2: Create output directory
mkdir -p "$OUT_DIR"

# Step 3: Compile all source files
echo -e "${YELLOW}Compiling source files...${NC}"
find "$SRC_DIR" -name "*.java" | xargs javac -cp ".:$JAR" -d "$OUT_DIR"
if [ $? -ne 0 ]; then
    echo -e "${RED}Compilation failed!${NC}"
    exit 1
fi
echo -e "${GREEN}Source compilation successful${NC}"

# Step 4: Compile test files
echo -e "${YELLOW}Compiling test files...${NC}"
find "$TEST_DIR" -name "*.java" | xargs javac -cp ".:$JAR:$OUT_DIR" -d "$OUT_DIR"
if [ $? -ne 0 ]; then
    echo -e "${RED}Test compilation failed!${NC}"
    exit 1
fi
echo -e "${GREEN}Test compilation successful${NC}"

# Step 5: Run integration tests
echo -e "${YELLOW}Running integration tests...${NC}"
java -cp ".:$JAR:$OUT_DIR" $TEST_CLASS
TEST_RESULT=$?

if [ $TEST_RESULT -ne 0 ]; then
    echo -e "${RED}Integration tests failed!${NC}"
    exit 1
fi
echo -e "${GREEN}Integration tests passed!${NC}"

# Step 6: Start server in background
echo -e "${YELLOW}Starting server...${NC}"
java -cp ".:$JAR:$OUT_DIR" $MAIN_CLASS &
SERVER_PID=$!

# Step 7: Health check - wait for server to be ready
echo -e "${YELLOW}Waiting for server to start...${NC}"
for i in {1..30}; do
    if curl -s http://localhost:8081/api/health > /dev/null 2>&1; then
        echo -e "${GREEN}Server is running on http://localhost:8081${NC}"
        break
    fi
    sleep 1
    if [ $i -eq 30 ]; then
        echo -e "${RED}Server failed to start within 30 seconds${NC}"
        kill $SERVER_PID 2>/dev/null
        exit 1
    fi
done

# Step 8: Keep server running (or add your own logic here)
echo -e "${GREEN}Server started successfully (PID: $SERVER_PID)${NC}"
echo "Press Ctrl+C to stop the server"

# Wait for server process
wait $SERVER_PID