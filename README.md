<div align="center">

# NotesApp
### A little space for what matters.

A Kotlin and Jetpack Compose app that combines a live REST API feed with local Room notes.

**Kotlin** · **Jetpack Compose** · **Material 3** · **Retrofit** · **Coroutines** · **Room**

</div>

---

## Maincrafts Technology Internship — Task 3

**API Integration, Networking & Dynamic Data Display**

Task 3 extends the Task 1 and Task 2 notes app with a real-time online posts feed. The app requests posts from JSONPlaceholder with Retrofit, parses the JSON response into Kotlin data classes with Gson, and displays the results in Jetpack Compose.

## Features

- Fetches posts from the public JSONPlaceholder API.
- Uses Retrofit suspend functions and Kotlin coroutines for asynchronous network calls.
- Separates networking into an API interface, Retrofit client, repository, and ViewModel.
- Displays loading, success, empty, and retryable error states.
- Renders each post’s title, body, ID, and author ID in a scrollable Compose list.
- Keeps the existing Room notes CRUD flow available from the **Notes** tab.
- Requests the Android `INTERNET` permission; no runtime permission prompt is needed.

## Screenshots

The existing screenshots show the Task 2 notes flows:

- [Notes dashboard](screenshots/Screenshot_Dashboard.png)
- [Add note](screenshots/Screenshot_addNote.png)
- [Edit note](screenshots/Screenshot_update.png)
- [Delete confirmation](screenshots/Screenshot_delete.png)

Task 3 screenshots to capture from the running emulator:

- Loading state: `screenshots/task3-loading.png`
- Loaded posts: `screenshots/task3-loaded.png`
- Network error and retry: `screenshots/task3-error.png`

## API and architecture

**Base URL:** `https://jsonplaceholder.typicode.com/`

**Endpoint:** `GET /posts`

```text
PostsScreen (Jetpack Compose)
       ↓ UI state + retry action
PostViewModel (StateFlow, viewModelScope)
       ↓ suspend call
PostRepository
       ↓
ApiService (Retrofit GET /posts)
       ↓ Gson
JSONPlaceholder
```

- **Post** models the response fields `userId`, `id`, `title`, and `body`.
- **ApiService** declares the suspend `getPosts()` endpoint.
- **RetrofitInstance** builds a shared Retrofit client with Gson conversion.
- **PostRepository** provides the ViewModel with the network operation.
- **PostViewModel** owns the UI state and runs requests in `viewModelScope`.
- **PostsScreen** renders loading, error, empty, and successful response states.

## Run the app

Open the project in Android Studio, sync Gradle, select an emulator or Android device, and run the **app** configuration. Internet access is needed to load online posts. The Notes tab continues to work offline using Room.

From the project root, build and install with the Gradle wrapper:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

## Optional extensions

The app keeps the Room notes feature from Task 2. Search/filter and offline post caching can be added as future extensions.

## Built with

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| API client | Retrofit 2 |
| JSON | Gson |
| Async work | Kotlin Coroutines |
| State | ViewModel and StateFlow |
| Local notes | Room |
| Build | Gradle Kotlin DSL, Version Catalog, KSP |

---

Made for thoughts worth keeping — online and offline.
