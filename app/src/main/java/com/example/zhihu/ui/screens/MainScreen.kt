package com.example.zhihu.ui.screens

import androidx.annotation.StringRes
import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes
import androidx.hilt.navigation.compose.hiltViewModel

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.R
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * 底部导航项定义
 */
sealed class BottomNavItem(
    val route: String,
    @StringRes val title: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavItem(
        route = "home",
        title = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Search : BottomNavItem(
        route = "search_tab",
        title = R.string.nav_discover,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore
    )

    data object Add : BottomNavItem(
        route = "add",
        title = 0,
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.AddCircle
    )

    data object Notification : BottomNavItem(
        route = "notification_tab",
        title = R.string.nav_notification,
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    )

    data object Profile : BottomNavItem(
        route = "profile_tab",
        title = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}

/**
 * 主屏幕（包含底部导航）
 */
@Composable
fun MainScreen() {
    // 使用 rememberSaveable 保存 Tab 状态，避免导航返回时状态重置
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    
    val navItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Add,
        BottomNavItem.Notification,
        BottomNavItem.Profile
    )
    
    // 获取 Activity 用于退出 App
    val activity = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    
    // 拦截系统返回键
    androidx.activity.compose.BackHandler(enabled = true) {
        // 在首页按返回键，弹出退出确认对话框
        showExitDialog = true
    }
    
    // 退出确认对话框
    if (showExitDialog) {
        IOSAlertDialog(
            title = "退出应用",
            content = "确定要退出知乎吗？",
            onDismissRequest = { showExitDialog = false },
            onConfirm = {
                showExitDialog = false
                activity?.finish()
            },
            confirmText = "退出",
            dismissText = "取消"
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 8.dp
                ) {
                    navItems.forEachIndexed { index, item ->
                        if (item == BottomNavItem.Add) {
                            // 中间的添加按钮 - 特殊样式
                            NavigationBarItem(
                                selected = false,
                                onClick = { showCreateDialog = true },
                                icon = {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .shadow(4.dp, CircleShape)
                                            .clip(CircleShape)
                                            .background(
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        ZhihuBlue,
                                                        ZhihuBlue.copy(alpha = 0.8f)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "创作",
                                            modifier = Modifier.size(26.dp),
                                            tint = Color.White
                                        )
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color.Transparent
                                )
                            )
                        } else {
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == index) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.route
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.title),
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ZhihuBlue,
                                    selectedTextColor = ZhihuBlue,
                                    indicatorColor = MaterialTheme.colorScheme.surface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                val navController = LocalNavController.current
                
                when (selectedTab) {
                    0 -> HomeScreen()
                    1 -> DiscoverScreen()
                    3 -> NotificationTabScreen()
                    4 -> ProfileScreen()
                }
            }
        }
        
        // 创建内容对话框
        val navController = LocalNavController.current
        CreateContentBottomSheet(
            isVisible = showCreateDialog,
            onDismiss = { showCreateDialog = false },
            onCreateQuestion = { 
                showCreateDialog = false
                navController.navigate(Routes.CREATE_QUESTION)
            },
            onCreateAnswer = { 
                showCreateDialog = false
                navController.navigate(Routes.CREATE_ANSWER)
            },
            onCreateArticle = { 
                showCreateDialog = false
                navController.navigate(Routes.CREATE_ARTICLE)
            },
            onCreateIdea = { 
                showCreateDialog = false
                navController.navigate(Routes.CREATE_IDEA)
            }
        )
    }
}

/**
 * 发现页面（Tab 内）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen() {
    val navController = LocalNavController.current
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // 获取热榜 ViewModel
    val hotListViewModel: com.example.zhihu.ui.viewmodel.HotListViewModel = hiltViewModel()
    val hotListState by hotListViewModel.uiState.collectAsState()
    
    // 推荐用户关注状态
    var followedUsers by remember { mutableStateOf(setOf<String>()) }
    
    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部标题栏
        TopAppBar(
            title = {
                Text(
                    text = "发现",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { navController.navigate(Routes.SEARCH) }) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "搜索"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        
        // 可滚动内容 - 直接在 LazyColumn 中渲染所有内容
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // 分类入口
            item(key = "category") {
                DiscoverCategorySection(
                    onCategoryClick = { category ->
                        // 点击分类跳转到搜索页或显示提示
                        when (category) {
                            "热榜" -> { /* 当前页面已经有热榜 */ }
                            "更多" -> navController.navigate(Routes.SEARCH)
                            else -> {
                                android.widget.Toast.makeText(
                                    context,
                                    "即将推出「$category」功能",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )
            }
            
            // 热门专题
            item(key = "topics") {
                DiscoverTopicsSection(
                    onTopicClick = { topic ->
                        android.widget.Toast.makeText(
                            context,
                            "进入专题「$topic」",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
            
            // 推荐关注
            item(key = "recommend_users") {
                DiscoverRecommendUsersSection(
                    followedUsers = followedUsers,
                    onUserClick = { userId -> navController.navigate(Routes.userProfile(userId)) },
                    onFollowClick = { userId ->
                        followedUsers = if (followedUsers.contains(userId)) {
                            followedUsers - userId
                        } else {
                            followedUsers + userId
                        }
                        android.widget.Toast.makeText(
                            context,
                            if (followedUsers.contains(userId)) "已关注" else "已取消关注",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
            
            // 分隔
            item(key = "spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // 热榜标题
            item(key = "hotlist_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Whatshot,
                        contentDescription = null,
                        tint = Color(0xFFFF6B35),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "今日热榜",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "查看全部",
                        style = MaterialTheme.typography.labelMedium,
                        color = ZhihuBlue
                    )
                }
            }
            
            // 热榜加载状态
            if (hotListState.hotList.isEmpty() && hotListState.isLoading) {
                items(5) { index ->
                    HotListItemSkeleton()
                    HorizontalDivider(thickness = 0.5.dp)
                }
            } else if (hotListState.hotList.isEmpty()) {
                item(key = "hotlist_empty") {
                    EmptyState(
                        title = "暂无热榜数据",
                        description = "稍后再来看看",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            } else {
                // 直接渲染热榜 items（不嵌套 LazyColumn）
                items(
                    items = hotListState.hotList,
                    key = { "hotlist_${it.id}" }
                ) { item ->
                    HotListItem(
                        item = item,
                        onClick = { navController.navigate(Routes.answerDetail(item.questionId)) }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

/**
 * 分类入口区域
 */
@Composable
private fun DiscoverCategorySection(
    onCategoryClick: (String) -> Unit
) {
    val categories = listOf(
        Triple(Icons.Outlined.Whatshot, "热榜", Color(0xFFFF6B35)),
        Triple(Icons.Outlined.LiveTv, "直播", Color(0xFFE91E63)),
        Triple(Icons.Outlined.MenuBook, "专栏", Color(0xFF2196F3)),
        Triple(Icons.Outlined.School, "学习", Color(0xFF4CAF50)),
        Triple(Icons.Outlined.Psychology, "圆桌", Color(0xFF9C27B0)),
        Triple(Icons.Outlined.Newspaper, "日报", Color(0xFF00BCD4)),
        Triple(Icons.Outlined.EmojiEvents, "盐选", Color(0xFFFFAB00)),
        Triple(Icons.Outlined.MoreHoriz, "更多", Color.Gray)
    )
    
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 两行四列
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0..3) {
                        val index = row * 4 + col
                        if (index < categories.size) {
                            val (icon, title, color) = categories[index]
                            CategoryItem(
                                icon = icon,
                                title = title,
                                color = color,
                                onClick = { onCategoryClick(title) }
                            )
                        }
                    }
                }
                if (row == 0) Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CategoryItem(
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .width(60.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = color.copy(alpha = 0.1f),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 热门专题区域
 */
@Composable
private fun DiscoverTopicsSection(
    onTopicClick: (String) -> Unit
) {
    val topics = listOf(
        Triple("2024年度盘点", "12.5万人参与", Color(0xFFE91E63)),
        Triple("科技前沿探索", "8.2万人参与", Color(0xFF2196F3)),
        Triple("职场成长指南", "15.3万人参与", Color(0xFF4CAF50)),
        Triple("心理健康专题", "6.8万人参与", Color(0xFF9C27B0))
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "热门专题",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "更多",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 横向滚动的专题卡片
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(topics.size) { index ->
                val (title, participants, color) = topics[index]
                TopicCard(
                    title = title,
                    participants = participants,
                    color = color,
                    onClick = { onTopicClick(title) }
                )
            }
        }
    }
}

@Composable
private fun TopicCard(
    title: String,
    participants: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = color,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Tag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(10.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = participants,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 推荐关注用户区域
 */
@Composable
private fun DiscoverRecommendUsersSection(
    followedUsers: Set<String>,
    onUserClick: (String) -> Unit,
    onFollowClick: (String) -> Unit
) {
    val users = listOf(
        Triple("张三丰", "知名科技博主 · 10万粉丝", "https://picsum.photos/seed/user1/100"),
        Triple("李清照", "心理咨询师 · 5.2万粉丝", "https://picsum.photos/seed/user2/100"),
        Triple("王阳明", "职场导师 · 8.8万粉丝", "https://picsum.photos/seed/user3/100"),
        Triple("苏轼", "知名作家 · 15万粉丝", "https://picsum.photos/seed/user4/100")
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "推荐关注",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "换一批",
                style = MaterialTheme.typography.labelMedium,
                color = ZhihuBlue,
                modifier = Modifier.clickable { /* 换一批功能 */ }
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 横向滚动的用户卡片
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(users.size) { index ->
                val userId = "user_$index"
                val (name, description, avatar) = users[index]
                val isFollowed = followedUsers.contains(userId)
                RecommendUserCard(
                    name = name,
                    description = description,
                    avatarUrl = avatar,
                    isFollowed = isFollowed,
                    onUserClick = { onUserClick(userId) },
                    onFollowClick = { onFollowClick(userId) }
                )
            }
        }
    }
}

@Composable
private fun RecommendUserCard(
    name: String,
    description: String,
    avatarUrl: String,
    isFollowed: Boolean,
    onUserClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(onClick = onUserClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.height(32.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (isFollowed) {
                OutlinedButton(
                    onClick = onFollowClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "已关注",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            } else {
                Button(
                    onClick = onFollowClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZhihuBlue
                    )
                ) {
                    Text(
                        text = "+ 关注",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

/**
 * 消息页面（Tab 内）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationTabScreen() {
    val navController = LocalNavController.current
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部栏
        TopAppBar(
            title = {
                Text(
                    text = "消息",
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // 使用通知 ViewModel
        val viewModel: com.example.zhihu.ui.viewmodel.NotificationViewModel =
            hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()

        when {
            uiState.notifications.isEmpty() && uiState.isLoading -> {
                com.example.zhihu.ui.components.LoadingState(
                    modifier = Modifier.fillMaxSize()
                )
            }
            uiState.notifications.isEmpty() -> {
                com.example.zhihu.ui.components.EmptyState(
                    title = "暂无消息",
                    description = "有新消息时会在这里显示",
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = uiState.notifications,
                        key = { it.id }
                    ) { notification ->
                        com.example.zhihu.ui.components.NotificationItem(
                            notification = notification,
                            onClick = {
                                viewModel.markAsRead(notification.id)
                                notification.targetId?.let { 
                                    navController.navigate(Routes.answerDetail(it))
                                }
                            }
                        )
                        HorizontalDivider(thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}
