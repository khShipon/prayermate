# Auto Silent During Prayer — Implementation Guide

This project includes an optional feature to automatically set the device to Silent mode at prayer start and restore the previous ringer mode after a configurable duration. It works in the background, across reboots, and supports the in-app EN/BN language toggle.

Key files
- [AndroidManifest.xml](app/src/main/AndroidManifest.xml:1)
- [SilentModeReceiver.kt](app/src/main/java/com/example/prayermate/auto/SilentModeReceiver.kt:1)
- [AutoSilentScheduler.kt](app/src/main/java/com/example/prayermate/auto/AutoSilentScheduler.kt:1)
- [AutoSilentPrefs.kt](app/src/main/java/com/example/prayermate/auto/AutoSilentPrefs.kt:1)
- [BootReceiver.kt](app/src/main/java/com/example/prayermate/auto/BootReceiver.kt:1)
- [PrayerTimeProvider.kt](app/src/main/java/com/example/prayermate/auto/PrayerTimeProvider.kt:1)
- Settings UI is embedded inside the Prayer screen: [DeenCompanionApp.kt — AutoSilentSettingsCard()](app/src/main/java/com/example/prayermate/DeenCompanionApp.kt:1065)

What was added

1) Permissions & manifest
- Notification policy, modify audio settings, and boot completed.
- Receiver registrations.
See [AndroidManifest.xml](app/src/main/AndroidManifest.xml:1)

2) DND permission flow
- If Notification Policy Access is not granted, the settings card shows a “Grant DND Permission” button which opens the platform settings:
  Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
See [DeenCompanionApp.kt — AutoSilentSettingsCard()](app/src/main/java/com/example/prayermate/DeenCompanionApp.kt:1089)

3) Settings UI (Compose)
- Toggle: Enable Auto Silent
- Default duration (minutes)
- Per-prayer durations: Fajr, Dhuhr, Asr, Maghrib, Isha, Jummah
- Suspend Today (temporary disable)
- Buttons: Save (persists prefs and schedules), Schedule Today (non-persistent reschedule)
All labels are bilingual via LocalStrings. See [DeenCompanionApp.kt](app/src/main/java/com/example/prayermate/DeenCompanionApp.kt:1065)

4) Core scheduling logic
- Uses AlarmManager.setExactAndAllowWhileIdle for precise start/end alarms.
- Stores a CSV snapshot so alarms are rescheduled after reboot.
See [AutoSilentScheduler.scheduleForDay(...)](app/src/main/java/com/example/prayermate/auto/AutoSilentScheduler.kt:23)

5) Receivers
- [SilentModeReceiver.onReceive()](app/src/main/java/com/example/prayermate/auto/SilentModeReceiver.kt:14) handles:
  - ACTION_START_SILENT: save current ringer mode (once) then set RINGER_MODE_SILENT
  - ACTION_END_SILENT: restore previous ringer mode or NORMAL if missing
  - AUTO_SILENT_DAILY_REFRESH: calls scheduler for daily rescheduling
- [BootReceiver](app/src/main/java/com/example/prayermate/auto/BootReceiver.kt:1) reschedules on reboot.

6) Resilience
- Daily refresh alarm at 00:01.
- Reboot rescheduling.
- Unique requestCodes per prayer/day to avoid collisions.

7) UX
- Top app bar shows a bell-off icon when Auto Silent is enabled and not suspended: [TopBar(...)](app/src/main/java/com/example/prayermate/DeenCompanionApp.kt:398)
- “Suspend Today” switch to temporarily pause.

8) Testing instructions

Grant DND and verify silent:
- Open the app → Prayer tab → scroll to Auto Silent card.
- Tap “Grant DND Permission” and allow access.
- Enable “Enable Auto Silent”.
- Set default/per-prayer durations as desired.
- Tap Save or Schedule Today.
- Adjust device time forward (or use debug short times) to hit the next scheduled prayer.
- Verify device goes to Silent at start and restores after duration.

DND denied:
- Disable DND access in system settings.
- App shows permission instructions; auto-silent will not execute.

Change durations:
- Update durations in the card, tap Save, verify next end alarms respect new durations.

Reboot:
- Reboot device. After boot, BootReceiver calls reschedule from stored items.

Manual override:
- Use “Suspend Today” to skip all auto silent actions for the day.

Android versions:
- Tested logic is compatible with Android 9–12+. On Android 12+, exact alarms may require SCHEDULE_EXACT_ALARM app-ops approval (varies by OEM). If exact alarms are restricted, consider WorkManager or user approval for exact alarms.

9) Strings & localization
- All new text is backed by message catalog in code via LocalStrings with EN/BN variants:
  See [Strings data class and EN/BN values](app/src/main/java/com/example/prayermate/DeenCompanionApp.kt:196)

10) Branch & notes
- Recommended branch name: feature/auto-silent-prayer
- If using Git: 
  - git checkout -b feature/auto-silent-prayer
  - Commit changes.
- If you need to integrate real prayer time calculation, replace [PrayerTimeProvider.getTodayPrayerTimes](app/src/main/java/com/example/prayermate/auto/PrayerTimeProvider.kt:21) with your implementation.

Build prerequisites
- Android Gradle Plugin 8.x requires JDK 17. Ensure JAVA_HOME points to a valid JDK 17+.
- If build fails with JAVA_HOME invalid, fix JAVA_HOME or set org.gradle.java.home in gradle.properties.