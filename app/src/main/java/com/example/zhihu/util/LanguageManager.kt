package com.example.zhihu.util

import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.os.LocaleListCompat
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 语言管理器
 *
 * 使用 Compose 状态驱动的方式实现无闪烁语言切换。 通过更新 Configuration 和使用 CompositionLocal 来实现即时的 UI 更新， 无需 Activity
 * recreate。
 */
object LanguageManager {

    // 当前语言的 StateFlow，用于触发 Compose 重组
    private val _currentLanguageTag = MutableStateFlow(loadSavedLanguageTag())
    val currentLanguageTag: StateFlow<String> = _currentLanguageTag.asStateFlow()

    /** 支持的语言列表 */
    val supportedLanguages =
            listOf(
                    LanguageOption("system", "跟随系统", "System Default"),
                    LanguageOption("zh-CN", "简体中文", "Simplified Chinese"),
                    LanguageOption("zh-TW", "繁體中文", "Traditional Chinese"),
                    LanguageOption("en", "English", "English")
            )

    /** 设置新的应用语言（无闪烁版本） 通过更新 StateFlow 触发 Compose 重组，同时使用 AppCompatDelegate 持久化 */
    fun setLanguage(languageTag: String) {
        // 1. 更新 StateFlow，触发 Compose 重组
        _currentLanguageTag.value = languageTag

        // 2. 使用 AppCompatDelegate 持久化（但不会立即 recreate，因为我们手动控制）
        val localeList =
                if (languageTag == "system" || languageTag.isEmpty()) {
                    LocaleListCompat.getEmptyLocaleList()
                } else {
                    val locale = getLocaleByCode(languageTag)
                    LocaleListCompat.create(locale)
                }
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    /** 获取当前设置的应用语言 */
    fun getCurrentLanguageTag(): String = _currentLanguageTag.value

    /** 获取当前语言的显示名称 */
    fun getCurrentLanguageDisplayName(currentTag: String = getCurrentLanguageTag()): String {
        return supportedLanguages.find { it.tag == currentTag }?.displayName
                ?: supportedLanguages.first().displayName
    }

    /** 获取指定语言标签对应的 Locale */
    fun getLocaleByCode(code: String): Locale {
        return when (code) {
            "zh-CN" -> Locale.SIMPLIFIED_CHINESE
            "zh-TW" -> Locale.TRADITIONAL_CHINESE
            "en" -> Locale.ENGLISH
            "system" -> Locale.getDefault()
            else -> Locale.forLanguageTag(code)
        }
    }

    /** 根据语言标签创建对应的 Configuration */
    fun createConfigurationForLocale(
            baseConfig: Configuration,
            languageTag: String
    ): Configuration {
        val locale =
                if (languageTag == "system") {
                    Locale.getDefault()
                } else {
                    getLocaleByCode(languageTag)
                }

        return Configuration(baseConfig).apply { setLocale(locale) }
    }

    /** 从 AppCompatDelegate 加载已保存的语言设置 */
    private fun loadSavedLanguageTag(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) {
            return "system"
        }
        val locale = locales.get(0) ?: return "system"
        return normalizeTag(locale.toLanguageTag())
    }

    /** 规范化语言标签 */
    private fun normalizeTag(tag: String): String {
        return when {
            tag.startsWith("zh-CN") || tag.startsWith("zh-Hans") -> "zh-CN"
            tag.startsWith("zh-TW") || tag.startsWith("zh-HK") || tag.startsWith("zh-Hant") ->
                    "zh-TW"
            tag.startsWith("en") -> "en"
            else -> "system"
        }
    }
}

/** 语言选项数据类 */
data class LanguageOption(
        val tag: String, // 语言标签 (BCP 47)
        val displayName: String, // 本地显示名称
        val englishName: String // 英文名称
)

/**
 * 提供本地化 Context 和 Configuration 的 Composable 包装器
 *
 * 用法：在 App 的最外层包裹此 Composable
 * ```
 * LocalizedContent {
 *     // 你的 App 内容
 * }
 * ```
 */
@Composable
fun LocalizedContent(content: @Composable () -> Unit) {
    val baseConfiguration = LocalConfiguration.current

    // 观察语言变化
    val currentLanguageTag by LanguageManager.currentLanguageTag.collectAsState()

    // 根据当前语言创建新的 Configuration
    val localizedConfiguration =
            remember(currentLanguageTag, baseConfiguration) {
                LanguageManager.createConfigurationForLocale(baseConfiguration, currentLanguageTag)
            }

    // 只提供本地化的 Configuration，保留原始 Context（Activity Context）
    // 这样 Hilt ViewModel 可以正常工作
    CompositionLocalProvider(LocalConfiguration provides localizedConfiguration) { content() }
}

/** Compose 中获取当前语言的 State（简化版） */
@Composable
fun rememberCurrentLanguage(): State<String> {
    return LanguageManager.currentLanguageTag.collectAsState()
}
