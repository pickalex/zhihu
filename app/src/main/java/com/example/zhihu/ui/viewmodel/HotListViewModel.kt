package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.HotListEntity
import com.example.zhihu.data.repository.HotListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 热榜 UI 状态
 */
data class HotListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val hotList: List<HotListEntity> = emptyList(),
    val error: String? = null
)

/**
 * 热榜 ViewModel
 */
@HiltViewModel
class HotListViewModel @Inject constructor(
    private val hotListRepository: HotListRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HotListUiState())
    val uiState: StateFlow<HotListUiState> = _uiState.asStateFlow()
    
    init {
        // 监听热榜数据
        viewModelScope.launch {
            hotListRepository.getHotListFlow().collect { hotList ->
                _uiState.update { it.copy(hotList = hotList, isLoading = false) }
            }
        }
        
        // 初始加载（使用 isLoading 而不是 isRefreshing）
        initialLoad()
    }
    
    /**
     * 初始加载（不显示下拉刷新指示器）
     */
    private fun initialLoad() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            hotListRepository.refreshHotList()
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
     * 刷新热榜（下拉刷新）
     */
    fun refreshHotList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            
            hotListRepository.refreshHotList()
                .onSuccess {
                    _uiState.update { it.copy(isRefreshing = false) }
                }
                .onFailure { throwable ->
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
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
