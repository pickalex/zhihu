package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Fill

// ========================================
// CupertinoPopButton - 通用气泡弹出组件
// ========================================

/**
 * 弹出位置枚举
 */
enum class PopoverPosition {
    /** 自动：优先下方，空间不足时上方 */
    Auto,
    /** 强制上方 */
    Top,
    /** 强制下方 */
    Bottom
}

/**
 * 箭头水平对齐
 */
enum class PopoverArrowAlignment {
    Start,
    Center,
    End
}

/**
 * iOS 风格的气泡弹出组件
 * 可用于菜单、提示、自定义内容等任何场景
 *
 * @param expanded 是否展开
 * @param onDismissRequest 关闭请求回调
 * @param modifier 修饰符
 * @param backgroundColor 气泡背景色
 * @param position 弹出位置（Auto/Top/Bottom）
 * @param arrowAlignment 箭头水平对齐方式
 * @param arrowWidth 箭头宽度
 * @param arrowHeight 箭头高度
 * @param cornerRadius 圆角半径
 * @param horizontalPadding 水平边距（距离屏幕边缘）
 * @param showOverlay 是否显示半透明蒙层
 * @param overlayAlpha 蒙层透明度（0-1）
 * @param trigger 触发器内容
 * @param content 弹出内容
 */
@Composable
fun CupertinoPopButton(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    position: PopoverPosition = PopoverPosition.Auto,
    arrowAlignment: PopoverArrowAlignment = PopoverArrowAlignment.End,
    arrowWidth: Dp = 14.dp,
    arrowHeight: Dp = 7.dp,
    cornerRadius: Dp = 8.dp,
    horizontalPadding: Dp = 8.dp,
    showOverlay: Boolean = false,
    overlayAlpha: Float = 0.2f,
    trigger: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    
    // 记录触发器的尺寸和位置
    var triggerWidth by remember { mutableIntStateOf(0) }
    var triggerHeight by remember { mutableIntStateOf(0) }
    var triggerY by remember { mutableFloatStateOf(0f) }
    
    // 预估弹出内容高度（用于判断空间是否足够）
    val estimatedContentHeight = 200.dp
    
    Box(modifier = modifier) {
        // 触发器 - 测量尺寸和位置
        Box(
            modifier = Modifier
                .onGloballyPositioned { coordinates ->
                    triggerWidth = coordinates.size.width
                    triggerHeight = coordinates.size.height
                    triggerY = coordinates.positionInRoot().y
                }
        ) {
            trigger()
        }
        
        // 弹出内容
        if (expanded) {
            val menuShape = RoundedCornerShape(cornerRadius)
            
            // 计算是否在上方显示
            val showOnTop = when (position) {
                PopoverPosition.Top -> true
                PopoverPosition.Bottom -> false
                PopoverPosition.Auto -> {
                    // 计算下方剩余空间
                    val triggerBottomY = with(density) { triggerY.toDp() } + with(density) { triggerHeight.toDp() }
                    val remainingBottom = screenHeight - triggerBottomY
                    remainingBottom < estimatedContentHeight
                }
            }
            
            // 计算箭头的水平位置
            val triggerCenterOffset = with(density) { (triggerWidth / 2).toDp() }
            val arrowPadding = when (arrowAlignment) {
                PopoverArrowAlignment.Start -> 16.dp
                PopoverArrowAlignment.Center -> triggerCenterOffset - (arrowWidth / 2)
                PopoverArrowAlignment.End -> triggerCenterOffset - (arrowWidth / 2) + horizontalPadding
            }
            
            // 半透明蒙层（可选）
            if (showOverlay) {
                Popup(
                    alignment = Alignment.TopStart,
                    onDismissRequest = onDismissRequest,
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = overlayAlpha))
                            .clickable { onDismissRequest() }
                    )
                }
            }
            
            // 弹出内容
            Popup(
                alignment = if (showOnTop) Alignment.BottomEnd else Alignment.TopEnd,
                offset = IntOffset(
                    x = with(density) { (-horizontalPadding).roundToPx() },
                    y = if (showOnTop) 0 else triggerHeight
                ),
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                )
            ) {
                Column(
                    horizontalAlignment = when (arrowAlignment) {
                        PopoverArrowAlignment.Start -> Alignment.Start
                        PopoverArrowAlignment.Center -> Alignment.CenterHorizontally
                        PopoverArrowAlignment.End -> Alignment.End
                    }
                ) {
                    if (showOnTop) {
                        // 上方显示：先内容，后箭头（向下）
                        PopoverCard(
                            backgroundColor = backgroundColor,
                            cornerRadius = cornerRadius,
                            content = content
                        )
                        PopoverArrow(
                            width = arrowWidth,
                            height = arrowHeight,
                            color = backgroundColor,
                            pointUp = false,
                            padding = arrowPadding.coerceAtLeast(8.dp)
                        )
                    } else {
                        // 下方显示：先箭头（向上），后内容
                        PopoverArrow(
                            width = arrowWidth,
                            height = arrowHeight,
                            color = backgroundColor,
                            pointUp = true,
                            padding = arrowPadding.coerceAtLeast(8.dp)
                        )
                        PopoverCard(
                            backgroundColor = backgroundColor,
                            cornerRadius = cornerRadius,
                            content = content
                        )
                    }
                }
            }
        }
    }
}

/**
 * 简化版：带状态管理的 CupertinoPopButton
 */
@Composable
fun CupertinoPopButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    position: PopoverPosition = PopoverPosition.Auto,
    arrowAlignment: PopoverArrowAlignment = PopoverArrowAlignment.End,
    arrowWidth: Dp = 14.dp,
    arrowHeight: Dp = 7.dp,
    cornerRadius: Dp = 8.dp,
    horizontalPadding: Dp = 8.dp,
    showOverlay: Boolean = false,
    overlayAlpha: Float = 0.2f,
    trigger: @Composable (onClick: () -> Unit) -> Unit,
    content: @Composable (onDismiss: () -> Unit) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    CupertinoPopButton(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = modifier,
        backgroundColor = backgroundColor,
        position = position,
        arrowAlignment = arrowAlignment,
        arrowWidth = arrowWidth,
        arrowHeight = arrowHeight,
        cornerRadius = cornerRadius,
        horizontalPadding = horizontalPadding,
        showOverlay = showOverlay,
        overlayAlpha = overlayAlpha,
        trigger = { trigger { expanded = true } },
        content = { content { expanded = false } }
    )
}

/**
 * 气泡卡片主体
 */
@Composable
private fun PopoverCard(
    backgroundColor: Color,
    cornerRadius: Dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = Modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false
            )
            .clip(shape),
        color = backgroundColor,
        tonalElevation = 2.dp,
        shape = shape
    ) {
        content()
    }
}

/**
 * 气泡箭头
 */
@Composable
private fun PopoverArrow(
    width: Dp,
    height: Dp,
    color: Color,
    pointUp: Boolean,
    padding: Dp
) {
    Box(
        modifier = Modifier.padding(end = padding)
    ) {
        Canvas(modifier = Modifier.size(width, height)) {
            val path = Path().apply {
                if (pointUp) {
                    // 向上的三角形
                    moveTo(size.width / 2, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                } else {
                    // 向下的三角形
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2, size.height)
                }
                close()
            }
            drawPath(path, color, style = Fill)
        }
    }
}


// ========================================
// PopupMenuButton - 菜单专用组件（使用 CupertinoPopButton）
// ========================================

/**
 * 弹出菜单项数据
 */
data class PopupMenuItem(
    val title: String,
    val icon: ImageVector? = null,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

/**
 * 箭头位置枚举（兼容旧 API）
 */
enum class ArrowPosition {
    TopStart,
    TopCenter,
    TopEnd,
    BottomStart,
    BottomCenter,
    BottomEnd
}

/**
 * 带箭头的气泡弹出菜单组件
 * 点击 trigger 后在其正下方弹出带小箭头指向的菜单
 */
@Composable
fun PopupMenuButton(
    items: List<PopupMenuItem>,
    modifier: Modifier = Modifier,
    arrowPosition: ArrowPosition = ArrowPosition.TopEnd,
    showOverlay: Boolean = false,
    arrowWidth: Dp = 14.dp,
    arrowHeight: Dp = 7.dp,
    cornerRadius: Dp = 8.dp,
    trigger: @Composable () -> Unit
) {
    CupertinoPopButton(
        modifier = modifier,
        backgroundColor = MaterialTheme.colorScheme.surface,
        position = PopoverPosition.Auto,
        arrowAlignment = when (arrowPosition) {
            ArrowPosition.TopStart, ArrowPosition.BottomStart -> PopoverArrowAlignment.Start
            ArrowPosition.TopCenter, ArrowPosition.BottomCenter -> PopoverArrowAlignment.Center
            ArrowPosition.TopEnd, ArrowPosition.BottomEnd -> PopoverArrowAlignment.End
        },
        arrowWidth = arrowWidth,
        arrowHeight = arrowHeight,
        cornerRadius = cornerRadius,
        showOverlay = showOverlay,
        trigger = { onClick ->
            Box(modifier = Modifier.clickable { onClick() }) {
                trigger()
            }
        },
        content = { onDismiss ->
            Column(
                modifier = Modifier
                    .width(IntrinsicSize.Max)
                    .widthIn(min = 150.dp)
            ) {
                items.forEachIndexed { index, item ->
                    PopupMenuItemRow(
                        item = item,
                        onClick = {
                            onDismiss()
                            item.onClick()
                        }
                    )
                    if (index < items.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    )
}

/**
 * 单个菜单项
 */
@Composable
private fun PopupMenuItemRow(
    item: PopupMenuItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item.icon?.let { icon ->
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (item.enabled) 
                    MaterialTheme.colorScheme.onSurface 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (item.enabled) 
                MaterialTheme.colorScheme.onSurface 
            else 
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 默认的更多按钮触发器
 */
@Composable
fun MoreMenuButton(
    items: List<PopupMenuItem>,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    PopupMenuButton(
        items = items,
        modifier = modifier,
        arrowPosition = ArrowPosition.TopEnd
    ) {
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "更多",
            tint = tint
        )
    }
}
