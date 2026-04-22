# Testing Guide - Parental Control System

This guide will help you test all components of the system.

## Prerequisites

1. **Node.js** (v18+) installed
2. **Android Studio** with Android SDK
3. **Firebase Project** (for FCM - optional, can mock)
4. **Two Android devices** (or emulators) - one for parent, one for child

## Step 1: Backend Setup

### 1.1 Install Dependencies
```bash
cd backend
npm install
```

### 1.2 Create Environment File
Create `backend/.env`:
```env
PORT=3000
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production
DATABASE_URL="file:./dev.db"
FIREBASE_SERVICE_ACCOUNT_PATH=./path/to/firebase-service-account.json
```

### 1.3 Initialize Database
```bash
cd backend
npx prisma generate
npx prisma migrate dev --name init
```

### 1.4 Start Backend Server
```bash
npm run dev
```

The server should start on `http://localhost:3000`. Test it:
```bash
curl http://localhost:3000/
# Should return: "Parental Control API is running"
```

## Step 2: Test Backend API

### 2.1 Register a Parent Account
```bash
curl -X POST http://localhost:3000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"parent@test.com","password":"test123"}'
```

### 2.2 Login and Get Token
```bash
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"parent@test.com","password":"test123"}'
```

Save the `token` from the response.

### 2.3 Generate Pairing Code
```bash
curl -X POST http://localhost:3000/api/devices/pairing-code \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{"alias":"Test-Child-Phone"}'
```

Save the `pairingCode` from the response.

## Step 3: Android Child App Setup

### 3.1 Update Backend URL
Edit `android-child/app/src/main/java/com/example/device_tracker_child/utils/NetworkManager.kt`:
- Replace `YOUR_BACKEND_IP` with your computer's IP address (e.g., `192.168.1.100`)
- Or use `10.0.2.2` if testing on Android emulator

### 3.2 Build and Install
1. Open `android-child` in Android Studio
2. Build the project
3. Install on the child device/emulator

### 3.3 Initial Setup
1. Launch the app
2. Enter a **Device Alias** (e.g., "Test-Child-Phone")
3. Enter the **Pairing Code** from Step 2.3
4. Click "Pair & Save Alias"
5. Click "Whitelist Battery Optimization" (follow system prompts)
6. Click "Hide App Icon & Start Service"

### 3.4 Verify Stealth Mode
- App icon should disappear from launcher
- Dial `*#007#` in the phone app to reopen
- Check notification tray for "Weather" notification

## Step 4: Android Parent App Setup

### 4.1 Update Backend URL
Edit `android-parent/app/src/main/java/com/example/device_tracker_parent/utils/NetworkManager.kt`:
- Replace `YOUR_BACKEND_IP` with your computer's IP address

### 4.2 Build and Install
1. Open `android-parent` in Android Studio
2. Build the project
3. Install on the parent device/emulator

### 4.3 Test Dashboard
1. Launch the parent app
2. Click "Trigger Sync Now" to send FCM signal to child device
3. View telemetry data (keystrokes, location, usage)

## Step 5: Test Monitoring Features

### 5.1 Test Keystroke Logging
1. On child device, open any app (e.g., Messages, Notes)
2. Type some text
3. Wait 3 minutes for local logging
4. Wait 30 minutes for scheduled sync OR trigger sync from parent app
5. Check parent dashboard for keystroke logs

### 5.2 Test Location Tracking
1. On child device, ensure location permissions are granted
2. Move around (or simulate location in emulator)
3. Wait for sync
4. Check parent dashboard for location history

### 5.3 Test App Usage
1. On child device, use various apps
2. Wait for sync
3. Check parent dashboard for app usage statistics

## Step 6: Test Alert System

### 6.1 Create Keyword Alert
```bash
curl -X POST http://localhost:3000/api/alerts/rules \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "deviceId": "DEVICE_ID_FROM_PAIRING",
    "type": "KEYWORD",
    "value": "test"
  }'
```

### 6.2 Trigger Alert
1. On child device, type the keyword "test" in any app
2. Wait for sync
3. Check parent app for alert notification

## Step 7: Test Data Export

```bash
curl -X GET http://localhost:3000/api/privacy/export/DEVICE_ID \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Troubleshooting

### Backend Issues
- **Port already in use**: Change `PORT` in `.env`
- **Database errors**: Run `npx prisma migrate reset` to reset DB
- **FCM not working**: System will mock FCM if Firebase not configured

### Android Issues
- **Network errors**: Ensure device and computer are on same network
- **Permissions denied**: Grant all required permissions in Settings
- **Service not starting**: Check battery optimization whitelist
- **Accessibility not working**: Enable in Settings > Accessibility

### Testing on Emulator
- Use `10.0.2.2` instead of localhost IP for backend URL
- Enable location simulation in emulator settings
- Test dial-pad trigger: Use emulator's phone app

## Quick Test Script

Save this as `test-backend.sh`:

```bash
#!/bin/bash
BASE_URL="http://localhost:3000/api"

# Register
echo "Registering parent..."
REGISTER_RESPONSE=$(curl -s -X POST $BASE_URL/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}')
echo $REGISTER_RESPONSE

# Login
echo "Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}')
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo "Token: $TOKEN"

# Generate pairing code
echo "Generating pairing code..."
PAIRING_RESPONSE=$(curl -s -X POST $BASE_URL/devices/pairing-code \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"alias":"Test-Device"}')
echo $PAIRING_RESPONSE
```

Run with: `chmod +x test-backend.sh && ./test-backend.sh`
