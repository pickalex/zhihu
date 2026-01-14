package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.zhihu.data.local.entity.HotListEntity
import com.example.zhihu.ui.theme.*

/**
 * 热榜条目组件
 */
@Composable
fun HotListItem(
    item: HotListEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 排名
        RankBadge(
            rank = item.rank,
            modifier = Modifier.padding(top = 4.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // 内容区域
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // 标题行（包含标签）
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 热度标签
                item.labelType?.let { labelType ->
                    HotLabel(type = labelType)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // 热度值
            Text(
                text = formatHotValue(item.hotValue) + " 热度",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // 封面图（如果有）
        item.imageUrl?.let { imageUrl ->
            Spacer(modifier = Modifier.width(12.dp))
            AsyncImage(
                model = imageUrl,
                contentDescription = "Cover",
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}

/**
 * 排名徽章
 */
@Composable
fun RankBadge(
    rank: Int,
    modifier: Modifier = Modifier
) {
    val color = when (rank) {
        1 -> HotLabelBoiling
        2 -> HotLabelHot
        3 -> HotLabelNew
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = modifier.width(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rank.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (rank <= 3) FontWeight.Bold else FontWeight.Normal,
            color = color,
            fontSize = if (rank <= 3) 18.sp else 16.sp
        )
    }
}

/**
 * 热度标签
 */
@Composable
fun HotLabel(
    type: String,
    modifier: Modifier = Modifier
) {
    val (text, color) = when (type) {
        "new", "新" -> "新" to HotLabelNew
        "hot", "热" -> "热" to HotLabelHot
        "boiling", "沸" -> "沸" to HotLabelBoiling
        else -> return
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(color)
            .padding(horizontal = 4.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

/**
 * 格式化热度值
 */
private fun formatHotValue(value: Long): String {
    return when {
        value >= 100000000 -> "${value / 100000000}.${(value % 100000000) / 10000000}亿"
        value >= 10000 -> "${value / 10000}万"
        else -> value.toString()
    }
}
