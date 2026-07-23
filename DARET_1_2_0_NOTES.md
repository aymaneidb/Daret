# Daret 1.2.0 — startup stability and brand release

## What changed

- Changed the Room database name from the old `dourna_database` to `daret_database`.
- Increased the Room schema version to 5.
- Enabled destructive fallback for this local MVP so an old incompatible development database cannot crash startup.
- Added a visible recovery screen with a one-tap local database reset instead of closing the app.
- Added `android.useAndroidX=true` and disabled Gradle configuration cache for reliable CI builds.
- Updated the app version to `1.2.0` / version code `3`.
- Applied the Daret alternate mark as the launcher icon.
- Kept the Daret preloader, premium dashboard, profile editor, invitations, RSVP, dishes, rotation, notifications, suggestions and history/statistics screens.

## First installation test

Because earlier debug APKs used a different/incompatible local database, uninstall the old Daret debug app before installing the new APK. This deletes only the demo data stored on that phone.

## Scope

This build is a stable local/offline MVP. True group synchronization across several phones still requires a shared backend, authentication and a hosted invitation page.
