#!/bin/bash

# Quick Backend Test Script
# This script tests the basic backend functionality

BASE_URL="http://localhost:3000/api"

echo "=== Testing Parental Control Backend ==="
echo ""

# Test 1: Health Check
echo "1. Testing health endpoint..."
HEALTH=$(curl -s http://localhost:3000/)
echo "Response: $HEALTH"
echo ""

# Test 2: Register Parent
echo "2. Registering parent account..."
REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}')
echo "Response: $REGISTER_RESPONSE"
echo ""

# Test 3: Login
echo "3. Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}')
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
if [ -z "$TOKEN" ]; then
  echo "ERROR: Failed to get token. Response: $LOGIN_RESPONSE"
  exit 1
fi
echo "Token received: ${TOKEN:0:20}..."
echo ""

# Test 4: Generate Pairing Code
echo "4. Generating pairing code..."
PAIRING_RESPONSE=$(curl -s -X POST $BASE_URL/devices/pairing-code \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"alias":"Test-Device-01"}')
echo "Response: $PAIRING_RESPONSE"
PAIRING_CODE=$(echo $PAIRING_RESPONSE | grep -o '"pairingCode":"[^"]*' | cut -d'"' -f4)
DEVICE_ID=$(echo $PAIRING_RESPONSE | grep -o '"deviceId":"[^"]*' | cut -d'"' -f4)
echo "Pairing Code: $PAIRING_CODE"
echo "Device ID: $DEVICE_ID"
echo ""

# Test 5: List Devices
echo "5. Listing devices..."
DEVICES=$(curl -s -X GET $BASE_URL/devices \
  -H "Authorization: Bearer $TOKEN")
echo "Response: $DEVICES"
echo ""

# Test 6: Upload Test Telemetry
echo "6. Uploading test telemetry..."
TELEMETRY_RESPONSE=$(curl -s -X POST $BASE_URL/telemetry/batch \
  -H "Content-Type: application/json" \
  -d "{
    \"deviceId\": \"$DEVICE_ID\",
    \"keystrokes\": [{\"package\": \"com.test\", \"content\": \"hello world\", \"timestamp\": $(date +%s)000}],
    \"locations\": [{\"lat\": 37.7749, \"lng\": -122.4194, \"timestamp\": $(date +%s)000}],
    \"usage\": [{\"package\": \"com.test\", \"duration\": 5000, \"timestamp\": $(date +%s)000}]
  }")
echo "Response: $TELEMETRY_RESPONSE"
echo ""

# Test 7: Get Telemetry
echo "7. Retrieving telemetry..."
TELEMETRY_GET=$(curl -s -X GET "$BASE_URL/telemetry/$DEVICE_ID" \
  -H "Authorization: Bearer $TOKEN")
echo "Response: $TELEMETRY_GET"
echo ""

echo "=== All Tests Complete ==="
echo ""
echo "Next Steps:"
echo "1. Use pairing code '$PAIRING_CODE' in the child app"
echo "2. Device ID: $DEVICE_ID"
echo "3. Token: ${TOKEN:0:30}..."
