package com.example.notesapp

import kotlinx.coroutines.flow.Flow

class PostRepository(
    private val postDao: PostDao,
    private val apiService: ApiService = RetrofitInstance.api
) {
    fun observePosts(): Flow<List<Post>> = postDao.observeAllPosts()

    suspend fun getCachedPosts(): List<Post> = postDao.getAllPosts()

    suspend fun refreshPosts(): List<Post> {
        val freshPosts = apiService.getPosts()
        postDao.replaceAll(freshPosts)
        return freshPosts
    }
}
