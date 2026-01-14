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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.components.EmptyState
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * 关注者列表页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun FollowersListScreen() {
    val navController = LocalNavController.current
    val followers = remember {
        listOf(
            UserListItem("1", "张三", "前端开发工程师", "https://picsum.photos/seed/user1/200", true),
            UserListItem("2", "李四", "产品经理 | 知乎优秀答主", "https://picsum.photos/seed/user2/200", false),
            UserListItem("3", "王五", "自由职业者", "https://picsum.photos/seed/user3/200", true),
            UserListItem("4", "赵六", "UI设计师", "https://picsum.photos/seed/user4/200", false),
            UserListItem("5", "钱七", "大学生", "https://picsum.photos/seed/user5/200", false)
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "关注者",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (followers.isEmpty()) {
            EmptyState(
                title = "暂无关注者",
                description = "分享优质内容获得更多关注",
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
                items(followers) { user ->
                    UserListItemRow(
                        user = user,
                        onUserClick = { navController.navigate(Routes.userProfile(user.id)) },
                        onMessageClick = { navController.navigate(Routes.privateMessage(user.id)) },
                        onFollowClick = { }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

/**
 * 关注列表页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun FollowingListScreen() {
    val navController = LocalNavController.current
    val following = remember {
        listOf(
            UserListItem("1", "知乎官方", "知乎官方账号", "https://picsum.photos/seed/zhihu/200", true),
            UserListItem("2", "技术大牛", "10年技术经验分享", "https://picsum.photos/seed/tech/200", true),
            UserListItem("3", "读书笔记", "每天分享一本好书", "https://picsum.photos/seed/book/200", true),
            UserListItem("4", "职场达人", "职场成长攻略", "https://picsum.photos/seed/work/200", true)
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "关注了",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (following.isEmpty()) {
            EmptyState(
                title = "暂未关注任何人",
                description = "去发现有趣的创作者吧",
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
                items(following) { user ->
                    UserListItemRow(
                        user = user,
                        onUserClick = { navController.navigate(Routes.userProfile(user.id)) },
                        onMessageClick = { navController.navigate(Routes.privateMessage(user.id)) },
                        onFollowClick = { },
                        isFollowing = true
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class UserListItem(
    val id: String,
    val name: String,
    val headline: String,
    val avatarUrl: String,
    val isFollowingMe: Boolean
)

@Composable
private fun UserListItemRow(
    user: UserListItem,
    onUserClick: () -> Unit,
    onMessageClick: () -> Unit,
    onFollowClick: () -> Unit,
    isFollowing: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onUserClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 头像
        AsyncImage(
            model = user.avatarUrl,
            contentDescription = "Avatar",
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // 用户信息
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (user.isFollowingMe && !isFollowing) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = ZhihuBlue.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "互相关注",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZhihuBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = user.headline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        // 私信按钮
        IconButton(onClick = onMessageClick) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = "私信",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // 关注按钮
        if (isFollowing) {
            OutlinedButton(
                onClick = onFollowClick,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("已关注", style = MaterialTheme.typography.labelMedium)
            }
        } else {
            Button(
                onClick = onFollowClick,
                colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("关注", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/**
 * 私信页面
 */
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun PrivateMessageScreen(
    userId: String?
) {
    val navController = LocalNavController.current
    var messageText by remember { mutableStateOf("") }
    
    // 模拟消息列表
    val messages = remember {
        mutableStateListOf(
            MessageItem("1", "你好！很高兴认识你", false, "10:30"),
            MessageItem("2", "你好！我也很高兴认识你，请问有什么可以帮助你的吗？", true, "10:32"),
            MessageItem("3", "我想请教一下关于Android开发的问题", false, "10:35"),
            MessageItem("4", "当然可以，请说", true, "10:36")
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "私信",
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("输入消息...") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        maxLines = 4
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                messages.add(
                                    MessageItem(
                                        id = (messages.size + 1).toString(),
                                        content = messageText,
                                        isSentByMe = true,
                                        time = "刚刚"
                                    )
                                )
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ZhihuBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "发送",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            reverseLayout = false
        ) {
            items(messages) { message ->
                MessageBubble(message = message)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

private data class MessageItem(
    val id: String,
    val content: String,
    val isSentByMe: Boolean,
    val time: String
)

@Composable
private fun MessageBubble(message: MessageItem) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isSentByMe) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isSentByMe) 16.dp else 4.dp,
                bottomEnd = if (message.isSentByMe) 4.dp else 16.dp
            ),
            color = if (message.isSentByMe) ZhihuBlue else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (message.isSentByMe) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .widthIn(max = 280.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = message.time,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 消息列表页面（私信列表）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun MessageListScreen() {
    val navController = LocalNavController.current
    val conversations = remember {
        listOf(
            ConversationItem("1", "张三", "你好，请问有空吗？", "10:30", "https://picsum.photos/seed/c1/200", 2),
            ConversationItem("2", "李四", "好的，收到", "昨天", "https://picsum.photos/seed/c2/200", 0),
            ConversationItem("3", "知乎小助手", "您的问题已被收录到热榜", "2天前", "https://picsum.photos/seed/c3/200", 1)
        )
    }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "私信",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (conversations.isEmpty()) {
            EmptyState(
                title = "暂无私信",
                description = "和感兴趣的人开始对话吧",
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
                items(conversations) { conversation ->
                    ConversationListItem(
                        conversation = conversation,
                        onClick = { navController.navigate(Routes.privateMessage(conversation.id)) }
                    )
                    HorizontalDivider(thickness = 0.5.dp)
                }
            }
        }
    }
}

private data class ConversationItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val avatarUrl: String,
    val unreadCount: Int
)

@Composable
private fun ConversationListItem(
    conversation: ConversationItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            AsyncImage(
                model = conversation.avatarUrl,
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            if (conversation.unreadCount > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = if (conversation.unreadCount > 99) "99+" else conversation.unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = conversation.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = conversation.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = conversation.lastMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
