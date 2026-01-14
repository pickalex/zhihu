package com.example.zhihu.data.local.dao

import androidx.room.*
import com.example.zhihu.data.local.entity.HotListEntity
import kotlinx.coroutines.flow.Flow

/**
 * 热榜数据访问对象
 */
@Dao
interface HotListDao {
    
    @Query("SELECT * FROM hot_list WHERE category = :category ORDER BY rank ASC")
    fun getHotList(category: String = "全站"): Flow<List<HotListEntity>>
    
    @Query("SELECT * FROM hot_list ORDER BY rank ASC LIMIT :limit")
    fun getTopHotList(limit: Int = 50): Flow<List<HotListEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotList(hotList: List<HotListEntity>)
    
    @Query("DELETE FROM hot_list WHERE category = :category")
    suspend fun deleteHotListByCategory(category: String)
    
    @Query("DELETE FROM hot_list")
    suspend fun deleteAllHotList()
}
