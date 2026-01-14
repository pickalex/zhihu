package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.data.local.entity.NotificationEntity
import com.example.zhihu.ui.theme.*

/**
 * 通知项组件
 */
@Composable
fun NotificationItem(
    notification: NotificationEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                if (notification.isRead) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 头像区域（使用 Box 叠加蓝点）
        Box {
            // 头像
            AsyncImage(
                model = notification.senderAvatar,
                contentDescription = "Sender Avatar",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            // 未读蓝点 - 叠加在头像左上角
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ZhihuBlue)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // 内容
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // 标题
            Text(
                text = notification.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // 内容
            Text(
                text = notification.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // 时间
            Text(
                text = formatNotificationTime(notification.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // 类型图标
        NotificationTypeIcon(type = notification.type)
    }
}

/**
 * 通知类型图标
 */
@Composable
private fun NotificationTypeIcon(type: String) {
    val (icon, tint) = when (type) {
        "like" -> Icons.Outlined.ThumbUp to ZhihuBlue
        "comment" -> Icons.Outlined.ChatBubbleOutline to Green
        "follow" -> Icons.Outlined.PersonAdd to Orange
        "system" -> Icons.Outlined.Notifications to Gray500
        else -> Icons.Outlined.Notifications to Gray500
    }
    
    Icon(
        imageVector = icon,
        contentDescription = type,
        tint = tint,
        modifier = Modifier.size(20.dp)
    )
}

/**
 * 格式化通知时间
 */
private fun formatNotificationTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "刚刚"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} 分钟前"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} 小时前"
        diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)} 天前"
        else -> "${diff / (7 * 24 * 60 * 60 * 1000)} 周前"
    }
}
