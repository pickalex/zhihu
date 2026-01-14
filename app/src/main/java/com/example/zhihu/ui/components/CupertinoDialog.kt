package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.zhihu.ui.theme.ZhihuBlue

/**
 * iOS 风格标准对话框组件
 * 
 * @param title 标题
 * @param content 内容
 * @param onDismissRequest 点击外部或取消时的回调
 * @param onConfirm 点击确定时的回调
 * @param dismissText 取消按钮文字
 * @param confirmText 确定按钮文字
 * @param isConfirmDestructive 确定按钮是否为破坏性操作（显示红色）
 * @param confirmColor 确定按钮颜色（默认蓝色，如果 isConfirmDestructive=true 则忽略此项）
 */
@Composable
fun IOSAlertDialog(
    title: String,
    content: String? = null,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    dismissText: String = "取消",
    confirmText: String = "确定",
    isConfirmDestructive: Boolean = false,
    confirmColor: Color = ZhihuBlue
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = false) {}, // 拦截点击
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(280.dp) // iOS 标准宽度约为 270-280dp
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface) // 适配深色/浅色模式，iOS通常是浅灰
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 标题
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                
                // 内容
                if (!content.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp
                        ),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // 横向分割线
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                
                // 按钮区域
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    // 取消按钮
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = onDismissRequest),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dismissText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Normal // iOS 取消通常是 Regular
                            ),
                            color = ZhihuBlue // iOS 默认也是蓝色
                        )
                    }
                    
                    // 竖向分割线
                    Box(
                        modifier = Modifier
                            .width(0.5.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    )
                    
                    // 确定按钮
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = onConfirm),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold // 确定通常是 Bold
                            ),
                            color = if (isConfirmDestructive) Color.Red else confirmColor
                        )
                    }
                }
            }
        }
    }
}
