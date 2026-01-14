package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.HotListDao
import com.example.zhihu.data.local.entity.HotListEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 热榜 Repository
 */
@Singleton
class HotListRepository @Inject constructor(
    private val hotListDao: HotListDao
) {
    
    /**
     * 获取热榜数据流
     */
    fun getHotListFlow(category: String = "全站"): Flow<List<HotListEntity>> {
        return hotListDao.getHotList(category)
    }
    
    /**
     * 刷新热榜数据
     */
    suspend fun refreshHotList(category: String = "全站"): Result<List<HotListEntity>> {
        return try {
            delay(500)
            
            val hotList = MockDataProvider.generateHotList(50)
            
            // 清除旧数据并插入新数据
            hotListDao.deleteHotListByCategory(category)
            hotListDao.insertHotList(hotList)
            
            Result.success(hotList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
