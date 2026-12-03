# OverPlayer

A local-first Android music player built with Kotlin, Jetpack Compose and AndroidX Media3.

## Implemented in this source package

- Device audio library scan, recently-added sorting and song/artist search.
- Local playback with Media3/ExoPlayer and a `MediaSessionService` for background playback and system media controls.
- Play/pause, next/previous, seek, shuffle and repeat controls.
- Full-screen Now Playing with five selectable styles: Neon, Minimal, Vinyl, Wave and Aurora. The selected style is saved locally.
- Album-art lookup through Android MediaStore where artwork is available.
- Persistent favorites, recently-played history and named playlists stored locally on the device.
- Sleep timer that pauses playback while the playback service remains active.
- Android Equalizer and BassBoost audio effects with preset selection and bass control (availability/quality depends on the device audio implementation).
- Bluetooth output route detection, car-mode toggle and per-output-name preset persistence.
- Adaptive UI for different screen sizes and Android versions from API 26 upward.

## Build

Open this directory in Android Studio with JDK 17 and Android SDK Platform 35, or run the GitHub Actions workflow **OverPlayer Android Build**. The workflow builds a debug APK and uploads it as `OverPlayer-debug-apk`.

## Important scope notes

This is a local music player. Online music providers are not bundled: each provider needs its own official API, authorization and licensing. YouTube audio extraction or bypassing YouTube playback restrictions is intentionally not implemented. The current car-mode implementation is an in-app driving-oriented toggle and Bluetooth route awareness; it is not Android Auto certification or a guarantee of automatic vehicle recognition. Bluetooth preset selection is keyed to the reported output device name; device routing behavior varies by manufacturer. Wave artwork is decorative, not a live audio-reactive analyzer. The player UI and code have not yet been compiled or device-tested in this environment.
