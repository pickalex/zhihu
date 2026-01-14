package com.example.zhihu.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.example.zhihu.data.local.entity.QuestionEntity
import kotlinx.coroutines.flow.Flow

/**
 * 问题数据访问对象
 */
@Dao
interface QuestionDao {
    
    @Query("SELECT * FROM questions WHERE id = :questionId")
    suspend fun getQuestionById(questionId: String): QuestionEntity?
    
    @Query("SELECT * FROM questions WHERE id = :questionId")
    fun getQuestionByIdFlow(questionId: String): Flow<QuestionEntity?>
    
    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>
    
    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun getQuestionsPaging(): PagingSource<Int, QuestionEntity>
    
    @Query("SELECT * FROM questions WHERE authorId = :authorId ORDER BY createdAt DESC")
    fun getQuestionsByAuthor(authorId: String): Flow<List<QuestionEntity>>
    
    @Query("SELECT * FROM questions WHERE title LIKE '%' || :keyword || '%' OR content LIKE '%' || :keyword || '%'")
    fun searchQuestions(keyword: String): Flow<List<QuestionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)
    
    @Update
    suspend fun updateQuestion(question: QuestionEntity)
    
    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)
    
    @Query("DELETE FROM questions")
    suspend fun deleteAllQuestions()
}
