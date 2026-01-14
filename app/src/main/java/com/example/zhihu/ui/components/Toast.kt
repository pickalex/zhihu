package com.example.zhihu.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Toast 类型
 */
enum class ToastType {
    SUCCESS,
    ERROR,
    WARNING,
    INFO
}

/**
 * Toast 显示位置
 */
enum class ToastPosition {
    TOP,
    CENTER,
    BOTTOM
}

/**
 * Toast 显示模式
 */
enum class ToastDisplayMode {
    STACK,   // 堆叠模式（最多显示2条）
    REPLACE  // 替换模式（新消息顶掉旧消息）
}

/**
 * Toast 数据
 */
data class ToastData(
    val id: Long = System.nanoTime(),
    val message: String = "",
    val type: ToastType = ToastType.INFO,
    val duration: Long = 2000L,
    val position: ToastPosition = ToastPosition.TOP,
    val content: (@Composable () -> Unit)? = null
)

/**
 * 全局 Toast 管理器
 */
object ToastManager {
    // 使用线程安全的列表存储 Toast
    private val _toasts = CopyOnWriteArrayList<ToastData>()
    
    // 触发 UI 更新的状态
    var updateTrigger by mutableIntStateOf(0)
        private set
    
    // 全局显示模式配置
    var displayMode = ToastDisplayMode.REPLACE
    
    // 最大堆叠数量
    private const val MAX_STACK_COUNT = 2
    
    private fun addToast(toast: ToastData) {
        if (displayMode == ToastDisplayMode.REPLACE) {
            // 替换模式：清空现有的
            _toasts.clear()
        } else {
            // 堆叠模式：保留最新的 MAX_STACK_COUNT - 1 条
            while (_toasts.size >= MAX_STACK_COUNT) {
                _toasts.removeAt(0)
            }
        }
        _toasts.add(toast)
        updateTrigger++
    }
    
    internal fun removeToast(id: Long) {
        _toasts.removeIf { it.id == id }
        updateTrigger++
    }
    
    internal fun getToasts(): List<ToastData> = _toasts.toList()
    
    fun showToast(
        message: String, 
        type: ToastType = ToastType.INFO, 
        duration: Long = 2000L, 
        position: ToastPosition = ToastPosition.TOP
    ) {
        addToast(ToastData(message = message, type = type, duration = duration, position = position))
    }
    
    /**
     * 显示自定义内容的 Toast
     */
    fun showCustom(
        content: @Composable () -> Unit,
        duration: Long = 2000L,
        position: ToastPosition = ToastPosition.CENTER
    ) {
        addToast(ToastData(duration = duration, position = position, content = content))
    }
    
    /**
     * 设置显示模式
     */
    fun setMode(mode: ToastDisplayMode) {
        displayMode = mode
    }
    
    fun success(message: String, duration: Long = 2000L, position: ToastPosition = ToastPosition.TOP) {
        showToast(message, ToastType.SUCCESS, duration, position)
    }
    
    fun error(message: String, duration: Long = 3000L, position: ToastPosition = ToastPosition.TOP) {
        showToast(message, ToastType.ERROR, duration, position)
    }
    
    fun warning(message: String, duration: Long = 2500L, position: ToastPosition = ToastPosition.TOP) {
        showToast(message, ToastType.WARNING, duration, position)
    }
    
    fun info(message: String, duration: Long = 2000L, position: ToastPosition = ToastPosition.TOP) {
        showToast(message, ToastType.INFO, duration, position)
    }

    /**
     * 中间显示的错误提示 (快捷方法)
     */
    fun centerError(message: String, duration: Long = 2000L) {
        showToast(message, ToastType.ERROR, duration, ToastPosition.CENTER)
    }
}

/**
 * Toast Host - 放在应用顶层
 */
@Composable
fun ToastHost(
    modifier: Modifier = Modifier
) {
    // 监听更新触发器
    val trigger = ToastManager.updateTrigger
    val toasts = remember(trigger) { ToastManager.getToasts() }
    
    Box(modifier = modifier.fillMaxSize()) {
        // 按位置分组
        val topToasts = toasts.filter { it.position == ToastPosition.TOP }
        val centerToasts = toasts.filter { it.position == ToastPosition.CENTER }
        val bottomToasts = toasts.filter { it.position == ToastPosition.BOTTOM }
        
        // Top Area
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            topToasts.forEach { toast ->
                key(toast.id) {
                    ToastItemAnimated(toast = toast)
                }
            }
        }
        
        // Center Area
        Column(
            modifier = Modifier.align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            centerToasts.forEach { toast ->
                key(toast.id) {
                    ToastItemAnimated(toast = toast)
                }
            }
        }
        
        // Bottom Area
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            bottomToasts.forEach { toast ->
                key(toast.id) {
                    ToastItemAnimated(toast = toast)
                }
            }
        }
    }
}

@Composable
private fun ToastItemAnimated(toast: ToastData) {
    var isVisible by remember { mutableStateOf(true) }
    
    // 自动隐藏计时器
    LaunchedEffect(Unit) {
        delay(toast.duration)
        isVisible = false
        delay(300) // 等待退出动画
        ToastManager.removeToast(toast.id)
    }
    
    // 动画配置
    val enterTransition = when (toast.position) {
        ToastPosition.CENTER -> fadeIn(tween(200)) + scaleIn(initialScale = 0.9f, animationSpec = tween(200))
        ToastPosition.BOTTOM -> slideInVertically(initialOffsetY = { it }, animationSpec = tween(300)) + fadeIn(tween(300))
        else -> slideInVertically(initialOffsetY = { -it }, animationSpec = tween(300)) + fadeIn(tween(300))
    }
    
    val exitTransition = when (toast.position) {
        ToastPosition.CENTER -> fadeOut(tween(200)) + scaleOut(targetScale = 0.9f, animationSpec = tween(200))
        ToastPosition.BOTTOM -> slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(tween(300))
        else -> slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(300)) + fadeOut(tween(300))
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = enterTransition,
        exit = exitTransition
    ) {
        if (toast.content != null) {
            Box(modifier = Modifier.padding(16.dp)) {
                toast.content.invoke()
            }
        } else {
            ToastItem(toast = toast)
        }
    }
}

@Composable
private fun ToastItem(toast: ToastData) {
    val isCenterError = toast.position == ToastPosition.CENTER && toast.type == ToastType.ERROR
    
    val (backgroundColor, icon) = when {
        isCenterError -> Pair(Color(0xCC000000), Icons.Default.ErrorOutline)
        else -> when (toast.type) {
            ToastType.SUCCESS -> Pair(Color(0xFF4CAF50), Icons.Default.CheckCircle)
            ToastType.ERROR -> Pair(Color(0xFFE53935), Icons.Default.Error)
            ToastType.WARNING -> Pair(Color(0xFFFFA726), Icons.Default.Warning)
            ToastType.INFO -> Pair(Color(0xFF2196F3), Icons.Default.Info)
        }
    }
    
    val isCenter = toast.position == ToastPosition.CENTER
    
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .padding(horizontal = if (isCenter) 24.dp else 16.dp, vertical = if (isCenter) 16.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(if (isCenter) 24.dp else 20.dp)
        )
        Text(
            text = toast.message,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize =  14.sp
            ),
            color = Color.White
        )
    }
}
