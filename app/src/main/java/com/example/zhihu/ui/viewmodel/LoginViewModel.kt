package com.example.zhihu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.zhihu.data.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun login(username: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            // 模拟网络请求延迟
            delay(1000)
            
            // 模拟登录成功，保存登录状态
            // 实际项目中这里应该调用 Repository 进行网络请求
            userPreferences.saveLoginState(
                isLoggedIn = true,
                userId = "user_${System.currentTimeMillis()}", // Mock ID
                token = "mock_token_${System.currentTimeMillis()}"
            )
            
            _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
        }
    }
    
    fun register(username: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            delay(1000)
            
            // 注册成功同时也自动登录
            userPreferences.saveLoginState(
                isLoggedIn = true,
                userId = "user_${System.currentTimeMillis()}",
                token = "mock_token_${System.currentTimeMillis()}"
            )
            
            _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }
}

data class LoginUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)
