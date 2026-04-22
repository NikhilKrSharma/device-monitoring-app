# Android Emulator Testing Guide

This guide will help you run and test both Android apps (Child and Parent) in Android Studio emulators.

## Prerequisites

1. **Android Studio** (latest version) - [Download here](https://developer.android.com/studio)
2. **Android SDK** (API 26+ recommended)
3. **Backend server running** (see `TESTING_GUIDE.md`)

## Step 1: Setup Android Studio

### 1.1 Install Android Studio
1. Download and install Android Studio
2. Open Android Studio
3. Go to **Tools → SDK Manager**
4. Install:
   - Android SDK Platform (API 26+)
   - Android SDK Build-Tools
   - Android Emulator
   - Android SDK Platform-Tools

### 1.2 Create Android Virtual Devices (AVDs)

You'll need **TWO emulators** - one for Parent app, one for Child app.

#### Create Child Device Emulator:
1. Go to **Tools → Device Manager**
2. Click **Create Device**
3. Select a device (e.g., **Pixel 5**)
4. Click **Next**
5. Select a system image (e.g., **API 33 - Android 13**)
6. Click **Download** if needed, then **Next**
7. Name it: **"Child Device"**
8. Click **Finish**

#### Create Parent Device Emulator:
1. Repeat the above steps
2. Name it: **"Parent Device"**
3. Click **Finish**

## Step 2: Import Android Projects

### 2.1 Import Child App
1. In Android Studio: **File → Open**
2. Navigate to `android-child` folder
3. Click **OK**
4. Wait for Gradle sync to complete
5. If prompted, click **Sync Now**

### 2.2 Import Parent App
1. Open a **new window**: **File → New → New Window**
2. **File → Open** → Navigate to `android-parent` folder
3. Click **OK**
4. Wait for Gradle sync

## Step 3: Configure Backend URL for Emulator

**Important**: Android emulator uses `10.0.2.2` to access your host machine's `localhost`.

### 3.1 Update Child App NetworkManager
Edit: `android-child/app/src/main/java/com/example/device_tracker_child/utils/NetworkManager.kt`

```kotlin
private val BASE_URL = "http://10.0.2.2:3000/api" // For emulator
// Use your computer's IP (e.g., 192.168.1.100) for physical devices
```

### 3.2 Update Parent App NetworkManager
Edit: `android-parent/app/src/main/java/com/example/device_tracker_parent/utils/NetworkManager.kt`

```kotlin
private val BASE_URL = "http://10.0.2.2:3000/api" // For emulator
```

## Step 4: Build and Run Apps

### 4.1 Start Backend Server First
```bash
cd backend
npm run dev
```
Keep this terminal open. Server should be running on `http://localhost:3000`

### 4.2 Run Child App
1. In Android Studio (Child app project):
   - Select **"Child Device"** from device dropdown (top toolbar)
   - Click **Run** button (green play icon) or press `Shift+F10`
   - Wait for app to install and launch

### 4.3 Run Parent App
1. In Android Studio (Parent app project - second window):
   - Select **"Parent Device"** from device dropdown
   - Click **Run** button
   - Wait for app to install and launch

## Step 5: Initial Setup Flow

### 5.1 Setup Child App (First Time)
1. **Grant Permissions** when prompted:
   - Location permissions
   - Accessibility Service (Settings will open)
   - Usage Stats (Settings will open)
   - Battery Optimization (Settings will open)

2. **Enable Accessibility Service**:
   - App will open Settings
   - Find "System Update Helper" or your app name
   - Toggle it **ON**

3. **Enable Usage Stats**:
   - App will open Settings
   - Find your app in the list
   - Toggle it **ON**

4. **Enter Device Alias**: e.g., "Child-Phone-01"

5. **Get Pairing Code** from Parent app (see next step)

6. **Enter Pairing Code** in Child app

7. **Click "Pair & Save Alias"**

8. **Whitelist Battery Optimization**:
   - Click the button
   - In Settings, find your app
   - Select "Don't optimize"

9. **Hide App Icon**:
   - Click "Hide App Icon & Start Service"
   - App icon will disappear
   - Service starts running

### 5.2 Setup Parent App
1. **Register/Login** (if you have auth implemented)
2. **Generate Pairing Code**:
   - Enter device alias
   - Click "Generate Pairing Code"
   - Copy the code shown
   - Give this code to Child app

## Step 6: Test Features

### 6.1 Test Stealth Mode
1. After hiding icon in Child app, verify:
   - App icon is gone from launcher
   - Open Phone app
   - Dial: `*#007#`
   - Press call button
   - Hidden UI should appear

### 6.2 Test Keystroke Logging
1. On Child device emulator:
   - Open any app (Messages, Notes, etc.)
   - Type some text
   - Wait 3 minutes (or trigger manual sync)

2. On Parent device emulator:
   - Click "Trigger Sync Now"
   - View keystroke logs in dashboard

### 6.3 Test Location Tracking
1. On Child device emulator:
   - Go to **Settings → Location**
   - Enable location
   - In emulator controls, set a mock location:
     - Click **...** (three dots) in emulator toolbar
     - Go to **Location** tab
     - Enter coordinates (e.g., 37.7749, -122.4194)
     - Click **Send**

2. Wait for sync and check Parent dashboard

### 6.4 Test App Usage Tracking
1. On Child device:
   - Use various apps
   - Wait for sync
   - Check Parent dashboard for usage stats

### 6.5 Test On-Demand Sync
1. On Parent app:
   - Click "Trigger Sync Now" button
   - This sends FCM signal to Child app
   - Child app should immediately upload data

## Step 7: Debugging Tips

### 7.1 View Logs
- **Child App**: In Android Studio, open **Logcat** (bottom panel)
- Filter by: `device_tracker_child`
- Look for errors or service status

### 7.2 Check Service Status
- In Child device emulator:
  - Pull down notification shade
  - Look for "Weather" notification (this is the masked service)
  - Click it to refresh content

### 7.3 Test Backend Connection
In Child app Logcat, you should see:
- Network requests to `10.0.2.2:3000`
- Success/failure responses

### 7.4 Common Issues

**Issue**: "Network error" or "Connection refused"
- **Solution**: Ensure backend is running on `localhost:3000`
- Verify emulator can reach host: `adb shell ping 10.0.2.2`

**Issue**: "Accessibility service not working"
- **Solution**: 
  - Go to Settings → Accessibility
  - Ensure service is enabled
  - Restart the app

**Issue**: "Location not updating"
- **Solution**:
  - Grant location permissions
  - Set mock location in emulator controls
  - Check Logcat for location errors

**Issue**: "App crashes on launch"
- **Solution**:
  - Check Logcat for stack trace
  - Ensure all dependencies are installed
  - Try: **Build → Clean Project**, then **Build → Rebuild Project**

## Step 8: Quick Test Checklist

- [ ] Backend server running on port 3000
- [ ] Both emulators started
- [ ] Child app installed and permissions granted
- [ ] Parent app installed
- [ ] Devices paired successfully
- [ ] Child app icon hidden
- [ ] Dial-pad trigger works (`*#007#`)
- [ ] Keystroke logging works
- [ ] Location tracking works
- [ ] App usage tracking works
- [ ] On-demand sync works
- [ ] Parent dashboard shows data

## Alternative: Use Physical Devices

If you prefer testing on physical Android devices:

1. **Enable USB Debugging** on both devices
2. **Connect via USB** to your computer
3. **Update NetworkManager** to use your computer's IP:
   ```kotlin
   private val BASE_URL = "http://192.168.1.XXX:3000/api" // Your computer's IP
   ```
4. Find your IP: 
   - Mac/Linux: `ifconfig | grep "inet "`
   - Windows: `ipconfig`

## Next Steps

Once basic testing works:
1. Test alert system (keyword detection)
2. Test data export
3. Test persistence (reboot device, service should restart)
4. Test battery optimization whitelisting

For more details, see `TESTING_GUIDE.md`
