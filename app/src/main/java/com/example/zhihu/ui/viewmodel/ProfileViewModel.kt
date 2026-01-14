package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.UserEntity
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.datastore.UserPreferences
import com.example.zhihu.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 个人中心 UI 状态
 */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val user: UserEntity? = null,
    val isCurrentUser: Boolean = true,
    val answers: List<AnswerEntity> = emptyList(),
    val favorites: List<AnswerEntity> = emptyList(),
    val selectedTab: Int = 0, // 0: 回答, 1: 收藏
    val isDarkMode: Boolean = false,
    val error: String? = null,
    val currentLanguageCode: String = "system"
)

/**
 * 个人中心 ViewModel
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    
    // 如果有 userId 参数则查看他人主页，否则查看自己的主页
    private val userId: String? = savedStateHandle.get<String>("userId")
    private val isCurrentUser: Boolean = userId == null
    
    private val _uiState = MutableStateFlow(ProfileUiState(isCurrentUser = isCurrentUser))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    init {
        // 1. 将所有状态的监听和合并集中在一个地方
        observeStateChanges()
        
        // 2. 一次性的数据加载/刷新操作
        loadUser()
        loadAnswers()
    }
    
    /**
     * 使用 combine 操作符，将所有需要监听的 Flow 合并，统一更新 UI State。
     * 这是响应式 UI 编程的最佳实践。
     */
    private fun observeStateChanges() {
        // 确定要监听哪个用户的 Flow
        val userFlow = if (isCurrentUser) {
            userRepository.getCurrentUserFlow()
        } else {
            userRepository.getUserByIdFlow(userId!!)
        }

        viewModelScope.launch {
            combine(
                userFlow, 
                userPreferences.isDarkMode,
                userPreferences.languageCode,
                userRepository.getFavoritedAnswersFlow()
            ) { user, isDark, langCode, favorites ->
                // 在这个 lambda 中，你可以拿到所有 Flow 的最新值
                // 用它们来构建一个全新的、完整的 UiState
                _uiState.update { currentState ->
                    currentState.copy(
                        user = user,
                        isDarkMode = isDark,
                        currentLanguageCode = langCode,
                        favorites = favorites
                    )
                }
            }.collect() // collect() 开始监听这个合并后的 Flow
        }
    }
    
    /**
     * 加载用户信息（一次性网络请求）
     */
    private fun loadUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                if (isCurrentUser) {
                    userRepository.refreshCurrentUser()
                } else {
                    userRepository.refreshUserById(userId!!)
                }
                _uiState.update { it.copy(isLoading = false) } // 加载成功后停止 loading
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
     * 加载用户回答
     */
    private fun loadAnswers() {
        val targetUserId = userId ?: "current_user"
        
        viewModelScope.launch {
            userRepository.getUserAnswersFlow(targetUserId).collect { answers ->
                _uiState.update { it.copy(answers = answers) }
            }
        }
        
        // 刷新回答
        viewModelScope.launch {
            userRepository.refreshUserAnswers(targetUserId)
        }
    }
    
    /**
     * 切换 Tab
     */
    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }
    
    /**
     * 关注/取消关注
     */
    fun toggleFollow() {
        if (isCurrentUser) return
        val user = _uiState.value.user ?: return
        
        viewModelScope.launch {
            userRepository.toggleFollow(user.id, !user.isFollowed)
        }
    }
    
    /**
     * 切换深色模式
     */
    fun toggleDarkMode() {
        viewModelScope.launch {
            userPreferences.setDarkMode(!_uiState.value.isDarkMode)
        }
    }
    
    /**
     * 登出
     */
    fun logout() {
        viewModelScope.launch {
            userPreferences.logout()
        }
    }
    
    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}