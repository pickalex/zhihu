package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.AnswerEntity
import com.example.zhihu.data.repository.FeedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 首页 Feed UI 状态 (UI State)
 *
 * 这是一个 Data Class，用于封装首页 Feed 所需的所有状态数据。
 * 在 MVVM (Model-View-ViewModel) 架构中，UI 应该只观察这个状态对象。
 * 
 * @property isLoading: 是否正在加载更多数据 (底部加载)。
 * @property isRefreshing: 是否正在下拉刷新 (顶部加载)。
 * @property feeds: 当前显示的文章/回答列表，直接来自数据库。
 * @property error: 如果发生错误，这里存储错误信息；否则为 null。
 */
data class FeedUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val feeds: List<AnswerEntity> = emptyList(),
    val error: String? = null
)

/**
 * 首页 ViewModel
 *
 * ViewModel 的主要职责是：
 * 1. 保存 UI 状态 (State)，即使屏幕旋转也不会丢失。
 * 2. 处理业务逻辑 (Business Logic)，如调用 Repository 获取数据。
 * 3. 将数据转换为 UI 易于展示的格式。
 *
 * @HiltViewModel: 告诉 Hilt 这是一个 ViewModel，可以被注入。
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val feedRepository: FeedRepository // 注入 Repository
) : ViewModel() {
    
    // _uiState: 内部可变的状态流 (MutableStateFlow)。
    // 我们使用下划线前缀表示这是私有的，不应该被外部直接修改。
    private val _uiState = MutableStateFlow(FeedUiState())
    
    // uiState: 公开的不可变状态流 (StateFlow)。
    // UI 层 (View) 只能观察这个流，不能修改它，保证了数据流动的单向性 (Unidirectional Data Flow)。
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()
    
    // 当前选中的 Tab 索引 (关注/推荐/热榜)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()
    
    init {
        // init 代码块在 ViewModel 创建时立即执行。
        
        // viewModelScope: 可以在这里启动协程。
        // 当 ViewModel 被销毁时，这个作用域下的所有协程会自动取消，防止内存泄漏。
        viewModelScope.launch {
            // 监听 Repository 提供的 Flow 数据流。
            // 只要数据库中的数据发生变化，collect 代码块就会被触发。
            feedRepository.getRecommendFeedFlow().collect { feeds ->
                // 更新 UI 状态。
                // update { ... } 是线程安全的更新方式。
                // it.copy(...) 创建一个新的状态对象，只修改变动的部分。
                _uiState.update { it.copy(feeds = feeds, isLoading = false) }
            }
        }
        
        // 初始加载数据（使用 isLoading 而不是 isRefreshing）
        initialLoad()
    }
    
    /**
     * 选择 Tab
     * @param index: 0=关注, 1=推荐, 2=热榜
     */
    fun selectTab(index: Int) {
        _selectedTab.value = index
    }
    
    /**
     * 初始加载（不显示下拉刷新指示器）
     */
    private fun initialLoad() {
        viewModelScope.launch {
            // 初始加载使用 isLoading，不使用 isRefreshing
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            feedRepository.refreshRecommendFeed(forceRefresh = false)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { throwable ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = throwable.message ?: "加载失败"
                        ) 
                    }
                }
        }
    }
    
    /**
     * 刷新 Feed (下拉刷新)
     */
    fun refreshFeed() {
        viewModelScope.launch {
            // 1. 设置刷新状态为 true，UI 会显示下拉刷新指示器
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            
            // 2. 调用 Repository 执行实际的网络请求 (或模拟请求)
            feedRepository.refreshRecommendFeed(forceRefresh = true)
                .onSuccess {
                    // 3. 成功后，只需关闭刷新状态。
                    // 数据会自动通过上面的 getRecommendFeedFlow().collect 更新，不需要在这里手动赋值。
                    _uiState.update { it.copy(isRefreshing = false) }
                }
                .onFailure { throwable ->
                    // 4. 失败后，记录错误信息，UI 可以显示 Toast 或 Snackbar。
                    _uiState.update { 
                        it.copy(
                            isRefreshing = false, 
                            error = throwable.message ?: "加载失败"
                        ) 
                    }
                }
        }
    }
    
    /**
     * 加载更多 (上拉加载)
     */
    fun loadMore() {
        // 防止重复加载：如果已经在加载中，直接返回
        if (_uiState.value.isLoading) return
        
        viewModelScope.launch {
            // 1. 设置 loading 状态，UI 可以在列表底部显示菊花图
            _uiState.update { it.copy(isLoading = true) }
            
            // 2. 请求更多数据，传入当前列表长度作为 offset
            feedRepository.loadMoreRecommendFeed(_uiState.value.feeds.size)
                .onSuccess {
                    // 3. 成功，关闭 loading
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { throwable ->
                    // 4. 失败，显示错误
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = throwable.message
                        ) 
                    }
                }
        }
    }
    
    /**
     * 点赞回答
     *
     * @param currentState: 当前的点赞状态，主要用于取反
     */
    fun voteUpAnswer(answerId: String, currentState: Boolean) {
        viewModelScope.launch {
            feedRepository.voteUpAnswer(answerId, !currentState)
        }
    }
    
    /**
     * 收藏回答
     */
    fun favoriteAnswer(answerId: String, currentState: Boolean) {
        viewModelScope.launch {
            feedRepository.favoriteAnswer(answerId, !currentState)
        }
    }
    
    /**
     * 清除错误信息 (通常在显示过 Toast 后调用)
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
