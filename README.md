# TuneVie

TuneVie is a personal music server and Android client. The Spring Boot service scans a local music library, stores song metadata in SQLite, and exposes the library over HTTP. The Android app uses Jetpack Compose to browse and play the music, manage playlists and queues, and synchronize its local cache with the server.

## Project layout

- `Springboot/tunevie/` - Spring Boot backend
- `App/` - Android Jetpack Compose client

## Features

- Scan a local music library and extract song metadata
- Browse songs, albums, artists, and genres
- Search the music library
- Create and manage playlists and collections
- Stream or download songs to the Android device
- Queue management and background media playback
- Local playback and library caching
- Playback statistics and configurable server settings

## Requirements

### Backend

- Java 17
- Gradle (the included Gradle wrapper is recommended)

The backend uses Spring Boot, Spring Data JPA, SQLite, and JAudiotagger.

### Android app

- Android Studio
- Android SDK
- An Android device or emulator running Android 8.0 (API 26) or newer

The app uses Kotlin, Jetpack Compose, Room, Retrofit/Moshi, Media3, and Coil.

## Backend setup

1. Open `Springboot/tunevie/src/main/resources/application.properties` and set `music.library-path` to the directory containing the music files:

   ```properties
   music.library-path=C:\\path\\to\\music
   ```

2. Start the server from the backend directory:

   ```powershell
   cd "Springboot\tunevie"
   .\gradlew.bat bootRun
   ```

The API will run on port `8080` by default. Library data is stored in `tunevie.db`, using the SQLite database configured in `application.properties`.

Useful endpoints:

- `GET /api/health` - health check
- `GET /api/library` - library data
- `GET /api/admin/sync` - scan and synchronize the configured music library
- `GET /api/songs/{id}` - song details
- `GET /api/songs/{id}/download` - stream/download a song

## Android setup

1. Open the `App/` directory in Android Studio.
2. Run Gradle sync and build the app.
3. Start or connect an Android device.
4. Run the `app` configuration.
5. In the app settings, configure the server URL, for example:

   ```text
   http://192.168.1.100:8080/
   ```

The URL must be reachable from the Android device. If the backend and app use the same network, replace the example IP address with the backend machine's LAN address.

## Development

Build or test the Android app:

```powershell
cd App
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

Build or test the backend:

```powershell
cd "Springboot\tunevie"
.\gradlew.bat build
.\gradlew.bat test
```