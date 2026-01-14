package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.SearchHistoryDao
import com.example.zhihu.data.local.dao.QuestionDao
import com.example.zhihu.data.local.entity.SearchHistoryEntity
import com.example.zhihu.data.local.entity.QuestionEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 搜索 Repository
 */
@Singleton
class SearchRepository @Inject constructor(
    private val searchHistoryDao: SearchHistoryDao,
    private val questionDao: QuestionDao
) {
    
    /**
     * 获取搜索历史
     */
    fun getSearchHistoryFlow(limit: Int = 20): Flow<List<SearchHistoryEntity>> {
        return searchHistoryDao.getSearchHistory(limit)
    }
    
    /**
     * 保存搜索记录
     */
    suspend fun saveSearchHistory(keyword: String) {
        val history = SearchHistoryEntity(
            keyword = keyword,
            lastSearchAt = System.currentTimeMillis()
        )
        searchHistoryDao.insertSearchHistory(history)
    }
    
    /**
     * 删除单条搜索记录
     */
    suspend fun deleteSearchHistory(keyword: String) {
        searchHistoryDao.deleteSearchHistory(keyword)
    }
    
    /**
     * 清空搜索历史
     */
    suspend fun clearSearchHistory() {
        searchHistoryDao.deleteAllSearchHistory()
    }
    
    /**
     * 搜索问题
     */
    suspend fun searchQuestions(keyword: String): Result<List<QuestionEntity>> {
        return try {
            // 保存搜索记录
            saveSearchHistory(keyword)
            
            // 模拟网络搜索
            delay(500)
            val questions = MockDataProvider.generateQuestions(20).map {
                it.copy(title = if (it.title.contains(keyword)) it.title else "$keyword - ${it.title}")
            }
            questionDao.insertQuestions(questions)
            
            Result.success(questions)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 获取热门搜索
     */
    suspend fun getHotSearches(): List<String> {
        delay(200)
        return listOf(
            "Android 面试", "Kotlin 协程", "Jetpack Compose",
            "Flutter vs React Native", "MVVM 架构",
            "性能优化", "内存泄漏", "Hilt 依赖注入"
        )
    }
}
