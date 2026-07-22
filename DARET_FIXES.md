# Daret 1.1.0 — audit and fixes

## Critical fixes completed

- Fixed inconsistent RSVP values (`present`, `absent`, `maybe`, `unanswered`) so dashboard counts and invitation responses now match.
- Fixed event detail loading that created long-running nested Flow collectors.
- Made event, member and rotation writes transactional with Room.
- Prevented menu loss when approving a date or location suggestion.
- Prevented repeated completion taps from incrementing a host twice.
- Fixed rotation exchange, reassign, skip and postpone behavior.
- Removed stale rotation rows when deleting a member.
- Preserved dish mappings when duplicating an event.
- Added input cleanup and non-negative accompanying-guest validation.
- Fixed Google Maps fallback when no compatible map application exists.
- Centralized the public invitation URL in `BuildConfig`.
- Added HTTPS and custom-scheme invitation deep links.

## UX and branding improvements

- Added the Daret launcher identity and Moroccan green/terracotta/cream visual system.
- Improved the dashboard hierarchy, notification badge and menu cards.
- Added an accessible member profile editor from the dashboard.
- Reworked avatar selection to use local assets/keys instead of broken remote image URLs.
- Fixed the preloader contrast and changed remaining visible branding to “Daret”.
- Added a real menu carousel based on the selected event dishes.
- Restricted the seeded dish catalogue to large Moroccan sharing dishes.
- Added the Africa/Casablanca timezone to countdown and host-fairness calculations.
- Fixed past-event handling for events that already ended earlier the same day.
- Excluded inactive and temporarily unavailable members from fairness suggestions.

## Build cleanup

- Removed unused Firebase, Gemini, Retrofit, Moshi, OkHttp, Coil, navigation and screenshot-test dependencies.
- Removed the invalid custom debug-keystore requirement.
- Added optional environment-based release signing.
- Standardized the project on Java 17, Android SDK 35, Gradle 8.9 and AGP 8.7.3.
- Added an automatic GitHub Actions APK build.
- Removed the obsolete Robolectric sample test and misleading Gemini API setup.

## Checks performed in this workspace

- Kotlin delimiter and duplicate named-argument scan: passed.
- Android XML parsing: passed.
- Resource-reference scan: no missing drawable or string resources.
- Removed references to deleted networking, Firebase and screenshot-test libraries.
- ZIP integrity check is performed when the delivery archive is created.

## Not compiled in this workspace

An APK could not be compiled here because this execution environment does not contain Gradle or the Android SDK/build tools. The source includes a repeatable Android Studio build path and a GitHub Actions workflow that generates `app-debug.apk`.

## Remaining product work for a shared group app

The app is currently an offline/local MVP. To make invitations and RSVPs update for every friend on separate phones, add:

1. Shared authentication and roles.
2. A hosted database/backend.
3. A public web invitation page.
4. Push or WhatsApp Business notifications.
5. Server-side authorization for admin actions.
