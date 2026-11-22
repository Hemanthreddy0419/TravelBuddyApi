# TravelBuddy (Retrofit + live data)

TravelBuddy is a small Android app written in **Jetpack Compose** with **Material 3**. In this version the mock data is gone: the list of local guides is downloaded from a real public REST API using **Retrofit**, **OkHttp** and **Kotlin coroutines**.

- API: [JSONPlaceholder](https://jsonplaceholder.typicode.com) (free, no key needed)
- Endpoint: `GET https://jsonplaceholder.typicode.com/users`

---

## What the app does

- Shows a loading spinner while the guides are downloaded.
- Lists the guides with their initials, name, city and catch phrase.
- Tap a guide to see the details: location (address and coordinates), contact (phone, email, website) and company.
- Shows a readable error message with a **Try again** button when the request fails (for example in airplane mode).
- Call, email, open the map, open the website or share a guide (implicit Intents), save a favourite, and an About screen.

---

## How it meets the project requirements

| Requirement | Where |
|---|---|
| Retrofit client with a base URL hitting a real GET endpoint | `data/remote/NetworkModule.kt` (base URL `https://jsonplaceholder.typicode.com/`) and `GuidesApi.kt` (`@GET("users")`) |
| Kotlin data classes matching the JSON, parsed by a converter | `data/remote/UserDto.kt` + `GsonConverterFactory` |
| Calls run off the main thread with coroutines | `suspend fun getGuides()` in `GuidesApi`, called inside `viewModelScope.launch` in `GuidesViewModel` |
| Loading and error states visible in the UI | `GuidesUiState` (`Loading`, `Success`, `Error`) shown by `LoadingIndicator` and `ErrorMessage` |
| List screen shows real API data | `ui/screens/ListScreen.kt` (`LazyColumn` of `GuideCard`) |
| Detail screen shows the tapped item's real details | `ui/screens/DetailScreen.kt`, found by the guide id in the route (`detail/{id}`) |
| OkHttp logging interceptor | `NetworkModule.kt` (BODY level in debug builds, check Logcat with the tag `OkHttp`) |

---

## Project structure

```
app/src/main/java/com/example/travelbuddy/
├── MainActivity.kt                  Single Activity, hosts the NavHost
├── navigation/AppNavHost.kt         Routes + navigation graph, creates the ViewModel
├── data/
│   ├── GuideRepository.kt           Calls the API and maps JSON models to UI models
│   ├── model/Guide.kt               Clean model used by the UI
│   └── remote/
│       ├── UserDto.kt               Classes matching the JSON
│       ├── GuidesApi.kt             Retrofit interface (suspend function)
│       └── NetworkModule.kt         Retrofit + OkHttp setup
└── ui/
    ├── state/GuidesViewModel.kt     Loading / Success / Error state
    ├── components/                  GuideCard, Avatar, SectionCard, LoadingIndicator, ErrorMessage, ...
    ├── screens/                     ListScreen, DetailScreen, AboutScreen
    └── theme/                       Light and dark MaterialTheme
```

---

## How to run it

1. Open the project folder (the one containing `settings.gradle.kts`) in Android Studio with **File > Open**.
2. Set **Gradle JDK** to the bundled JDK (17 to 21) if sync complains, then sync.
3. Run on an emulator or phone **with internet access**.

**Requirements:** minSdk 24, compileSdk and targetSdk 35, Kotlin 2.0.21, Gradle 8.9.

---

## Try it yourself

1. Start the app. You should see a spinner, then the list of guides.
2. Tap a guide, check the details, then go back.
3. Turn on **airplane mode**, close and reopen the app (or tap **Try again**). You should see the "No internet connection" message, not a crash.
4. Turn airplane mode off and tap **Try again**. The list loads.
5. Open Logcat and filter by `OkHttp` to see the request and the JSON response.
