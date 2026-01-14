package com.example.zhihu.data.remote.api

import com.example.zhihu.data.remote.model.AnswerDto
import com.example.zhihu.data.remote.model.ApiResponse
import com.example.zhihu.data.remote.model.CommentDto
import com.example.zhihu.data.remote.model.HotListDto
import com.example.zhihu.data.remote.model.QuestionDto
import com.example.zhihu.data.remote.model.UserDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ZhihuApi {
    
    // --- User ---
    @GET("user/profile")
    suspend fun getCurrentUser(): UserDto
    
    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: String): UserDto

    // --- Feed ---
    @GET("answers")
    suspend fun getAnswers(@Query("page") page: Int, @Query("limit") limit: Int): ApiResponse<List<AnswerDto>>

    // --- Question & Answer ---
    @GET("questions/{id}")
    suspend fun getQuestion(@Path("id") questionId: String): QuestionDto

    @GET("answers/{id}")
    suspend fun getAnswer(@Path("id") answerId: String): AnswerDto

    // --- Comments ---
    @GET("{targetType}/{targetId}/comments")
    suspend fun getComments(
        @Path("targetType") targetType: String,
        @Path("targetId") targetId: String
    ): ApiResponse<List<CommentDto>>
    
    // --- HotList ---
    @GET("hot-list")
    suspend fun getHotList(): ApiResponse<List<HotListDto>>
    
}
