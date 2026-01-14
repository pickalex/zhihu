package com.example.zhihu.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes
import com.example.zhihu.ui.theme.ZhihuBlue
import com.example.zhihu.ui.viewmodel.ProfileViewModel
import com.example.zhihu.util.LanguageManager

/** 设置屏幕 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    // 直接监听 LanguageManager 的语言状态，确保语言切换后立即更新
    val currentLanguageTag by LanguageManager.currentLanguageTag.collectAsState()

    Scaffold(
            topBar = {
                // CommonAppBar 会自动根据导航栈判断是否显示返回按钮
                CommonAppBar(title = "设置")
            }
    ) { paddingValues ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(paddingValues)
                                .verticalScroll(rememberScrollState())
        ) {
            // 账号与安全
            SettingsSection(title = "账号与安全") {
                SettingsItem(
                        icon = Icons.Outlined.Person,
                        title = "账号设置",
                        onClick = { navController.navigate(Routes.ACCOUNT_SETTINGS) }
                )
                SettingsItem(
                        icon = Icons.Outlined.Lock,
                        title = "隐私设置",
                        onClick = { navController.navigate(Routes.PRIVACY_SETTINGS) }
                )
                SettingsItem(
                        icon = Icons.Outlined.Notifications,
                        title = "通知设置",
                        onClick = { navController.navigate(Routes.NOTIFICATION_SETTINGS) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 通用设置
            SettingsSection(title = "通用") {
                SettingsSwitchItem(
                        icon = Icons.Outlined.DarkMode,
                        title = "深色模式",
                        checked = uiState.isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode() }
                )
                SettingsItem(
                        icon = Icons.Outlined.Language,
                        title = "语言",
                        subtitle =
                                LanguageManager.getCurrentLanguageDisplayName(currentLanguageTag),
                        onClick = { navController.navigate(Routes.LANGUAGE_SETTINGS) }
                )
                SettingsItem(
                        icon = Icons.Outlined.CleaningServices,
                        title = "清除缓存",
                        subtitle = "12.5 MB",
                        onClick = {
                            // Toast or Dialog
                            android.widget.Toast.makeText(
                                            context,
                                            "缓存已清除",
                                            android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                        }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 关于
            SettingsSection(title = "关于") {
                SettingsItem(
                        icon = Icons.Outlined.Info,
                        title = "关于知乎",
                        onClick = { navController.navigate(Routes.ABOUT) }
                )
                SettingsItem(
                        icon = Icons.Outlined.Star,
                        title = "给我们评分",
                        onClick = {
                            android.widget.Toast.makeText(
                                            context,
                                            "感谢您的支持！",
                                            android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                        }
                )
                SettingsItem(
                        icon = Icons.Outlined.SystemUpdate,
                        title = "检查更新",
                        onClick = {
                            android.widget.Toast.makeText(
                                            context,
                                            "当前已是最新版本",
                                            android.widget.Toast.LENGTH_SHORT
                                    )
                                    .show()
                        }
                )
                SettingsItem(
                        icon = Icons.Outlined.Policy,
                        title = "用户协议与隐私政策",
                        onClick = { navController.navigate(Routes.PRIVACY_POLICY) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Toast 测试
            SettingsSection(title = "Toast 测试") {
                SettingsItem(
                        icon = Icons.Default.ViewAgenda,
                        title = "Stack 模式 (堆叠)",
                        subtitle = "点击多次测试堆叠",
                        onClick = {
                            com.example.zhihu.ui.components.ToastManager.setMode(
                                    com.example.zhihu.ui.components.ToastDisplayMode.STACK
                            )
                            com.example.zhihu.ui.components.ToastManager.success(
                                    "Stack 消息 #${System.currentTimeMillis() % 1000}"
                            )
                        }
                )
                SettingsItem(
                        icon = Icons.Default.SwapVert,
                        title = "Replace 模式 (覆盖)",
                        subtitle = "点击多次测试覆盖效果",
                        onClick = {
                            com.example.zhihu.ui.components.ToastManager.setMode(
                                    com.example.zhihu.ui.components.ToastDisplayMode.REPLACE
                            )
                            val messages =
                                    listOf(
                                            "短消息 #${(Math.random() * 100).toInt()}",
                                            "这是一条中等长度的测试消息，用来测试 Replace 模式 #${(Math.random() * 100).toInt()}",
                                            "这是一条比较长的测试消息，用来验证 Toast 组件在显示多行文本时的表现效果 #${(Math.random() * 100).toInt()}",
                                            "Replace 模式测试：当新消息出现时，旧消息会立即被替换。这是一个三行的长文本消息示例 #${(Math.random() * 100).toInt()}"
                                    )
                            com.example.zhihu.ui.components.ToastManager.centerError(
                                    messages.random()
                            )
                        }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 退出登录按钮
            Button(
                    onClick = {
                        viewModel.logout()
                        navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                            )
            ) { Text(text = "退出登录") }

            // 版本号
            Text(
                    text = "版本 1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp)
            )
        }
    }
}

/** 设置分区 */
@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Surface(color = MaterialTheme.colorScheme.surface) { Column { content() } }
    }
}

/** 设置项 */
@Composable
private fun SettingsItem(
        icon: ImageVector,
        title: String,
        subtitle: String? = null,
        onClick: () -> Unit
) {
    Row(
            modifier =
                    Modifier.fillMaxWidth()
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
}

/** 开关设置项 */
@Composable
private fun SettingsSwitchItem(
        icon: ImageVector,
        title: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
) {
    Row(
            modifier =
                    Modifier.fillMaxWidth()
                            .clickable { onCheckedChange(!checked) }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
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
}
