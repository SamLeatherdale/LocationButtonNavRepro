# LocationButtonNavRepro

Minimal standalone Android project reproducing an exit-transition overlay bug with `androidx.core.locationbutton:locationbutton-compose:1.0.0-alpha01` inside a Jetpack Compose `NavHost` on Android 17 (API 37).

No workaround is included in this project so the bug reproduces out of the box with `NavHost`'s default transitions.

## Bug Summary

When navigating back (`navController.popBackStack()`) from a destination containing `LocationButton` (placed next to a regular `FilledIconButton`), the `FilledIconButton` fades out with the exiting screen, while `LocationButton` stays at 100% opacity floating over the previous screen until `NavHost`'s exit transition finishes (~700 ms).

In `1.0.0-alpha01`, `RemoteLocationButton` calls `SurfaceView.setZOrderOnTop(true)` and only closes `LocationButtonSession` inside `DisposableEffect.onDispose`, which runs after the exit transition finishes.

## Versions

- Gradle: `9.6.0`
- AGP: `9.5.3`
- Kotlin / Compose Compiler: `2.5.0`
- `compileSdk`: `37` (minorApiLevel `2`)
- `targetSdk`: `37`
- `minSdk`: `26`
- JVM Toolchain: `25` (bytecode target `17`)
- `androidx.compose:compose-bom`: `2026.12.00`
- `androidx.activity:activity-compose`: `1.14.0-alpha03`
- `androidx.core:core-ktx`: `1.20.0`
- `androidx.compose.material3:material3`: `1.5.0`
- `androidx.navigation:navigation-compose`: `2.10.2`
- `androidx.core.locationbutton:locationbutton-compose`: `1.0.0-alpha01`

## Expected vs Actual Behavior

- **Expected:** When popping back from the second screen, `LocationButton` fades out together with the rest of the screen and the adjacent `FilledIconButton`.
- **Actual (Android 17 / API 37):** `FilledIconButton` fades out normally, while `LocationButton` remains fully opaque floating on top of the home screen until the exit transition finishes and the destination is disposed.

## How to Reproduce

1. Build and install the debug APK on an Android 17 (API 37) emulator or device:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```
2. Launch **LocationButton Nav Repro**.
3. Tap **Open second screen**.
4. Tap **Pop back** (or press system Back) and compare `LocationButton` with the adjacent `FilledIconButton`.
5. Check Logcat with tag `LocationButtonRepro` for `onPermissionResult` and `onError` callbacks.
