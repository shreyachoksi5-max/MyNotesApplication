package com.example.notesapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface PostsUiState {
    data object Loading : PostsUiState
    data class Success(
        val posts: List<Post>,
        val isCached: Boolean = false,
        val isRefreshing: Boolean = false,
        val refreshError: String? = null
    ) : PostsUiState
    data class Error(val message: String) : PostsUiState
}

class PostViewModel(
    private val repository: PostRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<PostsUiState>(PostsUiState.Loading)
    val uiState: StateFlow<PostsUiState> = _uiState.asStateFlow()
    private var cachedPosts: List<Post> = emptyList()

    init {
        viewModelScope.launch {
            repository.observePosts().collect { posts ->
                cachedPosts = posts
                val current = _uiState.value
                if (posts.isNotEmpty() && current is PostsUiState.Loading) {
                    _uiState.value = PostsUiState.Success(posts, isCached = true)
                } else if (current is PostsUiState.Success && current.isCached) {
                    _uiState.value = current.copy(posts = posts)
                }
            }
        }
        fetchPosts()
    }

    fun fetchPosts() {
        viewModelScope.launch {
            val existingPosts = cachedPosts.ifEmpty { repository.getCachedPosts() }
            cachedPosts = existingPosts
            _uiState.value = if (existingPosts.isEmpty()) {
                PostsUiState.Loading
            } else {
                PostsUiState.Success(existingPosts, isCached = true, isRefreshing = true)
            }

            try {
                val freshPosts = repository.refreshPosts()
                cachedPosts = freshPosts
                _uiState.value = PostsUiState.Success(freshPosts)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (networkError: IOException) {
                showRefreshFailure(existingPosts, "Couldn’t connect. Showing saved posts.")
            } catch (httpError: HttpException) {
                showRefreshFailure(existingPosts, "Server error ${httpError.code()}. Showing saved posts.")
            } catch (error: Exception) {
                showRefreshFailure(existingPosts, "Couldn’t refresh posts. Showing saved posts.")
            }
        }
    }

    private fun showRefreshFailure(posts: List<Post>, message: String) {
        _uiState.value = if (posts.isEmpty()) {
            PostsUiState.Error(message.replace(" Showing saved posts.", ""))
        } else {
            PostsUiState.Success(posts, isCached = true, refreshError = message)
        }
    }
}

class PostViewModelFactory(
    private val repository: PostRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(PostViewModel::class.java))
        return PostViewModel(repository) as T
    }
}
