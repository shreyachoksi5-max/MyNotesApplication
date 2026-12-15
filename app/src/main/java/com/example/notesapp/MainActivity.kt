package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.notesapp.ui.theme.NotesAppTheme

private const val MAX_TITLE_LENGTH = 80
private const val MAX_BODY_LENGTH = 2_000

class MainActivity : ComponentActivity() {
    private val noteViewModel: NoteViewModel by viewModels {
        val database = NotesDatabase.getDatabase(application)
        NoteViewModelFactory(NoteRepository(database.noteDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotesAppTheme {
                val notes by noteViewModel.notes.collectAsState()
                NotesApp(
                    notes = notes,
                    onAddNote = noteViewModel::addNote,
                    onUpdateNote = noteViewModel::updateNote,
                    onDeleteNote = noteViewModel::deleteNote
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesApp(
    notes: List<Note>,
    onAddNote: (String, String) -> Unit,
    onUpdateNote: (Note, String, String) -> Unit,
    onDeleteNote: (Note) -> Unit
) {
    var showEditor by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var notePendingDeletion by remember { mutableStateOf<Note?>(null) }

    val paper = Color(0xFFF4F0E7)
    val ink = Color(0xFF172B36)
    val mutedInk = Color(0xFF68736F)
    val accents = listOf(
        Color(0xFFE2A84B),
        Color(0xFF71958B),
        Color(0xFFD47C63)
    )

    fun closeEditor() {
        showEditor = false
        editingNote = null
        title = ""
        body = ""
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = paper,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "My Notes",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = paper,
                    titleContentColor = ink
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    title = ""
                    body = ""
                    showEditor = true
                }
            ) {
                Text("Add")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = ink
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "FIELD JOURNAL",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFD9C9A8),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${notes.size} ENTRIES",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Ideas,\nkept close.",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "A little space for what matters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD9E0DD)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "RECENT NOTES",
                style = MaterialTheme.typography.labelLarge,
                color = mutedInk,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (notes.isEmpty()) {
                Text(
                    text = "Your first thought can go here.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = mutedInk
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    itemsIndexed(
                        items = notes,
                        key = { _, note -> note.id }
                    ) { index, note ->
                        val accent = accents[index % accents.size]
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 1.dp
                            )
                        ) {
                            Row {
                                Box(
                                    modifier = Modifier
                                        .width(7.dp)
                                        .fillMaxHeight()
                                        .background(accent)
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 17.dp, vertical = 15.dp)
                                ) {
                                    Text(
                                        text = "ENTRY ${note.id.toString().padStart(2, '0')}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(5.dp))

                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ink,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = note.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = mutedInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = if (note.createdAt > 0L) {
                                            "Saved ${SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.getDefault()).format(Date(note.createdAt))}"
                                        } else {
                                            "Saved earlier"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mutedInk
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                editingNote = note
                                                title = note.title
                                                body = note.body
                                                showEditor = true
                                            }
                                        ) {
                                            Text("Edit")
                                        }
                                        TextButton(
                                            onClick = { notePendingDeletion = note }
                                        ) {
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        val isEditing = editingNote != null
        AlertDialog(
            onDismissRequest = { closeEditor() },
            title = { Text(if (isEditing) "Edit note" else "Add a note") },
            text = {
                Column {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { value ->
                            if (value.length <= MAX_TITLE_LENGTH) title = value
                        },
                        label = { Text("Title") },
                        supportingText = { Text("${title.length} / $MAX_TITLE_LENGTH") },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = body,
                        onValueChange = { value ->
                            if (value.length <= MAX_BODY_LENGTH) body = value
                        },
                        label = { Text("What would you like to remember?") },
                        supportingText = { Text("${body.length} / $MAX_BODY_LENGTH") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val note = editingNote
                        if (note == null) {
                            onAddNote(title, body)
                        } else {
                            onUpdateNote(note, title, body)
                        }
                        closeEditor()
                    },
                    enabled = title.isNotBlank() && body.isNotBlank()
                ) {
                    Text(if (isEditing) "Save changes" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { closeEditor() }) {
                    Text("Cancel")
                }
            }
        )
    }

    notePendingDeletion?.let { note ->
        AlertDialog(
            onDismissRequest = { notePendingDeletion = null },
            title = { Text("Delete note?") },
            text = { Text("\"${note.title}\" will be removed from your notes.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNote(note)
                        notePendingDeletion = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { notePendingDeletion = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
