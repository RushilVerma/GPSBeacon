# GPSBeacon

An Android app that saves your GPS position as a beacon, then works out how far apart two beacons
are, in which direction, and how much higher or lower. It also records where nearby Wi-Fi networks
were seen.

Built with Kotlin and Jetpack Compose.

**Status:** prototype. The core works from the Location tab; see [Known issues](#known-issues)
before installing it.

## Features

- **Save beacons:** store the current latitude, longitude and altitude with one tap.
- **Compare two beacons:** select two in the list to see the distance in metres, the compass
  direction from the first to the second, and the height difference.
- **Live position:** the current reading refreshes every second.
- **Wi-Fi list:** nearby networks with signal strength and the position where each was recorded.
- **Export:** share the beacons and Wi-Fi list as a CSV file through any app on the phone.
- **Accelerometer:** live X, Y and Z readings.

## How it works

| Part | Approach |
|---|---|
| Position | Last known location from Google Play services (`FusedLocationProviderClient`) |
| Distance | Haversine formula, with an Earth radius of 6,371 km |
| Direction | Initial bearing, shown as one of 8 compass points |
| Export | CSV in the app's own storage, shared through `FileProvider` |

The code is in `app/src/main/java/com/techcravers/gpsbeacon/`:

| File | Purpose |
|---|---|
| `LocationActivity.kt` | The main screen, and the state it holds |
| `LocationButton.kt`, `LocationCard.kt` | Save a beacon; show the live position |
| `LocationList.kt`, `ShowDirection.kt` | Select beacons; compare two of them |
| `WifiList.kt` | Scan results and where each network was seen |
| `ExportButton.kt`, `ImportButton.kt` | CSV export and import |
| `AccelerometerActivity.kt` | Sensor readings |

## Build and run

You need Android Studio with JDK 17 and Android SDK 34, and a phone or emulator with Android 7.0
(API 24) or newer and Google Play services.

Open the folder in Android Studio and press **Run**, or install it from a terminal with a device
connected:

```bash
./gradlew installDebug
```

Then:

1. Allow precise location for GPSBeacon in the phone's app settings, and turn location on.
2. Open the **Location** tab and tap **Add X** to save a beacon.
3. Move somewhere else and save another.
4. Tap both in the list to compare them.

## Permissions

| Permission | Used for |
|---|---|
| Precise and approximate location | Saving beacons, and reading Wi-Fi scan results |
| Wi-Fi state | Listing nearby networks |

The app does not request internet access. Data leaves the phone only when you share an export.

## Known issues

- **Opening the Location tab without location permission crashes the app.** Allow it in the phone's
  settings first.
- **Import does not work.** It expects a name column that export does not write, so importing an
  exported file crashes the app.
- Beacons are kept in memory only and are lost when the screen closes.
- Positions can be out of date, because the app reads the last known location and does not request
  a new one.
- Compass points are rounded down, so a bearing of 44° shows as N, not NE.
- The accelerometer's "Total Distance" includes gravity, so it is not a real distance.
- There are no tests beyond the Android Studio templates.
