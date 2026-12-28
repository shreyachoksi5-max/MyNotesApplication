package com.example.notesapp

class PostRepository(
    private val apiService: ApiService = RetrofitInstance.api
) {
    suspend fun getPosts(): List<Post> = apiService.getPosts()
}
