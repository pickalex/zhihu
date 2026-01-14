package com.example.zhihu.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.zhihu.ui.theme.ZhihuBlue
import java.util.Calendar
import kotlin.math.abs

/** Cupertino 风格底部选择器（类似 Flutter CupertinoPicker） 使用 Dialog 实现，禁用外部点击关闭 */
@Composable
fun CupertinoPickerBottomSheet(
        isVisible: Boolean,
        title: String,
        items: List<String>,
        selectedItem: String,
        onDismiss: () -> Unit,
        onConfirm: (String) -> Unit,
        dismissOnClickOutside: Boolean = true
) {
    if (isVisible) {
        // 找到初始选中项的索引
        val initialIndex = items.indexOf(selectedItem).coerceAtLeast(0)
        var currentSelectedIndex by remember { mutableIntStateOf(initialIndex) }

        Dialog(
                onDismissRequest = { /* 禁用点击外部关闭 */},
                properties =
                        DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                                usePlatformDefaultWidth = false
                        )
        ) {
            val window =
                    (androidx.compose.ui.platform.LocalView.current.parent as?
                                    androidx.compose.ui.window.DialogWindowProvider)
                            ?.window
            SideEffect { window?.setDimAmount(0f) }

            Box(
                    modifier =
                            Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .clickable(
                                            indication = null,
                                            interactionSource =
                                                    remember { MutableInteractionSource() }
                                    ) { if (dismissOnClickOutside) onDismiss() },
                    contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable(
                                                indication = null,
                                                interactionSource =
                                                        remember { MutableInteractionSource() }
                                        ) { /* 阻止点击穿透 */}
                ) {
                    // 标题栏
                    PickerHeader(
                            title = title,
                            onCancel = onDismiss,
                            onConfirm = {
                                onConfirm(items.getOrElse(currentSelectedIndex) { selectedItem })
                            }
                    )

                    HorizontalDivider(thickness = 0.5.dp)

                    // 滚轮选择器
                    Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) {
                        WheelPicker(
                                items = items,
                                initialIndex = initialIndex,
                                onSelectedIndexChange = { currentSelectedIndex = it },
                                modifier = Modifier.fillMaxSize()
                        )
                    }

                    // 底部安全区域
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

/**
 * Cupertino 风格日期选择器 使用 Dialog 实现，禁用外部点击关闭
 *
 * @param isVisible 是否显示
 * @param title 标题
 * @param initialDate 初始日期时间（毫秒）
 * @param showTime 是否显示时间选择（时、分、秒）
 * @param onDismiss 关闭回调
 * @param onConfirm 确认回调（返回毫秒时间戳）
 */
@Composable
fun CupertinoDatePickerBottomSheet(
        isVisible: Boolean,
        title: String = "选择日期",
        initialDate: Long? = null,
        showTime: Boolean = false,
        onDismiss: () -> Unit,
        onConfirm: (Long) -> Unit,
        dismissOnClickOutside: Boolean = true
) {
    if (isVisible) {
        // 当前选中的 Calendar
        val calendar =
                remember(initialDate) {
                    Calendar.getInstance().apply {
                        timeInMillis = initialDate ?: System.currentTimeMillis()
                    }
                }

        // 日期状态变量
        var year by remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
        var month by remember { mutableIntStateOf(calendar.get(Calendar.MONTH) + 1) } // 1-12
        var day by remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

        // 时间状态变量
        var hour by remember { mutableIntStateOf(calendar.get(Calendar.HOUR_OF_DAY)) }
        var minute by remember { mutableIntStateOf(calendar.get(Calendar.MINUTE)) }
        var second by remember { mutableIntStateOf(calendar.get(Calendar.SECOND)) }

        // 日期数据源
        val years = (1900..2100).map { it.toString() }
        val months = (1..12).map { it.toString() + "月" }

        // 动态计算天数
        val daysInMonth =
                remember(year, month) {
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.YEAR, year)
                    cal.set(Calendar.MONTH, month - 1)
                    cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                }
        val days = remember(daysInMonth) { (1..daysInMonth).map { it.toString() + "日" } }

        // 时间数据源
        val hours = (0..23).map { String.format("%02d", it) }
        val minutes = (0..59).map { String.format("%02d", it) }
        val seconds = (0..59).map { String.format("%02d", it) }

        // 修正 day (如果切换月份后 day 超过当前月最大天数)
        LaunchedEffect(daysInMonth) {
            if (day > daysInMonth) {
                day = daysInMonth
            }
        }

        Dialog(
                onDismissRequest = { /* 禁用点击外部关闭 */},
                properties =
                        DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                                usePlatformDefaultWidth = false
                        )
        ) {
            val window =
                    (androidx.compose.ui.platform.LocalView.current.parent as?
                                    androidx.compose.ui.window.DialogWindowProvider)
                            ?.window
            SideEffect { window?.setDimAmount(0f) }

            Box(
                    modifier =
                            Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .clickable(
                                            indication = null,
                                            interactionSource =
                                                    remember { MutableInteractionSource() }
                                    ) { if (dismissOnClickOutside) onDismiss() },
                    contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable(
                                                indication = null,
                                                interactionSource =
                                                        remember { MutableInteractionSource() }
                                        ) { /* 阻止点击穿透 */}
                ) {
                    PickerHeader(
                            title = title,
                            onCancel = onDismiss,
                            onConfirm = {
                                val resultCal = Calendar.getInstance()
                                resultCal.set(year, month - 1, day, hour, minute, second)
                                resultCal.set(Calendar.MILLISECOND, 0)
                                onConfirm(resultCal.timeInMillis)
                            }
                    )

                    HorizontalDivider(thickness = 0.5.dp)

                    // 日期选择器
                    Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) {
                        // 贯通背景
                        Box(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(44.dp)
                                                .padding(horizontal = 16.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                alpha = 0.08f
                                                        )
                                                )
                        )

                        Row(modifier = Modifier.fillMaxSize()) {
                            // 年
                            WheelPicker(
                                    items = years,
                                    initialIndex = years.indexOf(year.toString()).coerceAtLeast(0),
                                    onSelectedIndexChange = { idx -> year = years[idx].toInt() },
                                    modifier = Modifier.weight(1f),
                                    showBackground = false
                            )
                            // 月
                            WheelPicker(
                                    items = months,
                                    initialIndex = month - 1,
                                    onSelectedIndexChange = { idx -> month = idx + 1 },
                                    modifier = Modifier.weight(1f),
                                    showBackground = false
                            )
                            // 日
                            key(daysInMonth) {
                                WheelPicker(
                                        items = days,
                                        initialIndex = (day - 1).coerceAtMost(days.size - 1),
                                        onSelectedIndexChange = { idx -> day = idx + 1 },
                                        modifier = Modifier.weight(1f),
                                        showBackground = false
                                )
                            }
                        }
                    }

                    // 时间选择器（如果启用）
                    if (showTime) {
                        HorizontalDivider(
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxWidth().height(180.dp)
                        ) {
                            // 贯通背景
                            Box(
                                    modifier =
                                            Modifier.fillMaxWidth()
                                                    .height(44.dp)
                                                    .padding(horizontal = 16.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                            MaterialTheme.colorScheme.onSurface
                                                                    .copy(alpha = 0.08f)
                                                    )
                            )

                            Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 时
                                WheelPicker(
                                        items = hours,
                                        initialIndex = hour,
                                        onSelectedIndexChange = { idx -> hour = idx },
                                        modifier = Modifier.weight(1f),
                                        showBackground = false
                                )
                                Text(
                                        text = ":",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                )
                                // 分
                                WheelPicker(
                                        items = minutes,
                                        initialIndex = minute,
                                        onSelectedIndexChange = { idx -> minute = idx },
                                        modifier = Modifier.weight(1f),
                                        showBackground = false
                                )
                                Text(
                                        text = ":",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                )
                                // 秒
                                WheelPicker(
                                        items = seconds,
                                        initialIndex = second,
                                        onSelectedIndexChange = { idx -> second = idx },
                                        modifier = Modifier.weight(1f),
                                        showBackground = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

/**
 * Cupertino 风格日期范围选择器 使用 Dialog 实现，禁用外部点击关闭
 *
 * 逻辑约束：
 * - 选择开始时间时，如果比结束时间大，则结束时间自动更新为开始时间
 * - 选择结束时间时，如果比开始时间小，picker会动画滚动回开始日期
 */
@Composable
fun CupertinoDateRangePickerBottomSheet(
        isVisible: Boolean,
        startDate: Long?,
        endDate: Long?,
        onDismiss: () -> Unit,
        onConfirm: (Long, Long) -> Unit,
        dismissOnClickOutside: Boolean = true
) {
    if (isVisible) {
        // 临时状态
        var startTs by remember { mutableStateOf(startDate ?: System.currentTimeMillis()) }
        var endTs by remember { mutableStateOf(endDate ?: System.currentTimeMillis()) }

        // 当前激活的 tab (0: Start, 1: End)
        var activeTab by remember { mutableIntStateOf(0) }

        // 确保初始时 endTs >= startTs
        LaunchedEffect(Unit) {
            if (endTs < startTs) {
                endTs = startTs
            }
        }

        Dialog(
                onDismissRequest = { /* 禁用点击外部关闭 */},
                properties =
                        DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                                usePlatformDefaultWidth = false
                        )
        ) {
            val window =
                    (androidx.compose.ui.platform.LocalView.current.parent as?
                                    androidx.compose.ui.window.DialogWindowProvider)
                            ?.window
            SideEffect { window?.setDimAmount(0f) }

            Box(
                    modifier =
                            Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .clickable(
                                            indication = null,
                                            interactionSource =
                                                    remember { MutableInteractionSource() }
                                    ) { if (dismissOnClickOutside) onDismiss() },
                    contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable(
                                                indication = null,
                                                interactionSource =
                                                        remember { MutableInteractionSource() }
                                        ) { /* 阻止点击穿透 */}
                ) {
                    PickerHeader(
                            title = "选择时间范围",
                            onCancel = onDismiss,
                            onConfirm = {
                                // 确保 start <= end
                                val finalStart = minOf(startTs, endTs)
                                val finalEnd = maxOf(startTs, endTs)
                                onConfirm(finalStart, finalEnd)
                            }
                    )

                    HorizontalDivider(thickness = 0.5.dp)

                    // Tabs
                    Row(modifier = Modifier.fillMaxWidth()) {
                        DateRangeTab(
                                label = "开始时间",
                                dateMillis = startTs,
                                isActive = activeTab == 0,
                                onClick = { activeTab = 0 },
                                modifier = Modifier.weight(1f)
                        )
                        Box(
                                modifier =
                                        Modifier.width(0.5.dp)
                                                .height(40.dp)
                                                .background(
                                                        MaterialTheme.colorScheme.outlineVariant
                                                )
                                                .align(Alignment.CenterVertically)
                        )
                        DateRangeTab(
                                label = "结束时间",
                                dateMillis = endTs,
                                isActive = activeTab == 1,
                                onClick = { activeTab = 1 },
                                modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp)

                    // Date Picker Body
                    // 使用 key(activeTab) 强制在这个 tab 下重新渲染 picker
                    key(activeTab) {
                        WheelDatePickerBodyWithMinDate(
                                initialDate = if (activeTab == 0) startTs else endTs,
                                minDate = if (activeTab == 1) startTs else null, // 只给结束时间设置最小日期
                                onDateChange = { newTs ->
                                    if (activeTab == 0) {
                                        startTs = newTs
                                        // 如果开始时间大于结束时间，自动更新结束时间
                                        if (newTs > endTs) {
                                            endTs = newTs
                                        }
                                    } else {
                                        // 结束时间由组件内部处理约束
                                        endTs = newTs
                                    }
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun DateRangeTab(
        label: String,
        dateMillis: Long,
        isActive: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    Column(
            modifier = modifier.clickable(onClick = onClick).padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) ZhihuBlue else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
                text = "$year/$month/$day",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) ZhihuBlue else MaterialTheme.colorScheme.onSurface
        )
    }
}

/** 带最小日期约束的日期选择器主体 当选择的日期小于最小日期时，会在滚动结束后动画滚动回最小日期 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelDatePickerBodyWithMinDate(
        initialDate: Long,
        minDate: Long? = null,
        onDateChange: (Long) -> Unit
) {
    val calendar =
            remember(initialDate) { Calendar.getInstance().apply { timeInMillis = initialDate } }

    var year by remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
    var month by remember { mutableIntStateOf(calendar.get(Calendar.MONTH) + 1) }
    var day by remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

    // 计算最小日期的年月日
    val minCalendar =
            remember(minDate) {
                minDate?.let { Calendar.getInstance().apply { timeInMillis = it } }
            }
    val minYear = minCalendar?.get(Calendar.YEAR) ?: 1900
    val minMonth = (minCalendar?.get(Calendar.MONTH) ?: 0) + 1
    val minDay = minCalendar?.get(Calendar.DAY_OF_MONTH) ?: 1

    val years = (1900..2100).map { it.toString() }
    val months = (1..12).map { it.toString() + "月" }

    val daysInMonth =
            remember(year, month) {
                val cal = Calendar.getInstance()
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month - 1)
                cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            }
    val days = remember(daysInMonth) { (1..daysInMonth).map { it.toString() + "日" } }

    // LazyListState 用于控制动画滚动
    val yearListState =
            rememberLazyListState(
                    initialFirstVisibleItemIndex = years.indexOf(year.toString()).coerceAtLeast(0)
            )
    val monthListState = rememberLazyListState(initialFirstVisibleItemIndex = month - 1)
    val dayListState =
            rememberLazyListState(
                    initialFirstVisibleItemIndex = (day - 1).coerceAtMost(days.size - 1)
            )

    // 用于追踪是否正在自动修正（防止循环）
    var isAutoCorrepting by remember { mutableStateOf(false) }

    // 监听任意一个 picker 的滚动停止事件
    LaunchedEffect(yearListState, monthListState, dayListState, minDate) {
        if (minDate == null) return@LaunchedEffect

        // 监听滚动状态变化
        snapshotFlow {
            Triple(
                    yearListState.isScrollInProgress,
                    monthListState.isScrollInProgress,
                    dayListState.isScrollInProgress
            )
        }
                .collect { (yearScrolling, monthScrolling, dayScrolling) ->
                    // 当所有 picker 都停止滚动，且不是正在自动修正中
                    if (!yearScrolling && !monthScrolling && !dayScrolling && !isAutoCorrepting) {
                        // 延迟一小段时间确保状态已更新
                        kotlinx.coroutines.delay(50)

                        // 检查当前日期是否小于最小日期
                        val currentCal = Calendar.getInstance()
                        currentCal.set(year, month - 1, day.coerceAtMost(daysInMonth), 0, 0, 0)
                        currentCal.set(Calendar.MILLISECOND, 0)

                        if (currentCal.timeInMillis < minDate) {
                            isAutoCorrepting = true

                            // 动画滚动回最小日期
                            val targetYear = minYear
                            val targetMonth = minMonth
                            val targetDay = minDay

                            // 依次动画滚动（需要按顺序，因为月份和日期受年份影响）
                            if (year != targetYear) {
                                val targetYearIndex =
                                        years.indexOf(targetYear.toString()).coerceAtLeast(0)
                                yearListState.animateScrollToItem(targetYearIndex)
                                year = targetYear
                            }

                            if (month != targetMonth) {
                                monthListState.animateScrollToItem(targetMonth - 1)
                                month = targetMonth
                            }

                            if (day != targetDay) {
                                val newDaysInMonth =
                                        Calendar.getInstance()
                                                .apply {
                                                    set(Calendar.YEAR, targetYear)
                                                    set(Calendar.MONTH, targetMonth - 1)
                                                }
                                                .getActualMaximum(Calendar.DAY_OF_MONTH)
                                val safeTargetDay = targetDay.coerceAtMost(newDaysInMonth)
                                dayListState.animateScrollToItem(
                                        (safeTargetDay - 1).coerceAtLeast(0)
                                )
                                day = safeTargetDay
                            }

                            isAutoCorrepting = false
                        }
                    }
                }
    }

    // 当日期变化时通知外部（只有在不是自动修正时才通知，避免中间状态）
    LaunchedEffect(year, month, day, isAutoCorrepting) {
        if (!isAutoCorrepting) {
            val resultCal = Calendar.getInstance()
            val validDay = day.coerceAtMost(daysInMonth)
            resultCal.set(year, month - 1, validDay, 0, 0, 0)
            resultCal.set(Calendar.MILLISECOND, 0)

            // 如果有最小日期限制，确保返回的日期不小于最小日期
            val finalTimestamp =
                    if (minDate != null && resultCal.timeInMillis < minDate) {
                        minDate
                    } else {
                        resultCal.timeInMillis
                    }
            onDateChange(finalTimestamp)
        }
    }

    val density = LocalDensity.current
    val itemHeight = 44.dp

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(220.dp)) {
        // 贯通背景
        Box(
                modifier =
                        Modifier.fillMaxWidth()
                                .height(44.dp)
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            // 年
            WheelPickerWithState(
                    items = years,
                    listState = yearListState,
                    onSelectedIndexChange = { idx -> year = years[idx].toInt() },
                    modifier = Modifier.weight(1f),
                    showBackground = false
            )
            // 月
            WheelPickerWithState(
                    items = months,
                    listState = monthListState,
                    onSelectedIndexChange = { idx -> month = idx + 1 },
                    modifier = Modifier.weight(1f),
                    showBackground = false
            )
            // 日
            key(daysInMonth) {
                WheelPickerWithState(
                        items = days,
                        listState = dayListState,
                        onSelectedIndexChange = { idx -> day = idx + 1 },
                        modifier = Modifier.weight(1f),
                        showBackground = false
                )
            }
        }
    }
}

/** 通用 Picker Header */
@Composable
fun PickerHeader(title: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        TextButton(onClick = onCancel, modifier = Modifier.align(Alignment.CenterStart)) {
            Text(text = "取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
        )
        TextButton(onClick = onConfirm, modifier = Modifier.align(Alignment.CenterEnd)) {
            Text(text = "确定", color = ZhihuBlue, fontWeight = FontWeight.Bold)
        }
    }
}

/** 滚轮选择器核心组件 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
        items: List<String>,
        initialIndex: Int,
        onSelectedIndexChange: (Int) -> Unit,
        modifier: Modifier = Modifier,
        visibleItemCount: Int = 5,
        showBackground: Boolean = true,
        minFontSize: TextUnit = 10.sp // 最小字号
) {
    val itemHeight = 44.dp
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    WheelPickerWithState(
            items = items,
            listState = listState,
            onSelectedIndexChange = onSelectedIndexChange,
            modifier = modifier,
            visibleItemCount = visibleItemCount,
            showBackground = showBackground,
            minFontSize = minFontSize
    )
}

/** 滚轮选择器核心组件（使用外部 LazyListState） */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPickerWithState(
        items: List<String>,
        listState: LazyListState,
        onSelectedIndexChange: (Int) -> Unit,
        modifier: Modifier = Modifier,
        visibleItemCount: Int = 5,
        showBackground: Boolean = true,
        minFontSize: TextUnit = 10.sp // 最小字号
) {
    val itemHeight = 44.dp
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    // 当 items 改变时，检查索引是否越界，重置为 0
    LaunchedEffect(items) {
        if (items.isNotEmpty()) {
            // 如果当前位置已经超出新列表范围，重置回 0
            if (listState.firstVisibleItemIndex >= items.size) {
                listState.scrollToItem(0)
            }
        }
    }

    val density = LocalDensity.current

    // 计算中间选中项
    val centerItemIndex by remember {
        derivedStateOf {
            val firstVisible = listState.firstVisibleItemIndex
            val firstVisibleOffset = listState.firstVisibleItemScrollOffset

            // 将 dp 转换为 px
            val itemHeightPx = with(density) { itemHeight.toPx() }

            if (firstVisibleOffset > itemHeightPx / 2) {
                firstVisible + 1
            } else {
                firstVisible
            }
        }
    }

    // 监听选中项变化
    LaunchedEffect(centerItemIndex, items) {
        if (items.isNotEmpty()) {
            onSelectedIndexChange(centerItemIndex.coerceIn(0, items.size - 1))
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // 选中项高亮背景 (如果开启)
        if (showBackground) {
            Box(
                    modifier =
                            Modifier.fillMaxWidth()
                                    .height(itemHeight)
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                    )
            )
        }

        // 滚动列表
        LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding =
                        PaddingValues(vertical = itemHeight * ((visibleItemCount - 1) / 2)),
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(items) { index, item ->
                val distanceFromCenter = abs(index - centerItemIndex)
                val alpha by animateFloatAsState(
                        targetValue =
                                when (distanceFromCenter) {
                                    0 -> 1f
                                    1 -> 0.6f
                                    2 -> 0.3f
                                    else -> 0.15f
                                },
                        label = "alpha"
                )
                val scale by animateFloatAsState(
                        targetValue =
                                when (distanceFromCenter) {
                                    0 -> 1f
                                    1 -> 0.9f
                                    else -> 0.85f
                                },
                        label = "scale"
                )

                // 计算当前项的基础字号（根据缩放比例）
                val baseFontSize = (18 * scale).sp

                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .height(itemHeight)
                                        .padding(horizontal = 20.dp), // 添加水平内边距
                        contentAlignment = Alignment.Center
                ) {
                    AutoSizeText(
                            text = item,
                            style =
                                    MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = baseFontSize
                                    ),
                            fontWeight =
                                    if (distanceFromCenter == 0) FontWeight.Medium
                                    else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            color =
                                    if (distanceFromCenter == 0) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.alpha(alpha).fillMaxWidth(),
                            maxFontSize = baseFontSize,
                            minFontSize = minFontSize
                    )
                }
            }
        }
    }
}

/**
 * 自适应字体大小的 Text 组件 类似 Flutter 的 AutoSizeText
 *
 * 使用 rememberTextMeasurer 在渲染前计算好正确的字号， 避免用户看到文字逐步缩小的过程。
 *
 * @param text 显示的文本
 * @param maxFontSize 最大字号（初始字号）
 * @param minFontSize 最小字号（缩小到此为止）
 * @param stepGranularity 每次缩小的步长
 */
@Composable
fun AutoSizeText(
        text: String,
        modifier: Modifier = Modifier,
        style: TextStyle = TextStyle.Default,
        color: Color = Color.Unspecified,
        fontWeight: FontWeight? = null,
        textAlign: TextAlign? = null,
        maxFontSize: TextUnit = 18.sp,
        minFontSize: TextUnit = 10.sp,
        stepGranularity: TextUnit = 1.sp,
        maxLines: Int = 1
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    // 使用 BoxWithConstraints 获取可用宽度
    BoxWithConstraints(modifier = modifier) {
        // 将约束转换为像素
        val availableWidthPx = with(density) { maxWidth.toPx() }

        // 计算合适的字号（预先计算，不在渲染中）
        val calculatedFontSize =
                remember(text, maxFontSize, minFontSize, availableWidthPx, style) {
                    var testFontSize = maxFontSize

                    // 如果文字为空，直接使用最大字号
                    if (text.isEmpty()) {
                        return@remember maxFontSize
                    }

                    // 逐步缩小字号直到文字适合宽度
                    while (testFontSize > minFontSize) {
                        val textStyle = style.copy(fontSize = testFontSize)
                        val textLayoutResult =
                                textMeasurer.measure(
                                        text = text,
                                        style = textStyle,
                                        maxLines = maxLines,
                                        softWrap = false
                                )

                        // 检查文字是否适合容器宽度
                        if (textLayoutResult.size.width <= availableWidthPx) {
                            break
                        }

                        // 缩小字号
                        val newSize = (testFontSize.value - stepGranularity.value).sp
                        testFontSize = if (newSize < minFontSize) minFontSize else newSize
                    }

                    testFontSize
                }

        // 使用计算好的字号渲染文字（一次性，无闪烁）
        Text(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = style.copy(fontSize = calculatedFontSize),
                color = color,
                fontWeight = fontWeight,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
                softWrap = false
        )
    }
}
