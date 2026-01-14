package com.example.zhihu.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.zhihu.ui.navigation.LocalNavController

/**
 * 通用 AppBar 组件
 * iOS 风格：标题居中，左侧简洁返回箭头

 * @param title 标题
 * @param onBackClick 返回按钮点击回调（null = 使用默认 navigateUp）
 * @param showBackButton 是否强制控制返回按钮显示（null = 自动判断）
 * @param actions 自定义 actions（优先级高于 menuItems）
 * @param menuItems 菜单项列表（1个时直接显示，多个时显示 "..." 弹出菜单）
 * @param scrollBehavior 滚动行为
 * @param containerColor 背景颜色
 * @param contentColor 内容颜色
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonAppBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    showBackButton: Boolean? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    menuItems: List<PopupMenuItem>? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val navController = LocalNavController.current
    
    CenterAlignedTopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            BackButton {
                onBackClick?.invoke() ?: navController.navigateUp()
            }
        },
        actions = {
            when {
                // 优先使用自定义 actions
                actions != null -> actions()
                
                // 使用 menuItems
                menuItems != null && menuItems.isNotEmpty() -> {
                    if (menuItems.size == 1) {
                        // 只有一个菜单项，直接显示为按钮
                        val item = menuItems.first()
                        if (item.icon != null) {
                            IconButton(
                                onClick = item.onClick,
                                enabled = item.enabled
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = if (item.enabled) contentColor 
                                           else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            TextButton(
                                onClick = item.onClick,
                                enabled = item.enabled
                            ) {
                                Text(
                                    text = item.title,
                                    fontWeight = FontWeight.Medium,
                                    color = if (item.enabled) contentColor 
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // 多个菜单项，显示 "..." 弹出菜单
                        PopupMenuButton(
                            items = menuItems,
                            arrowPosition = ArrowPosition.TopEnd,
                            showOverlay = true  // 显示蒙层突出菜单
                        ) {
                            // 使用 Box + padding 替代 IconButton，避免点击事件被消费
                            Box(
                                modifier = Modifier
                                    .size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "更多",
                                    tint = contentColor
                                )
                            }
                        }
                    }
                }
            }
        },
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = containerColor,
            titleContentColor = contentColor,
            navigationIconContentColor = contentColor,
            actionIconContentColor = contentColor
        )
    )
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    val navController = LocalNavController.current
    if (navController.previousBackStackEntry != null) {
        IconButton(onClick = onClick) {
            Icon(
                Icons.Filled.ArrowBackIosNew,
                contentDescription = "返回"
            )
        }
    }
}
