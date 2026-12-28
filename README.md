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
- Searches posts by title, body text, and author ID as you type.
- Caches successful API responses in Room and shows saved posts when the device is offline.
- Shows when the feed is using saved data and reports refresh failures without hiding cached posts.
- Renders each post’s title, body, ID, and author ID in a scrollable Compose list.
- Keeps the existing Room notes CRUD flow available from the **Notes** tab.
- Requests the Android `INTERNET` permission; no runtime permission prompt is needed.

## Screenshots

### Task 3: API feed

These images show the API loading state, the loaded JSONPlaceholder feed, and the retryable error UI.

<p align="center">
  <img src="./screenshots/task3-loading.svg" alt="API posts loading state" width="300">
  <img src="./screenshots/task3-loaded.svg" alt="Posts loaded from JSONPlaceholder" width="300">
  <img src="./screenshots/task3-error.svg" alt="API error message with Try again action, rendered from the Compose preview" width="300">
</p>

The error image is rendered from the same Compose screen used by the running app. It shows the retry state without changing the API endpoint or disabling network access.

### Search and cached API feed

The Posts screen includes a live search field that filters post titles and bodies. Successful API results are persisted in Room for offline access.

<p align="center">
  <img src="./screenshots/task3-search-room.svg" alt="Loaded API feed with search and Room-backed posts" width="300">
</p>

### Notes dashboard

<p align="center">
  <img src="./screenshots/Screenshot_Dashboard.png" alt="NotesApp dashboard" width="300">
</p>

### Journal

<p align="center">
  <img src="./screenshots/Screenshot_20261219_210058.png" alt="Notes journal with saved entries" width="300">
</p>

### Add note

<p align="center">
  <img src="./screenshots/Screenshot_addNote.png" alt="Add note form" width="300">
</p>

### Note ready to save

<p align="center">
  <img src="./screenshots/Screenshot_adding.png" alt="Note entered and ready to save" width="300">
</p>

### Saved notes after reopening

<p align="center">
  <img src="./screenshots/Screenshot_display.png" alt="Saved notes displayed after reopening the app" width="300">
</p>

### Edit note

<p align="center">
  <img src="./screenshots/Screenshot_update.png" alt="Edit note with its saved values" width="300">
</p>

### Delete confirmation

<p align="center">
  <img src="./screenshots/Screenshot_delete.png" alt="Delete note confirmation dialog" width="300">
</p>

## API and architecture

**Base URL:** `https://jsonplaceholder.typicode.com/`

**Endpoint:** `GET /posts`

```text
PostsScreen (Jetpack Compose)
       ↓ UI state + retry action
PostViewModel (StateFlow, viewModelScope)
       ↓
PostRepository ─────────────────┐
       ↓                         ↓
ApiService (Retrofit GET /posts) PostDao (Room cache)
       ↓ Gson                    ↓
JSONPlaceholder              cached_posts
```

- **Post** models the response fields `userId`, `id`, `title`, and `body`.
- **ApiService** declares the suspend `getPosts()` endpoint.
- **RetrofitInstance** builds a shared Retrofit client with Gson conversion.
- **PostRepository** refreshes from the API and writes successful responses to Room.
- **PostDao** exposes cached posts as a Flow and replaces the cache transactionally.
- **PostViewModel** observes the cache, refreshes in `viewModelScope`, and keeps saved data visible after a failed refresh.
- **PostsScreen** renders loading, error, offline, empty, and successful response states, with live local search.
- Room migration 3 → 4 adds the `cached_posts` table while preserving existing notes.

## Run the app

Open the project in Android Studio, sync Gradle, select an emulator or Android device, and run the **app** configuration. Internet access is needed to load online posts. The Notes tab works offline using Room. The Posts tab also displays its last successfully loaded feed while offline; reconnect and tap **Refresh** to update it.

From the project root, build and install with the Gradle wrapper:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

## Optional deliverables

Both optional Task 3 extensions are implemented:

- **API + Room offline caching:** successful feed responses are stored in the existing Room database. The app reads the saved feed immediately and keeps it visible when a refresh fails.
- **Search/filter:** the Posts tab filters by post title, body, or author ID as the query is typed.

The cache is replaced transactionally after a successful API response. If the network request fails, the existing cached data remains available.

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
