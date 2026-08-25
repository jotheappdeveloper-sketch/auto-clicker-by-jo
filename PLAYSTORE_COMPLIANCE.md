# Play Store Compliance Notes

Last updated: 2026-05-27

This document summarizes the app's Google Play compliance posture and the declarations that should be kept consistent in Play Console.

## App Summary

Auto Clicker By Jo is a user-controlled assistive touch automation app. Users manually define tap and swipe targets, then explicitly start automation through the app or visible floating controls. The app also includes user-enabled volume lock monitoring and a battery full alarm.

## Sensitive Permissions And APIs

### Accessibility Service API

Use in app:

- Executes only user-created tap and swipe gestures.
- Does not retrieve window content.
- Does not read text, passwords, messages, or payment data.
- Does not capture keystrokes.
- Does not make autonomous decisions or run hidden actions.
- Can be disabled in Android Accessibility settings.

Manifest/config:

- `android:canPerformGestures="true"`
- `android:canRetrieveWindowContent="false"`
- `android:isAccessibilityTool="false"`

Play Console declaration guidance:

- Do not claim the app is an accessibility tool unless the app is specifically positioned and reviewed as disability-support software.
- Declare that the Accessibility API is used for deterministic, user-configured tap/swipe automation.
- Explain that no screen content, text input, or personal data is accessed.

### Display Over Other Apps

Use in app:

- Shows the visible floating FAB.
- Shows the floating tools panel.
- Shows target markers and capture guides.
- Does not record, analyze, or transmit screen content.

User disclosure:

- The onboarding overlay disclosure explains the purpose of the overlay and requires an affirmative continue action.

### Foreground Services

Services:

- `OverlayService`: user-started floating controls and marker overlay.
- `VolumeLockService`: user-enabled volume lock monitor.
- `BatteryFullAlarmService`: user-enabled battery full monitor and alarm.

Manifest status:

- Each service declares `android:foregroundServiceType="specialUse"`.
- Each service includes `android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE` with a specific user-visible use case.
- Foreground services show ongoing notifications while active.

Play Console declaration guidance:

- Declare each foreground service use case in the Foreground Service declaration.
- Emphasize that each service is user-enabled, visible to the user, and tied to core app functionality.
- Do not declare or request `USE_FULL_SCREEN_INTENT`; the battery alarm uses normal notification plus sound playback.

### Notifications

Use in app:

- Shows active overlay/automation status.
- Shows active volume lock monitor status.
- Shows active battery full alarm monitor status.
- Provides a `Silence` action for the current battery full alarm.

### User Data / Data Safety

Data handled locally:

- Automation profile names and timing settings.
- Click target coordinates.
- Swipe start/end coordinates.
- Floating FAB position.
- Marker visibility and animation preferences.
- Volume lock stream settings.
- Battery full alarm enabled/disabled setting.

Data not collected or shared:

- No screen content.
- No text input or keystrokes.
- No passwords, messages, contacts, location, photos, videos, or audio recordings.
- No analytics.
- No crash reporting.
- No server upload or cloud sync.

Recommended Data Safety answer:

- Data collection: No, unless future distribution adds analytics, crash reporting, cloud sync, ads, or remote logging.
- Data sharing: No.
- Data encrypted in transit: Not applicable if no data leaves the device.
- User deletion: Users can clear app data or uninstall. The app also includes Clear All App Data in Settings.

## In-App Compliance Text

Updated app-facing text:

- `AccessibilityDisclosureScreen.kt`
- `LanguageSelectionScreen.kt`
- `OverlayDisclosureScreen.kt`
- `PermissionGuideScreen.kt`
- `PrivacyPolicyScreen.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-hi/strings.xml`
- `app/src/main/res/values-bn/strings.xml`
- `app/src/main/res/values-te/strings.xml`
- `app/src/main/res/values-mr/strings.xml`
- `app/src/main/res/values-ta/strings.xml`
- `app/src/main/res/values-ur/strings.xml`
- `app/src/main/res/values-gu/strings.xml`
- `app/src/main/res/values-kn/strings.xml`
- `app/src/main/res/values-or/strings.xml`
- `app/src/main/res/values-ml/strings.xml`
- `app/src/main/res/values-pa/strings.xml`
- `app/src/main/res/values-as/strings.xml`
- `PERMISSIONS_GUIDE.md`

These screens state the app's sensitive API use, local-only storage model, and user control points.

## Language And Localization

Supported in-app languages:

- English
- Hindi
- Bengali
- Telugu
- Marathi
- Tamil
- Urdu
- Gujarati
- Kannada
- Odia
- Malayalam
- Punjabi
- Assamese

Implementation notes:

- First launch shows a language selection screen before onboarding.
- Users can change the app language later from `Settings > General > Language`.
- The onboarding, sensitive API disclosures, permission guide, privacy policy, and main feature screens use Android string resources.
- English remains the default/fallback locale for any untranslated text.

Play Console listing guidance:

- If localized Play Store listings are added for any of these languages, keep the translated descriptions consistent with the app's narrow positioning: user-configured tap/swipe automation, visible overlay controls, volume lock, and battery full alarm.
- Do not add translated listing claims that imply screen reading, hidden automation, credential access, disability-support status, or autonomous decision-making.
- Keep Accessibility API, overlay, foreground service, Data Safety, and privacy disclosures aligned across English and localized listings.
- If a localized listing is not available for a language, the in-app language option can still be used, but Play Console metadata for that language should not be marked complete until store text and screenshots are reviewed.

## Current Risk Items

- Accessibility automation apps may receive close Play review. Keep Play listing language narrow: user-configured tap/swipe automation only.
- Do not imply the app reads or reacts to screen contents.
- Do not set `isAccessibilityTool="true"` unless the app is explicitly redesigned and submitted as disability-support software.
- Keep foreground service notifications visible and accurate.
- If future features add analytics, crash reporting, ads, cloud backup, account login, or remote logging, update this document, the privacy policy, and Play Console Data Safety before release.

## Reference Policy Pages

- AccessibilityService API policy: https://support.google.com/googleplay/android-developer/answer/10964491
- Permissions and APIs that access sensitive information: https://support.google.com/googleplay/android-developer/answer/9888170
- Foreground service and full-screen intent requirements: https://support.google.com/googleplay/android-developer/answer/13392821
- Android foreground service type requirements: https://developer.android.com/about/versions/14/changes/fgs-types-required
