# How To Grant Permissions

This guide explains how to grant the permissions needed by Auto Clicker By Jo.

Menu names can vary by Android version and phone brand. If a path is not exact on your device, use Android Settings search for the permission name.

## Required For Tap And Swipe Automation

### 1. Accessibility Service

Accessibility Service is required to execute the tap and swipe gestures you create.

Steps:

1. Open Auto Clicker By Jo.
2. On any permission card, tap `Grant`.
3. The in-app permission guide opens.
4. Tap `Open Accessibility Settings`.
5. Open `Downloaded apps` or `Installed apps` if the service list is not already shown.
6. Find `Auto Clicker Gesture Service` or `Auto Clicker By Jo`.
7. Turn the service on.
8. Read Android's warning screen.
9. Tap `Allow` or `OK`.
10. Return to Auto Clicker By Jo.

Manual path:

```text
Android Settings > Accessibility > Downloaded apps or Installed apps > Auto Clicker Gesture Service > On
```

Important:

- The app uses this service only to perform user-created taps and swipes.
- The app does not retrieve window content, read text, read passwords, or capture keystrokes.
- You can turn this off anytime from Android Accessibility settings.

### 2. Display Over Other Apps

Overlay permission is required to show the floating FAB, tools panel, capture overlay, and target markers.

Steps:

1. Open Auto Clicker By Jo.
2. On any permission card, tap `Grant`.
3. The in-app permission guide opens.
4. Tap `Open Overlay Settings`.
5. Select `Auto Clicker By Jo`.
6. Enable `Allow display over other apps`.
7. Return to Auto Clicker By Jo.

Manual path:

```text
Android Settings > Apps > Special app access > Display over other apps > Auto Clicker By Jo > Allow
```

Important:

- The overlay is visible when active.
- The overlay does not record or analyze screen content.
- You can stop the overlay from the floating tools panel or from the app.

### 3. Notifications

Notification permission is required for foreground service status notifications.

Steps:

1. Open Auto Clicker By Jo.
2. On any permission card, tap `Grant`.
3. The in-app permission guide opens.
4. Tap `Open Notification Settings`.
5. Enable notifications for Auto Clicker By Jo.

Manual path:

```text
Android Settings > Apps > Auto Clicker By Jo > Notifications > Allow notifications
```

Important:

- Notifications show when overlay controls, volume lock, or battery alarm monitoring is active.
- If notifications are disabled, foreground services may not be visible or may not behave as expected.

## Optional Feature Permissions And Settings

### Battery Full Alarm

Battery Full Alarm does not need a separate Android permission, but it needs notifications enabled because it runs as a foreground monitor when turned on.

Steps:

1. Grant notification permission.
2. Open Auto Clicker By Jo.
3. Enable `Battery Full Alarm` from the Home page, or go to `Settings > Safety`.
4. Keep the monitor notification active while using the feature.

Behavior:

- The alarm plays when the device reaches 100% while charging.
- Tap `Silence` in the notification to stop the current alarm until the next charge cycle.
- Disable `Battery Full Alarm` in Settings to stop monitoring.

### Volume Lock

Volume Lock does not need a separate Android permission, but it needs notifications enabled because it runs as a foreground monitor when active.

Steps:

1. Grant notification permission.
2. Open Auto Clicker By Jo.
3. Open `Volume Lock`.
4. Choose the audio streams and target volumes you want to lock.
5. Enable the lock.

Behavior:

- The app monitors selected volume streams locally.
- The app does not record audio.
- Disable the lock to stop the volume monitor.

## Troubleshooting

### Floating FAB Does Not Appear

Check:

- `Display Over Other Apps` is allowed.
- Notification permission is allowed.
- `Start Floating Controls` was tapped in the app.
- Battery saver or background restrictions are not blocking the app.

### Taps Or Swipes Do Not Run

Check:

- Accessibility Service is turned on.
- At least one target is configured.
- The active profile is selected.
- The floating FAB shows the automation start/stop state.
- The app behind the overlay is not blocking accessibility gestures.

### Battery Alarm Does Not Play

Check:

- `Battery Full Alarm` is enabled in Settings.
- Notification permission is allowed.
- Device alarm or notification sound is configured.
- Device is charging and has reached 100%.
- Do Not Disturb or silent mode is not suppressing alarm audio.

### Permission Was Granted But App Still Shows It Missing

Try:

1. Close and reopen Auto Clicker By Jo.
2. Toggle the permission off and on again in Android Settings.
3. Restart the device if Android Settings does not update the permission state.

## Revoking Permissions

Accessibility:

```text
Android Settings > Accessibility > Downloaded apps or Installed apps > Auto Clicker Gesture Service > Off
```

Overlay:

```text
Android Settings > Apps > Special app access > Display over other apps > Auto Clicker By Jo > Off
```

Notifications:

```text
Android Settings > Apps > Auto Clicker By Jo > Notifications > Off
```

After revoking permissions, related features will stop working until permission is granted again.
