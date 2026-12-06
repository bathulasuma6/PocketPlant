# PocketPlant

Android app to keep a list of my houseplants. Made for the CIS4034-N Mobile App Development ICA at Teesside University.

- Student: Suma Bathula (S3633826)
- Tutor: Julien Cordry

## What works so far

Sprint 1
- US-01: welcome screen with the leaf logo when the app opens
- US-02: the app moves on to the My Plants screen after 1.5 seconds
- US-03: green theme for light and dark mode

Sprint 2
- US-04: My Plants shows the saved plants, newest first
- US-05: add a plant with a common name and a nickname
- US-06: swipe a plant to the left to delete it, with Undo
- US-07: plants are saved on the phone with Room and are still there after a restart

Sprint 3
- US-08: search for a plant by name in the Perenual plant API
- US-09: each search result shows a photo
- US-10: picking a result saves the plant with its watering, sunlight and care level
- US-11: tap a saved plant to open its detail screen
- US-12: a clear message when there is no internet, and a plant can still be added by hand

Sprint 4
- US-13: measure the light next to a plant with the phone's light sensor
- US-14: the app says if the light is too dark, good or too bright for the plant
- US-15: the last reading is saved with the plant and shown on its detail screen
- US-16: a clear message when the phone has no light sensor

Sprint 5 has not started yet.

## How the code is organised

Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, Retrofit and Coil. It follows MVVM.

- `screens/` the five screens (SplashScreen, MyPlantsScreen, AddPlantScreen, PlantDetailScreen, LightMeterScreen)
- `viewmodel/PlantsViewModel.kt` holds the plant list and the add, delete and undo actions
- `viewmodel/SearchViewModel.kt` holds the plant search on the Add Plant screen
- `data/PlantsRepository.kt` sits between the ViewModels and the database and API
- `data/remote/PerenualApi.kt` the Retrofit calls to the Perenual plant API
- `data/Plant.kt` and `data/local/` the Room table, DAO and database
- `data/LightGuide.kt` the rules that turn a lux reading into a light level and advice
- `PocketPlantApp.kt` the navigation between screens

The app only asks for the internet permission. It uses it to search perenual.com and load plant photos.
The light sensor needs no permission.

## How to run

1. Open this folder in Android Studio.
2. Get a free API key from https://perenual.com/docs/api and add this line to `local.properties`:
   `PERENUAL_API_KEY=your_key_here`
3. Wait for the Gradle sync.
4. Press Run on an emulator or phone with Android 10 or newer.

Without a key the app still runs, but the plant search does not work. `local.properties` is not in Git.

Or build from the command line:

```
gradlew.bat assembleDebug
```

Run the unit tests:

```
gradlew.bat testDebugUnitTest
```

## Change note

28 November 2026: after tutor feedback the Sprint 1 and Sprint 2 code was simplified
(one ViewModel, one Plant class, fewer comments). The features did not change.

Sprint 3: plant search with the Perenual API, saved care info and the plant detail screen.
The database moved to version 2 with a migration, so plants saved before are kept.

Sprint 4: light meter screen that uses the phone's light sensor, and the first unit tests.
The database moved to version 3 with a migration, so plants saved before are kept.
