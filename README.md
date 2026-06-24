# Fieldsboro Tides

An Android app that shows kayaking and sandbar conditions for **Fieldsboro, NJ**
(NOAA Tides & Currents station **8539487**, Delaware River).

It reads high/low tide predictions from the NOAA Tides & Currents API and plots
two kinds of days on a month calendar:

- **Yak days** (teal dot) — days whose **high tide** falls between **12:00 PM and 8:00 PM**.
- **Sandbar days** (gold dot) — days whose **low tide** falls between **11:00 AM and 9:00 PM**.

A day can be both. Tap any highlighted day to open its detail view:

- **Yak day** → the time of the qualifying **high tide**.
- **Sandbar day** → **"Sandbar open"** (2 hours before the low tide) and the **low tide** time.

## Data source

```
https://api.tidesandcurrents.noaa.gov/api/prod/datagetter
    ?product=predictions
    &interval=hilo        # high/low events only
    &station=8539487      # Fieldsboro, NJ
    &datum=MLLW
    &time_zone=lst_ldt    # local standard / daylight time
    &units=english
    &format=json
    &begin_date=YYYYMMDD&end_date=YYYYMMDD
```

The app requests one month of predictions at a time as the user navigates the calendar.

## Tech

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose (calendar → detail)
- ViewModel + Kotlin coroutines / `StateFlow`
- Retrofit + Gson for networking
- `java.time` for date/time handling (minSdk 26)

## Build & run

The Android SDK location is read from `local.properties` (`sdk.dir=...`).

```bash
./gradlew :app:assembleDebug          # build the debug APK
./gradlew :app:installDebug           # install on a connected device/emulator
```

The debug APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

Or open the project in Android Studio and press Run.

## Project layout

```
app/src/main/java/com/fieldsboro/tides/
├── MainActivity.kt              # Compose entry point + navigation graph
├── data/
│   ├── NoaaApi.kt               # Retrofit interface + station constant
│   ├── TideModels.kt            # API response models
│   ├── DayTides.kt             # per-day model + yak/sandbar classification rules
│   └── TideRepository.kt        # fetches a month and groups by day
└── ui/
    ├── TideViewModel.kt         # month state, loading/error, day lookup
    ├── CalendarScreen.kt        # month grid with yak/sandbar markers
    ├── DayDetailScreen.kt       # detail cards for a tapped day
    ├── TimeFormatting.kt        # time display helper
    └── theme/Theme.kt           # Material 3 theme
```

The yak/sandbar windows are defined as constants in `DayTides.kt` if you want to tweak them.
