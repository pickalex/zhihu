package com.example.zhihu.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * 权限类型枚举
 */
enum class PermissionType(
    val permission: String,
    val icon: ImageVector,
    val title: String,
    val rationale: String
) {
    CAMERA(
        permission = Manifest.permission.CAMERA,
        icon = Icons.Outlined.CameraAlt,
        title = "相机权限",
        rationale = "我们需要使用您的相机来扫描二维码或拍摄照片"
    ),
    READ_STORAGE(
        permission = Manifest.permission.READ_EXTERNAL_STORAGE,
        icon = Icons.Outlined.PhotoLibrary,
        title = "相册权限",
        rationale = "我们需要访问您的相册以选择图片"
    ),
    READ_MEDIA_IMAGES(
        permission = Manifest.permission.READ_MEDIA_IMAGES,
        icon = Icons.Outlined.PhotoLibrary,
        title = "媒体访问权限",
        rationale = "我们需要访问您的照片和媒体文件"
    ),
    LOCATION(
        permission = Manifest.permission.ACCESS_FINE_LOCATION,
        icon = Icons.Outlined.LocationOn,
        title = "位置权限",
        rationale = "我们需要获取您的位置信息以提供本地化服务"
    ),
    RECORD_AUDIO(
        permission = Manifest.permission.RECORD_AUDIO,
        icon = Icons.Outlined.Mic,
        title = "麦克风权限",
        rationale = "我们需要使用麦克风来录制语音消息"
    )
}

/**
 * 权限申请结果
 */
sealed class PermissionResult {
    data object Granted : PermissionResult()
    data object Denied : PermissionResult()
}

/**
 * 权限申请组件（同步显示蒙层）
 * 
 * 当系统权限弹窗弹出时，同时在顶部显示蒙层告知权限用途
 * 用户只需要在系统权限框里点击允许/拒绝，蒙层自动消失
 * 
 * @param permissionType 权限类型
 * @param shouldRequest 是否应该请求权限（设为true时触发请求）
 * @param customRationale 自定义权限说明文字
 * @param onResult 权限申请结果回调
 */
@Composable
fun PermissionRequestWithOverlay(
    permissionType: PermissionType,
    shouldRequest: Boolean,
    customRationale: String? = null,
    onResult: (PermissionResult) -> Unit
) {
    val context = LocalContext.current
    
    // 蒙层是否显示
    var showOverlay by remember { mutableStateOf(false) }
    
    // 权限请求启动器
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // 权限请求完成，隐藏蒙层
        showOverlay = false
        onResult(if (isGranted) PermissionResult.Granted else PermissionResult.Denied)
    }
    
    // 当 shouldRequest 变为 true 时，开始权限申请流程
    LaunchedEffect(shouldRequest) {
        if (shouldRequest) {
            // 检查是否已有权限
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                permissionType.permission
            ) == PackageManager.PERMISSION_GRANTED
            
            if (hasPermission) {
                // 已有权限，直接返回成功
                onResult(PermissionResult.Granted)
            } else {
                // 同时显示蒙层和请求权限
                showOverlay = true
                permissionLauncher.launch(permissionType.permission)
            }
        }
    }
    
    // 顶部权限说明蒙层（与系统权限弹窗同时显示）
    AnimatedVisibility(
        visible = showOverlay,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            // 顶部权限说明卡片
            PermissionOverlayCard(
                icon = permissionType.icon,
                title = permissionType.title,
                rationale = customRationale ?: permissionType.rationale
            )
        }
    }
}

/**
 * 权限说明蒙层卡片
 * 只显示说明信息，没有操作按钮
 */
@Composable
private fun PermissionOverlayCard(
    icon: ImageVector,
    title: String,
    rationale: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface  // 完全不透明
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)  // 增强阴影
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ZhihuBlue.copy(alpha = 0.1f),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ZhihuBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 文字说明
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = rationale,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.3
                )
            }
        }
    }
}

/**
 * 便捷的权限请求 Hook
 * 返回一个可调用的请求函数
 */
@Composable
fun rememberPermissionRequester(
    permissionType: PermissionType,
    customRationale: String? = null,
    onResult: (PermissionResult) -> Unit
): () -> Unit {
    var shouldRequest by remember { mutableStateOf(false) }
    
    PermissionRequestWithOverlay(
        permissionType = permissionType,
        shouldRequest = shouldRequest,
        customRationale = customRationale,
        onResult = { result ->
            shouldRequest = false
            onResult(result)
        }
    )
    
    return { shouldRequest = true }
}

/**
 * 多权限同时请求组件
 */
@Composable
fun MultiPermissionRequestWithOverlay(
    permissions: List<PermissionType>,
    shouldRequest: Boolean,
    onResult: (Map<PermissionType, PermissionResult>) -> Unit
) {
    val context = LocalContext.current
    var showOverlay by remember { mutableStateOf(false) }
    
    val permissionStrings = remember(permissions) {
        permissions.map { it.permission }.toTypedArray()
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultsMap ->
        showOverlay = false
        val results = permissions.associateWith { permType ->
            if (resultsMap[permType.permission] == true) {
                PermissionResult.Granted
            } else {
                PermissionResult.Denied
            }
        }
        onResult(results)
    }
    
    LaunchedEffect(shouldRequest) {
        if (shouldRequest) {
            // 检查是否所有权限已授予
            val allGranted = permissions.all { permType ->
                ContextCompat.checkSelfPermission(
                    context,
                    permType.permission
                ) == PackageManager.PERMISSION_GRANTED
            }
            
            if (allGranted) {
                onResult(permissions.associateWith { PermissionResult.Granted })
            } else {
                showOverlay = true
                permissionLauncher.launch(permissionStrings)
            }
        }
    }
    
    // 蒙层显示所有权限说明
    AnimatedVisibility(
        visible = showOverlay,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it })
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            MultiPermissionOverlayCard(permissions = permissions)
        }
    }
}

/**
 * 多权限说明蒙层卡片
 */
@Composable
private fun MultiPermissionOverlayCard(
    permissions: List<PermissionType>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface  // 完全不透明
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)  // 增强阴影
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "需要以下权限",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            permissions.forEach { permType ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ZhihuBlue.copy(alpha = 0.1f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = permType.icon,
                                contentDescription = null,
                                tint = ZhihuBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            text = permType.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = permType.rationale,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ============ 兼容旧 API ============

/**
 * 保留旧的 API 兼容性
 * @deprecated 使用 PermissionRequestWithOverlay 替代
 */
@Composable
fun PermissionRequestDialog(
    permissionType: PermissionType,
    isVisible: Boolean,
    customRationale: String? = null,
    onResult: (PermissionResult) -> Unit
) {
    PermissionRequestWithOverlay(
        permissionType = permissionType,
        shouldRequest = isVisible,
        customRationale = customRationale,
        onResult = onResult
    )
}
