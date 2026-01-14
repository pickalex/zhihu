package com.example.zhihu.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.data.local.entity.CommentEntity
import com.example.zhihu.ui.theme.ZhihuBlue
import java.text.SimpleDateFormat
import java.util.*

/**
 * 子回复数据类
 */
data class ReplyData(
    val id: String,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val likeCount: Int,
    val createdAt: Long,
    val replyToName: String? = null  // 回复某人
)

/**
 * 评论项组件
 */
@Composable
fun CommentItem(
    comment: CommentEntity,
    onLikeClick: () -> Unit,
    onReplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 是否展开子回复
    var showReplies by remember { mutableStateOf(false) }
    
    // 模拟子回复数据
    val replies = remember(comment.id) {
        if (comment.replyCount > 0) {
            generateMockReplies(comment.id, comment.replyCount)
        } else {
            emptyList()
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {
            // 头像
            AsyncImage(
                model = comment.authorAvatar,
                contentDescription = "Author Avatar",
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // 评论内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 用户名
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // 评论内容
                Text(
                    text = comment.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 底部操作栏
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 时间
                    Text(
                        text = formatTime(comment.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // 回复按钮 - 如果有子回复则显示展开/收起
                    TextButton(
                        onClick = {
                            if (comment.replyCount > 0) {
                                showReplies = !showReplies
                            } else {
                                onReplyClick()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = when {
                                comment.replyCount > 0 && showReplies -> "收起回复"
                                comment.replyCount > 0 -> "${comment.replyCount} 条回复"
                                else -> "回复"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (comment.replyCount > 0) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (comment.replyCount > 0) {
                            Icon(
                                imageVector = if (showReplies) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = ZhihuBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    
                    // 点赞按钮
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onLikeClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (comment.isLiked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                            contentDescription = "Like",
                            tint = if (comment.isLiked) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        if (comment.likeCount > 0) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = comment.likeCount.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (comment.isLiked) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // 子回复列表
                AnimatedVisibility(
                    visible = showReplies && replies.isNotEmpty(),
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        replies.forEachIndexed { index, reply ->
                            ReplyItem(
                                reply = reply,
                                onReplyClick = onReplyClick
                            )
                            if (index < replies.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 子回复项
 */
@Composable
private fun ReplyItem(
    reply: ReplyData,
    onReplyClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        // 头像
        AsyncImage(
            model = reply.authorAvatar,
            contentDescription = "Reply Author",
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            // 用户名和回复对象
            Row {
                Text(
                    text = reply.authorName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = ZhihuBlue
                )
                if (reply.replyToName != null) {
                    Text(
                        text = " 回复 ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = reply.replyToName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = ZhihuBlue
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            // 回复内容
            Text(
                text = reply.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // 时间和操作
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTime(reply.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    text = "回复",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onReplyClick)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                
                if (reply.likeCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = reply.likeCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 生成模拟子回复数据
 */
private fun generateMockReplies(commentId: String, count: Int): List<ReplyData> {
    val names = listOf("小明", "小红", "知乎用户", "匿名用户", "路人甲")
    val contents = listOf(
        "说得太对了！",
        "同意楼上",
        "这个观点很有意思",
        "学到了，感谢分享",
        "我有不同的看法...",
        "补充一下，其实还有另一种情况"
    )
    
    return (0 until minOf(count, 3)).map { index ->
        ReplyData(
            id = "${commentId}_reply_$index",
            authorName = names[index % names.size],
            authorAvatar = "https://picsum.photos/seed/reply${commentId}$index/100",
            content = contents[index % contents.size],
            likeCount = (0..50).random(),
            createdAt = System.currentTimeMillis() - (index + 1) * 3600 * 1000,
            replyToName = if (index > 0) names[(index - 1) % names.size] else null
        )
    }
}

/**
 * 格式化时间
 */
private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "刚刚"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} 分钟前"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} 小时前"
        diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)} 天前"
        else -> {
            val sdf = SimpleDateFormat("MM-dd", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}
