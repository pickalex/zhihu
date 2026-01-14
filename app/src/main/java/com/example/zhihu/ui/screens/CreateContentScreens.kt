package com.example.zhihu.ui.screens

import androidx.compose.ui.platform.LocalContext
import com.example.zhihu.ui.navigation.LocalNavController

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * 提问页面
 */
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun CreateQuestionScreen() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "提问",
                onBackClick = { navController.popBackStack() },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank()) {
                                isSubmitting = true
                                android.widget.Toast.makeText(context, "问题发布成功", android.widget.Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        },
                        enabled = title.isNotBlank() && !isSubmitting
                    ) {
                        Text(
                            text = "发布",
                            color = if (title.isNotBlank()) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 标题输入
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("输入问题（以问号结尾效果更好）") },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 内容补充
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("问题补充说明（选填）") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 底部操作栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("添加话题") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                
                AssistChip(
                    onClick = { },
                    label = { Text("添加图片") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 提示文案
            Text(
                text = "发布问题后，将会推荐给擅长该问题的回答者",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

/**
 * 写回答页面
 */
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun CreateAnswerScreen() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    
    var content by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "写回答",
                onBackClick = { navController.popBackStack() },
                actions = {
                    Button(
                        onClick = {
                            if (content.isNotBlank()) {
                                isSubmitting = true
                                android.widget.Toast.makeText(context, "回答发布成功", android.widget.Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        },
                        enabled = content.isNotBlank() && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("发布")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 选择问题提示
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "点击选择要回答的问题",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 内容输入
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("写下你的回答...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 底部工具栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("添加图片") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}

/**
 * 写文章页面
 */
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun CreateArticleScreen() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "写文章",
                onBackClick = { navController.popBackStack() },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                isSubmitting = true
                                android.widget.Toast.makeText(context, "文章发布成功", android.widget.Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        },
                        enabled = title.isNotBlank() && content.isNotBlank() && !isSubmitting
                    ) {
                        Text(
                            text = "发布",
                            color = if (title.isNotBlank() && content.isNotBlank()) ZhihuBlue 
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 文章标题
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("请输入标题") },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 文章内容
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("开始你的创作...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 底部工具栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("添加封面") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                
                AssistChip(
                    onClick = { },
                    label = { Text("添加话题") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}

/**
 * 发想法页面
 */
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun CreateIdeaScreen() {
    val navController = LocalNavController.current
    val context = LocalContext.current
    
    var content by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            CommonAppBar(
                title = "发想法",
                onBackClick = { navController.popBackStack() },
                actions = {
                    Button(
                        onClick = {
                            if (content.isNotBlank()) {
                                isSubmitting = true
                                android.widget.Toast.makeText(context, "想法发布成功", android.widget.Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        },
                        enabled = content.isNotBlank() && !isSubmitting,
                        colors = ButtonDefaults.buttonColors(containerColor = ZhihuBlue),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("发布")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // 内容输入
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                placeholder = { Text("分享你此刻的想法...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    focusedBorderColor = ZhihuBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 底部工具栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("添加图片") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                
                AssistChip(
                    onClick = { },
                    label = { Text("添加话题") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }
        }
    }
}
