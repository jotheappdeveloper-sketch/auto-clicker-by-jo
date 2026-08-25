# Auto Clicker By Jo

Android assistive touch automation utility for user-defined taps, swipes, floating controls, volume lock, and battery full alerts.

## Features

- Floating overlay controller with draggable FAB position.
- Tap the FAB to start or stop automation.
- Long press or fling the FAB to open the overlay tools panel.
- Add click targets directly on top of other apps.
- Add swipe targets with press, drag, and release capture.
- Live capture preview for click points, swipe start/end points, and swipe path.
- Draggable click and swipe markers.
- Markers become non-touchable during automation so gestures reach the app underneath.
- Single-target and multi-target execution modes.
- Per-profile click delay, swipe delay, swipe duration, stop timer, and stop cycle settings.
- Volume lock monitor for selected audio streams.
- Home page Battery Full Alarm toggle that plays the device alarm sound at 100% while charging.
- First-launch app language selection for English and major Indian languages.
- Language can be changed later from `Settings > General > Language`.
- Main feature screens use resource-backed UI text so app-language support can cover Home, Settings, permissions, profiles, targets, volume lock, export/import, and privacy screens.
- Local profile export/import.
- Local-only storage with no analytics or cloud sync.

## Permissions

The app uses these Android permissions and services:

- Accessibility Service: performs only the tap and swipe gestures configured by the user.
- Display Over Other Apps: shows the floating FAB, tools panel, capture overlay, and target markers.
- Foreground Service: keeps overlay, volume lock, and battery alarm monitors active when enabled.
- Notifications: shows running status and monitor notifications.

The app does not read screen text, capture passwords, collect messages, or send user data to a server.

See [PERMISSIONS_GUIDE.md](PERMISSIONS_GUIDE.md) for step-by-step permission setup instructions.

See [PLAYSTORE_COMPLIANCE.md](PLAYSTORE_COMPLIANCE.md) for Play Console declaration notes and sensitive API review guidance.

## Main Workflows

### Choose App Language

1. On first launch, select the language you want to use.
2. Tap `Continue` to start onboarding in that language.
3. To change it later, open `Settings > General > Language`.

### Start Floating Controls

1. Open the app.
2. Grant Accessibility, Overlay, and Notification permissions when prompted.
3. Tap `Start Floating Controls`.
4. Use the floating FAB to start or stop automation.
5. Drag the FAB to reposition it. The position is saved automatically.

### Add A Click Target

1. Open the floating tools panel from the FAB.
2. Tap the add-click control.
3. Tap the desired screen location.
4. A live point preview appears during capture, then the saved marker is shown.

### Add A Swipe Target

1. Open the floating tools panel from the FAB.
2. Tap the add-swipe control.
3. Press at the desired swipe start point.
4. Drag to the desired end point.
5. Release to save the swipe.
6. The capture overlay shows the start point, end point, and path while dragging.

### Battery Full Alarm

1. Open `Settings`.
2. Enable `Battery Full Alarm` from the Home page, or go to `Settings > Safety`.
3. When the device reaches 100% while charging, the app plays the default alarm sound.
4. Use the notification `Silence` action to stop the current alarm until the next charge cycle.

## Build

From the project root:

```powershell
.\gradlew.bat :app:assembleDebug
```

The debug APK is generated under:

```text
app/build/outputs/apk/debug/
```

## Tech Stack

- Kotlin
- Jetpack Compose
- Hilt
- Room
- DataStore Preferences
- Android Accessibility Service
- Android overlay windows via `WindowManager`

## Notes

- Battery Full Alarm must stay enabled in Settings to keep monitoring.
- Overlay markers are intentionally touchable while editing and non-touchable while automation is running.
- Swipe capture is drag-based, not two separate taps.
