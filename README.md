# Pokédex Android App

<img src="app/f1f47d57-7766-4a4b-b00e-333d058b777b.png" />

A Kotlin + Jetpack Compose Pokémon browser using MVVM, Retrofit, Room, Hilt, Navigation Compose, and Coil.

## Package
`com.seintseintthu.pokedex`

## Open in Android Studio
1. Extract this ZIP.
2. Open the **Pokedex** folder (the folder containing `settings.gradle.kts`).
3. Install/select JDK 17 if Android Studio asks.
4. Allow Gradle Sync to finish.
5. Run the `app` configuration on an emulator or Android device.

## Features
- Browse Pokémon from PokéAPI
- Search loaded Pokémon by name
- Load additional pages
- Pokémon detail screen with type, abilities, height, weight, and base stats
- Save/remove favorites locally with Room
- MVVM with StateFlow and Hilt dependency injection

## Notes
- Internet permission is included in the manifest.
- `MainActivity.kt` is in `app/src/main/java/com/seintseintthu/pokedex/` and its package declaration matches the manifest entry `.MainActivity`.
- This source bundle does not include the Gradle wrapper JAR. Android Studio can sync and run the project; if command-line Gradle is needed, generate a wrapper from Android Studio/Gradle.
- PokéAPI is a public service; network availability is required for browsing and detail requests.
