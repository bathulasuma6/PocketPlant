# PocketPlant

PocketPlant is an Android app for people who keep houseplants. You save the plants you own, look up their care info, and use the phone's light sensor to check if each plant sits in enough light.

It was made for the CIS4034-N Mobile App Development ICA at Teesside University.

- Student: Suma Bathula (S3633826)
- Tutor: Julien Cordry
- Package: `uk.ac.tees.mad.s3633826.pocketplant`
- Version: 1.0.0 (end of Sprint 5)

## Screenshots

| Welcome | My Plants | Search and add |
|:---:|:---:|:---:|
| <img src="docs/screenshots/splash.png" width="230" alt="Welcome screen"> | <img src="docs/screenshots/my-plants.png" width="230" alt="My Plants list"> | <img src="docs/screenshots/search.png" width="230" alt="Plant search"> |

| Plant detail | Light meter | Dark mode |
|:---:|:---:|:---:|
| <img src="docs/screenshots/detail.png" width="230" alt="Plant detail screen"> | <img src="docs/screenshots/light-meter.png" width="230" alt="Light meter screen"> | <img src="docs/screenshots/dark.png" width="230" alt="My Plants in dark mode"> |

The detail screen with the phone held sideways:

<img src="docs/screenshots/landscape.png" width="620" alt="Plant detail in landscape">

## What the app does

- **Welcome screen.** A short splash with the leaf logo, then the app opens My Plants.
- **My Plants.** The saved plants, newest first, each with a photo, a nickname and its last light result. A plant in the wrong light is marked in red.
- **Add a plant.** Search the Perenual plant database by name and pick a result. The photo, watering, sunlight and care level are saved with the plant. A plant can also be typed in by hand, which works with no internet.
- **Plant detail.** The photo and care info of one plant, its last light reading, and a button to change its nickname.
- **Light meter.** Reads the phone's light sensor in lux and says if the light is too dark, good or too bright for that plant. The reading can be saved with the plant.
- **Delete with Undo.** Swipe a plant to the left to delete it. A message at the bottom offers Undo.
- **Light and dark theme, portrait and landscape.**

## How it meets the assignment brief

| The brief asks for | In PocketPlant |
|---|---|
| Multiple connected screens and a splash screen | 5 screens: Splash, My Plants, Add Plant, Plant Detail, Light Meter. Navigation Compose connects them. |
| Data passed from one screen to another | The plant id is passed in the route (`plant/{plantId}`) to the detail and light meter screens. |
| Screens that fit the screen size and orientation | Lists and long screens scroll. The detail screen changes to a side by side layout in landscape. |
| A mobile device feature | The light sensor (`Sensor.TYPE_LIGHT`). It is only switched on while the Light Meter screen is open, to save battery. |
| Data persistence | A Room database on the phone. Care info from the API is saved with the plant, so it still shows with no internet. |
| A web service | The Perenual plant API, called with Retrofit over HTTPS. |
| Privacy, security and permissions | No account and no personal data. Only the internet permission. HTTPS only. The API key is not in Git. |

## Built with

| Part | Library | Version |
|---|---|---|
| Language | Kotlin | 2.0.21 |
| User interface | Jetpack Compose with Material 3 | Compose BOM 2024.11.00 |
| Navigation | Navigation Compose | 2.8.4 |
| Database | Room (with KSP) | 2.6.1 |
| Web calls | Retrofit with the Gson converter | 2.11.0 |
| Images | Coil | 2.7.0 |
| Tests | JUnit 4 and AndroidX Test | 4.13.2 |

Minimum Android version: 10 (API 29). Target: API 36.

## How the code is organised

The app follows MVVM. Screens only show data and report clicks. ViewModels hold the state. One repository sits between the ViewModels and the data.

```mermaid
flowchart LR
    S[Compose screens] --> VM[PlantsViewModel and SearchViewModel]
    VM --> R[PlantsRepository]
    R --> DB[(Room database)]
    R --> API[Perenual API with Retrofit]
    S --> L[Light sensor]
```

```
app/src/main/java/uk/ac/tees/mad/s3633826/pocketplant/
├── MainActivity.kt            starts the app
├── PocketPlantApp.kt          the navigation between screens
├── navigation/Destinations.kt the route names
├── screens/                   the five screens and the shared plant photo
├── viewmodel/                 PlantsViewModel (saved plants), SearchViewModel (plant search)
├── data/
│   ├── Plant.kt               the Room table
│   ├── PlantsRepository.kt    one place for database and API calls
│   ├── LightGuide.kt          the rules that turn lux into a level and advice
│   ├── local/                 the DAO and the database with its migrations
│   └── remote/PerenualApi.kt  the Retrofit calls
└── ui/theme/                  colours, type and the light and dark theme
```

### The light rules

The light meter shows a level for every reading:

| Reading | Level |
|---|---|
| under 500 lux | Low light |
| 500 to 2,499 lux | Medium light |
| 2,500 to 9,999 lux | Bright light |
| 10,000 lux and more | Very bright light |

For plants found in the search, the app also gives advice. It reads the plant's sunlight text from Perenual, for example "full sun, part shade":

- If the text has "shade", the plant is fine from 200 lux. If not, it needs 2,500 lux.
- If the text has "sun", there is no upper limit. If not, more than 5,000 lux is too bright.

This is a rough guide, not a scientific measure. The rules are in `data/LightGuide.kt` and are covered by unit tests.

## How to run

You need Android Studio and an emulator or phone with Android 10 or newer.

1. Clone the repository and open the folder in Android Studio.
2. Get a free API key from https://perenual.com/docs/api
3. Add this line to the file `local.properties` in the project folder:

   ```
   PERENUAL_API_KEY=your_key_here
   ```

4. Wait for the Gradle sync, then press Run.

Without a key the app still builds and runs. Only the plant search does not work, and plants can still be added by hand. `local.properties` is not in Git, so the key stays private.

To build from the command line on Windows:

```
gradlew.bat assembleDebug
```

To try the light meter on an emulator, open the emulator's Extended Controls, choose Virtual sensors, then Additional sensors, and move the Light slider.

## Tests

| Kind | File | Tests | What it checks |
|---|---|---|---|
| Unit | `LightGuideTest` | 5 | The lux levels and the light advice |
| Unit | `PlantsRepositoryTest` | 7 | Adding, renaming, saving a reading and the search, with a fake database and a fake API |
| On device | `PlantDaoTest` | 4 | The real Room database: order, update, delete and Undo |

Run the unit tests:

```
gradlew.bat testDebugUnitTest
```

Run the on device tests (an emulator or phone must be connected):

```
gradlew.bat connectedDebugAndroidTest
```

The app was also checked by hand on a Pixel 8a emulator at the end of every sprint. The sprint reviews list what was checked.

## Privacy and security

- There is no account and no sign in. The app does not collect personal data.
- Plants are stored only in the app's private database on the phone.
- The only permission is the internet permission. The light sensor needs no permission.
- All web calls use HTTPS. Cleartext traffic is turned off in the manifest.
- Only the plant name typed in the search box is sent to Perenual.
- The API key is read from `local.properties`, which is in `.gitignore`.

## Known limits

- The free Perenual plan gives care info for about the first 3,000 plants only. Other plants are saved with their name and photo, and their care info shows "Not known".
- The free plan allows 100 requests a day, so the search only runs when the search icon is tapped.
- The light meter was tested with the emulator's virtual sensor, not on a real phone.
- The message for phones with no light sensor could not be tested, because the emulator always has one.
- Only the last light reading is kept for each plant.

## Sprint history

The app was built in five sprints. The sprint plans and reviews are in the Documentation folder of the submission.

| Sprint | What was added | Commits |
|---|---|---|
| 1 | Project set up, welcome screen, My Plants screen, theme | `9c41a7d`, `b311cce` |
| 2 | Room database, plant list, add a plant, swipe to delete with Undo | `e5bc245`, `cb7ae5b`, `c047b9c` |
| 3 | Plant search with the Perenual API, photos, saved care info, plant detail screen | `35666ee` |
| 4 | Light meter with the phone's light sensor, first unit tests | `04ca17b`, `b402ace` |
| 5 | Light result on the list, change nickname, landscape layout, more tests | tag `v1.0.0` |

After tutor feedback in Sprint 2 the code of Sprints 1 and 2 was simplified (commit `4e9f6bb`). The features did not change.

## Credits

- Plant data and photos: [Perenual plant API](https://perenual.com/docs/api), free plan.
- Libraries: AndroidX, Jetpack Compose, Room, Retrofit, Gson and Coil. All are open source under the Apache 2.0 licence.
