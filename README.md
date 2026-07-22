# Daret — rotation gourmande entre amis

Daret is a native Android application for a group of friends who take turns hosting a Moroccan meal every 15 days.

## Main features

- Member and profile management
- Editable hosting rotation
- Event date, time, location and Google Maps access
- Large Moroccan shared dishes only
- RSVP statuses and accompanying guests
- Public invitation/deep-link structure
- WhatsApp invitation sharing
- Event history, statistics, suggestions and notifications
- Local Room database with demo data
- Moroccan visual identity, branded launcher icon and preloader

## Included main dishes

The demo catalogue focuses on large dishes intended for sharing: Pastilla, Chwa, Djaj mhamer, Rfissa, Seffa medfouna, Méchoui, Tanjia, Mrouzia, couscous, meat tagines, fish and seafood platters.

## Build an APK

See [`BUILD_APK.md`](BUILD_APK.md). The project includes an automatic GitHub Actions workflow at `.github/workflows/build-apk.yml`.

The debug APK output is:

`app/build/outputs/apk/debug/app-debug.apk`

## Technical stack

- Kotlin
- Jetpack Compose / Material 3
- Room
- Coroutines and Flow
- Android SDK 35
- Java 17
- Gradle 8.9 / Android Gradle Plugin 8.7.3

## Important architecture note

The current database is local to each Android device. Real-time synchronization between all friends requires a shared backend such as Supabase, Firebase or a custom API.

The invitation URL is configurable in `gradle.properties`:

`DARET_INVITE_BASE_URL=https://daretfood.app/invite`

A real public invitation page must be deployed at that address. The app already supports Android deep links, but an APK by itself cannot host a public webpage for people who do not have the app installed.
