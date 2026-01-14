package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.UserDao
import com.example.zhihu.data.local.entity.UserEntity
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.remote.api.ZhihuApi
import com.example.zhihu.data.remote.DataMapper.toEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val zhihuApi: ZhihuApi,
    private val userDao: UserDao
) {
    
    // --- User Info ---
    
    fun getCurrentUserFlow(): Flow<UserEntity?> = userDao.getUserByIdFlow("current_user")
    
    fun getUserByIdFlow(userId: String): Flow<UserEntity?> = userDao.getUserByIdFlow(userId)

    suspend fun getCurrentUser(): UserEntity? = userDao.getUserById("current_user")

    suspend fun getUserById(userId: String): UserEntity? = userDao.getUserById(userId)
    
    suspend fun refreshCurrentUser() {
        val userDto = zhihuApi.getCurrentUser()
        userDao.insertUser(userDto.toEntity())
    }
    
    suspend fun refreshUserById(userId: String) {
        val userDto = zhihuApi.getUser(userId)
        userDao.insertUser(userDto.toEntity())
    }
    
    suspend fun toggleFollow(userId: String, follow: Boolean) {
        // Simulate API call
        val user = userDao.getUserById(userId)
        user?.let {
            userDao.insertUser(it.copy(isFollowed = follow))
        }
    }
    
    // --- User Content ---
    
    fun getUserAnswersFlow(userId: String): Flow<List<AnswerEntity>> {
        // TODO: Replace with actual implementation
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }
    
    suspend fun refreshUserAnswers(userId: String) {
        // TODO: Fetch from API and update DB
    }
    
    fun getFavoritedAnswersFlow(): Flow<List<AnswerEntity>> {
        // TODO: Replace with actual implementation
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }
}