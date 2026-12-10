# Daily Carmel Prayers

**Daily Carmel Prayers** is an offline-first Android application built with Kotlin and Jetpack Compose for praying the **Discalced Carmelite Liturgy of the Hours**. It resolves proper Carmelite celebrations for any date, applies liturgical precedence and seasonal rules, and presents prayer texts in a calm, accessible reader.

This project is brought to you by a volunteer who is also a member of the Secular Order of Discalced Carmelites.

This software is available in testing via Google Play Store. To sign up as a test user via Google Play, use this link: https://play.google.com/store/apps/details?id=com.aistudio.dailycarmelprayers.carmel

---

## Features

- **Today's Prayers (`Home`)**
  - Automatically checks today's date against the Discalced Carmelite Proper Calendar and displays the active Proper Office (if observed today) along with the current liturgical season.
  - Shows clear precedence notices if a calendar memorial is superseded by a Sunday, Solemnity, Feast, or privileged liturgical day, and surfaces the **Next Upcoming Feast** when no proper office falls on today's date.
  - Quick access to saved **Bookmarks** and the **Appendix (Office for Deceased Members of Our Order)**.

- **Liturgical Calendar (`Calendar`)**
  - Interactive month-by-month calendar grid with rank indicators for **Solemnities / Feasts**, **Memorials / Commemorations**, and **Martyrology / Devotional** entries.
  - Visually distinguishes active observances from dates superseded by higher-precedence liturgical days while still allowing users to inspect any saint's notes and Collect.
  - Responsive layout that adapts between compact handheld screens and wider tablet/foldable screens.

- **Complete Offices Directory (`Offices`)**
  - Chronologically ordered directory covering **80 Carmelite celebrations** across the year plus the **Office for Deceased Members of Our Order** (81 offices total).
  - Instant search across saint names, titles, dates, and liturgical ranks, plus a **Bookmarks** filter.

- **Accessible Prayer Reader**
  - Clean, distraction-free reading layout with hour selection tabs (*Invitatory*, *Office of Readings*, *Morning Prayer*, *Daytime Prayer*, *Evening Prayer*, etc.).
  - Persistent **Text Size (`A-` / `A+`)** controls and **Bookmark** toggles stored locally with Jetpack DataStore.
  - Expandable **Saint & Feast Note** biographies and an expandable **Liturgical Pacing & Rules to Pray** reference covering prayer times, psalter use, posture, signs of the cross, and the lay conclusion.
  - Always-accessible **Back to Home** navigation bar at the bottom of the reader.

---

## Liturgical Rules & Calendar Logic

The calendar resolver (`LiturgicalCalendarResolver`) models movable and fixed liturgical seasons without external network calls:

- **Liturgical Seasons & Days**: Computes Gregorian Easter Sunday, Ash Wednesday, Holy Week, Easter Triduum, Easter Octave, Pentecost, Most Sacred Heart of Jesus, Advent (including privileged weekdays Dec 17–24), Christmas Octave, Baptism of the Lord, and Ordinary Time.
- **Carmelite Transfers & Precedence (GILH #225–241)**:
  - **March 19 (St. Joseph)** transfers to March 20 if on a Sunday of Lent, or to the Monday after the Octave of Easter if falling in Holy Week or the Easter Octave.
  - **July 16 (Our Lady of Mount Carmel)** and **October 15 (St. Teresa of Jesus)** remain observed on Sundays during Ordinary Time.
  - **November 15 (All Carmelite Souls)** is classified as an **Obligatory Memorial** and transfers to November 16 when falling on a Sunday.
  - **December 14 (St. John of the Cross)** transfers to December 15 when falling on a Sunday in Advent.
  - **Feasts** are marked superseded on Sundays, Ash Wednesday, the Easter Triduum, and the Octave of Easter; **Memorials** are marked superseded on Sundays, Ash Wednesday, Holy Week, Easter Octave, Sacred Heart, and dates occupied by a Solemnity or Feast.
  - **Lenten Weekdays, Dec 17–24, and Christmas Octave**: Obligatory memorials are annotated for optional observance/commemoration per GILH #238–239.
- **Seasonal Alleluia Formatting**: Parenthetical `(alleluia)` markers in antiphons, responsories, versicles, and prayers are automatically included during the **Easter Season** and omitted during **Lent** and the rest of the year.

---

## Tech Stack

- **Language**: Kotlin (JVM target 11)
- **UI**: Jetpack Compose with Material Design 3
- **Architecture**: MVVM (`CarmelViewModel` + `StateFlow`) with Repository & Domain Calendar Resolver
- **Navigation**: Jetpack Navigation Compose
- **Local Storage**: Bundled JSON raw resources + Jetpack DataStore Preferences (`fontScale`, `bookmarkedIds`)
- **Testing**: JUnit 4, Robolectric, and Compose UI Test (`androidx.compose.ui:ui-test-junit4`)

---

## Project Structure

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/
│   ├── MainActivity.kt                  # Navigation host, adaptive bottom bar / nav rail
│   ├── data/
│   │   ├── LiturgicalRepository.kt      # Loads & sorts bundled JSON liturgical offices
│   │   └── UserPreferencesRepository.kt # DataStore persistence for font scale & bookmarks
│   ├── domain/
│   │   └── LiturgicalCalendarResolver.kt# Easter computus, seasons, transfers & GILH rules
│   ├── model/
│   │   └── LiturgicalModels.kt          # Data models for offices, ranks, hours & prayer blocks
│   └── ui/
│       ├── CarmelViewModel.kt           # UI state & date/search/preferences coordination
│       ├── components/
│       │   └── LiturgicalBlockViews.kt  # Composables for hymns, psalms, readings, prayers
│       ├── screens/
│       │   ├── HomeScreen.kt            # Today's Prayers, Next Feast, Bookmarks, Appendix
│       │   ├── CalendarScreen.kt        # Interactive monthly grid & day detail cards
│       │   ├── DirectoryScreen.kt       # Searchable catalog of all offices
│       │   └── ReaderScreen.kt          # Prayer reader, font scaling, pacing & bio accordions
│       └── theme/                       # Material 3 color scheme, typography & Carmelite palette
└── res/
    ├── raw/                             # Offline liturgical JSON datasets (9 files)
    └── values/strings.xml               # Localized UI strings
```

---

## Download Latest APK

Every push to `main` / `master` (or manual run from the **Actions** tab) automatically runs tests, builds the latest APK, and uploads it to the repository's **Releases** page:

1. Open the **Releases** section in the right-hand sidebar of this GitHub repository.
2. Select **Daily Carmel Prayers (Latest Build)** (or a versioned tag release).
3. Download **`daily-carmel-prayers-latest-debug.apk`** under **Assets** and install it on your Android device.

> **Optional Signed Release APKs:** By default, the GitHub workflow builds a ready-to-install debug APK with zero extra configuration. If you also want GitHub Actions to publish a signed release APK (`daily-carmel-prayers-latest-release.apk`), add `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` under **Settings → Secrets and variables → Actions**.

---

## Building & Running

### Requirements

- Android Studio (Ladybug / Meerkat or newer recommended) or Android SDK with `compileSdk = 36` (`minSdk = 24`)
- JDK 11 or newer

### Build Debug APK

Open the project in Android Studio and click **Run**, or run from the command line:

```bash
./gradlew :app:assembleDebug
```

The output APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Run Tests

```bash
./gradlew :app:testDebugUnitTest
```
