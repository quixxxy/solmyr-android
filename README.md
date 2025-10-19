# Solmyr - Child Device Checklist Lock

A simple Android parental control app that displays a checklist screen and locks device access until tasks are completed.

## Overview

This is a minimal prototype (MVP) for a child's device (Retroid Mini v2 or any Android tablet). The app shows a list of daily tasks that must be checked off before the device is "unlocked."

**Current Features:**
- 📋 Display checklist items with checkboxes
- 🔒 Lock/unlock status based on checklist completion
- 🚫 Prevents back button navigation when locked
- 🎨 Visual feedback (background color changes when unlocked)
- 📱 Full-screen, distraction-free interface

**Coming Soon:**
- ☁️ Firebase integration for parent-child sync
- 🔐 Real device lock enforcement (LockTask Mode)
- 👨‍👩‍👧 Parent dashboard to manage tasks remotely

## Requirements

- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0 Nougat or higher)
- Target SDK 36
- Kotlin 2.0.21

## Build Instructions

### 1. Clone or Open Project

```bash
cd /Users/quix/dev/solmyr
```

### 2. Sync Gradle Dependencies

In Android Studio:
- File → Sync Project with Gradle Files

Or via command line:
```bash
./gradlew build
```

### 3. Build the App

**Debug build:**
```bash
./gradlew assembleDebug
```

**Release build:**
```bash
./gradlew assembleRelease
```

### 4. Install on Device/Emulator

**Via Android Studio:**
- Click the green "Run" button (▶️)
- Select your target device or emulator

**Via command line:**
```bash
# Install debug build
./gradlew installDebug

# Or manually install APK
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Running the App

1. Launch the app on your Android device or emulator
2. You'll see a checklist with 5 daily tasks:
   - Brush teeth
   - Do homework
   - Feed the dog
   - Clean your room
   - Practice piano

3. Check off each item as completed
4. When all items are checked, the status changes from "LOCKED 🔒" to "UNLOCKED! 🎉"
5. The background color changes from light red (locked) to light green (unlocked)
6. Try pressing the back button when locked - you'll see a toast message preventing exit

## Testing

**Run unit tests:**
```bash
./gradlew test
```

**Run instrumented tests (requires device/emulator):**
```bash
./gradlew connectedAndroidTest
```

**Run a specific test:**
```bash
./gradlew test --tests com.quix.solmyr.ExampleUnitTest
```

## Project Structure

```
app/src/main/
├── java/com/quix/solmyr/
│   └── MainActivity.kt          # Main app logic and UI
├── res/                         # Android resources
│   ├── values/strings.xml       # String resources
│   ├── values/themes.xml        # App theme
│   └── mipmap-*/                # App icons
└── AndroidManifest.xml          # App configuration
```

## Technical Details

### Architecture
- **UI Framework**: Jetpack Compose with Material3
- **Language**: Kotlin
- **State Management**: Compose `remember` and `mutableStateOf`
- **Back Button Handling**: `OnBackPressedCallback` to prevent exits when locked

### Key Components
- `MainActivity` - Main activity that sets up Compose UI and handles back button
- `ChecklistScreen` - Main composable displaying the full UI
- `ChecklistItemRow` - Individual checklist item with checkbox
- `LockStatusIndicator` - Visual status indicator (locked/unlocked)
- `ChecklistItem` - Data class representing a task

### Current Behavior
- **Back Button (Locked)**: Shows toast message, prevents exit
- **Back Button (Unlocked)**: Allows normal app exit
- **State**: Stored in local memory (resets on app restart)

## Future Enhancements

1. **Firebase Integration**
   - Real-time sync between parent and child devices
   - Parent can add/remove/edit tasks remotely
   - Completion status syncs to parent dashboard

2. **LockTask Mode**
   - True kiosk mode implementation
   - Prevent task switching and home button
   - Requires device owner or admin privileges

3. **Persistence**
   - Save checklist state locally (Room database or SharedPreferences)
   - Remember completion status across app restarts

4. **Customization**
   - Parent-configured task lists
   - Reward system integration
   - Time-based auto-reset

## Troubleshooting

**Build fails with Compose errors:**
- Ensure Kotlin version is 2.0.21
- Verify `kotlinCompilerExtensionVersion` matches Compose BOM version

**App doesn't install:**
- Check that device/emulator is running Android 7.0 (API 24) or higher
- Verify USB debugging is enabled

**Back button still exits the app:**
- This is expected when all tasks are completed (unlocked state)
- Uncheck at least one task to re-enable lock behavior

## License

This is a prototype project for parental control purposes.

## Contact

For questions or issues, refer to the project documentation in `CLAUDE.md`.
