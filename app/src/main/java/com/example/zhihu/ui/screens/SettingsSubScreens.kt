package com.example.zhihu.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.zhihu.R
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.theme.ZhihuBlue
import com.example.zhihu.util.LanguageManager

/** 账号设置页面 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen() {
    val navController = LocalNavController.current
    Scaffold(
            topBar = {
                CommonAppBar(title = "账号设置", onBackClick = { navController.popBackStack() })
            }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            item {
                SettingsDetailItem(
                        icon = Icons.Outlined.Phone,
                        title = "手机号",
                        subtitle = "138****8888",
                        onClick = {}
                )
            }
            item {
                SettingsDetailItem(
                        icon = Icons.Outlined.Email,
                        title = "邮箱",
                        subtitle = "未绑定",
                        onClick = {}
                )
            }
            item {
                SettingsDetailItem(icon = Icons.Outlined.Password, title = "修改密码", onClick = {})
            }
            item {
                SettingsDetailItem(icon = Icons.Outlined.Security, title = "账号安全", onClick = {})
            }
            item { SettingsDetailItem(icon = Icons.Outlined.Link, title = "第三方账号绑定", onClick = {}) }
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                        text = "注销账号",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().clickable {}.padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

/** 隐私设置页面 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen() {
    val navController = LocalNavController.current

    var allowFollow by remember { mutableStateOf(true) }
    var allowMessage by remember { mutableStateOf(true) }
    var showOnlineStatus by remember { mutableStateOf(false) }
    var showActivity by remember { mutableStateOf(true) }

    Scaffold(
            topBar = {
                CommonAppBar(title = "隐私设置", onBackClick = { navController.popBackStack() })
            }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            item { SettingsSectionHeader(title = "互动设置") }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.PersonAdd,
                        title = "允许陌生人关注我",
                        checked = allowFollow,
                        onCheckedChange = { allowFollow = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Chat,
                        title = "允许陌生人私信",
                        checked = allowMessage,
                        onCheckedChange = { allowMessage = it }
                )
            }
            item { SettingsSectionHeader(title = "个人信息展示") }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Visibility,
                        title = "显示在线状态",
                        checked = showOnlineStatus,
                        onCheckedChange = { showOnlineStatus = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Timeline,
                        title = "公开个人动态",
                        checked = showActivity,
                        onCheckedChange = { showActivity = it }
                )
            }
            item { SettingsSectionHeader(title = "其他") }
            item {
                SettingsDetailItem(
                        icon = Icons.Outlined.Block,
                        title = "黑名单管理",
                        subtitle = "0 人",
                        onClick = {}
                )
            }
            item { SettingsDetailItem(icon = Icons.Outlined.History, title = "浏览历史", onClick = {}) }
        }
    }
}

/** 通知设置页面 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen() {
    val navController = LocalNavController.current

    var pushEnabled by remember { mutableStateOf(true) }
    var likeNotify by remember { mutableStateOf(true) }
    var commentNotify by remember { mutableStateOf(true) }
    var followNotify by remember { mutableStateOf(true) }
    var systemNotify by remember { mutableStateOf(true) }
    var nightMode by remember { mutableStateOf(true) }

    Scaffold(
            topBar = {
                CommonAppBar(title = "通知设置", onBackClick = { navController.popBackStack() })
            }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            item { SettingsSectionHeader(title = "推送设置") }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Notifications,
                        title = "接收推送通知",
                        checked = pushEnabled,
                        onCheckedChange = { pushEnabled = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.NightsStay,
                        title = "夜间免打扰 (22:00-8:00)",
                        checked = nightMode,
                        onCheckedChange = { nightMode = it }
                )
            }
            item { SettingsSectionHeader(title = "通知类型") }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.ThumbUp,
                        title = "点赞通知",
                        checked = likeNotify,
                        onCheckedChange = { likeNotify = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Comment,
                        title = "评论通知",
                        checked = commentNotify,
                        onCheckedChange = { commentNotify = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.PersonAdd,
                        title = "新增关注通知",
                        checked = followNotify,
                        onCheckedChange = { followNotify = it }
                )
            }
            item {
                SettingsSwitchDetailItem(
                        icon = Icons.Outlined.Campaign,
                        title = "系统通知",
                        checked = systemNotify,
                        onCheckedChange = { systemNotify = it }
                )
            }
        }
    }
}

/** 语言设置页面 - 使用 Android 官方推荐的 Per-App Language Preferences API */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSettingsScreen(
        userPreferences: com.example.zhihu.data.datastore.UserPreferences? = null
) {
    val navController = LocalNavController.current

    // 观察当前语言状态 - 使用 collectAsState 监听 StateFlow 变化
    val currentLanguageTag by LanguageManager.currentLanguageTag.collectAsState()

    // 用户选择的语言（可能与当前语言不同，表示有未保存的修改）
    var selectedLanguage by remember(currentLanguageTag) { mutableStateOf(currentLanguageTag) }

    // 是否有修改（用户选择的语言与当前实际语言不同）
    val hasChanges = selectedLanguage != currentLanguageTag

    Scaffold(
            topBar = {
                CommonAppBar(
                        title = stringResource(R.string.language_settings_title),
                        onBackClick = { navController.popBackStack() },
                        actions = {
                            TextButton(
                                    onClick = {
                                        // 直接调用 setLanguage，StateFlow 会触发整个 App 重组
                                        // 无需 Activity recreate，UI 会无闪烁更新
                                        LanguageManager.setLanguage(selectedLanguage)
                                    },
                                    enabled = hasChanges
                            ) {
                                Text(
                                        text = stringResource(R.string.common_save),
                                        fontWeight = FontWeight.Bold,
                                        color =
                                                if (hasChanges) MaterialTheme.colorScheme.primary
                                                else
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                                .copy(alpha = 0.5f)
                                )
                            }
                        }
                )
            }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // 提示信息
            item {
                Text(
                        text = stringResource(R.string.language_change_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            // 语言列表
            items(LanguageManager.supportedLanguages.size) { index ->
                val language = LanguageManager.supportedLanguages[index]
                val isSelected = selectedLanguage == language.tag

                Row(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clickable { selectedLanguage = language.tag }
                                        .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                                text = language.displayName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color =
                                        if (isSelected) ZhihuBlue
                                        else MaterialTheme.colorScheme.onSurface
                        )
                        if (language.tag != "system") {
                            Text(
                                    text = language.englishName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (isSelected) {
                        Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = ZhihuBlue
                        )
                    }
                }
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

/** 关于知乎页面 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen() {
    val navController = LocalNavController.current
    Scaffold(
            topBar = {
                CommonAppBar(title = "关于知乎", onBackClick = { navController.popBackStack() })
            }
    ) { paddingValues ->
        Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo
            Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ZhihuBlue,
                    modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                            text = "知",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                    text = "知乎",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                    text = "版本 1.0.0 (Build 100)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 链接列表
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column {
                    AboutLinkItem(title = "官方网站", onClick = {})
                    HorizontalDivider(thickness = 0.5.dp)
                    AboutLinkItem(title = "用户协议", onClick = {})
                    HorizontalDivider(thickness = 0.5.dp)
                    AboutLinkItem(title = "隐私政策", onClick = {})
                    HorizontalDivider(thickness = 0.5.dp)
                    AboutLinkItem(title = "开源许可", onClick = {})
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                    text = "© 2024 知乎",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                    text = "有问题，就会有答案",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutLinkItem(title: String, onClick: () -> Unit) {
    Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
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
}

// 通用组件
@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun SettingsDetailItem(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        onClick: () -> Unit
) {
    Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
        )
    }
    HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(start = 56.dp))
}

@Composable
private fun SettingsSwitchDetailItem(
        icon: ImageVector,
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
) {
    Row(
            modifier =
                    Modifier.fillMaxWidth()
                            .clickable { onCheckedChange(!checked) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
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

        Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors =
                        SwitchDefaults.colors(
                                checkedThumbColor = ZhihuBlue,
                                checkedTrackColor = ZhihuBlue.copy(alpha = 0.5f)
                        )
        )
    }
    HorizontalDivider(thickness = 0.5.dp, modifier = Modifier.padding(start = 56.dp))
}

private fun android.content.Context.findActivity(): android.app.Activity? {
    var context = this
    while (context is android.content.ContextWrapper) {
        if (context is android.app.Activity) return context
        context = context.baseContext
    }
    return null
}
