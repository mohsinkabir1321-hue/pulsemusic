# PulseMusic (Android Music Streaming App)

Spotify-style Android music streaming application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Hilt**, **Room**, **DataStore**, **Retrofit**, **Coil**, and **AndroidX Media3 (ExoPlayer + MediaSessionService)**.

## Included Features
- **Online Streaming**: Default pluggable `MusicRepository` wired to the public, legal **Audius REST API v1** (no API key required for read-only discovery & streaming).
- **Local Audio Files**: Scan and play MP3 / FLAC / M4A files from the device via `MediaStore`.
- **Home Screen**: Time-based greeting, genre filter chips, recently played carousel, and trending tracks with skeleton loading & retry states.
- **Search & Discovery**: Debounced search bar plus browsable genre cards.
- **Full-Screen Now Playing**: Artwork, interactive seek bar, play/pause, next/previous, shuffle, repeat (Off/All/One), favorite toggle, and sleep timer.
- **Persistent Mini-Player**: Docked above bottom navigation with progress bar and quick controls.
- **Library**: Liked songs, custom playlists (create/delete), and local file scanner.
- **Background Playback**: `MediaSessionService` with lock-screen controls, media notifications, audio focus handling, and Bluetooth/headset support.
- **Settings**: Streaming quality selector and equalizer toggle saved via DataStore.

## How to Build & Install the APK on Your Android Phone

### 1. Open in Android Studio
1. Extract `PulseMusic-Android.zip`.
2. Open **Android Studio** (Ladybug or newer recommended).
3. Choose **File → Open** and select the extracted `PulseMusic` folder.
4. Let Gradle sync automatically (requires JDK 17 and Android SDK 35).

### 2. Optional API Keys
Copy `local.properties.example` values into your `local.properties` if you want to customize `AUDIUS_APP_NAME` or add future providers like `JAMENDO_CLIENT_ID`. Audius read-only streaming works out of the box with no key.

### 3. Build the APK
- **From Android Studio**: Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
- **From Terminal**:
  ```bash
  ./gradlew assembleDebug
  ```
  The installable APK will be generated at:
  `app/build/outputs/apk/debug/app-debug.apk`

### 4. Install on Your Phone
- **USB (ADB)**: Enable *Developer options → USB debugging* on your Android phone, connect via USB, and run:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- **Manual Transfer**: Copy `app-debug.apk` to your phone, open it in the Files app, allow *Install unknown apps*, and tap **Install**.

## Adding Another Legal Music Source
Implement `com.pulsemusic.domain.repository.MusicRepository` (or add a secondary Retrofit service inside `data/remote/`) and swap the binding in `di/AppModule.kt` (`RepositoryModule`). The Compose UI, Room library, and Media3 player require zero changes.
