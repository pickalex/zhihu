package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.AnswerDao
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 首页 Feed 仓库 (Repository)
 *
 * Repository 模式是 Android 架构中的关键模式。
 * 它的作用是作为数据的"单一真实来源" (Single Source of Truth)，协调本地数据库 (Room) 和网络数据源。
 * UI 层 (ViewModel) 只需要调用 Repository，不需要关心数据是从网络来的还是数据库来的。
 *
 * @Singleton: Hilt 注解，表示在整个应用生命周期中，这个类只有一个实例。
 * 这对于 Repository 很重要，因为我们要确保数据状态的一致性。
 */
@Singleton
class FeedRepository @Inject constructor(
    private val answerDao: AnswerDao // 注入本地数据库访问接口
) {
    
    /**
     * 获取推荐 Feed 流 (Flow)
     *
     * @return Flow<List<AnswerEntity>>: 返回一个 Kotlin Flow。
     * Flow 类似于一个管道，数据会源源不断地流出来。
     * 这里我们直接返回 Room 数据库的 Flow。
     * Room 有个非常强大的功能：当数据库中的数据发生变化（增删改）时，它会自动发射新的 List，
     * UI 会自动收到更新并刷新。
     */
    fun getRecommendFeedFlow(): Flow<List<AnswerEntity>> = answerDao.getAllAnswers()
    
    /**
     * 刷新推荐 Feed (网络请求)
     *
     * 这是一个 suspend 函数，必须在协程 (Coroutine) 中运行。
     *
     * @param forceRefresh: 是否强制刷新。如果为 true，会先清空旧缓存。
     * @return Result<List<AnswerEntity>>: 使用 Result 包装结果，类似 Try-Catch。
     * 它可以是 Success (包含数据) 或者 Failure (包含异常)。
     */
    suspend fun refreshRecommendFeed(forceRefresh: Boolean = false): Result<List<AnswerEntity>> {
        return try {
            // delay(500): 暂停 500 毫秒。
            // 为什么？因为我们没有真正的后端，这里模拟网络延迟，让加载圈转一会儿，
            // 这样用户体验更真实。
            delay(500)
            
            // 获取模拟数据
            val answers = MockDataProvider.generateAnswers(30)
            
            // 数据库事务操作
            if (forceRefresh) {
                // 如果是下拉刷新，先清空本地数据库
                answerDao.deleteAllAnswers()
            }
            // 将新数据插入数据库
            // 注意：我们这里是"向数据库写"，而不是"直接返回数据给 UI"。
            // UI 是通过上面的 getRecommendFeedFlow() 监听到数据库变化而自动更新的。
            // 这就是 "单一真实来源" 的精髓。
            answerDao.insertAnswers(answers)
            
            Result.success(answers)
        } catch (e: Exception) {
            // 如果发生错误，封装到 Result.failure 中返回
            Result.failure(e)
        }
    }
    
    /**
     * 加载更多推荐内容 (分页加载)
     *
     * @param offset: 偏移量 (虽然这里用作 Mock 的 startIndex)，
     * 在真实 API 中通常用于告诉服务器从第几条开始取数据。
     */
    suspend fun loadMoreRecommendFeed(offset: Int): Result<List<AnswerEntity>> {
        return try {
            delay(300)
            // 模拟生成更多数据，offset 确保生成的数据 ID 是唯一的，不会和之前的冲突
            val answers = MockDataProvider.generateAnswers(20, startIndex = offset)
            
            // 将新数据追加到数据库
            // Flow 会再次自动触发，UI 会显示更多内容
            answerDao.insertAnswers(answers)
            
            Result.success(answers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 点赞回答
     *
     * @param isVotedUp: 是否已赞 (true=已赞, false=未赞)
     */
    suspend fun voteUpAnswer(answerId: String, isVotedUp: Boolean): Result<Unit> {
        return try {
            // 计算增量：如果原本已赞现在取消(-1)，如果原本未赞现在点赞(+1)
            val delta = if (isVotedUp) 1 else -1
            
            // 更新数据库中的状态和数字
            // UI 会自动更新图标和数字
            answerDao.updateVoteUp(answerId, isVotedUp, delta)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 收藏回答
     */
    suspend fun favoriteAnswer(answerId: String, isFavorited: Boolean): Result<Unit> {
        return try {
            answerDao.updateFavorite(answerId, isFavorited)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
