package com.example.notesapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_posts")
data class Post(
    val userId: Int,
    @PrimaryKey val id: Int,
    val title: String,
    val body: String
)
