package com.example.mobileadvappnew.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileadvappnew.data.remote.ApiConfig
import com.example.mobileadvappnew.data.remote.PostRequest
import com.example.mobileadvappnew.data.remote.PostResponse
import com.example.mobileadvappnew.data.remote.UserResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ResultState<out T> {
    object Loading : ResultState<Nothing>()
    data class Success<out T>(val data: T) : ResultState<T>()
    data class Error(val message: String) : ResultState<Nothing>()
}

class UserViewModel : ViewModel() {

    private val apiService = ApiConfig.getApiService()

    private val _userState = MutableStateFlow<ResultState<List<UserResponse>>>(ResultState.Loading)
    val userState: StateFlow<ResultState<List<UserResponse>>> = _userState

    private val _userDetailState = MutableStateFlow<ResultState<UserResponse>?>(null)
    val userDetailState: StateFlow<ResultState<UserResponse>?> = _userDetailState

    private val _postResultState = MutableStateFlow<ResultState<PostResponse>?>(null)
    val postResultState: StateFlow<ResultState<PostResponse>?> = _postResultState

    fun fetchUsers() {
        viewModelScope.launch {
            _userState.value = ResultState.Loading
            try {
                val users = apiService.getUsers()
                _userState.value = ResultState.Success(users)
            } catch (e: Exception) {
                _userState.value = ResultState.Error(e.message ?: "Terjadi kesalahan jaringan")
            }
        }
    }

    // Tugas 1: Memanggil endpoint Path & Query
    fun fetchUserDetailAndPosts(userId: Int) {
        viewModelScope.launch {
            try {
                val detail = apiService.getUserDetail(userId)
                // Contoh memanggil query posts (bisa dilihat hasilnya di Logcat)
                val posts = apiService.getPostsByUser(userId)
                _userDetailState.value = ResultState.Success(detail)
            } catch (e: Exception) {
                _userDetailState.value = ResultState.Error(e.message ?: "Gagal memuat detail user")
            }
        }
    }

    // Tugas 3: Memanggil endpoint POST
    fun createNewPost(title: String, body: String, userId: Int) {
        viewModelScope.launch {
            _postResultState.value = ResultState.Loading
            try {
                val request = PostRequest(title = title, body = body, userId = userId)
                val response = apiService.createPost(request)
                _postResultState.value = ResultState.Success(response)
            } catch (e: Exception) {
                _postResultState.value = ResultState.Error(e.message ?: "Gagal mengirim POST request")
            }
        }
    }

    fun clearPostState() {
        _postResultState.value = null
    }

    fun clearDetailState() {
        _userDetailState.value = null
    }
}