package com.example.zhihu.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 监听页面重新可见的 Hook
 * 当从其他页面返回时会触发 onResume 回调
 * 
 * @param onResume 页面重新可见时的回调
 * 
 * 使用示例：
 * ```
 * OnResumeEffect {
 *     viewModel.refreshData()
 * }
 * ```
 */
@Composable
fun OnResumeEffect(
    onResume: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResume by rememberUpdatedState(onResume)
    
    // 用于跳过首次 Resume（组件首次创建时）
    var isFirstResume by remember { mutableStateOf(true) }
    
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (isFirstResume) {
                    isFirstResume = false
                } else {
                    // 只有从其他页面返回时才触发
                    currentOnResume()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

/**
 * 监听页面生命周期的 Hook（包括首次创建）
 * 
 * @param onResume 页面可见时的回调（包括首次创建）
 * @param onPause 页面不可见时的回调
 * 
 * 使用示例：
 * ```
 * LifecycleEffect(
 *     onResume = { viewModel.startListening() },
 *     onPause = { viewModel.stopListening() }
 * )
 * ```
 */
@Composable
fun LifecycleEffect(
    onResume: (() -> Unit)? = null,
    onPause: (() -> Unit)? = null
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResume by rememberUpdatedState(onResume)
    val currentOnPause by rememberUpdatedState(onPause)
    
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> currentOnResume?.invoke()
                Lifecycle.Event.ON_PAUSE -> currentOnPause?.invoke()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

/**
 * 导航返回结果 Hook
 * 用于在页面间传递操作结果
 * 
 * @param key 结果的唯一标识
 * @param onResult 收到结果时的回调
 * 
 * 使用示例（接收方）：
 * ```
 * NavigationResultEffect<Boolean>("needRefresh") { needRefresh ->
 *     if (needRefresh) {
 *         viewModel.refreshData()
 *     }
 * }
 * ```
 * 
 * 使用示例（发送方）：
 * ```
 * navController.previousBackStackEntry
 *     ?.savedStateHandle
 *     ?.set("needRefresh", true)
 * navController.popBackStack()
 * ```
 */
@Composable
inline fun <reified T> NavigationResultEffect(
    key: String,
    crossinline onResult: (T) -> Unit
) {
    val navController = LocalNavController.current
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getStateFlow<T?>(key, null)?.collect { result ->
            result?.let {
                onResult(it)
                // 消费后清除结果
                savedStateHandle.set<T?>(key, null)
            }
        }
    }
}

/**
 * 扩展函数：设置导航返回结果
 * 
 * 使用示例：
 * ```
 * navController.setResult("needRefresh", true)
 * navController.popBackStack()
 * ```
 */
fun <T> androidx.navigation.NavController.setResult(key: String, value: T) {
    previousBackStackEntry?.savedStateHandle?.set(key, value)
}

/**
 * 扩展函数：设置结果并返回
 * 
 * 使用示例：
 * ```
 * navController.popBackStackWithResult("needRefresh", true)
 * ```
 */
fun <T> androidx.navigation.NavController.popBackStackWithResult(key: String, value: T) {
    setResult(key, value)
    popBackStack()
}
