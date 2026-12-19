<div align="center">

# NotesApp
### A little space for what matters.

A local-first notes app built with Kotlin, Jetpack Compose, and Room.

**Kotlin** · **Jetpack Compose** · **Material 3** · **Room**

</div>

---

## Assignment

**Implement Room Database and Persistent CRUD Operations (Kotlin + Jetpack Compose)**

NotesApp demonstrates create, read, update, and delete operations backed by a local Room database. Notes remain stored on the device across app restarts.

## Deliverables

1. **Complete Android project:** the Kotlin and Jetpack Compose project is maintained in the [GitHub repository](https://github.com/shreyachoksi5-max/MyNotesApplication).
2. **Working Room-based Notes app:** add, read, edit, and delete notes with local persistence.
3. **Screenshots:**
   - [Adding a note](screenshots/Screenshot_adding.png) shows a note entered and ready to save.
   - [App restart with persistent data](screenshots/Screenshot_display.png) shows saved notes available after reopening the app.
   - Updating a saved note, with the existing values loaded in the editor.
   - Deleting a note, with the confirmation prompt shown before deletion.
4. **Database architecture:** this README explains the Room entity, DAO, repository, ViewModel, database, and migration flow below.

## Screenshots

### Journal

The home screen shows saved notes in newest-first order.

<p align="center"><img src="./screenshots/Screenshot_20261219_210058.png" alt="NotesApp journal dashboard" width="320"></p>

### Add a note

Create a note with a required title and body.

<p align="center"><img src="./screenshots/Screenshot_addNote.png" alt="Add a note form" width="320"></p>

### Compose and save

Enter the note content and save it to the local database.

<p align="center"><img src="./screenshots/Screenshot_adding.png" alt="Composing a note before saving" width="320"></p>

### App restart and persistent data

After closing and reopening the app, notes saved earlier are still available in the Room-backed journal.

<p align="center"><img src="./screenshots/Screenshot_20261219_210058.png" alt="Journal showing saved notes after reopening" width="320"></p>

### Update a note

The edit form loads the selected note so its title and body can be changed and saved.

<p align="center"><img src="./screenshots/Screenshot_update.png" alt="Edit note dialog with existing content" width="320"></p>

### Delete a note

The confirmation dialog identifies the selected note and allows the user to cancel or confirm deletion.

<p align="center"><img src="./screenshots/Screenshot_delete.png" alt="Delete note confirmation dialog" width="320"></p>

## Features

- **Create:** Add a note with a non-blank title and body.
- **Read:** Observe all saved notes from Room as a Kotlin `Flow`; the newest notes appear first.
- **Update:** Edit a saved note’s title or body. Changes are written to Room.
- **Delete:** Remove a note after confirming the action.
- **Persistence:** Notes are stored locally in `notes_database` and survive app restarts.
- **Input validation:** Titles are limited to 80 characters and note bodies to 2,000 characters. Live counters show the current character counts; both fields are required.
- **Live UI updates:** Compose collects the observable notes flow, so the list refreshes after database changes.
- **Schema upgrade:** Migrations preserve existing notes while adding the creation timestamp to version 1 databases and upgrading the Room schema.

## Run the app

### Android Studio

1. Open this project in Android Studio.
2. Let Gradle sync and install the Android SDK required by the project.
3. Select the **app** run configuration and an emulator or connected Android device.
4. Select **Run**.

### Command line

From the project root, build the debug APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

Install it on the selected device or emulator:

```powershell
.\gradlew.bat :app:installDebug
```

The project uses the Gradle wrapper, so a separate Gradle installation is not needed.

## Database architecture

The app separates the Compose interface, application logic, and local persistence:

```text
Compose UI (MainActivity / NotesApp)
        ↓ user actions and displayed state
NoteViewModel
        ↓ validated suspend operations
NoteRepository
        ↓ database calls
NoteDao
        ↓
Room database: notes_database
```

- **Entity — `Note`:** Room stores each note in the `notes` table. The auto-generated `id` is the primary key. `title` and `body` contain the note text, and `createdAt` stores its creation time.
- **DAO — `NoteDao`:** Defines the SQL query and database operations. `observeAllNotes()` returns a `Flow<List<Note>>`, ordered by descending ID so newer notes appear first. Insert, update, and delete are suspend functions.
- **Repository — `NoteRepository`:** Provides the ViewModel with one place to read the notes flow and call DAO operations.
- **ViewModel — `NoteViewModel`:** Trims and validates note text, then runs database operations in `viewModelScope`. It converts the repository flow to a `StateFlow` for the Compose UI.
- **Compose UI — `NotesApp`:** Displays the current notes and sends add, edit, and delete actions to the ViewModel.
- **Database — `NotesDatabase`:** Creates the Room database as a process-wide singleton using the application context. Room persists its data locally, so notes remain after the app closes.

### Updating a note

Tapping **Edit** opens the editor with the selected note’s title and body already filled in. Saving sends the edited values to the ViewModel. The ViewModel trims and validates them, then creates an updated copy of the same note. Its existing ID and creation time are preserved, so Room’s `@Update` operation changes that row instead of creating a new note. The observed notes flow updates the journal after the write.

### Deleting a note

Tapping **Delete** opens a confirmation prompt for the selected note. Cancel closes the prompt without changing the database. Confirming passes that note through the ViewModel and repository to the DAO’s `@Delete` operation. Room removes the row, and the observed notes flow refreshes the journal.

### Schema migrations

The database is named `notes_database` and is currently at schema version 3. Migration 1→2 adds the non-null `createdAt` column with a default value, preserving existing rows. Migration 2→3 does not change the table structure. Registering both migrations lets existing installations upgrade without clearing saved notes.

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
