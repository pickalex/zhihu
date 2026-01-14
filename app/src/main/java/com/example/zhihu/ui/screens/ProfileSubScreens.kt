package com.example.zhihu.ui.screens

import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.components.EmptyState
import com.example.zhihu.ui.theme.ZhihuBlue
import com.example.zhihu.ui.theme.Orange
import com.example.zhihu.ui.theme.Green

/**
 * 创作中心页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorCenterScreen() {
    val navController = LocalNavController.current
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "创作中心",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 数据概览卡片
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF667EEA),
                                        Color(0xFF764BA2)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                text = "创作数据",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                CreatorStatItem(value = "12", label = "回答")
                                CreatorStatItem(value = "3", label = "文章")
                                CreatorStatItem(value = "256", label = "获赞")
                                CreatorStatItem(value = "1.2k", label = "阅读")
                            }
                        }
                    }
                }
            }
            
            // 功能入口
            item {
                Text(
                    text = "创作工具",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.Edit,
                    title = "草稿箱",
                    subtitle = "3篇草稿",
                    onClick = { }
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.Visibility,
                    title = "内容数据",
                    subtitle = "查看详细数据分析",
                    onClick = { }
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.TrendingUp,
                    title = "粉丝分析",
                    subtitle = "了解你的粉丝",
                    onClick = { }
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.MonetizationOn,
                    title = "收益中心",
                    subtitle = "查看收益详情",
                    onClick = { }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "创作权益",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.CardGiftcard,
                    title = "创作者激励",
                    subtitle = "参与活动获得奖励",
                    onClick = { }
                )
            }
            
            item {
                CreatorMenuItem(
                    icon = Icons.Outlined.School,
                    title = "创作者学院",
                    subtitle = "学习创作技巧",
                    onClick = { }
                )
            }
        }
    }
}

@Composable
private fun CreatorStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun CreatorMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ZhihuBlue,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(start = 56.dp))
}

/**
 * 浏览历史页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowsingHistoryScreen() {
    val navController = LocalNavController.current
    // 模拟历史数据
    val historyItems = remember {
        listOf(
            HistoryItem("1", "如何看待2024年的人工智能发展？", "张三", "今天 10:30"),
            HistoryItem("2", "程序员如何有效学习新技术？", "李四", "今天 09:15"),
            HistoryItem("3", "有哪些让你相见恨晚的App？", "王五", "昨天 20:00"),
            HistoryItem("4", "如何评价最新的 Android 15？", "赵六", "昨天 15:30"),
            HistoryItem("5", "年轻人应该如何理财？", "钱七", "2天前")
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "浏览历史",
                onBackClick = { navController.popBackStack() },
                actions = {
                    TextButton(onClick = { }) {
                        Text("清空", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        if (historyItems.isEmpty()) {
            EmptyState(
                title = "暂无浏览历史",
                description = "浏览的内容会在这里显示",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(historyItems) { item ->
                    HistoryListItem(
                        item = item,
                        onClick = { navController.navigate(Routes.answerDetail(item.id)) }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class HistoryItem(
    val id: String,
    val title: String,
    val author: String,
    val time: String
)

@Composable
private fun HistoryListItem(
    item: HistoryItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = item.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = " · ${item.time}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 我的收藏页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyFavoritesScreen() {
    val navController = LocalNavController.current
    val favorites = remember {
        listOf(
            FavoriteItem("1", "深度学习入门指南", "收录于 技术收藏", "128赞"),
            FavoriteItem("2", "健康饮食的10个建议", "收录于 生活收藏", "89赞"),
            FavoriteItem("3", "如何提高工作效率", "收录于 职场收藏", "256赞")
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "我的收藏",
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.CreateNewFolder, contentDescription = "新建收藏夹")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (favorites.isEmpty()) {
            EmptyState(
                title = "暂无收藏",
                description = "收藏感兴趣的内容",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(favorites) { item ->
                    FavoriteListItem(
                        item = item,
                        onClick = { navController.navigate(Routes.answerDetail(item.id)) }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class FavoriteItem(
    val id: String,
    val title: String,
    val folder: String,
    val likes: String
)

@Composable
private fun FavoriteListItem(
    item: FavoriteItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Bookmark,
            contentDescription = null,
            tint = Orange,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${item.folder} · ${item.likes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 我的赞同页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLikesScreen() {
    val navController = LocalNavController.current
    val likes = remember {
        listOf(
            LikeItem("1", "为什么说读书是最好的投资？", "知乎用户A", "1天前赞同"),
            LikeItem("2", "如何系统地学习编程？", "知乎用户B", "2天前赞同"),
            LikeItem("3", "有哪些值得推荐的纪录片？", "知乎用户C", "3天前赞同")
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "我的赞同",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (likes.isEmpty()) {
            EmptyState(
                title = "暂无赞同",
                description = "赞同过的内容会在这里显示",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(likes) { item ->
                    LikeListItem(
                        item = item,
                        onClick = { navController.navigate(Routes.answerDetail(item.id)) }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class LikeItem(
    val id: String,
    val title: String,
    val author: String,
    val time: String
)

@Composable
private fun LikeListItem(
    item: LikeItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.ThumbUp,
            contentDescription = null,
            tint = ZhihuBlue,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${item.author} · ${item.time}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 离线下载页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineDownloadsScreen() {
    val navController = LocalNavController.current
    val downloads = remember {
        listOf(
            DownloadItem("1", "Android开发指南", "12.5 MB", true),
            DownloadItem("2", "Kotlin协程详解", "8.2 MB", true),
            DownloadItem("3", "Compose UI教程", "15.8 MB", false)
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "离线下载",
                onBackClick = { navController.popBackStack() },
                actions = {
                    TextButton(onClick = { }) {
                        Text("管理", color = ZhihuBlue)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 存储空间提示
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Storage,
                        contentDescription = null,
                        tint = ZhihuBlue
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "已使用 36.5 MB",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "共3个文件",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            if (downloads.isEmpty()) {
                EmptyState(
                    title = "暂无离线内容",
                    description = "下载内容后可离线阅读",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn {
                    items(downloads) { item ->
                        DownloadListItem(item = item)
                        HorizontalDivider(thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

private data class DownloadItem(
    val id: String,
    val title: String,
    val size: String,
    val isCompleted: Boolean
)

@Composable
private fun DownloadListItem(item: DownloadItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Downloading,
            contentDescription = null,
            tint = if (item.isCompleted) Green else ZhihuBlue,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (item.isCompleted) "已下载 · ${item.size}" else "下载中...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "更多",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 我的书架页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookshelfScreen() {
    val navController = LocalNavController.current
    val books = remember {
        listOf(
            BookItem("1", "深度学习", "Ian Goodfellow", "阅读至 45%"),
            BookItem("2", "人类简史", "尤瓦尔·赫拉利", "阅读至 78%"),
            BookItem("3", "代码整洁之道", "Robert C. Martin", "未开始")
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "我的书架",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (books.isEmpty()) {
            EmptyState(
                title = "书架空空如也",
                description = "去发现更多好书吧",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(books) { book ->
                    BookListItem(book = book)
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class BookItem(
    val id: String,
    val title: String,
    val author: String,
    val progress: String
)

@Composable
private fun BookListItem(book: BookItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 书籍封面占位
        Box(
            modifier = Modifier
                .size(60.dp, 80.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ZhihuBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = null,
                tint = ZhihuBlue,
                modifier = Modifier.size(32.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = book.progress,
                style = MaterialTheme.typography.labelSmall,
                color = ZhihuBlue
            )
        }
        
        Button(
            onClick = { },
            colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("继续阅读", style = MaterialTheme.typography.labelMedium)
        }
    }
}

/**
 * 我的课程页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCoursesScreen() {
    val navController = LocalNavController.current
    val courses = remember {
        listOf(
            CourseItem("1", "Android高级开发", "已学习 12/20 课时", 60),
            CourseItem("2", "Kotlin实战", "已学习 8/15 课时", 53)
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "我的课程",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (courses.isEmpty()) {
            EmptyState(
                title = "暂无课程",
                description = "探索更多优质课程",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(courses) { course ->
                    CourseCard(course = course)
                }
            }
        }
    }
}

private data class CourseItem(
    val id: String,
    val title: String,
    val progress: String,
    val percent: Int
)

@Composable
private fun CourseCard(course: CourseItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF667EEA), Color(0xFF764BA2))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = course.progress,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LinearProgressIndicator(
                progress = { course.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = ZhihuBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("继续学习")
            }
        }
    }
}

/**
 * 帮助与反馈页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpFeedbackScreen() {
    val navController = LocalNavController.current
    var feedbackText by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "帮助与反馈",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                Text(
                    text = "常见问题",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            item {
                HelpItem(title = "如何修改个人资料？")
            }
            item {
                HelpItem(title = "如何注销账号？")
            }
            item {
                HelpItem(title = "如何举报不良内容？")
            }
            item {
                HelpItem(title = "如何联系客服？")
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "意见反馈",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            item {
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("请描述您的问题或建议...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            item {
                Button(
                    onClick = { },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("提交反馈")
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "客服热线: 400-XXX-XXXX",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpItem(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    HorizontalDivider(thickness = 0.5.dp)
}

/**
 * 隐私政策页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen() {
    val navController = LocalNavController.current
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "隐私政策",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "知乎隐私政策",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "更新日期：2024年1月1日\n生效日期：2024年1月1日",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            item {
                PolicySection(
                    title = "一、我们如何收集和使用您的个人信息",
                    content = """
                        我们会按照如下方式收集您在使用服务时主动提供的，以及通过自动化手段收集您在使用功能或接受服务过程中产生的信息：
                        
                        1. 注册和登录：当您注册和登录时，您需要提供手机号码、邮箱地址等信息。
                        
                        2. 个人资料：您可以选择填写性别、生日、地区、职业等信息。
                        
                        3. 内容发布：当您发布内容时，我们会收集您发布的内容、时间等信息。
                    """.trimIndent()
                )
            }
            
            item {
                PolicySection(
                    title = "二、我们如何使用Cookie和同类技术",
                    content = """
                        为确保网站正常运转、为您获得更轻松的访问体验，我们会在您的计算机或移动设备上存储名为Cookie的小数据文件。Cookie通常包含标识符、站点名称以及一些号码和字符。
                        
                        我们不会将Cookie用于本隐私政策所述目的之外的任何用途。您可根据自己的偏好管理或删除Cookie。
                    """.trimIndent()
                )
            }
            
            item {
                PolicySection(
                    title = "三、我们如何共享、转让、公开披露您的个人信息",
                    content = """
                        我们不会与知乎以外的任何公司、组织和个人共享您的个人信息，但以下情况除外：
                        
                        1. 在获取明确同意的情况下共享
                        2. 在法定情形下的共享
                        3. 与授权合作伙伴共享
                    """.trimIndent()
                )
            }
            
            item {
                PolicySection(
                    title = "四、我们如何保护您的个人信息安全",
                    content = """
                        我们已采取符合业界标准、合理可行的安全防护措施保护您的信息，防止个人信息遭到未经授权访问、公开披露、使用、修改、损坏或丢失。
                    """.trimIndent()
                )
            }
            
            item {
                PolicySection(
                    title = "五、您的权利",
                    content = """
                        按照中国相关的法律、法规、标准，以及其他国家、地区的通行做法，我们保障您对自己的个人信息行使以下权利：
                        
                        1. 访问您的个人信息
                        2. 更正您的个人信息
                        3. 删除您的个人信息
                        4. 注销您的账户
                    """.trimIndent()
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "如您对本隐私政策有任何疑问，可通过 privacy@zhihu.com 与我们联系。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.5
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}
