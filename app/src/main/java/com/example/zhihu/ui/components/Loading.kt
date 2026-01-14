package com.example.zhihu.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iOS/Flutter 风格的加载指示器 (CupertinoActivityIndicator)
 * 
 * 完全模拟 Flutter CupertinoActivityIndicator 的外观和动画：
 * - 8 个刻度条，呈圆形分布
 * - 刻度条是圆角矩形（pill shape）
 * - 每个刻度的透明度从头部向尾部递减
 * - 动画是离散的"步进"而非平滑旋转
 */
@Composable
fun CupertinoActivityIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 20.dp,
    tickCount: Int = 8
) {
    val infiniteTransition = rememberInfiniteTransition(label = "CupertinoActivityIndicator")
    
    // 步进动画：每个tick切换一次，模拟Flutter的离散动画
    val currentTick by infiniteTransition.animateValue(
        initialValue = 0,
        targetValue = tickCount,
        typeConverter = Int.VectorConverter,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                for (i in 0..tickCount) {
                    i at (1000 * i / tickCount)
                }
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "currentTick"
    )

    Canvas(
        modifier = modifier
            .progressSemantics()
            .size(size)
    ) {
        val canvasSize = this.size.minDimension
        val radius = canvasSize / 2f
        val center = Offset(radius, radius)
        
        // 刻度条的尺寸 - 模拟Flutter的比例
        val tickWidth = canvasSize * 0.1f      // 宽度
        val tickHeight = canvasSize * 0.26f    // 长度
        val tickRadius = tickWidth / 2f        // 圆角
        
        // 刻度条距离中心的距离
        val tickOffset = radius - tickHeight / 2 - canvasSize * 0.1f
        
        for (i in 0 until tickCount) {
            val angle = i * (360f / tickCount)
            
            // 计算透明度 - 从当前位置向后递减
            // Flutter 的效果是：当前tick最亮，之前的依次变暗
            val distance = (currentTick - i + tickCount) % tickCount
            val alpha = 1f - (distance.toFloat() / tickCount) * 0.8f // 0.2 ~ 1.0
            
            rotate(degrees = angle, pivot = center) {
                // 绘制圆角矩形刻度
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(
                        x = center.x - tickWidth / 2,
                        y = center.y - radius + canvasSize * 0.08f
                    ),
                    size = Size(tickWidth, tickHeight),
                    cornerRadius = CornerRadius(tickRadius, tickRadius)
                )
            }
        }
    }
}

/**
 * iOS 风格进度指示器的便捷别名
 */
@Composable
fun CupertinoProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    size: Dp = 20.dp
) {
    CupertinoActivityIndicator(
        modifier = modifier,
        color = color,
        size = size
    )
}
