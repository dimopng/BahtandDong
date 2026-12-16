# Baht & Dong — Android App (Kotlin + Jetpack Compose + Material 3)

A native Android travel companion designed with Google's Material 3 / Material You design system and adaptive foldable layouts for the **Samsung Galaxy Z Fold 8** (Cover 10:16, Unfolded Dual-Pane with hinge gutter, and Flex Mode tabletop).

## How to Build Your Installable `.apk`

### Option A: Zero-Install Cloud Build via GitHub (Easiest)
1. Create a free repository on [GitHub](https://github.com/new) and upload all files from this ZIP.
2. Open the **Actions** tab in your GitHub repository.
3. Click **Build Android APK** → **Run workflow** (or wait for the automatic build on push).
4. Once finished (~2 minutes), download **`BahtAndDong-Debug-APK`** from the Artifacts section, unzip it, and install `app-debug.apk` directly on your Galaxy Z Fold 8.

### Option B: Local Build in Android Studio
1. Unzip this folder and open it in **Android Studio** (Ladybug or newer, JDK 17).
2. Let Gradle sync automatically.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Copy `app/build/outputs/apk/debug/app-debug.apk` to your phone and tap to install.
