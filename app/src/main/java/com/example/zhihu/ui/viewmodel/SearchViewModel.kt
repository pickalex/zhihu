package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.local.entity.QuestionEntity
import com.example.zhihu.data.local.entity.SearchHistoryEntity
import com.example.zhihu.data.repository.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 搜索 UI 状态
 */
data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val searchHistory: List<SearchHistoryEntity> = emptyList(),
    val hotSearches: List<String> = emptyList(),
    val searchResults: List<QuestionEntity> = emptyList(),
    val showResults: Boolean = false,
    val error: String? = null
)

/**
 * 搜索 ViewModel
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    
    private var searchJob: Job? = null
    
    init {
        // 加载搜索历史
        viewModelScope.launch {
            searchRepository.getSearchHistoryFlow().collect { history ->
                _uiState.update { it.copy(searchHistory = history) }
            }
        }
        
        // 加载热门搜索
        viewModelScope.launch {
            val hotSearches = searchRepository.getHotSearches()
            _uiState.update { it.copy(hotSearches = hotSearches) }
        }
    }
    
    /**
     * 更新搜索关键词
     */
    fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query) }
        
        // 如果关键词为空，显示历史和热门搜索
        if (query.isEmpty()) {
            _uiState.update { it.copy(showResults = false, searchResults = emptyList()) }
        }
    }
    
    /**
     * 执行搜索
     */
    fun search(query: String = _uiState.value.query) {
        if (query.isBlank()) return
        
        // 取消之前的搜索
        searchJob?.cancel()
        
        searchJob = viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    query = query,
                    isSearching = true, 
                    showResults = true,
                    error = null
                ) 
            }
            
            searchRepository.searchQuestions(query)
                .onSuccess { results ->
                    _uiState.update { 
                        it.copy(
                            isSearching = false,
                            searchResults = results
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { 
                        it.copy(
                            isSearching = false,
                            error = throwable.message
                        )
                    }
                }
        }
    }
    
    /**
     * 删除单条搜索历史
     */
    fun deleteHistoryItem(keyword: String) {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory(keyword)
        }
    }
    
    /**
     * 清空搜索历史
     */
    fun clearHistory() {
        viewModelScope.launch {
            searchRepository.clearSearchHistory()
        }
    }
    
    /**
     * 清除搜索结果
     */
    fun clearResults() {
        _uiState.update { 
            it.copy(
                query = "",
                showResults = false,
                searchResults = emptyList()
            )
        }
    }
    
    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
