# Changelog

## 2026-05-27

### Added

- Added Battery Full Alarm feature under `Settings > Safety`.
- Added foreground battery monitor service.
- Added looping alarm playback when battery reaches 100% while charging.
- Added notification `Silence` action for the current full-charge alarm.
- Added persisted `battery_full_alarm_enabled` preference.
- Added project documentation in `README.md`.
- Added Play Store compliance notes in `PLAYSTORE_COMPLIANCE.md`.
- Added permission setup guide in `PERMISSIONS_GUIDE.md`.
- Added in-app permission guide linked from Home screen `Grant` buttons.
- Added simplified adaptive launcher icon artwork.
- Added Battery Full Alarm as a Home page main feature toggle.
- Added a direct Home/Open App button to the floating settings panel.
- Added visible text labels to floating settings panel actions.
- Added live Granted/Pending status badges to the in-app permission guide.
- Added first-launch app language selection.
- Added Settings option to change the app language.
- Added locale resources for English plus major Indian languages: Hindi, Bengali, Telugu, Marathi, Tamil, Urdu, Gujarati, Kannada, Odia, Malayalam, Punjabi, and Assamese.
- Added resource-backed UI text for Home, Settings, Permissions, Profiles, Targets, Volume Lock, Export/Import, and Privacy screens.

### Changed

- Swipe target capture now uses press, drag, and release.
- Capture overlay now shows live click and swipe previews while placing targets.
- FAB drag handling now owns the touch stream directly so the embedded Compose view does not consume drag gestures.
- Target markers become non-touchable during automation so dispatched gestures reach the app underneath.
- Dragged marker positions now save their center coordinate.
- Automation now waits for each dispatched click or swipe gesture to complete before continuing.
- Updated in-app accessibility, overlay, and privacy disclosures for Play review.
- Added foreground service `specialUse` subtype descriptions in the manifest.
- Fixed overlay marker startup crash caused by marker windows being created before the overlay lifecycle owner existed.
- Floating settings panel now stays attached to the FAB position instead of being independently draggable.
- Permission guide granted status badges now use the green active status color.
- Accessibility permission instructions now point users to `Downloaded apps` or `Installed apps` before selecting the service.
- Onboarding screens now read from localized string resources.
- Replaced remaining hardcoded user-facing text in main feature screens with string resources.
- Updated Play Store compliance notes for supported in-app languages and localized listing guidance.

### Verified

- `.\gradlew.bat :app:compileDebugKotlin`
- `.\gradlew.bat :app:assembleDebug`
