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

Sprint 3 has not started yet.

## How the code is organised

Kotlin, Jetpack Compose, Material 3, Navigation Compose and Room. It follows MVVM.

- `screens/` the three screens (SplashScreen, MyPlantsScreen, AddPlantScreen)
- `viewmodel/PlantsViewModel.kt` holds the plant list and the add, delete and undo actions
- `data/PlantsRepository.kt` sits between the ViewModel and the database
- `data/Plant.kt` and `data/local/` the Room table, DAO and database
- `PocketPlantApp.kt` the navigation between screens

The app asks for no permissions and does not use the internet.

## How to run

1. Open this folder in Android Studio.
2. Wait for the Gradle sync.
3. Press Run on an emulator or phone with Android 10 or newer.

Or build from the command line:

```
gradlew.bat assembleDebug
```

## Change note

28 November 2026: after tutor feedback the Sprint 1 and Sprint 2 code was simplified
(one ViewModel, one Plant class, fewer comments). The features did not change.
