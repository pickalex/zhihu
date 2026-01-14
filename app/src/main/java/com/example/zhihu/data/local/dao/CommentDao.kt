package com.example.zhihu.data.local.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.example.zhihu.data.local.entity.CommentEntity
import kotlinx.coroutines.flow.Flow

/**
 * 评论数据访问对象
 */
@Dao
interface CommentDao {
    
    @Query("SELECT * FROM comments WHERE targetId = :targetId AND targetType = :targetType ORDER BY createdAt DESC")
    fun getCommentsByTarget(targetId: String, targetType: String): Flow<List<CommentEntity>>
    
    @Query("SELECT * FROM comments WHERE targetId = :targetId AND targetType = :targetType ORDER BY createdAt DESC")
    fun getCommentsByTargetPaging(targetId: String, targetType: String): PagingSource<Int, CommentEntity>
    
    @Query("SELECT * FROM comments WHERE parentId = :parentId ORDER BY createdAt ASC")
    fun getReplies(parentId: String): Flow<List<CommentEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)
    
    @Delete
    suspend fun deleteComment(comment: CommentEntity)
    
    @Query("DELETE FROM comments WHERE targetId = :targetId")
    suspend fun deleteCommentsByTarget(targetId: String)
    
    @Query("UPDATE comments SET isLiked = :isLiked, likeCount = likeCount + :delta WHERE id = :commentId")
    suspend fun updateLike(commentId: String, isLiked: Boolean, delta: Int)
}
