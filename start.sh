#!/bin/bash

echo "Starting Cart Offer Application..."
echo ""

echo "Step 1: Starting Mock Server..."
cd mockserver
docker-compose up -d
cd ..

echo "Step 2: Building Application..."
./mvnw clean install -DskipTests

echo "Step 3: Starting Application..."
echo "Application will start on http://localhost:9001"
echo "Press Ctrl+C to stop"
java -jar target/simple-springboot-app-0.0.1-SNAPSHOT.jar

