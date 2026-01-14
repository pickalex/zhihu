package com.example.zhihu.data.repository

import com.example.zhihu.data.local.dao.CommentDao
import com.example.zhihu.data.local.entity.CommentEntity
import com.example.zhihu.data.remote.MockDataProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 评论 Repository
 */
@Singleton
class CommentRepository @Inject constructor(
    private val commentDao: CommentDao
) {
    
    /**
     * 获取评论列表
     */
    fun getCommentsFlow(targetId: String, targetType: String = "answer"): Flow<List<CommentEntity>> {
        return commentDao.getCommentsByTarget(targetId, targetType)
    }
    
    /**
     * 刷新评论列表
     */
    suspend fun refreshComments(targetId: String): Result<List<CommentEntity>> {
        return try {
            delay(500)
            val comments = MockDataProvider.generateComments(targetId, 30)
            commentDao.insertComments(comments)
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 发表评论
     */
    suspend fun postComment(
        targetId: String,
        targetType: String,
        content: String,
        authorId: String,
        authorName: String,
        authorAvatar: String
    ): Result<CommentEntity> {
        return try {
            delay(300)
            val comment = CommentEntity(
                id = UUID.randomUUID().toString(),
                targetId = targetId,
                targetType = targetType,
                content = content,
                authorId = authorId,
                authorName = authorName,
                authorAvatar = authorAvatar,
                createdAt = System.currentTimeMillis()
            )
            commentDao.insertComment(comment)
            Result.success(comment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 点赞评论
     */
    suspend fun likeComment(commentId: String, isLiked: Boolean): Result<Unit> {
        return try {
            val delta = if (isLiked) 1 else -1
            commentDao.updateLike(commentId, isLiked, delta)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
