package com.example.zhihu.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * 图片上传表单字段
 * 支持从相册或相机添加图片，网格显示，点击预览大图
 *
 * @param label 标签文本
 * @param images 当前已添加的图片 URI 列表
 * @param onImagesChange 图片列表变化回调
 * @param modifier 修饰符
 * @param maxImages 最大图片数量（默认 9）
 * @param columnsPerRow 每行显示的图片数量（默认 3）
 * @param isRequired 是否必填
 */
@Composable
fun FormImagePickerField(
    label: String,
    images: List<Uri>,
    onImagesChange: (List<Uri>) -> Unit,
    modifier: Modifier = Modifier,
    maxImages: Int = 9,
    columnsPerRow: Int = 3,
    isRequired: Boolean = false,
    borderType: FormFieldBorderType = FormFieldBorderType.Full,
    dividerColor: Color = DividerDefaults.color
) {
    val focusManager = LocalFocusManager.current
    var showSourceSheet by remember { mutableStateOf(false) }
    var previewImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    
    // 使用 rememberUpdatedState 确保回调始终指向最新的状态
    // 这样即使 Activity 被销毁重建，回调也能正确工作
    val currentOnImagesChange by rememberUpdatedState(onImagesChange)
    val currentImages by rememberUpdatedState(images)
    
    // 计算每个 item 的尺寸
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val horizontalPadding = FormFieldDefaults.horizontalPadding * 2
    val spacing = 8.dp
    val totalSpacing = spacing * (columnsPerRow - 1)
    val itemSize = (screenWidth - horizontalPadding - totalSpacing) / columnsPerRow
    
    // 图片选择器 - 使用 currentXxx 引用确保回调安全
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val newImages = (currentImages + uris).take(maxImages)
            currentOnImagesChange(newImages)
        }
    }
    
    // 相机拍照 - 同样使用 currentXxx 引用确保回调安全
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            val newImages = (currentImages + tempCameraUri!!).take(maxImages)
            currentOnImagesChange(newImages)
        }
    }
    
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = FormFieldDefaults.horizontalPadding, vertical = 12.dp)
        ) {
            // 标签行
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isRequired) "* $label" else label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isRequired) MaterialTheme.colorScheme.onSurface 
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${images.size}/$maxImages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 图片网格（使用 Column + Row 替代 LazyVerticalGrid 避免高度问题）
            val totalItems = images.size + if (images.size < maxImages) 1 else 0
            val rows = (totalItems + columnsPerRow - 1) / columnsPerRow
            
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                repeat(rows) { rowIndex ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        repeat(columnsPerRow) { colIndex ->
                            val index = rowIndex * columnsPerRow + colIndex
                            
                            if (index < images.size) {
                                // 显示图片
                                ImageItem(
                                    uri = images[index],
                                    size = itemSize,
                                    onClick = { previewImageUri = images[index] },
                                    onDelete = { 
                                        onImagesChange(images.filterIndexed { i, _ -> i != index })
                                    }
                                )
                            } else if (index == images.size && images.size < maxImages) {
                                // 显示添加按钮
                                AddImageButton(
                                    size = itemSize,
                                    onClick = {
                                        focusManager.clearFocus()
                                        showSourceSheet = true
                                    }
                                )
                            } else {
                                // 空占位
                                Spacer(modifier = Modifier.size(itemSize))
                            }
                        }
                    }
                }
            }
        }
        
        // Add Divider
        FormDivider(type = borderType, color = dividerColor)
    }
    
    // iOS ActionSheet 风格的来源选择
    if (showSourceSheet) {
        ActionSheetDialog(
            onDismiss = { showSourceSheet = false },
            actions = listOf(
                ActionSheetItem("从相册选择", Icons.Default.Image) {
                    showSourceSheet = false
                    galleryLauncher.launch("image/*")
                },
                ActionSheetItem("拍照", Icons.Default.CameraAlt) {
                    showSourceSheet = false
                    val file = java.io.File.createTempFile(
                        "camera_${System.currentTimeMillis()}",
                        ".jpg",
                        context.cacheDir
                    )
                    tempCameraUri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    cameraLauncher.launch(tempCameraUri!!)
                }
            )
        )
    }
    
    // 图片预览对话框
    previewImageUri?.let { uri ->
        ImagePreviewDialog(
            imageUri = uri,
            onDismiss = { previewImageUri = null }
        )
    }
}

/**
 * ActionSheet 动作项
 */
data class ActionSheetItem(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val destructive: Boolean = false,
    val onClick: () -> Unit
)

/**
 * iOS 风格 ActionSheet 对话框
 */
@Composable
fun ActionSheetDialog(
    onDismiss: () -> Unit,
    title: String? = null,
    message: String? = null,
    actions: List<ActionSheetItem>,
    dismissOnClickOutside: Boolean = true
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false, // 由内部 Box 处理点击
            usePlatformDefaultWidth = false
        )
    ) {
        val window = (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        SideEffect {
            window?.setDimAmount(0f)
            window?.setWindowAnimations(-1) // Optional: disable default dialog animations if we handle them
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.15f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { if (dismissOnClickOutside) onDismiss() }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 16.dp)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { /* 阻止点击穿透 */ }
            ) {
                // 主体卡片
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column {
                        // 标题和消息
                        if (title != null || message != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                title?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                message?.let {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp)
                        }
                        
                        // 操作项
                        actions.forEachIndexed { index, action ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = action.onClick)
                                    .padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                action.icon?.let { icon ->
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                        tint = if (action.destructive) 
                                            MaterialTheme.colorScheme.error 
                                        else ZhihuBlue
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = action.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = if (action.destructive) 
                                        MaterialTheme.colorScheme.error 
                                    else ZhihuBlue
                                )
                            }
                            if (index < actions.size - 1) {
                                HorizontalDivider(thickness = 0.5.dp)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 取消按钮
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Text(
                        text = "取消",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDismiss)
                            .padding(vertical = 16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ZhihuBlue,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * 单个图片项
 */
@Composable
private fun ImageItem(
    uri: Uri,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = uri,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // 删除按钮
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "删除",
                modifier = Modifier.size(14.dp),
                tint = Color.White
            )
        }
    }
}

/**
 * 添加图片按钮 - 美化版
 */
@Composable
private fun AddImageButton(
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ZhihuBlue.copy(alpha = 0.3f),
                        ZhihuBlue.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ZhihuBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "添加图片",
                    modifier = Modifier.size(24.dp),
                    tint = ZhihuBlue
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "添加",
                style = MaterialTheme.typography.labelSmall,
                color = ZhihuBlue
            )
        }
    }
}


/**
 * 图片预览对话框
 * 支持缩放和拖动
 */
@Composable
private fun ImagePreviewDialog(
    imageUri: Uri,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    
    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.5f, 4f)
        val maxX = (scale - 1) * 500f
        val maxY = (scale - 1) * 500f
        offset = Offset(
            x = (offset.x + panChange.x).coerceIn(-maxX, maxX),
            y = (offset.y + panChange.y).coerceIn(-maxY, maxY)
        )
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageUri,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
                    .transformable(state = transformableState)
                    .clickable { /* 阻止点击传递 */ },
                contentScale = ContentScale.Fit
            )
            
            // 返回按钮
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .statusBarsPadding() // 确保不被状态栏遮挡
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "返回",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
