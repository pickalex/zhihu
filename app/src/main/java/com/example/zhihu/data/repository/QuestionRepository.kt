package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.QuestionDao
import com.example.zhihu.data.local.dao.AnswerDao
import com.example.zhihu.data.local.entity.QuestionEntity
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 问答 Repository
 */
@Singleton
class QuestionRepository @Inject constructor(
    private val questionDao: QuestionDao,
    private val answerDao: AnswerDao
) {
    
    /**
     * 根据 ID 获取问题
     */
    suspend fun getQuestionById(questionId: String): QuestionEntity? {
        // 先从本地获取
        val localQuestion = questionDao.getQuestionById(questionId)
        if (localQuestion != null) {
            return localQuestion
        }
        
        // 模拟从网络获取
        delay(300)
        val questions = MockDataProvider.generateQuestions(1)
        val question = questions.firstOrNull()?.copy(id = questionId)
        question?.let { questionDao.insertQuestion(it) }
        return question
    }
    
    /**
     * 获取问题的回答列表
     */
    fun getAnswersByQuestionFlow(questionId: String): Flow<List<AnswerEntity>> {
        return answerDao.getAnswersByQuestion(questionId)
    }
    
    /**
     * 刷新问题的回答
     */
    suspend fun refreshAnswers(questionId: String): Result<List<AnswerEntity>> {
        return try {
            delay(500)
            val answers = MockDataProvider.generateAnswers(20).map { 
                it.copy(questionId = questionId) 
            }
            answerDao.insertAnswers(answers)
            Result.success(answers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取回答详情
     */
    suspend fun getAnswerById(answerId: String): AnswerEntity? {
        val localAnswer = answerDao.getAnswerById(answerId)
        if (localAnswer != null) {
            return localAnswer
        }
        
        delay(300)
        val answers = MockDataProvider.generateAnswers(1)
        val answer = answers.firstOrNull()?.copy(id = answerId)
        answer?.let { answerDao.insertAnswer(it) }
        return answer
    }
    
    /**
     * 获取回答详情 Flow
     */
    fun getAnswerByIdFlow(answerId: String): Flow<AnswerEntity?> {
        return answerDao.getAnswerByIdFlow(answerId)
    }
}
