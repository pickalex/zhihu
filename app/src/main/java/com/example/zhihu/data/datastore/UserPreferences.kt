package com.example.zhihu.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zhihu_preferences")

/**
 * 用户偏好设置管理
 * 使用 DataStore 替代 SharedPreferences
 */
@Singleton
class UserPreferences @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_TOKEN = stringPreferencesKey("user_token")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        private val KEY_AUTO_PLAY_VIDEO = booleanPreferencesKey("auto_play_video")
        private val KEY_NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        private val KEY_FONT_SIZE = intPreferencesKey("font_size") // 0: 小, 1: 中, 2: 大
        private val KEY_LOGIN_TIMESTAMP = longPreferencesKey("login_timestamp")
        private val KEY_LANGUAGE_CODE = stringPreferencesKey("language_code")
    }
    
    /**
     * 当前语言代码
     * system, zh-CN, zh-TW, en
     */
    val languageCode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_LANGUAGE_CODE] ?: "system"
    }
    
    /**
     * 是否已登录 (Login Status)
     * 
     * 这里增加了 7 天免登录的逻辑：
     * 即使 KEY_IS_LOGGED_IN 为 true，也要检查登录时间是否过期。
     */
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        val isLoggedIn = preferences[KEY_IS_LOGGED_IN] ?: false
        if (isLoggedIn) {
            val loginTime = preferences[KEY_LOGIN_TIMESTAMP] ?: 0L
            val currentTime = System.currentTimeMillis()
            // 7 天的毫秒数 = 7 * 24 * 60 * 60 * 1000
            val sevenDaysInMillis = 7L * 24 * 60 * 60 * 1000
            // 如果当前时间减去登录时间小于 7 天，则认为有效
            currentTime - loginTime < sevenDaysInMillis
        } else {
            false
        }
    }
    
    /**
     * 当前用户 ID
     */
    val userId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_ID]
    }
    
    /**
     * 是否深色模式
     */
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_DARK_MODE] ?: false
    }
    
    /**
     * 是否自动播放视频
     */
    val autoPlayVideo: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_AUTO_PLAY_VIDEO] ?: true
    }
    
    /**
     * 是否开启通知
     */
    val notificationEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATION_ENABLED] ?: true
    }
    
    /**
     * 字体大小
     */
    val fontSize: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_FONT_SIZE] ?: 1
    }
    
    /**
     * 保存登录状态
     */
    suspend fun saveLoginState(isLoggedIn: Boolean, userId: String?, token: String?) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = isLoggedIn
            if (isLoggedIn) {
                // 保存当前登录时间戳
                preferences[KEY_LOGIN_TIMESTAMP] = System.currentTimeMillis()
            }
            
            if (userId != null) {
                preferences[KEY_USER_ID] = userId
            } else {
                preferences.remove(KEY_USER_ID)
            }
            if (token != null) {
                preferences[KEY_USER_TOKEN] = token
            } else {
                preferences.remove(KEY_USER_TOKEN)
            }
        }
    }
    
    /**
     * 设置深色模式
     */
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }
    
    /**
     * 设置自动播放视频
     */
    suspend fun setAutoPlayVideo(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_AUTO_PLAY_VIDEO] = enabled
        }
    }
    
    /**
     * 设置通知开关
     */
    suspend fun setNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_NOTIFICATION_ENABLED] = enabled
        }
    }
    
    /**
     * 设置字体大小
     */
    suspend fun setFontSize(size: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_FONT_SIZE] = size
        }
    }
    
    /**
     * 设置语言代码
     */
    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LANGUAGE_CODE] = code
        }
    }
    
    /**
     * 登出
     */
    suspend fun logout() {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = false
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_TOKEN)
            preferences.remove(KEY_LOGIN_TIMESTAMP)
        }
    }
    
    /**
     * 清除所有设置
     */
    suspend fun clearAll() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
