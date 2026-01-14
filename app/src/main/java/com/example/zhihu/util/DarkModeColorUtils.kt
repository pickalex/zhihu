package com.example.zhihu.util

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 黑暗模式颜色计算工具类
 *
 * 提供多种算法将浅色模式的颜色转换为适合黑暗模式显示的颜色。 这些算法考虑了对比度、可读性和视觉舒适度。
 */
object DarkModeColorUtils {

    // ==================== 主要转换方法 ====================

    /**
     * 将颜色转换为黑暗模式版本（推荐使用）
     *
     * 这是一个综合算法，会根据输入颜色的特性自动选择最佳的转换策略：
     * - 对于高饱和度的品牌色：保持色相，适度降低饱和度，调整亮度
     * - 对于灰色/中性色：进行亮度反转
     * - 对于接近黑色的颜色：使其变亮以在深色背景上可见
     *
     * @param color 原始颜色
     * @param preserveHue 是否保持原始色相（对品牌色很重要）
     * @return 适合黑暗模式的颜色
     */
    fun toDarkModeColor(color: Color, preserveHue: Boolean = true): Color {
        val hsl = colorToHSL(color)
        val (hue, saturation, lightness) = hsl

        // 判断是否为中性色（低饱和度）
        val isNeutral = saturation < 0.1f

        return if (isNeutral) {
            // 对于中性色，进行亮度反转
            invertLightness(color)
        } else {
            // 对于彩色，使用智能调整
            adaptColorForDarkMode(color, preserveHue)
        }
    }

    /**
     * 反转颜色的亮度（适用于中性色/灰度色）
     *
     * 将亮色变暗，暗色变亮，非常适合文本颜色和背景色的转换。
     *
     * @param color 原始颜色
     * @return 亮度反转后的颜色
     */
    fun invertLightness(color: Color): Color {
        val hsl = colorToHSL(color)
        val newLightness = 1f - hsl.third

        return hslToColor(hsl.first, hsl.second, newLightness, color.alpha)
    }

    /**
     * 智能调整彩色颜色以适应黑暗模式
     *
     * @param color 原始颜色
     * @param preserveHue 是否严格保持色相
     * @return 适合黑暗模式的颜色
     */
    fun adaptColorForDarkMode(color: Color, preserveHue: Boolean = true): Color {
        val hsl = colorToHSL(color)
        var (hue, saturation, lightness) = hsl

        // 降低饱和度以减少视觉疲劳（在暗色背景上，高饱和度颜色会显得刺眼）
        val adjustedSaturation = saturation * 0.85f

        // 调整亮度 - 确保在深色背景上有足够的对比度
        val adjustedLightness =
                when {
                    lightness < 0.3f -> lightness + 0.4f // 非常暗的颜色需要变亮很多
                    lightness < 0.5f -> lightness + 0.25f // 中等暗度的颜色适度变亮
                    lightness < 0.7f -> lightness + 0.1f // 中等亮度的颜色轻微变亮
                    else -> lightness - 0.1f // 很亮的颜色可以适度变暗
                }.coerceIn(0.4f, 0.85f)

        return hslToColor(hue, adjustedSaturation, adjustedLightness, color.alpha)
    }

    // ==================== 特殊用途的转换方法 ====================

    /**
     * 为文本颜色生成黑暗模式版本
     *
     * 确保在深色背景（如 #121212）上有良好的可读性。
     *
     * @param color 原始文本颜色
     * @param backgroundLuminance 背景的相对亮度（默认为典型深色背景）
     * @return 适合黑暗模式的文本颜色
     */
    fun toDarkModeTextColor(color: Color, backgroundLuminance: Float = 0.05f): Color {
        val hsl = colorToHSL(color)

        // 对于文本，我们需要确保足够的对比度
        // WCAG 建议正常文本的对比度至少为 4.5:1
        val targetLightness =
                when {
                    hsl.third < 0.5f -> 0.85f // 原本暗色的文本变为高亮度
                    else -> 0.75f // 原本亮色的文本保持较高亮度
                }

        // 降低饱和度以提高可读性
        val adjustedSaturation = hsl.second * 0.7f

        return hslToColor(hsl.first, adjustedSaturation, targetLightness, color.alpha)
    }

    /**
     * 为背景/表面颜色生成黑暗模式版本
     *
     * 遵循 Material Design 的暗色模式建议，使用有层次感的深色。
     *
     * @param color 原始背景颜色
     * @param elevation 高度等级 (0-24)，用于计算表面叠加透明度
     * @return 适合黑暗模式的背景颜色
     */
    fun toDarkModeBackgroundColor(color: Color, elevation: Int = 0): Color {
        // 基础深色背景色
        val baseDarkColor = Color(0xFF121212)

        // 如果是纯白或接近白色，直接返回基础深色
        val hsl = colorToHSL(color)
        if (hsl.third > 0.95f && hsl.second < 0.1f) {
            return applyElevationOverlay(baseDarkColor, elevation)
        }

        // 对于带有色调的背景，保留一些色调但大幅降低亮度
        val targetLightness = 0.08f + (elevation * 0.005f).coerceAtMost(0.12f)
        val adjustedSaturation = hsl.second * 0.3f

        return hslToColor(hsl.first, adjustedSaturation, targetLightness, color.alpha)
    }

    /**
     * 应用 Material Design 风格的高度叠加
     *
     * 在 Material Design 暗色主题中，较高高度的表面会略微变亮， 以表示 z-axis 上的层次结构。
     *
     * @param color 基础颜色
     * @param elevation 高度等级 (0-24)
     * @return 应用高度叠加后的颜色
     */
    fun applyElevationOverlay(color: Color, elevation: Int): Color {
        if (elevation == 0) return color

        // Material Design 高度叠加透明度公式
        val overlayAlpha =
                ((4.5f * kotlin.math.ln(elevation.toFloat() + 1)) / 100f).coerceIn(0f, 0.16f)

        return blendColors(color, Color.White, overlayAlpha)
    }

    /**
     * 为品牌色/强调色生成黑暗模式版本
     *
     * 保持品牌识别度的同时确保在深色背景上的可见性。
     *
     * @param color 原始品牌颜色
     * @return 适合黑暗模式的品牌颜色
     */
    fun toDarkModeBrandColor(color: Color): Color {
        val hsl = colorToHSL(color)

        // 保持色相不变
        val hue = hsl.first

        // 适度降低饱和度（10-15%）
        val adjustedSaturation = (hsl.second * 0.9f).coerceAtLeast(0.3f)

        // 确保亮度在合适的范围内
        val adjustedLightness =
                when {
                    hsl.third < 0.4f -> 0.55f
                    hsl.third > 0.7f -> 0.65f
                    else -> hsl.third + 0.1f
                }.coerceIn(0.45f, 0.70f)

        return hslToColor(hue, adjustedSaturation, adjustedLightness, color.alpha)
    }

    /**
     * 为图标颜色生成黑暗模式版本
     *
     * @param color 原始图标颜色
     * @param isActive 是否为激活/选中状态
     * @return 适合黑暗模式的图标颜色
     */
    fun toDarkModeIconColor(color: Color, isActive: Boolean = false): Color {
        val hsl = colorToHSL(color)

        return if (hsl.second < 0.1f) {
            // 无色图标
            if (isActive) Color(0xFFFFFFFF) else Color(0xFFB3B3B3)
        } else {
            // 彩色图标
            val targetLightness = if (isActive) 0.7f else 0.6f
            val adjustedSaturation = hsl.second * 0.85f
            hslToColor(hsl.first, adjustedSaturation, targetLightness, color.alpha)
        }
    }

    // ==================== 辅助功能 ====================

    /**
     * 计算两个颜色之间的对比度
     *
     * 基于 WCAG 2.0 对比度计算公式。 返回值范围为 1:1 到 21:1。
     *
     * @param foreground 前景色
     * @param background 背景色
     * @return 对比度值
     */
    fun calculateContrastRatio(foreground: Color, background: Color): Float {
        val fgLuminance = calculateRelativeLuminance(foreground)
        val bgLuminance = calculateRelativeLuminance(background)

        val lighter = max(fgLuminance, bgLuminance)
        val darker = min(fgLuminance, bgLuminance)

        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /**
     * 检查颜色组合是否满足 WCAG AA 标准
     *
     * @param foreground 前景色
     * @param background 背景色
     * @param isLargeText 是否为大文本（>=18pt 或 >=14pt 粗体）
     * @return 是否满足 AA 标准
     */
    fun meetsWCAGAA(foreground: Color, background: Color, isLargeText: Boolean = false): Boolean {
        val ratio = calculateContrastRatio(foreground, background)
        return if (isLargeText) ratio >= 3f else ratio >= 4.5f
    }

    /**
     * 检查颜色组合是否满足 WCAG AAA 标准
     *
     * @param foreground 前景色
     * @param background 背景色
     * @param isLargeText 是否为大文本
     * @return 是否满足 AAA 标准
     */
    fun meetsWCAGAAA(foreground: Color, background: Color, isLargeText: Boolean = false): Boolean {
        val ratio = calculateContrastRatio(foreground, background)
        return if (isLargeText) ratio >= 4.5f else ratio >= 7f
    }

    /**
     * 自动调整颜色以满足目标对比度
     *
     * @param color 要调整的颜色
     * @param background 背景色
     * @param targetRatio 目标对比度
     * @param preferLighter 优先变亮（true）还是变暗（false）
     * @return 调整后的颜色
     */
    fun adjustForContrast(
            color: Color,
            background: Color,
            targetRatio: Float = 4.5f,
            preferLighter: Boolean = true
    ): Color {
        var currentColor = color
        var currentRatio = calculateContrastRatio(currentColor, background)

        if (currentRatio >= targetRatio) return currentColor

        val hsl = colorToHSL(color)
        var lightness = hsl.third

        // 调整亮度直到达到目标对比度
        val step = if (preferLighter) 0.02f else -0.02f
        repeat(50) {
            lightness = (lightness + step).coerceIn(0f, 1f)
            currentColor = hslToColor(hsl.first, hsl.second, lightness, color.alpha)
            currentRatio = calculateContrastRatio(currentColor, background)
            if (currentRatio >= targetRatio) return currentColor
        }

        return currentColor
    }

    // ==================== 颜色空间转换 ====================

    /**
     * 将 Color 转换为 HSL（色相、饱和度、亮度）
     *
     * @param color 输入颜色
     * @return Triple(hue, saturation, lightness)，范围均为 0-1
     */
    fun colorToHSL(color: Color): Triple<Float, Float, Float> {
        val r = color.red
        val g = color.green
        val b = color.blue

        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val delta = max - min

        // 计算亮度
        val lightness = (max + min) / 2f

        // 计算饱和度
        val saturation =
                if (delta == 0f) {
                    0f
                } else {
                    delta / (1f - kotlin.math.abs(2f * lightness - 1f))
                }

        // 计算色相
        val hue =
                when {
                    delta == 0f -> 0f
                    max == r -> ((g - b) / delta).mod(6f) / 6f
                    max == g -> ((b - r) / delta + 2f) / 6f
                    else -> ((r - g) / delta + 4f) / 6f
                }

        return Triple(hue, saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))
    }

    /**
     * 将 HSL 转换为 Color
     *
     * @param hue 色相 (0-1)
     * @param saturation 饱和度 (0-1)
     * @param lightness 亮度 (0-1)
     * @param alpha 透明度 (0-1)
     * @return 对应的 Color
     */
    fun hslToColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Color {
        val c = (1f - kotlin.math.abs(2f * lightness - 1f)) * saturation
        val x = c * (1f - kotlin.math.abs((hue * 6f).mod(2f) - 1f))
        val m = lightness - c / 2f

        val (r, g, b) =
                when ((hue * 6).toInt()) {
                    0 -> Triple(c, x, 0f)
                    1 -> Triple(x, c, 0f)
                    2 -> Triple(0f, c, x)
                    3 -> Triple(0f, x, c)
                    4 -> Triple(x, 0f, c)
                    else -> Triple(c, 0f, x)
                }

        return Color(
                red = (r + m).coerceIn(0f, 1f),
                green = (g + m).coerceIn(0f, 1f),
                blue = (b + m).coerceIn(0f, 1f),
                alpha = alpha
        )
    }

    /**
     * 计算颜色的相对亮度
     *
     * 基于 WCAG 2.0 规范的相对亮度计算公式。
     *
     * @param color 输入颜色
     * @return 相对亮度值 (0-1)
     */
    fun calculateRelativeLuminance(color: Color): Float {
        fun adjustChannel(channel: Float): Float {
            return if (channel <= 0.03928f) {
                channel / 12.92f
            } else {
                ((channel + 0.055f) / 1.055f).pow(2.4f)
            }
        }

        val r = adjustChannel(color.red)
        val g = adjustChannel(color.green)
        val b = adjustChannel(color.blue)

        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    /**
     * 混合两个颜色
     *
     * @param base 基础颜色
     * @param overlay 叠加颜色
     * @param ratio 混合比例 (0 = 全部为 base, 1 = 全部为 overlay)
     * @return 混合后的颜色
     */
    fun blendColors(base: Color, overlay: Color, ratio: Float): Color {
        val r = base.red + (overlay.red - base.red) * ratio
        val g = base.green + (overlay.green - base.green) * ratio
        val b = base.blue + (overlay.blue - base.blue) * ratio
        val a = base.alpha + (overlay.alpha - base.alpha) * ratio

        return Color(
                red = r.coerceIn(0f, 1f),
                green = g.coerceIn(0f, 1f),
                blue = b.coerceIn(0f, 1f),
                alpha = a.coerceIn(0f, 1f)
        )
    }

    /**
     * 判断颜色是深色还是浅色
     *
     * @param color 输入颜色
     * @return true 表示深色，false 表示浅色
     */
    fun isColorDark(color: Color): Boolean {
        return calculateRelativeLuminance(color) < 0.179f
    }

    /**
     * 获取颜色的最佳对比文字颜色
     *
     * @param backgroundColor 背景颜色
     * @return 黑色或白色，取决于哪个有更好的对比度
     */
    fun getContrastingTextColor(backgroundColor: Color): Color {
        return if (isColorDark(backgroundColor)) Color.White else Color.Black
    }
}

// ==================== 扩展函数 ====================

/** Color 的扩展函数：转换为黑暗模式颜色 */
fun Color.toDarkMode(preserveHue: Boolean = true): Color {
    return DarkModeColorUtils.toDarkModeColor(this, preserveHue)
}

/** Color 的扩展函数：作为文本颜色转换为黑暗模式 */
fun Color.toDarkModeText(): Color {
    return DarkModeColorUtils.toDarkModeTextColor(this)
}

/** Color 的扩展函数：作为背景颜色转换为黑暗模式 */
fun Color.toDarkModeBackground(elevation: Int = 0): Color {
    return DarkModeColorUtils.toDarkModeBackgroundColor(this, elevation)
}

/** Color 的扩展函数：作为品牌颜色转换为黑暗模式 */
fun Color.toDarkModeBrand(): Color {
    return DarkModeColorUtils.toDarkModeBrandColor(this)
}

/** Color 的扩展函数：反转亮度 */
fun Color.invertLightness(): Color {
    return DarkModeColorUtils.invertLightness(this)
}

/** Color 的扩展函数：判断是否为深色 */
fun Color.isDark(): Boolean {
    return DarkModeColorUtils.isColorDark(this)
}

/** Color 的扩展函数：获取最佳对比文字颜色 */
fun Color.contrastingTextColor(): Color {
    return DarkModeColorUtils.getContrastingTextColor(this)
}

/** Color 的扩展函数：转换为 HSL */
fun Color.toHSL(): Triple<Float, Float, Float> {
    return DarkModeColorUtils.colorToHSL(this)
}

/** Color 的扩展函数：计算与另一颜色的对比度 */
fun Color.contrastRatioWith(other: Color): Float {
    return DarkModeColorUtils.calculateContrastRatio(this, other)
}
