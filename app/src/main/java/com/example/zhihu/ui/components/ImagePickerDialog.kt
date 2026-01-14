package com.example.zhihu.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.zhihu.ui.theme.ZhihuBlue
import java.io.File

/**
 * 图片选择对话框
 * 支持从相册选择或拍照，集成权限申请
 */
@Composable
fun ImagePickerDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onImageSelected: (Uri?) -> Unit
) {
    val context = LocalContext.current
    
    // 使用 rememberUpdatedState 确保回调始终指向最新的状态
    // 这样即使 Activity 被销毁重建，回调也能正确工作
    val currentOnImageSelected by rememberUpdatedState(onImageSelected)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    
    // 临时拍照文件 URI
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }
    
    // 权限申请状态
    var showCameraPermission by remember { mutableStateOf(false) }
    
    // 相册选择器 (使用现代 Photo Picker API，不需要额外权限)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        currentOnImageSelected(uri)
        currentOnDismiss()
    }
    
    // 相机启动器
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentOnImageSelected(tempPhotoUri)
        }
        currentOnDismiss()
    }
    
    // 相机权限获得后启动相机
    fun launchCameraWithUri() {
        tempPhotoUri = createTempImageUri(context)
        tempPhotoUri?.let { cameraLauncher.launch(it) }
    }
    
    // 打开相册（Photo Picker 不需要额外权限）
    fun launchGallery() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    
    // 主对话框
    if (isVisible && !showCameraPermission) {
        ActionSheetDialog(
            onDismiss = onDismiss,
            title = "选择图片",
            actions = listOf(
                ActionSheetItem(
                    title = "拍照",
                    icon = Icons.Outlined.CameraAlt,
                    onClick = {
                        showCameraPermission = true
                    }
                ),
                ActionSheetItem(
                    title = "从相册选择",
                    icon = Icons.Outlined.PhotoLibrary,
                    onClick = {
                        launchGallery()
                    }
                )
            )
        )
    }
    
    // 相机权限申请对话框（使用新的权限模块）
    PermissionRequestDialog(
        permissionType = PermissionType.CAMERA,
        isVisible = showCameraPermission,
        customRationale = "我们需要使用相机来拍摄您的头像照片",
        onResult = { result ->
            showCameraPermission = false
            when (result) {
                is PermissionResult.Granted -> {
                    launchCameraWithUri()
                }
                is PermissionResult.Denied -> {
                    android.widget.Toast.makeText(
                        context,
                        "需要相机权限才能拍照",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    // 权限被拒绝，不关闭整个 Dialog，让用户可以选相册？
                    // 或者直接关闭？这里保持原有逻辑，不调用 onDismiss
                }
            }
        }
    )
}


/**
 * 创建临时图片文件 URI
 */
private fun createTempImageUri(context: Context): Uri? {
    return try {
        val tempFile = File.createTempFile(
            "temp_photo_${System.currentTimeMillis()}",
            ".jpg",
            context.cacheDir
        )
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
