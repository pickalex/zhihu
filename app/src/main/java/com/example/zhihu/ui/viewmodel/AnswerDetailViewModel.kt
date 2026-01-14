package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.local.entity.CommentEntity
import com.example.zhihu.data.repository.QuestionRepository
import com.example.zhihu.data.repository.CommentRepository
import com.example.zhihu.data.repository.FeedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 回答详情 UI 状态
 */
data class AnswerDetailUiState(
    val isLoading: Boolean = true,
    val answer: AnswerEntity? = null,
    val comments: List<CommentEntity> = emptyList(),
    val isCommentsLoading: Boolean = false,
    val showComments: Boolean = false,
    val isFollowingAuthor: Boolean = false,
    val error: String? = null
)

private const val SHOW_COMMENTS_KEY = "show_comments"

/**
 * 回答详情 ViewModel
 */
@HiltViewModel
class AnswerDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val questionRepository: QuestionRepository,
    private val commentRepository: CommentRepository,
    private val feedRepository: FeedRepository
) : ViewModel() {
    
    private val answerId: String = savedStateHandle.get<String>("answerId") ?: ""
    
    private val _uiState = MutableStateFlow(
        AnswerDetailUiState(
            // 1. 初始化时，从 savedStateHandle 恢复评论区的显示状态
            showComments = savedStateHandle.get<Boolean>(SHOW_COMMENTS_KEY) ?: false
        )
    )
    val uiState: StateFlow<AnswerDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadAnswer()
        // 2. 如果恢复的状态是“显示评论”，则自动加载评论数据
        if (uiState.value.showComments) {
            loadComments()
        }
    }
    
    /**
     * 加载回答详情
     */
    private fun loadAnswer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val answer = questionRepository.getAnswerById(answerId)
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        answer = answer
                    )
                }
                
                // 开始监听回答变化
                if (answer != null) {
                    questionRepository.getAnswerByIdFlow(answerId).collect { updatedAnswer ->
                        _uiState.update { it.copy(answer = updatedAnswer) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
    
    /**
     * 加载评论（也意味着展开评论区）
     */
    fun loadComments() {
        // 3. 当用户主动加载评论时，将“显示”状态保存到 savedStateHandle
        savedStateHandle[SHOW_COMMENTS_KEY] = true
        
        viewModelScope.launch {
            _uiState.update { it.copy(isCommentsLoading = true, showComments = true) }
            
            // 监听评论数据
            commentRepository.getCommentsFlow(answerId).collect { comments ->
                _uiState.update { 
                    it.copy(
                        comments = comments,
                        isCommentsLoading = false
                    )
                }
            }
        }
        
        // 刷新评论
        viewModelScope.launch {
            commentRepository.refreshComments(answerId)
        }
    }
    
    /**
     * 隐藏评论
     */
    fun hideComments() {
        // 4. 当用户隐藏评论时，将“隐藏”状态保存到 savedStateHandle
        savedStateHandle[SHOW_COMMENTS_KEY] = false
        _uiState.update { it.copy(showComments = false) }
    }
    
    /**
     * 点赞回答
     */
    fun voteUp() {
        val answer = _uiState.value.answer ?: return
        viewModelScope.launch {
            feedRepository.voteUpAnswer(answerId, !answer.isVotedUp)
        }
    }
    
    /**
     * 收藏回答
     */
    fun favorite() {
        val answer = _uiState.value.answer ?: return
        viewModelScope.launch {
            feedRepository.favoriteAnswer(answerId, !answer.isFavorited)
        }
    }
    
    /**
     * 发表评论
     */
    fun postComment(content: String) {
        viewModelScope.launch {
            commentRepository.postComment(
                targetId = answerId,
                targetType = "answer",
                content = content,
                authorId = "current_user",
                authorName = "知乎用户",
                authorAvatar = "https://picsum.photos/seed/current/200"
            )
        }
    }
    
    /**
     * 点赞评论
     */
    fun likeComment(commentId: String, currentState: Boolean) {
        viewModelScope.launch {
            commentRepository.likeComment(commentId, !currentState)
        }
    }
    
    /**
     * 关注/取消关注作者
     */
    fun toggleFollowAuthor() {
        _uiState.update { it.copy(isFollowingAuthor = !it.isFollowingAuthor) }
    }
}