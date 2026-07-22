# Build the Daret APK

## Fastest method: Android Studio

1. Open this project folder in Android Studio.
2. Let Gradle sync and install Android SDK 35 when prompted.
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. The debug APK is created at:

   `app/build/outputs/apk/debug/app-debug.apk`

The debug APK can be installed directly on Android for testing.

## Automatic method: GitHub Actions

This project includes `.github/workflows/build-apk.yml`.

1. Create a GitHub repository and upload the project.
2. Open **Actions > Build Daret APK**.
3. Select **Run workflow**.
4. Download the `daret-debug-apk` artifact after the build finishes.

## Release signing

For a production release, provide these environment variables:

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

Then run:

`gradle :app:assembleRelease`

## Public invitation links

The configurable invitation base URL is in `gradle.properties`:

`DARET_INVITE_BASE_URL=https://daretfood.app/invite`

This URL must point to a real deployed invitation website or backend. The Android application alone cannot create a public webpage for people who do not have the app installed.
