package com.example.zhihu.ui.screens

import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.theme.*
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.viewmodel.ProfileViewModel

/**
 * 个人中心屏幕 - 美化版本
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val navController = LocalNavController.current
    Scaffold(
        topBar = {
            // CommonAppBar 会自动根据导航栈判断是否显示返回按钮
            CommonAppBar(
                title = "",
                containerColor = Color.Transparent,
                menuItems = listOf(
                    PopupMenuItem(
                        title = "分享主页",
                        icon = Icons.Outlined.Share,
                        onClick = { /* TODO: Share profile */ }
                    ),
                    PopupMenuItem(
                        title = "设置",
                        icon = Icons.Outlined.Settings,
                        onClick = { navController.navigate(Routes.SETTINGS) }
                    ),
                    PopupMenuItem(
                        title = "夜间模式",
                        icon = Icons.Outlined.DarkMode,
                        onClick = { /* TODO: Toggle dark mode */ }
                    )
                )
            )
        }
    ) { paddingValues ->

        when {
            uiState.isLoading -> {
                LoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            uiState.user == null -> {
                ErrorState(
                    message = uiState.error ?: "加载失败",
                    onRetry = { /* TODO: Retry */ },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            else -> {
                val user = uiState.user!!
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding())
                ) {
                    // 用户信息头部 - 带渐变背景
                    item {
                        ProfileHeaderEnhanced(
                            name = user.name,
                            headline = user.headline,
                            avatarUrl = user.avatarUrl,
                            followerCount = user.followerCount,
                            followingCount = user.followingCount,
                            answerCount = user.answerCount,
                            isCurrentUser = uiState.isCurrentUser,
                            onFollowClick = { viewModel.toggleFollow() },
                            onEditClick = { navController.navigate(Routes.EDIT_PROFILE) },
                            onMessageClick = { navController.navigate(Routes.MESSAGE_LIST) },
                            onFollowersClick = { navController.navigate(Routes.FOLLOWERS_LIST) },
                            onFollowingClick = { navController.navigate(Routes.FOLLOWING_LIST) }
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // 创作中心入口
                    item {
                        CreatorCenterCard(onClick = { navController.navigate(Routes.CREATOR_CENTER) })
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // 功能菜单
                    item {
                        ProfileMenuSectionEnhanced(
                            onBrowsingHistoryClick = { navController.navigate(Routes.BROWSING_HISTORY) },
                            onMyFavoritesClick = { navController.navigate(Routes.MY_FAVORITES) },
                            onMyLikesClick = { navController.navigate(Routes.MY_LIKES) },
                            onOfflineDownloadsClick = { navController.navigate(Routes.OFFLINE_DOWNLOADS) },
                            onMyBookshelfClick = { navController.navigate(Routes.MY_BOOKSHELF) },
                            onMyCoursesClick = { navController.navigate(Routes.MY_COURSES) },
                            onHelpFeedbackClick = { navController.navigate(Routes.HELP_FEEDBACK) }
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    // Tab 切换
                    item {
                        ProfileTabRow(
                            selectedTab = uiState.selectedTab,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    }
                    
                    // 内容列表
                    when (uiState.selectedTab) {
                        0 -> {
                            if (uiState.answers.isEmpty()) {
                                item {
                                    EmptyState(
                                        title = "还没有回答",
                                        description = "分享你的知识和见解",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                    )
                                }
                            } else {
                                items(uiState.answers) { answer ->
                                    ProfileAnswerItemEnhanced(
                                        questionTitle = answer.questionTitle,
                                        excerpt = answer.excerpt,
                                        voteCount = answer.voteUpCount,
                                        commentCount = answer.commentCount,
                                        onClick = { navController.navigate(Routes.answerDetail(answer.id)) }
                                    )
                                    HorizontalDivider(thickness = 0.5.dp)
                                }
                            }
                        }
                        1 -> {
                            if (uiState.favorites.isEmpty()) {
                                item {
                                    EmptyState(
                                        title = "还没有收藏",
                                        description = "收藏感兴趣的内容",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                    )
                                }
                            } else {
                                items(uiState.favorites) { answer ->
                                    ProfileAnswerItemEnhanced(
                                        questionTitle = answer.questionTitle,
                                        excerpt = answer.excerpt,
                                        voteCount = answer.voteUpCount,
                                        commentCount = answer.commentCount,
                                        onClick = { navController.navigate(Routes.answerDetail(answer.id)) }
                                    )
                                    HorizontalDivider(thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                    
                    // 底部间距
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

/**
 * 增强版个人资料头部 - 带渐变背景
 */
@Composable
private fun ProfileHeaderEnhanced(
    name: String,
    headline: String,
    avatarUrl: String,
    followerCount: Int,
    followingCount: Int,
    answerCount: Int,
    isCurrentUser: Boolean,
    onFollowClick: () -> Unit,
    onEditClick: (() -> Unit)?,
    onMessageClick: (() -> Unit)?,
    onFollowersClick: (() -> Unit)? = null,
    onFollowingClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ZhihuBlue.copy(alpha = 0.15f),
                        ZhihuBlue.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                // 头像 - 带边框和阴影
                Box(
                    modifier = Modifier
                        .shadow(8.dp, CircleShape)
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(3.dp)
                ) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    if (headline.isNotEmpty()) {
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // VIP标签 或 等级标签
                    Row {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Orange.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "创作者",
                                style = MaterialTheme.typography.labelSmall,
                                color = Orange,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // 统计数据 - 卡片式设计
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItemEnhanced(
                    value = formatCount(followerCount), 
                    label = "关注者",
                    onClick = onFollowersClick
                )
                
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                
                StatItemEnhanced(
                    value = formatCount(followingCount), 
                    label = "关注了",
                    onClick = onFollowingClick
                )
                
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                
                StatItemEnhanced(value = formatCount(answerCount), label = "回答")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 操作按钮
            Row(
                 modifier = Modifier.fillMaxWidth(),
                 horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            if (isCurrentUser) {
                Button(
                    onClick = { onEditClick?.invoke() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "编辑个人资料",
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Button(
                    onClick = onFollowClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "关注")
                }
                
                Spacer(modifier = Modifier.width(10.dp))

                Button(
                     onClick = { onMessageClick?.invoke() },
                     modifier = Modifier
                         .weight(1f)
                         .height(44.dp),
                     shape = RoundedCornerShape(22.dp),
                     colors = ButtonDefaults.buttonColors(
                         containerColor = MaterialTheme.colorScheme.surfaceVariant,
                         contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                     )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "私信")
                }
            }
          }
        }
    }
}

/**
 * 增强版统计项
 */
@Composable
private fun StatItemEnhanced(
    value: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() }
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 创作中心入口卡片
 */
@Composable
private fun CreatorCenterCard(
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "创作中心",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "管理你的创作内容",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * 增强版功能菜单区域
 */
@Composable
private fun ProfileMenuSectionEnhanced(
    onBrowsingHistoryClick: (() -> Unit)? = null,
    onMyFavoritesClick: (() -> Unit)? = null,
    onMyLikesClick: (() -> Unit)? = null,
    onOfflineDownloadsClick: (() -> Unit)? = null,
    onMyBookshelfClick: (() -> Unit)? = null,
    onMyCoursesClick: (() -> Unit)? = null,
    onHelpFeedbackClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 第一组菜单
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            QuickMenuItem(
                icon = Icons.Outlined.History,
                title = "浏览历史",
                onClick = { onBrowsingHistoryClick?.invoke() }
            )
            QuickMenuItem(
                icon = Icons.Outlined.Bookmark,
                title = "我的收藏",
                onClick = { onMyFavoritesClick?.invoke() }
            )
            QuickMenuItem(
                icon = Icons.Outlined.ThumbUp,
                title = "我的赞同",
                onClick = { onMyLikesClick?.invoke() }
            )
            QuickMenuItem(
                icon = Icons.Outlined.Download,
                title = "离线下载",
                onClick = { onOfflineDownloadsClick?.invoke() }
            )
        }
        
        HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))
        
        // 更多菜单
        ProfileMenuItemEnhanced(
            icon = Icons.Outlined.MenuBook,
            title = "我的书架",
            subtitle = "3本书",
            onClick = { onMyBookshelfClick?.invoke() }
        )
        ProfileMenuItemEnhanced(
            icon = Icons.Outlined.School,
            title = "我的课程",
            subtitle = "2门课程",
            onClick = { onMyCoursesClick?.invoke() }
        )
        ProfileMenuItemEnhanced(
            icon = Icons.Outlined.Feedback,
            title = "帮助与反馈",
            onClick = { onHelpFeedbackClick?.invoke() }
        )
    }
}

/**
 * 快捷菜单项
 */
@Composable
private fun QuickMenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(ZhihuBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ZhihuBlue,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 增强版菜单项
 */
@Composable
private fun ProfileMenuItemEnhanced(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Tab 切换
 */
@Composable
private fun ProfileTabRow(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = ZhihuBlue,
        indicator = { tabPositions ->
            if (selectedTab < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedTab])
                        .padding(horizontal = 40.dp),
                    height = 3.dp,
                    color = ZhihuBlue
                )
            }
        },
        divider = { HorizontalDivider(thickness = 0.5.dp) }
    ) {
        Tab(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            text = { 
                Text(
                    text = "回答",
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                ) 
            },
            selectedContentColor = ZhihuBlue,
            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Tab(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            text = { 
                Text(
                    text = "收藏",
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                ) 
            },
            selectedContentColor = ZhihuBlue,
            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 增强版回答列表项
 */
@Composable
private fun ProfileAnswerItemEnhanced(
    questionTitle: String,
    excerpt: String,
    voteCount: Int,
    commentCount: Int,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .animateContentSize()
    ) {
        Text(
            text = questionTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = excerpt,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.3
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 点赞数
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.ThumbUp,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCount(voteCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 评论数
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatCount(commentCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
