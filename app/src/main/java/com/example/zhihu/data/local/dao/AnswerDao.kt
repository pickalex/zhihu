package com.example.zhihu.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.example.zhihu.data.local.entity.AnswerEntity
import kotlinx.coroutines.flow.Flow

/**
 * 回答数据访问对象
 */
@Dao
interface AnswerDao {
    
    @Query("SELECT * FROM answers WHERE id = :answerId")
    suspend fun getAnswerById(answerId: String): AnswerEntity?
    
    @Query("SELECT * FROM answers WHERE id = :answerId")
    fun getAnswerByIdFlow(answerId: String): Flow<AnswerEntity?>
    
    @Query("SELECT * FROM answers ORDER BY createdAt DESC")
    fun getAllAnswers(): Flow<List<AnswerEntity>>
    
    @Query("SELECT * FROM answers ORDER BY updatedAt DESC")
    fun getAnswersPaging(): PagingSource<Int, AnswerEntity>
    
    @Query("SELECT * FROM answers WHERE questionId = :questionId ORDER BY voteUpCount DESC")
    fun getAnswersByQuestion(questionId: String): Flow<List<AnswerEntity>>
    
    @Query("SELECT * FROM answers WHERE questionId = :questionId ORDER BY voteUpCount DESC")
    fun getAnswersByQuestionPaging(questionId: String): PagingSource<Int, AnswerEntity>
    
    @Query("SELECT * FROM answers WHERE authorId = :authorId ORDER BY createdAt DESC")
    fun getAnswersByAuthor(authorId: String): Flow<List<AnswerEntity>>
    
    @Query("SELECT * FROM answers WHERE isFavorited = 1 ORDER BY createdAt DESC")
    fun getFavoritedAnswers(): Flow<List<AnswerEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswer(answer: AnswerEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<AnswerEntity>)
    
    @Update
    suspend fun updateAnswer(answer: AnswerEntity)
    
    @Delete
    suspend fun deleteAnswer(answer: AnswerEntity)
    
    @Query("DELETE FROM answers")
    suspend fun deleteAllAnswers()
    
    @Query("UPDATE answers SET isVotedUp = :isVotedUp, voteUpCount = voteUpCount + :delta WHERE id = :answerId")
    suspend fun updateVoteUp(answerId: String, isVotedUp: Boolean, delta: Int)
    
    @Query("UPDATE answers SET isFavorited = :isFavorited WHERE id = :answerId")
    suspend fun updateFavorite(answerId: String, isFavorited: Boolean)
}
