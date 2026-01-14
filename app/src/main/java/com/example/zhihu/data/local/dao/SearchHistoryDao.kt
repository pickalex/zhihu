package com.example.zhihu.data.local.dao

import androidx.room.*
import com.example.zhihu.data.local.entity.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 搜索历史数据访问对象
 */
@Dao
interface SearchHistoryDao {
    
    @Query("SELECT * FROM search_history ORDER BY lastSearchAt DESC LIMIT :limit")
    fun getSearchHistory(limit: Int = 20): Flow<List<SearchHistoryEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(searchHistory: SearchHistoryEntity)
    
    @Query("DELETE FROM search_history WHERE keyword = :keyword")
    suspend fun deleteSearchHistory(keyword: String)
    
    @Query("DELETE FROM search_history")
    suspend fun deleteAllSearchHistory()
    
    @Query("UPDATE search_history SET searchCount = searchCount + 1, lastSearchAt = :time WHERE keyword = :keyword")
    suspend fun updateSearchCount(keyword: String, time: Long = System.currentTimeMillis())
}
