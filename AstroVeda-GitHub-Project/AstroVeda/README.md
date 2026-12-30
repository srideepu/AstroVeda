# AstroVeda

A modern Vedic astrology Android app, built with Kotlin and Jetpack Compose.

## Current starter build
- AstroVeda dark purple and gold visual identity
- Home dashboard
- Bottom navigation: Home, Panchang, Kundli, Profile
- Placeholder feature screens for the next development phase

## Android configuration
- Application ID: `com.astroveda.app`
- Minimum Android: API 23
- Compile / target SDK: 35
- Java / Kotlin target: 17

## Build
Open this project in Android Studio and let Gradle sync. Then run the `app` configuration or use:

```bash
gradle assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

Astrology calculations and personalized predictions are not implemented in this starter UI. They will be added with a verified calculation engine in later phases.
