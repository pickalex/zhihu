package com.example.zhihu.ui.screens

import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.theme.ZhihuBlue
import com.example.zhihu.ui.theme.Orange
import com.example.zhihu.ui.viewmodel.AnswerDetailViewModel

/**
 * 回答详情屏幕
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerDetailScreen(
    viewModel: AnswerDetailViewModel = hiltViewModel()
) {
    val navController = LocalNavController.current
    val uiState by viewModel.uiState.collectAsState()
    var commentInput by remember { mutableStateOf("") }
    var showShareDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "",
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { /* TODO: More options */ }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "More"
                        )
                    }
                }
            )
        },
        bottomBar = {
            // 底部操作栏
            AnswerDetailBottomBar(
                answer = uiState.answer,
                commentInput = commentInput,
                onCommentInputChange = { commentInput = it },
                onVoteClick = { viewModel.voteUp() },
                onFavoriteClick = { viewModel.favorite() },
                onCommentClick = { viewModel.loadComments() },
                onShareClick = { showShareDialog = true },
                onSendComment = {
                    if (commentInput.isNotEmpty()) {
                        viewModel.postComment(commentInput)
                        commentInput = ""
                    }
                }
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
            uiState.answer == null -> {
                ErrorState(
                    message = uiState.error ?: "加载失败",
                    onRetry = { /* TODO: Retry */ },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            else -> {
                val answer = uiState.answer!!
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // 问题标题
                    item {
                        Text(
                            text = answer.questionTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    
                    // 作者信息
                    item {
                        AuthorSection(
                            authorName = answer.authorName,
                            authorAvatar = answer.authorAvatar,
                            authorHeadline = answer.authorHeadline,
                            isFollowing = uiState.isFollowingAuthor,
                            onClick = { 
                                navController.navigate(Routes.userProfile(answer.authorId))
                            },
                            onFollowClick = { viewModel.toggleFollowAuthor() }
                        )
                    }
                    
                    // 回答内容
                    item {
                        Text(
                            text = answer.content,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp),
                            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5
                        )
                    }
                    
                    // 评论区域
                    if (uiState.showComments) {
                        item {
                            HorizontalDivider(thickness = 8.dp, color = MaterialTheme.colorScheme.background)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "评论 ${answer.commentCount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                
                                IconButton(onClick = { viewModel.hideComments() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close"
                                    )
                                }
                            }
                        }
                        
                        if (uiState.isCommentsLoading) {
                            item {
                                LoadingState(
                                    message = "加载评论中...",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else if (uiState.comments.isEmpty()) {
                            item {
                                EmptyState(
                                    title = "还没有评论",
                                    description = "快来发表第一条评论吧",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            items(uiState.comments) { comment ->
                                CommentItem(
                                    comment = comment,
                                    onLikeClick = { viewModel.likeComment(comment.id, comment.isLiked) },
                                    onReplyClick = { /* TODO: Reply */ }
                                )
                                HorizontalDivider(thickness = 0.5.dp)
                            }
                        }
                    }
                    
                    // 底部空间
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
    
    // 分享对话框
    ShareDialog(
        isVisible = showShareDialog,
        title = "分享这篇回答",
        onDismiss = { showShareDialog = false },
        onShareClick = { target ->
            // TODO: Handle share based on target
            showShareDialog = false
        }
    )
}

/**
 * 作者区域
 */
@Composable
private fun AuthorSection(
    authorName: String,
    authorAvatar: String,
    authorHeadline: String,
    isFollowing: Boolean,
    onClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = authorAvatar,
            contentDescription = "Author Avatar",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = authorName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            
            if (authorHeadline.isNotEmpty()) {
                Text(
                    text = authorHeadline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        
        if (isFollowing) {
            OutlinedButton(
                onClick = onFollowClick,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(text = "已关注")
            }
        } else {
            Button(
                onClick = onFollowClick,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZhihuBlue
                )
            ) {
                Text(text = "关注")
            }
        }
    }
}

/**
 * 底部操作栏
 */
@Composable
private fun AnswerDetailBottomBar(
    answer: com.example.zhihu.data.local.entity.AnswerEntity?,
    commentInput: String,
    onCommentInputChange: (String) -> Unit,
    onVoteClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSendComment: () -> Unit
) {
    Surface(
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 评论输入框
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (commentInput.isEmpty()) {
                    Text(
                        text = "写评论...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                BasicTextField(
                    value = commentInput,
                    onValueChange = onCommentInputChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(ZhihuBlue)
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // 发送按钮（当有输入时显示）
            if (commentInput.isNotEmpty()) {
                IconButton(onClick = onSendComment) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = ZhihuBlue
                    )
                }
            } else {
                // 点赞按钮
                IconButton(onClick = onVoteClick) {
                    Icon(
                        imageVector = if (answer?.isVotedUp == true) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Vote",
                        tint = if (answer?.isVotedUp == true) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // 评论按钮
                IconButton(onClick = onCommentClick) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Comment",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // 收藏按钮
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (answer?.isFavorited == true) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favorite",
                        tint = if (answer?.isFavorited == true) com.example.zhihu.ui.theme.Orange else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // 分享按钮
                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
