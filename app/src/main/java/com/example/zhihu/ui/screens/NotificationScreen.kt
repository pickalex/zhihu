package com.example.zhihu.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.theme.ZhihuBlue
import com.example.zhihu.ui.viewmodel.NotificationViewModel

/**
 * 消息通知屏幕
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBackClick: () -> Unit,
    onNotificationClick: (String) -> Unit,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val tabs = listOf(
        "all" to "全部",
        "like" to "赞同",
        "comment" to "评论",
        "follow" to "关注"
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "消息",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // 全部已读按钮
                    if (uiState.unreadCount > 0) {
                        TextButton(onClick = { viewModel.markAllAsRead() }) {
                            Text(
                                text = "全部已读",
                                color = ZhihuBlue
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 类型筛选 Tab
            ScrollableTabRow(
                selectedTabIndex = tabs.indexOfFirst { it.first == uiState.selectedType },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ZhihuBlue,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    val index = tabs.indexOfFirst { it.first == uiState.selectedType }
                    if (index >= 0 && index < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.Start).width(tabPositions[index].width - 32.dp).offset(x = tabPositions[index].left + 16.dp),
                            height = 3.dp,
                            color = ZhihuBlue
                        )
                    }
                }
            ) {
                tabs.forEach { (type, label) ->
                    Tab(
                        selected = uiState.selectedType == type,
                        onClick = { viewModel.selectType(type) },
                        text = { Text(text = label) },
                        selectedContentColor = ZhihuBlue,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // 通知列表
            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.refreshNotifications() },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    uiState.notifications.isEmpty() && uiState.isLoading -> {
                        LoadingState(
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    uiState.notifications.isEmpty() -> {
                        EmptyState(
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
                                NotificationItem(
                                    notification = notification,
                                    onClick = {
                                        viewModel.markAsRead(notification.id)
                                        notification.targetId?.let { onNotificationClick(it) }
                                    }
                                )
                                HorizontalDivider(thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}
