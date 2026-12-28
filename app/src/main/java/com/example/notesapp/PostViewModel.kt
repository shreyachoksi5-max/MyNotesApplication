package com.example.notesapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Success(val posts: List<Post>) : PostsUiState
    data class Error(val message: String) : PostsUiState
}

class PostViewModel(
    private val repository: PostRepository = PostRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()

    init {
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = PostsUiState.Loading
            _uiState.value = try {
                PostsUiState.Success(repository.getPosts())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (networkError: IOException) {
                PostsUiState.Error("Couldn’t connect. Check your internet connection and try again.")
            } catch (httpError: HttpException) {
                PostsUiState.Error("The server returned ${httpError.code()}. Please try again.")
            } catch (error: Exception) {
                PostsUiState.Error("Posts couldn’t be loaded. Please try again.")
            }
        }
    }
}
