package com.example.zhihu.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 扩展颜色配置 类似 Flutter 的 ThemeExtension，用于定义 UI 设计师提供的自定义颜色 支持亮色/暗色模式自动切换
 *
 * 使用方式：ExtendedTheme.colors.brandGradientStart
 */
@Immutable
data class ExtendedColors(
        // ==================== 品牌色 ====================
        val brandGradientStart: Color,
        val brandGradientEnd: Color,
        val brandAccent: Color,

        // ==================== 功能色 ====================
        val success: Color,
        val successLight: Color,
        val warning: Color,
        val warningLight: Color,
        val info: Color,
        val infoLight: Color,
        val danger: Color,
        val dangerLight: Color,

        // ==================== 文本色 ====================
        val textTitle: Color, // 标题文字
        val textBody: Color, // 正文文字
        val textCaption: Color, // 辅助文字
        val textLink: Color, // 链接文字
        val textDisabled: Color, // 禁用文字
        val textPlaceholder: Color, // 占位文字

        // ==================== 背景色 ====================
        val bgPrimary: Color, // 主背景
        val bgSecondary: Color, // 次级背景
        val bgTertiary: Color, // 三级背景
        val bgElevated: Color, // 悬浮卡片背景
        val bgMask: Color, // 遮罩层

        // ==================== 边框色 ====================
        val borderPrimary: Color, // 主边框
        val borderSecondary: Color, // 次级边框
        val borderFocus: Color, // 聚焦边框

        // ==================== 按钮色 ====================
        val buttonPrimary: Color,
        val buttonPrimaryPressed: Color,
        val buttonSecondary: Color,
        val buttonSecondaryPressed: Color,
        val buttonDisabled: Color,

        // ==================== 状态色 ====================
        val online: Color, // 在线状态
        val offline: Color, // 离线状态
        val unread: Color, // 未读标记

        // ==================== 特殊用途 ====================
        val skeleton: Color, // 骨架屏颜色
        val shimmer: Color, // 骨架屏闪烁色
        val divider: Color, // 分割线
        val shadow: Color, // 阴影色
        val highlight: Color, // 高亮背景
        val tag: Color, // 标签背景
        val tagText: Color, // 标签文字
)

/** 亮色模式扩展颜色 */
val LightExtendedColors =
        ExtendedColors(
                // 品牌色
                brandGradientStart = Color(0xFF0066FF),
                brandGradientEnd = Color(0xFF00D4FF),
                brandAccent = Color(0xFFFF6B35),

                // 功能色
                success = Color(0xFF52C41A),
                successLight = Color(0xFFE6F7E6),
                warning = Color(0xFFFAAD14),
                warningLight = Color(0xFFFFF7E6),
                info = Color(0xFF1890FF),
                infoLight = Color(0xFFE6F7FF),
                danger = Color(0xFFFF4D4F),
                dangerLight = Color(0xFFFFF1F0),

                // 文本色
                textTitle = Color(0xFF1A1A1A),
                textBody = Color(0xFF333333),
                textCaption = Color(0xFF999999),
                textLink = Color(0xFF0066FF),
                textDisabled = Color(0xFFBFBFBF),
                textPlaceholder = Color(0xFFCCCCCC),

                // 背景色
                bgPrimary = Color(0xFFFFFFFF),
                bgSecondary = Color(0xFFF5F5F5),
                bgTertiary = Color(0xFFFAFAFA),
                bgElevated = Color(0xFFFFFFFF),
                bgMask = Color(0x40000000),

                // 边框色
                borderPrimary = Color(0xFFE5E5E5),
                borderSecondary = Color(0xFFF0F0F0),
                borderFocus = Color(0xFF0066FF),

                // 按钮色
                buttonPrimary = Color(0xFF0066FF),
                buttonPrimaryPressed = Color(0xFF0052CC),
                buttonSecondary = Color(0xFFF5F5F5),
                buttonSecondaryPressed = Color(0xFFE5E5E5),
                buttonDisabled = Color(0xFFCCCCCC),

                // 状态色
                online = Color(0xFF52C41A),
                offline = Color(0xFFBFBFBF),
                unread = Color(0xFFFF4D4F),

                // 特殊用途
                skeleton = Color(0xFFE5E5E5),
                shimmer = Color(0xFFF5F5F5),
                divider = Color(0xFFF0F0F0),
                shadow = Color(0x14000000),
                highlight = Color(0xFFFFF7E6),
                tag = Color(0xFFE6F7FF),
                tagText = Color(0xFF1890FF),
        )

/** 暗色模式扩展颜色 */
val DarkExtendedColors =
        ExtendedColors(
                // 品牌色
                brandGradientStart = Color(0xFF3385FF),
                brandGradientEnd = Color(0xFF33DDFF),
                brandAccent = Color(0xFFFF8A5C),

                // 功能色
                success = Color(0xFF73D13D),
                successLight = Color(0xFF1A3A1A),
                warning = Color(0xFFFFBE3D),
                warningLight = Color(0xFF3A3A1A),
                info = Color(0xFF40A9FF),
                infoLight = Color(0xFF1A2A3A),
                danger = Color(0xFFFF7875),
                dangerLight = Color(0xFF3A1A1A),

                // 文本色
                textTitle = Color(0xFFF5F5F5),
                textBody = Color(0xFFE0E0E0),
                textCaption = Color(0xFF808080),
                textLink = Color(0xFF3385FF),
                textDisabled = Color(0xFF595959),
                textPlaceholder = Color(0xFF666666),

                // 背景色
                bgPrimary = Color(0xFF121212),
                bgSecondary = Color(0xFF1E1E1E),
                bgTertiary = Color(0xFF252525),
                bgElevated = Color(0xFF2D2D2D),
                bgMask = Color(0x80000000),

                // 边框色
                borderPrimary = Color(0xFF3D3D3D),
                borderSecondary = Color(0xFF2D2D2D),
                borderFocus = Color(0xFF3385FF),

                // 按钮色
                buttonPrimary = Color(0xFF3385FF),
                buttonPrimaryPressed = Color(0xFF1A6EFF),
                buttonSecondary = Color(0xFF2D2D2D),
                buttonSecondaryPressed = Color(0xFF3D3D3D),
                buttonDisabled = Color(0xFF595959),

                // 状态色
                online = Color(0xFF73D13D),
                offline = Color(0xFF595959),
                unread = Color(0xFFFF7875),

                // 特殊用途
                skeleton = Color(0xFF3D3D3D),
                shimmer = Color(0xFF4D4D4D),
                divider = Color(0xFF2D2D2D),
                shadow = Color(0x40000000),
                highlight = Color(0xFF3A3A1A),
                tag = Color(0xFF1A2A3A),
                tagText = Color(0xFF40A9FF),
        )

/** CompositionLocal 用于提供扩展颜色 */
val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

/** 扩展主题访问对象 使用方式: ExtendedTheme.colors.success */
object ExtendedTheme {
    val colors: ExtendedColors
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current
}
