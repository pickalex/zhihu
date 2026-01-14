package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.zhihu.ui.theme.*

/**
 * 分享对话框
 */
@Composable
fun ShareDialog(
    isVisible: Boolean,
    title: String = "分享到",
    onDismiss: () -> Unit,
    onShareClick: (ShareTarget) -> Unit
) {
    if (isVisible) {
        Dialog(onDismissRequest = onDismiss) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // 标题
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // 分享目标网格
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ShareTargetItem(
                            target = ShareTarget.WECHAT,
                            icon = Icons.Filled.Message,
                            name = "微信",
                            backgroundColor = Color(0xFF07C160),
                            onClick = { onShareClick(ShareTarget.WECHAT) }
                        )
                        ShareTargetItem(
                            target = ShareTarget.MOMENTS,
                            icon = Icons.Filled.Groups,
                            name = "朋友圈",
                            backgroundColor = Color(0xFF07C160),
                            onClick = { onShareClick(ShareTarget.MOMENTS) }
                        )
                        ShareTargetItem(
                            target = ShareTarget.QQ,
                            icon = Icons.Filled.Chat,
                            name = "QQ",
                            backgroundColor = Color(0xFF12B7F5),
                            onClick = { onShareClick(ShareTarget.QQ) }
                        )
                        ShareTargetItem(
                            target = ShareTarget.WEIBO,
                            icon = Icons.Filled.Public,
                            name = "微博",
                            backgroundColor = Color(0xFFE6162D),
                            onClick = { onShareClick(ShareTarget.WEIBO) }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ShareTargetItem(
                            target = ShareTarget.COPY_LINK,
                            icon = Icons.Filled.Link,
                            name = "复制链接",
                            backgroundColor = Gray500,
                            onClick = { onShareClick(ShareTarget.COPY_LINK) }
                        )
                        ShareTargetItem(
                            target = ShareTarget.SAVE_IMAGE,
                            icon = Icons.Filled.Image,
                            name = "保存图片",
                            backgroundColor = Orange,
                            onClick = { onShareClick(ShareTarget.SAVE_IMAGE) }
                        )
                        ShareTargetItem(
                            target = ShareTarget.MORE,
                            icon = Icons.Filled.MoreHoriz,
                            name = "更多",
                            backgroundColor = Gray400,
                            onClick = { onShareClick(ShareTarget.MORE) }
                        )
                        Spacer(modifier = Modifier.width(56.dp)) // 占位
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // 取消按钮
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "取消")
                    }
                }
            }
        }
    }
}

/**
 * 分享目标项
 */
@Composable
private fun ShareTargetItem(
    target: ShareTarget,
    icon: ImageVector,
    name: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 分享目标枚举
 */
enum class ShareTarget {
    WECHAT,
    MOMENTS,
    QQ,
    WEIBO,
    COPY_LINK,
    SAVE_IMAGE,
    MORE
}
