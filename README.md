# MathQuiz Android App — CLI Build & Run Guide

This repository contains an Android app written in **Kotlin**. This README explains how to **build, install, and run the app from the command line (CLI)** without relying on the Android Studio UI.

> ✅ Works best if this project includes the **Gradle Wrapper** (`./gradlew`, `gradlew.bat`).
> If it doesn’t, generate it or install Gradle—but the wrapper is strongly recommended.

---

## 1) Prerequisites

### Required
- **Java JDK** (recommended: 17 for modern Android Gradle Plugin)
- **Android SDK** (via Android Studio or Android Command Line Tools)
- **ADB / platform-tools**
- (Recommended) **Android Emulator** + a system image, or a **physical device** with USB debugging

### Verify installs
```bash
java -version
adb version
```

---

## 2) Environment Setup

### Android SDK location
You need `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) set to your SDK directory.

#### macOS / Linux (bash/zsh)
```bash
export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"   # macOS (common)
# export ANDROID_SDK_ROOT="$HOME/Android/Sdk"         # Linux (common)

export PATH="$PATH:$ANDROID_SDK_ROOT/platform-tools"
export PATH="$PATH:$ANDROID_SDK_ROOT/emulator"
export PATH="$PATH:$ANDROID_SDK_ROOT/cmdline-tools/latest/bin"
```

#### Windows (PowerShell)
```powershell
setx ANDROID_SDK_ROOT "$env:LOCALAPPDATA\Android\Sdk"
# After reopening the terminal:
$env:Path += ";$env:ANDROID_SDK_ROOT\platform-tools"
$env:Path += ";$env:ANDROID_SDK_ROOT\emulator"
$env:Path += ";$env:ANDROID_SDK_ROOT\cmdline-tools\latest\bin"
```

### Confirm SDK tools are reachable
```bash
sdkmanager --version
adb devices
```

---

## 3) Get Project Info (Module Name, Application ID)

Most projects use an `app` module, but not always.

List modules:
```bash
./gradlew projects
```

Find your `applicationId` (usually in `app/build.gradle(.kts)`):
- `android { defaultConfig { applicationId = "com.example.app" } }`

---

## 4) Build the App (CLI)

### Debug build (APK)
```bash
./gradlew assembleDebug
```

APK output is typically under:
- `app/build/outputs/apk/debug/app-debug.apk`

### Release build (APK)
```bash
./gradlew assembleRelease
```

> If signing is required and not configured, release build may fail. Use debug for local run.

---

## 5) Run on a Physical Android Device (CLI)

### Enable device debugging
On your phone:
1. Settings → About phone → tap **Build number** 7 times (enable Developer Options)
2. Developer Options → **USB debugging** ON
3. Connect USB and accept the prompt “Allow USB debugging”.

### Confirm device is connected
```bash
adb devices
```

You should see a device listed (not `unauthorized`).

### Install the debug build
```bash
./gradlew installDebug
```

### Launch the app (CLI)

#### Option A (recommended): launch by package using Monkey
Replace `com.your.appid` with your `applicationId`:
```bash
adb shell monkey -p com.your.appid -c android.intent.category.LAUNCHER 1
```

#### Option B: launch a specific Activity (if you know it)
```bash
adb shell am start -n com.your.appid/.MainActivity
```

If your Activity has a full name (common), use:
```bash
adb shell am start -n com.your.appid/com.your.appid.MainActivity
```

---

## 6) Run on Android Emulator (CLI)

### (A) Install emulator + system image (one-time)
List packages:
```bash
sdkmanager --list
```

Install platform tools + emulator + a system image (example for API 34 Google APIs x86_64):
```bash
sdkmanager "platform-tools" "emulator" "platforms;android-34" "system-images;android-34;google_apis;x86_64"
```

### (B) Create an AVD (one-time)
List available system images:
```bash
avdmanager list system-images
```

Create an AVD:
```bash
avdmanager create avd -n Pixel_API_34 -k "system-images;android-34;google_apis;x86_64" --device "pixel"
```

### (C) Start the emulator
```bash
emulator -avd Pixel_API_34
```

Wait until it boots, then verify:
```bash
adb devices
```

### (D) Install & run
```bash
./gradlew installDebug
adb shell monkey -p com.your.appid -c android.intent.category.LAUNCHER 1
```

---

## 7) Run Tests (CLI)

### Unit tests (JVM)
```bash
./gradlew test
```

### Instrumentation tests (requires device/emulator)
```bash
./gradlew connectedAndroidTest
```

---

## 8) Clean / Rebuild

```bash
./gradlew clean
./gradlew assembleDebug
```

---

## 9) Common Troubleshooting

### ❌ `adb: command not found`
- Ensure `platform-tools` is installed and added to `PATH`
- Run:
  ```bash
  sdkmanager "platform-tools"
  ```

### ❌ Device shows `unauthorized`
- Unplug/replug USB
- Accept the authorization prompt on the phone
- Try:
  ```bash
  adb kill-server
  adb start-server
  adb devices
  ```

### ❌ Gradle/JDK mismatch (build fails)
- Ensure you’re using the recommended JDK (often 17)
- Check Gradle wrapper:
  ```bash
  ./gradlew -v
  ```

### ❌ “SDK location not found”
- Set `ANDROID_SDK_ROOT` or `ANDROID_HOME`
- Or create `local.properties` in the project root:
  ```properties
  sdk.dir=/absolute/path/to/Android/Sdk
  ```

---

## 10) Handy Commands

Show connected devices:
```bash
adb devices -l
```

Uninstall app:
```bash
adb uninstall com.your.appid
```

View logs:
```bash
adb logcat
```

---

## Notes / Placeholders to Update

Replace the following placeholders in this README:
- `com.your.appid` → your app’s real `applicationId`
- `Pixel_API_34` → your preferred emulator name
- Module name `app` → if your module is different, use:
  ```bash
  ./gradlew :<module>:installDebug
  ```

---

## Quick Start (Most Common)

```bash
export ANDROID_SDK_ROOT=~/Android/Sdk
export PATH="$PATH:$ANDROID_SDK_ROOT/platform-tools"

adb devices
./gradlew installDebug
adb shell monkey -p com.your.appid -c android.intent.category.LAUNCHER 1
```
