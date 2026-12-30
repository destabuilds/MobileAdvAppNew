package com.example.mobileadvappnew.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<UserResponse>

    // Tugas 1.1: Path Variable untuk detail pengguna
    @GET("users/{id}")
    suspend fun getUserDetail(
        @Path("id") userId: Int
    ): UserResponse

    // Tugas 1.2: Query Parameter untuk mencari postingan berdasarkan userId
    @GET("posts")
    suspend fun getPostsByUser(
        @Query("userId") userId: Int
    ): List<PostResponse>

    // Tugas 3.1: POST Request untuk membuat data baru
    @POST("posts")
    suspend fun createPost(
        @Body request: PostRequest
    ): PostResponse
}