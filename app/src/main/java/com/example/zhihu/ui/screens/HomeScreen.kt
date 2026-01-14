package com.example.zhihu.ui.screens

import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.theme.*
import com.example.zhihu.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

/**
 * 首页屏幕
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    
    // 用 ViewModel 中保存的 tab 作为初始页，防止返回时状态不同步
    val pagerState = rememberPagerState(
        initialPage = selectedTab,
        pageCount = { 4 }
    )
    
    val tabs = listOf("关注", "推荐", "热榜", "直播")
    
    // 分享对话框状态
    var showShareDialog by remember { mutableStateOf(false) }
    var shareAnswerId by remember { mutableStateOf("") }
    
    // 同步 Tab 和 Pager - 使用 settledPage 避免动画过程中的冲突
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != selectedTab) {
            viewModel.selectTab(pagerState.settledPage)
        }
    }
    
    // 当 Tab 被点击选中时，滚动 Pager 到对应页面
    LaunchedEffect(selectedTab) {
        // 只有当页面真正不同时才触发滚动，并且不在滚动中
        if (pagerState.currentPage != selectedTab && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(selectedTab)
        }
    }
    
    val navController = LocalNavController.current
    Scaffold(
        topBar = {
            HomeTopBar(
                tabs = tabs,
                selectedTab = selectedTab,
                onTabSelected = { index ->
                    // 只更新状态，动画由 LaunchedEffect(selectedTab) 统一处理
                    viewModel.selectTab(index)
                },
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onScanClick = { navController.navigate(Routes.QR_SCANNER) }
            )
        }
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            // 使用 snapFlingBehavior 确保页面会正确吸附，不会卡在中间
            flingBehavior = PagerDefaults.flingBehavior(
                state = pagerState,
                snapPositionalThreshold = 0.3f // 滑动超过30%就切换到下一页
            ),
            // 禁用超出边界的预加载
            beyondViewportPageCount = 0,
            // 页面之间添加间距，防止滑动时看到相邻页面内容
            pageSpacing = 1.dp
        ) { page ->
            when (page) {
                0 -> FollowingFeedPage(
                    uiState = uiState,
                    onRefresh = { viewModel.refreshFeed() },
                    onAnswerClick = { answerId -> navController.navigate(Routes.answerDetail(answerId)) },
                    onVoteClick = { answerId, isVotedUp -> 
                        viewModel.voteUpAnswer(answerId, isVotedUp)
                    },
                    onShareClick = { answerId ->
                        shareAnswerId = answerId
                        showShareDialog = true
                    }
                )
                1 -> RecommendFeedPage(
                    uiState = uiState,
                    onRefresh = { viewModel.refreshFeed() },
                    onLoadMore = { viewModel.loadMore() },
                    onAnswerClick = { answerId -> navController.navigate(Routes.answerDetail(answerId)) },
                    onVoteClick = { answerId, isVotedUp -> 
                        viewModel.voteUpAnswer(answerId, isVotedUp)
                    },
                    onFavoriteClick = { answerId, isFavorited ->
                        viewModel.favoriteAnswer(answerId, isFavorited)
                    },
                    onShareClick = { answerId ->
                        shareAnswerId = answerId
                        showShareDialog = true
                    }
                )
                2 -> HotListPage(onQuestionClick = { questionId -> navController.navigate(Routes.answerDetail(questionId)) })
                3 -> VideoFeedPage()
            }
        }
    }
    
    // 分享对话框
    ShareDialog(
        isVisible = showShareDialog,
        title = "分享这篇回答",
        onDismiss = { showShareDialog = false },
        onShareClick = { target ->
            // TODO: Handle share action based on target
            showShareDialog = false
        }
    )
    
    // 错误提示
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // 显示 Snackbar 或 Toast
            viewModel.clearError()
        }
    }
}

/**
 * 首页顶部栏 - 优化搜索框位置
 */
@Composable
private fun HomeTopBar(
    tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onScanClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column {
            // 顶部状态栏间距
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo
                Text(
                    text = "知乎",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ZhihuBlue
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 搜索框 - 移到中间位置
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onSearchClick)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "搜索",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "搜索问题、话题或用户",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // 扫一扫按钮
                IconButton(
                    onClick = onScanClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "扫一扫",
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            
            // Tab 栏
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ZhihuBlue,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[selectedTab])
                                .padding(horizontal = 24.dp),
                            height = 3.dp,
                            color = ZhihuBlue
                        )
                    }
                },
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    val textColor by animateColorAsState(
                        targetValue = if (selected) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "tabTextColor"
                    )
                    
                    Tab(
                        selected = selected,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = textColor
                            )
                        },
                        selectedContentColor = ZhihuBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * 关注页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FollowingFeedPage(
    uiState: com.example.zhihu.ui.viewmodel.FeedUiState,
    onRefresh: () -> Unit,
    onAnswerClick: (String) -> Unit,
    onVoteClick: (String, Boolean) -> Unit,
    onShareClick: (String) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.feeds.isEmpty() && !uiState.isLoading && !uiState.isRefreshing) {
            EmptyState(
                title = "还没有关注的人",
                description = "关注感兴趣的创作者，获取优质内容",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.feeds.take(10),
                    key = { it.id }
                ) { answer ->
                    FeedCard(
                        answer = answer,
                        onCardClick = { onAnswerClick(answer.id) },
                        onVoteClick = { onVoteClick(answer.id, answer.isVotedUp) },
                        onCommentClick = { onAnswerClick(answer.id) },
                        onShareClick = { onShareClick(answer.id) }
                    )
                    HorizontalDivider(
                        thickness = 8.dp,
                        color = MaterialTheme.colorScheme.background
                    )
                }
            }
        }
    }
}

/**
 * 推荐页面 - 支持分页加载
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecommendFeedPage(
    uiState: com.example.zhihu.ui.viewmodel.FeedUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onAnswerClick: (String) -> Unit,
    onVoteClick: (String, Boolean) -> Unit,
    onFavoriteClick: (String, Boolean) -> Unit,
    onShareClick: (String) -> Unit
) {
    val listState = rememberLazyListState()
    
    // 检测滚动到底部 - 触发分页加载
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
            lastVisibleItem?.index != null && 
            lastVisibleItem.index >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !uiState.isLoading) {
            onLoadMore()
        }
    }
    
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.feeds.isEmpty() && uiState.isLoading) {
            LoadingSkeletonList(itemCount = 5) {
                FeedCardSkeleton()
                Spacer(modifier = Modifier.height(8.dp))
            }
        } else if (uiState.feeds.isEmpty()) {
            EmptyState(
                title = "暂无内容",
                description = "稍后再试试吧",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                // 文章内容
                items(
                    items = uiState.feeds,
                    key = { it.id }
                ) { answer ->
                    EnhancedFeedCard(
                        answer = answer,
                        onCardClick = { onAnswerClick(answer.id) },
                        onVoteClick = { onVoteClick(answer.id, answer.isVotedUp) },
                        onCommentClick = { onAnswerClick(answer.id) },
                        onShareClick = { onShareClick(answer.id) },
                        onFavoriteClick = { onFavoriteClick(answer.id, answer.isFavorited) }
                    )
                    HorizontalDivider(
                        thickness = 8.dp,
                        color = MaterialTheme.colorScheme.background
                    )
                }
                
                // 加载更多指示器
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CupertinoProgressIndicator(
                                    size = 20.dp,
                                    color = ZhihuBlue
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "加载更多内容...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                // 到达底部提示
                if (!uiState.isLoading && uiState.feeds.size >= 50) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "—— 已经到底了 ——",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 增强版 Feed 卡片 - 带收藏功能
 */
@Composable
private fun EnhancedFeedCard(
    answer: com.example.zhihu.data.local.entity.AnswerEntity,
    onCardClick: () -> Unit,
    onVoteClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 问题标题
            Text(
                text = answer.questionTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 作者信息
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = answer.authorAvatar,
                    contentDescription = "Author Avatar",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Column {
                    Text(
                        text = answer.authorName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    if (answer.authorHeadline.isNotEmpty()) {
                        Text(
                            text = answer.authorHeadline,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 回答摘要
            Text(
                text = answer.excerpt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
            )
            
            // 封面图
            if (answer.imageUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                
                val images = answer.imageUrls.split(",").take(3)
                if (images.size == 1) {
                    AsyncImage(
                        model = images.first(),
                        contentDescription = "Cover Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        images.forEach { imageUrl ->
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Image",
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 操作栏 - 优化样式
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 点赞按钮
                ActionButton(
                    icon = if (answer.isVotedUp) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                    text = formatCount(answer.voteUpCount),
                    isActive = answer.isVotedUp,
                    onClick = onVoteClick
                )
                
                Spacer(modifier = Modifier.width(20.dp))
                
                // 评论按钮
                ActionButton(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    text = formatCount(answer.commentCount),
                    onClick = onCommentClick
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                // 收藏按钮
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (answer.isFavorited) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "收藏",
                        tint = if (answer.isFavorited) Orange else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                // 分享按钮
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "分享",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
