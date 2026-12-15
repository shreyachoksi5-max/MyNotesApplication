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
   - [Updating a note](screenshots/Screenshot_update.svg) shows the note editor with the existing values loaded.
   - [Deleting a note](screenshots/Screenshot_delete.svg) shows the confirmation prompt before deletion.
4. **Database architecture:** this README explains the Room entity, DAO, repository, ViewModel, database, and migration flow below.

## Screenshots

### Journal

The home screen shows saved notes in newest-first order.

<p align="center"><img src="screenshots/Screenshot_Dashboard.png" alt="NotesApp journal dashboard" width="280"></p>

### Add a note

Create a note with a required title and body.

<p align="center"><img src="screenshots/Screenshot_addNote.png" alt="Add a note form" width="280"></p>

### Compose and save

Enter the note content and save it to the local database.

<p align="center"><img src="screenshots/Screenshot_adding.png" alt="Composing a note before saving" width="280"></p>

### App restart and persistent data

After closing and reopening the app, notes saved earlier are still available in the Room-backed journal.

<p align="center"><img src="screenshots/Screenshot_display.png" alt="Journal showing saved notes" width="280"></p>

### Update a note

The edit form loads the selected note so its title and body can be changed and saved.

<p align="center"><img src="screenshots/Screenshot_update.svg" alt="Edit note dialog with existing content" width="280"></p>

### Delete a note

The confirmation dialog identifies the selected note and allows the user to cancel or confirm deletion.

<p align="center"><img src="screenshots/Screenshot_delete.svg" alt="Delete note confirmation dialog" width="280"></p>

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

## Architecture

The app separates Compose UI, app logic, and persistence:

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

- **`Note`** is the Room entity. Its generated `id` is the primary key; `title`, `body`, and `createdAt` store note content and creation time.
- **`NoteDao`** observes notes and provides Room insert, update, and delete operations.
- **`NoteRepository`** exposes database operations to the ViewModel.
- **`NoteViewModel`** validates titles and runs database operations in `viewModelScope`.
- **`NotesApp`** collects the notes flow and provides the journal, editor, and delete confirmation UI.
- **`NotesDatabase`** creates the Room database. The 1→2 migration adds `createdAt` with a default value, and the 2→3 migration retains that schema while updating the Room identity hash.

Room’s observable flow keeps the displayed list synchronized with database writes.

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
