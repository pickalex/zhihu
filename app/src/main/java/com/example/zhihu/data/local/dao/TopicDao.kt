package com.example.zhihu.data.local.dao

import androidx.room.*
import com.example.zhihu.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

/**
 * 话题数据访问对象
 */
@Dao
interface TopicDao {
    
    @Query("SELECT * FROM topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: String): TopicEntity?
    
    @Query("SELECT * FROM topics ORDER BY followerCount DESC")
    fun getAllTopics(): Flow<List<TopicEntity>>
    
    @Query("SELECT * FROM topics WHERE isFollowed = 1")
    fun getFollowedTopics(): Flow<List<TopicEntity>>
    
    @Query("SELECT * FROM topics WHERE name LIKE '%' || :keyword || '%'")
    fun searchTopics(keyword: String): Flow<List<TopicEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: TopicEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)
    
    @Query("UPDATE topics SET isFollowed = :isFollowed WHERE id = :topicId")
    suspend fun updateFollowStatus(topicId: String, isFollowed: Boolean)
    
    @Delete
    suspend fun deleteTopic(topic: TopicEntity)
}
