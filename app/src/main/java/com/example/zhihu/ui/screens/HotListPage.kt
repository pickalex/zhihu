package com.example.zhihu.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.viewmodel.HotListViewModel

/**
 * 热榜页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotListPage(
    onQuestionClick: (String) -> Unit,
    viewModel: HotListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = { viewModel.refreshHotList() },
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.hotList.isEmpty() && uiState.isLoading) {
            LoadingSkeletonList(itemCount = 10) {
                HotListItemSkeleton()
                HorizontalDivider(thickness = 0.5.dp)
            }
        } else if (uiState.hotList.isEmpty()) {
            EmptyState(
                title = "暂无热榜数据",
                description = "下拉刷新试试",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.hotList,
                    key = { it.id }
                ) { item ->
                    HotListItem(
                        item = item,
                        onClick = { onQuestionClick(item.questionId) }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
    
    // 错误处理
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            viewModel.clearError()
        }
    }
}
