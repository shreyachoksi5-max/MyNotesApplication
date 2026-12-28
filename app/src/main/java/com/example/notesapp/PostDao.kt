package com.example.notesapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM cached_posts ORDER BY id ASC")
    fun observeAllPosts(): Flow<List<Post>>

    @Query("SELECT * FROM cached_posts ORDER BY id ASC")
    suspend fun getAllPosts(): List<Post>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(posts: List<Post>)

    @Query("DELETE FROM cached_posts")
    suspend fun clearAll()

    @androidx.room.Transaction
    suspend fun replaceAll(posts: List<Post>) {
        clearAll()
        if (posts.isNotEmpty()) upsertAll(posts)
    }
}
