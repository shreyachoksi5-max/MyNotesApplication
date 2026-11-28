<div align="center">

# NotesApp
### A little space for what matters.

A clean, local-first Android journal for capturing everyday thoughts.

**Kotlin** · **Jetpack Compose** · **Material 3** · **Room**

</div>

---

## A closer look

### Your journal

The dashboard keeps recent notes together in a warm, uncluttered journal view.

<p align="center"><img src="screenshots/Screenshot_Dashboard.png" alt="NotesApp dashboard with the journal and recent notes" width="280"></p>

### Start a note

The add-note form gives each new thought a title and space for its details.

<p align="center"><img src="screenshots/Screenshot_addNote.png" alt="Add a note form ready for input" width="280"></p>

### Write it down

The composing view shows a note taking shape before it is saved.

<p align="center"><img src="screenshots/Screenshot_adding.png" alt="A note being composed in the Add a note form" width="280"></p>

### Keep it close

Saved notes appear in the journal so they are easy to scan later.

<p align="center"><img src="screenshots/Screenshot_display.png" alt="NotesApp journal displaying saved notes" width="280"></p>

## What it does

- **Validated note entry:** A title and note body are required. The Save action stays unavailable until both contain non-blank text.
- **Character limits:** The title accepts up to 80 characters and the note body up to 2,000, with live counters in the form.
- **Date and time:** Each saved note shows when it was created, making the journal easier to scan chronologically.
- **Journal-style UI:** A warm paper background, deep-ink feature panel, colored note accents, and rounded cards give the app a calm, readable feel.
- **Local persistence:** Room keeps notes on the device, and recent notes appear first.

## Run the app

### Android Studio

1. Open this project in Android Studio.
2. Let Gradle sync finish and make sure an Android SDK is installed.
3. Choose the **app** run configuration and an emulator or connected Android device.
4. Select **Run**.

### Command line

From the project root, build and install the debug app:

```powershell
.\gradlew.bat :app:installDebug
```

Open **NotesApp** on the selected device or emulator. The project uses the Gradle wrapper, so a separate Gradle installation is not needed.

## How the app is put together

The app keeps UI, app logic, and storage in small layers:

```text
Compose UI (MainActivity / NotesApp)
        ↓
NoteViewModel
        ↓
NoteRepository
        ↓
NoteDao
        ↓
Room database (notes_database)
```

- **`Note`** is the Room entity. Its generated `id` is the primary key; `title` and `body` hold the note text.
- **`NoteDao`** exposes notes as a Kotlin `Flow`, ordered by descending ID.
- **`NoteRepository`** is the storage boundary used by the ViewModel.
- **`NoteViewModel`** validates the title and writes notes from `viewModelScope`.
- **`NotesApp`** collects the notes flow and renders the journal list.

Room's observable `Flow` means the list refreshes when a note is inserted. The database is created once through `NotesDatabase.getDatabase()`.

## Extend the app

### Add Room search

Add a query to `NoteDao` to match text in either field:

```kotlin
@Query(
    """
    SELECT * FROM notes
    WHERE title LIKE '%' || :query || '%'
       OR body LIKE '%' || :query || '%'
    ORDER BY id DESC
    """
)
fun searchNotes(query: String): Flow<List<Note>>
```

Expose that flow through `NoteRepository`, then connect a search field's query state to the ViewModel and collect the resulting flow in Compose. An empty query naturally returns all notes.

### Add note deletion

Room can delete an entity by its primary key. Add the import to `NoteDao.kt`, then add the DAO method:

```kotlin
import androidx.room.Delete

@Delete
suspend fun delete(note: Note)
```

Then add a suspend wrapper in `NoteRepository` and a ViewModel method that launches it in `viewModelScope`. Call the ViewModel method from a delete action on each note card. Consider showing a confirmation before removing a note.

### Keep schema changes safe

When adding a field to `Note`, increase the Room database version and provide a `Migration` in `NotesDatabase`. Register it with `addMigrations(...)` in the builder so existing users' notes are preserved.

## Built with

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Local persistence | Room |
| Observable data | Kotlin Flow |
| Lifecycle | AndroidX ViewModel |
| Build | Gradle Kotlin DSL, Version Catalog, KSP |

---

<div align="center">

Made for thoughts worth keeping.

</div>
