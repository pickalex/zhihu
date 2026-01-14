package com.example.zhihu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.zhihu.ui.theme.ZhihuBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 表单字段通用配置 */
object FormFieldDefaults {
    val iconWidth = 32.dp
    val iconSize = 20.dp
    val labelWidth = 100.dp // 固定标签区域宽度，包含图标
    val horizontalPadding = 16.dp
    val verticalPadding = 12.dp
    val spacing = 12.dp
    val minRowHeight = 48.dp // 固定行高
}

enum class FormFieldBorderType {
    Full, // 默认：包含 Label (左右 Padding)
    Half, // 一半：不包含 Label (从 Input 开始)
    None // 无分割线
}

enum class FormTextDisplayMode {
    Wrap,           // 换行展示全部
    EllipsisEnd,    // 单行，结尾省略 (默认)
    EllipsisStart   // 单行，头部省略 (...)
}

enum class FormClearButtonMode {
    Never,
    WhileEditing,
    Always
}

data class FormFieldConfig(
    val textStyle: TextStyle? = null,
    val placeholderStyle: TextStyle? = null,
    val labelStyle: TextStyle? = null,
    val pickerIconColor: Color? = null,
    val pickerIconSize: Dp? = null,
    val clearButtonMode: FormClearButtonMode = FormClearButtonMode.Always,
    val rowHeight: Dp? = null
)

val LocalFormFieldConfig = compositionLocalOf { FormFieldConfig() }

@Composable
fun ProvideFormFieldConfig(
    config: FormFieldConfig,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalFormFieldConfig provides config, content = content)
}

@Composable
fun FormDivider(
        type: FormFieldBorderType,
        color: Color = DividerDefaults.color,
        modifier: Modifier = Modifier
) {
    if (type == FormFieldBorderType.None) return

    val startPadding =
            when (type) {
                FormFieldBorderType.Full -> FormFieldDefaults.horizontalPadding
                FormFieldBorderType.Half ->
                        FormFieldDefaults.horizontalPadding +
                                FormFieldDefaults.labelWidth +
                                FormFieldDefaults.spacing
                else -> 0.dp
            }

    HorizontalDivider(
            modifier =
                    modifier.padding(
                            start = startPadding,
                            end = FormFieldDefaults.horizontalPadding
                    ),
            thickness = 0.5.dp,
            color = color
    )
}

/**
 * 通用文本输入表单字段 支持标签、图标、必填标记、最大长度、字数统计等 使用固定高度 50dp
 *
 * @param label 标签文本
 * @param value 当前值
 * @param onValueChange 值变化回调
 * @param modifier 修饰符
 * @param placeholder 占位符文本
 * @param icon 图标
 * @param isRequired 是否必填
 * @param maxLength 最大长度
 * @param showCharCount 是否显示字数统计（默认 true）
 * @param enabled 是否启用
 * @param errorMessage 错误信息（有值时显示在下方）
 */
@Composable
fun FormTextField(
        label: String,
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "",
        icon: ImageVector? = null,
        isRequired: Boolean = false,
        maxLength: Int? = null,
        showCharCount: Boolean = true,
        enabled: Boolean = true,
        errorMessage: String? = null,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        maxLines: Int = 1,
        minLines: Int = 1,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .height(effectiveRowHeight ?: 50.dp)
                                .padding(horizontal = FormFieldDefaults.horizontalPadding),
                verticalAlignment = Alignment.CenterVertically
        ) {
            // 标签区域
            FormFieldLabelSection(label = label, icon = icon, isRequired = isRequired, labelStyle = labelStyle)

            Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))

            // 输入区域
            Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty() && !isFocused) {
                    Text(
                            text = placeholder,
                            style = effectivePlaceholderStyle ?: MaterialTheme.typography.bodyMedium,
                            color = (effectivePlaceholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.5f)
                    )
                }

                val inputStyle = (effectiveTextStyle ?: MaterialTheme.typography.bodyMedium).let {
                     val defaultColor = MaterialTheme.colorScheme.onSurface
                     val color = if (it.color != Color.Unspecified) it.color else defaultColor
                     it.copy(color = color, fontWeight = it.fontWeight ?: FontWeight.Medium)
                }

                BasicTextField(
                        value = value,
                        onValueChange = {
                            if (maxLength == null || it.length <= maxLength) {
                                onValueChange(it)
                            }
                        },
                        enabled = enabled,
                        modifier =
                                Modifier.fillMaxWidth().onFocusChanged { isFocused = it.isFocused },
                        textStyle = inputStyle,
                        keyboardOptions = keyboardOptions,
                        singleLine = maxLines == 1,
                        maxLines = maxLines,
                        minLines = minLines,
                        cursorBrush = SolidColor(ZhihuBlue),
                        visualTransformation = visualTransformation
                )

                // 错误提示
                if (!errorMessage.isNullOrEmpty()) {
                    Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.error,
                            modifier =
                                    Modifier.align(Alignment.BottomEnd)
                                            .padding(bottom = 2.dp)
                    )
                }
            }

            // Clear Button
            val showClearButton = remember(value, isFocused, config.clearButtonMode) {
                when (config.clearButtonMode) {
                    FormClearButtonMode.Never -> false
                    FormClearButtonMode.WhileEditing -> isFocused
                    FormClearButtonMode.Always -> true
                }
            }
            if (value.isNotEmpty() && showClearButton) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp).clickable { onValueChange("") }
                )
            }

            // 字数统计
            if (maxLength != null && showCharCount && value.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))

                val density = LocalDensity.current
                val textMeasurer = rememberTextMeasurer()
                val labelStyle = MaterialTheme.typography.labelSmall
                
                val charCountWidth = remember(maxLength, density, labelStyle) {
                    val maxString = "$maxLength/$maxLength"
                    val widthPx = textMeasurer.measure(maxString, style = labelStyle).size.width
                    with(density) { widthPx.toDp() + 4.dp }
                }

                Box(
                    modifier = Modifier.width(charCountWidth),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                            text = "${value.length}/$maxLength",
                            style = labelStyle,
                            maxLines = 1,
                            color =
                                    if (value.length >= maxLength) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 分割线
        FormDivider(
                type = borderType,
                color =
                        if (!errorMessage.isNullOrEmpty())
                                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        else dividerColor,
                modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** 数字输入字段 支持整数、小数、最大值限制、格式校验 */
@Composable
fun FormNumberField(
        label: String,
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "请输入数字",
        icon: ImageVector? = null,
        isRequired: Boolean = false,
        isDecimal: Boolean = false, // 是否允许小数
        maxDecimalPlaces: Int = 2, // 最大小数位
        maxValue: Double? = null, // 最大值限制
        allowNegative: Boolean = false, // 是否允许负数
        errorMessage: String? = null,
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    // 内部校验逻辑
    fun validateAndChange(input: String) {
        if (input.isEmpty()) {
            onValueChange("")
            return
        }

        // 负数处理
        if (input == "-" && allowNegative) {
            onValueChange(input)
            return
        }

        // 基础格式校验 (正则)
        val integerPart = if (allowNegative) "-?(0|[1-9]\\d*)" else "(0|[1-9]\\d*)"
        val decimalPart = if (isDecimal) "(\\.\\d{0,$maxDecimalPlaces})?" else ""
        val regex = "^$integerPart$decimalPart$".toRegex()

        if (!regex.matches(input)) {
            return
        }

        // 数值范围校验
        if (maxValue != null) {
            try {
                // 处理结尾是小数点的情况，如 "10."，转 double 时是 10.0，可以校验
                val checkVal = input.toDoubleOrNull()
                if (checkVal != null && checkVal > maxValue) {
                    return // 超过最大值，拒绝
                }
            } catch (e: Exception) {
                return
            }
        }

        onValueChange(input)
    }

    FormTextField(
            label = label,
            value = value,
            onValueChange = ::validateAndChange,
            modifier = modifier,
            placeholder = placeholder,
            icon = icon,
            isRequired = isRequired,
            errorMessage = errorMessage,
            keyboardOptions =
                    KeyboardOptions(
                            keyboardType =
                                    if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
                            imeAction = ImeAction.Next
                    ),
            borderType = borderType,
            dividerColor = dividerColor,
            labelStyle = labelStyle,
            textStyle = textStyle,
            placeholderStyle = placeholderStyle,
            rowHeight = rowHeight
    )
}

/**
 * 日期选择字段
 *
 * @param label 标签
 * @param value 当前值（毫秒时间戳）
 * @param onValueChange 值变化回调
 * @param modifier 修饰符
 * @param placeholder 占位文本
 * @param icon 图标
 * @param isRequired 是否必填
 * @param showTime 是否显示时间选择（时、分、秒）
 * @param errorMessage 错误信息
 */
@Composable
fun FormDatePickerField(
        label: String,
        value: Long?,
        onValueChange: (Long?) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "yyyy/MM/dd",
        icon: ImageVector? = null,
        isRequired: Boolean = false,
        showTime: Boolean = false,
        errorMessage: String? = null,
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    CupertinoDatePickerBottomSheet(
            isVisible = showPicker,
            title = if (showTime) "选择日期和时间" else "选择日期",
            initialDate = value,
            showTime = showTime,
            onDismiss = { showPicker = false },
            onConfirm = {
                onValueChange(it)
                showPicker = false
            }
    )

    val displayValue =
            if (value != null) {
                val format = if (showTime) "yyyy/MM/dd HH:mm:ss" else "yyyy/MM/dd"
                SimpleDateFormat(format, Locale.getDefault()).format(Date(value))
            } else ""

    Row(
            modifier =
                    modifier.fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                showPicker = true
                            }
                            .let {
                                if (effectiveRowHeight != null) it.height(effectiveRowHeight)
                                else it.padding(vertical = FormFieldDefaults.verticalPadding)
                            }
                            .padding(horizontal = FormFieldDefaults.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        FormFieldLabelSection(label = label, icon = icon, isRequired = isRequired, labelStyle = labelStyle)
        Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))

        Box(modifier = Modifier.weight(1f)) {
            if (displayValue.isEmpty()) {
                Text(
                        text = if (showTime) "yyyy/MM/dd HH:mm:ss" else placeholder,
                        style = effectivePlaceholderStyle ?: MaterialTheme.typography.bodyMedium,
                        color = (effectivePlaceholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.5f)
                )
            } else {
                Text(
                        text = displayValue,
                        style = effectiveTextStyle ?: MaterialTheme.typography.bodyMedium,
                        color = effectiveTextStyle?.color ?: MaterialTheme.colorScheme.onSurface
                )
            }
        }
        val showClear = config.clearButtonMode != FormClearButtonMode.Never
        if (value != null && showClear) {
            Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp).clickable { onValueChange(null) }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = config.pickerIconColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(config.pickerIconSize ?: 20.dp)
        )
    }
    if (!errorMessage.isNullOrEmpty()) {
        Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier =
                        Modifier.padding(
                                start =
                                        FormFieldDefaults.horizontalPadding +
                                                FormFieldDefaults.labelWidth +
                                                FormFieldDefaults.spacing,
                                bottom = 4.dp
                        )
        )
    }
    FormDivider(type = borderType, color = dividerColor)
}

/** 日期范围选择字段 */
@Composable
fun FormDateRangePickerField(
        label: String,
        startDate: Long?,
        endDate: Long?,
        onValueChange: (Long?, Long?) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "开始时间 - 结束时间",
        icon: ImageVector? = null,
        isRequired: Boolean = false,
        errorMessage: String? = null,
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    CupertinoDateRangePickerBottomSheet(
            isVisible = showPicker,
            startDate = startDate,
            endDate = endDate,
            onDismiss = { showPicker = false },
            onConfirm = { start, end ->
                onValueChange(start, end)
                showPicker = false
            }
    )

    val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    val displayValue =
            if (startDate != null && endDate != null) {
                "${dateFormat.format(Date(startDate))} - ${dateFormat.format(Date(endDate))}"
            } else if (startDate != null) {
                "${dateFormat.format(Date(startDate))} - "
            } else ""

    Row(
            modifier =
                    modifier.fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                showPicker = true
                            }
                            .let {
                                if (effectiveRowHeight != null) it.height(effectiveRowHeight)
                                else it.padding(vertical = FormFieldDefaults.verticalPadding)
                            }
                            .padding(horizontal = FormFieldDefaults.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        FormFieldLabelSection(label = label, icon = icon, isRequired = isRequired, labelStyle = labelStyle)
        Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))
        Box(modifier = Modifier.weight(1f)) {
            if (displayValue.isEmpty()) {
                Text(
                        text = placeholder,
                        style = effectivePlaceholderStyle ?: MaterialTheme.typography.bodyMedium,
                        color = (effectivePlaceholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.5f)
                )
            } else {
                Text(
                        text = displayValue,
                        style = effectiveTextStyle ?: MaterialTheme.typography.bodyMedium,
                        color = effectiveTextStyle?.color ?: MaterialTheme.colorScheme.onSurface
                )
            }
        }
        val showClear = config.clearButtonMode != FormClearButtonMode.Never
        if ((startDate != null || endDate != null) && showClear) {
            Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp).clickable { onValueChange(null, null) }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = config.pickerIconColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(config.pickerIconSize ?: 20.dp)
        )
    }
    if (!errorMessage.isNullOrEmpty()) {
        Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier =
                        Modifier.padding(
                                start =
                                        FormFieldDefaults.horizontalPadding +
                                                FormFieldDefaults.labelWidth +
                                                FormFieldDefaults.spacing,
                                bottom = 4.dp
                        )
        )
    }
    FormDivider(type = borderType, color = dividerColor)
}

/**
 * 表单选择器字段 点击后弹出选择器对话框
 *
 * @param label 标签
 * @param value 当前选中值
 * @param options 选项列表
 * @param onValueChange 值变化回调
 * @param placeholder 占位文本
 * @param icon 左侧图标（可选）
 * @param pickerTitle 选择器标题
 */
@Composable
fun FormPickerField(
        label: String,
        value: String,
        options: List<String>,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "请选择",
        icon: ImageVector? = null,
        pickerTitle: String = "请选择",
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    Row(
            modifier =
                    modifier.fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                showPicker = true
                            }
                            .let {
                                if (effectiveRowHeight != null) it.height(effectiveRowHeight)
                                else it.padding(vertical = FormFieldDefaults.verticalPadding)
                            }
                            .padding(horizontal = FormFieldDefaults.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        // 标签区域
        FormFieldLabelSection(label = label, icon = icon, labelStyle = labelStyle)

        Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))

        // 值显示区域
        Text(
                text = value.ifEmpty { placeholder },
                style = effectiveTextStyle ?: MaterialTheme.typography.bodyMedium,
                color =
                        if (value.isEmpty())
                                (effectivePlaceholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f)
                        else (effectiveTextStyle?.color ?: MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.weight(1f)
        )

        val showClear = config.clearButtonMode != FormClearButtonMode.Never
        if (value.isNotEmpty() && showClear) {
            Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp).clickable { onValueChange("") }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        // 箭头
        Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = config.pickerIconColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(config.pickerIconSize ?: 20.dp)
        )
    }

    // 选择器对话框
    CupertinoPickerBottomSheet(
            isVisible = showPicker,
            title = pickerTitle,
            items = options,
            selectedItem = value,
            onDismiss = { showPicker = false },
            onConfirm = { selected ->
                onValueChange(selected)
                showPicker = false
            }
    )
    FormDivider(type = borderType, color = dividerColor)
}

/**
 * 表单多级联动选择字段（支持1-3级）
 *
 * @param label 标签
 * @param value 当前选中值列表（按级别顺序）
 * @param options 选项数据（嵌套结构）
 * @param onValueChange 值变化回调
 * @param placeholder 占位文本
 * @param icon 左侧图标（可选）
 * @param pickerTitle 选择器标题
 * @param separator 显示值的分隔符
 */
@Composable
fun FormCascadePickerField(
        label: String,
        value: List<String>,
        options: CascadeOptions,
        onValueChange: (List<String>) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "请选择",
        icon: ImageVector? = null,
        pickerTitle: String = "请选择",
        separator: String = " ",
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        displayMode: FormTextDisplayMode = FormTextDisplayMode.EllipsisEnd,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null
) {
    var showPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    val validValues = value.filter { it.isNotEmpty() }
    val fullText = validValues.joinToString(separator)
 
    Row(
            modifier =
                    modifier.fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                showPicker = true
                            }
                            .let {
                                if (effectiveRowHeight != null) it.height(effectiveRowHeight)
                                else it.padding(vertical = FormFieldDefaults.verticalPadding)
                            }
                            .padding(horizontal = FormFieldDefaults.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        // 标签区域
        FormFieldLabelSection(label = label, icon = icon, labelStyle = labelStyle)

        Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))

        // 值显示区域
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val textStyle = effectiveTextStyle ?: MaterialTheme.typography.bodyMedium
            val textMeasurer = rememberTextMeasurer()
            val maxWidthPx = this.constraints.maxWidth

            val textToDisplay = remember(fullText, displayMode, maxWidthPx, textStyle, placeholder) {
                if (fullText.isEmpty()) {
                    placeholder
                } else if (displayMode == FormTextDisplayMode.EllipsisStart) {
                    val fullWidth = textMeasurer.measure(fullText, style = textStyle).size.width
                    if (fullWidth <= maxWidthPx) {
                        fullText
                    } else {
                        val ellipsis = "..."
                        val ellipsisWidth = textMeasurer.measure(ellipsis, style = textStyle).size.width
                        val availableWidth = maxWidthPx - ellipsisWidth
                        
                        if (availableWidth <= 0) ellipsis
                        else {
                            var low = 0
                            var high = fullText.length
                            var bestStart = fullText.length
                            
                            while (low <= high) {
                                val mid = (low + high) / 2
                                val suffix = fullText.substring(mid)
                                val width = textMeasurer.measure(suffix, style = textStyle).size.width
                                
                                if (width <= availableWidth) {
                                    bestStart = mid
                                    high = mid - 1
                                } else {
                                    low = mid + 1
                                }
                            }
                            ellipsis + fullText.substring(bestStart)
                        }
                    }
                } else {
                    fullText
                }
            }

            Text(
                text = textToDisplay,
                style = textStyle,
                maxLines = if (displayMode == FormTextDisplayMode.Wrap) Int.MAX_VALUE else 1,
                overflow = if (displayMode == FormTextDisplayMode.EllipsisStart) androidx.compose.ui.text.style.TextOverflow.Clip else androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                color =
                    if (fullText.isEmpty())
                        (effectivePlaceholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f)
                    else {
                        val c = textStyle.color
                        if (c != Color.Unspecified) c else MaterialTheme.colorScheme.onSurface
                    }
            )
        }

        val showClear = config.clearButtonMode != FormClearButtonMode.Never
        if (value.isNotEmpty() && showClear) {
            Icon(
                    imageVector = Icons.Filled.Cancel,
                    contentDescription = "Clear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp).clickable { onValueChange(emptyList()) }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        // 箭头
        Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = config.pickerIconColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(config.pickerIconSize ?: 20.dp)
        )
    }

    // 多级联动选择器
    CascadePickerBottomSheet(
            isVisible = showPicker,
            title = pickerTitle,
            options = options,
            selectedValues = value,
            onDismiss = { showPicker = false },
            onConfirm = { selected ->
                onValueChange(selected)
                showPicker = false
            }
    )
    FormDivider(type = borderType, color = dividerColor)
}

/** 多级联动选项数据结构 */
data class CascadeOptions(val level1: List<CascadeItem>) {
    companion object {
        /**
         * 辅助构建方法，使用嵌套列表生成 CascadeOptions
         * @param l1 第一级标签列表
         * @param l2 第二级标签列表（对应 l1 的索引）
         * @param l3 第三级标签列表（对应 l1 -> l2 的索引）
         */
        fun create(
            l1: List<String>,
            l2: List<List<String>> = emptyList(),
            l3: List<List<List<String>>> = emptyList()
        ): CascadeOptions {
            val items =
                l1.mapIndexed { i, l1Val ->
                    val l2Vals = l2.getOrNull(i) ?: emptyList()
                    val l3Groups = l3.getOrNull(i) ?: emptyList()

                    val l2Items =
                        l2Vals.mapIndexed { j, l2Val ->
                            val l3Vals = l3Groups.getOrNull(j) ?: emptyList()
                            val l3Items = l3Vals.map { CascadeItem(it) }
                            CascadeItem(l2Val, l3Items)
                        }
                    CascadeItem(l1Val, l2Items)
                }
            return CascadeOptions(items)
        }

        /**
         * 从嵌套 Map 生成 CascadeOptions
         * 支持结构: Map<String, Any>
         * Key: 节点值
         * Value: 子节点结构 (List<String> 或 嵌套 Map<String, Any>)
         * 例如: mapOf("广东" to listOf("广州", "深圳"))
         * 或者: mapOf("浙江" to mapOf("杭州" to listOf("西湖区")))
         */
        fun fromMap(map: Map<String, Any>): CascadeOptions {
            return CascadeOptions(map.map { parseMapItem(it.key, it.value) })
        }

        private fun parseMapItem(value: String, data: Any?): CascadeItem {
            val children =
                when (data) {
                    is List<*> -> data.mapNotNull { it as? String }.map { CascadeItem(it) }
                    is Map<*, *> ->
                        data.mapNotNull { (k, v) -> (k as? String)?.let { parseMapItem(it, v) } }
                    else -> emptyList()
                }
            return CascadeItem(value, children)
        }
    }

    /** 通过索引列表获取对应的值列表 */
    fun getValuesByIndices(indices: List<Int>): List<String> {
        val result = mutableListOf<String>()
        var currentList = level1
        
        for (index in indices) {
            val item = currentList.getOrNull(index)
            if (item != null) {
                result.add(item.value)
                currentList = item.children
            } else {
                break
            }
        }
        return result
    }

    /** 通过值列表获取对应的索引列表 */
    fun getIndicesByValues(values: List<String>): List<Int> {
        val result = mutableListOf<Int>()
        var currentList = level1

        for (value in values) {
            val index = currentList.indexOfFirst { it.value == value }
            if (index != -1) {
                result.add(index)
                currentList = currentList[index].children
            } else {
                // 如果找不到匹配值，或者 value 为空，就不继续了
                break
            }
        }
        return result
    }
}

data class CascadeItem(val value: String, val children: List<CascadeItem> = emptyList())

/** 表单字段标签区域（包含可选图标 + 标签） 固定宽度确保输入区域对齐 */
@Composable
private fun FormFieldLabelSection(label: String, icon: ImageVector?, isRequired: Boolean = false, labelStyle: TextStyle? = null) {
    val config = LocalFormFieldConfig.current
    Row(
            modifier = Modifier.width(FormFieldDefaults.labelWidth),
            verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(FormFieldDefaults.iconSize),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        val finalLabelStyle = labelStyle ?: config.labelStyle ?: MaterialTheme.typography.bodyMedium
        val labelColor = 
            if (finalLabelStyle.color != Color.Unspecified) finalLabelStyle.color
            else if (isRequired) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant

        Text(
                text = if (isRequired) "* $label" else label,
                style = finalLabelStyle,
                color = labelColor,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
    }
}

// ====================
// 多级联动选择器
// ====================

/** 多级联动选择器 使用 Dialog 实现，禁用外部点击关闭 */
@Composable
private fun CascadePickerBottomSheet(
        isVisible: Boolean,
        title: String,
        options: CascadeOptions,
        selectedValues: List<String>,
        onDismiss: () -> Unit,
        onConfirm: (List<String>) -> Unit,
        dismissOnClickOutside: Boolean = true
) {
    if (isVisible) {
        // 当前各级选中项
        var level1Selected by remember {
            mutableStateOf(selectedValues.getOrNull(0) ?: options.level1.firstOrNull()?.value ?: "")
        }
        var level2Selected by remember { mutableStateOf(selectedValues.getOrNull(1) ?: "") }
        var level3Selected by remember { mutableStateOf(selectedValues.getOrNull(2) ?: "") }

        // 获取二级选项
        val level2Options =
                remember(level1Selected) {
                    options.level1.find { it.value == level1Selected }?.children ?: emptyList()
                }

        // 获取三级选项
        val level3Options =
                remember(level1Selected, level2Selected) {
                    level2Options.find { it.value == level2Selected }?.children ?: emptyList()
                }

        // 判断级别数
        val levels =
                when {
                    options.level1.any {
                        it.children.any { child -> child.children.isNotEmpty() }
                    } -> 3
                    options.level1.any { it.children.isNotEmpty() } -> 2
                    else -> 1
                }

        // 自动选择默认值
        LaunchedEffect(level2Options) {
            if (level2Options.isNotEmpty() &&
                            (level2Selected.isEmpty() ||
                                    level2Options.none { it.value == level2Selected })
            ) {
                level2Selected = level2Options.first().value
            }
        }

        LaunchedEffect(level3Options) {
            if (level3Options.isNotEmpty() &&
                            (level3Selected.isEmpty() ||
                                    level3Options.none { it.value == level3Selected })
            ) {
                level3Selected = level3Options.first().value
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
                    // 标题栏
                    PickerHeader(
                            title = title,
                            onCancel = onDismiss,
                            onConfirm = {
                                val result =
                                        when (levels) {
                                            1 -> listOf(level1Selected)
                                            2 -> listOf(level1Selected, level2Selected)
                                            else ->
                                                    listOf(
                                                            level1Selected,
                                                            level2Selected,
                                                            level3Selected
                                                    )
                                        }
                                onConfirm(result)
                            }
                    )

                    HorizontalDivider(thickness = 0.5.dp)

                    // 多列滚轮选择器
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        // 贯通的选中项高亮背景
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

                        Row(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                            // 第一级
                            WheelPicker(
                                    items = options.level1.map { it.value },
                                    initialIndex =
                                            options.level1
                                                    .indexOfFirst { it.value == level1Selected }
                                                    .coerceAtLeast(0),
                                    onSelectedIndexChange = { index ->
                                        options.level1.getOrNull(index)?.let {
                                            level1Selected = it.value
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    showBackground = false // 禁用单列背景
                            )

                            // 第二级
                            if (levels >= 2) {
                                // 使用 key 确保当第一级变化时，第二级选择器完全重置
                                key(level1Selected) {
                                    val currentLevel2Index =
                                            level2Options
                                                    .indexOfFirst { it.value == level2Selected }
                                                    .coerceAtLeast(0)
                                    WheelPicker(
                                            items = level2Options.map { it.value },
                                            initialIndex = currentLevel2Index,
                                            onSelectedIndexChange = { index ->
                                                level2Options.getOrNull(index)?.let {
                                                    level2Selected = it.value
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            showBackground = false
                                    )
                                }
                            }

                            // 第三级
                            if (levels >= 3) {
                                // 使用 key 确保前两级变化时，第三级选择器完全重置
                                key(level1Selected, level2Selected) {
                                    val currentLevel3Index =
                                            level3Options
                                                    .indexOfFirst { it.value == level3Selected }
                                                    .coerceAtLeast(0)
                                    WheelPicker(
                                            items = level3Options.map { it.value },
                                            initialIndex = currentLevel3Index,
                                            onSelectedIndexChange = { index ->
                                                level3Options.getOrNull(index)?.let {
                                                    level3Selected = it.value
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            showBackground = false
                                    )
                                }
                            }
                        }
                    } // end Box

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

/** 自定义内容的 Picker Field 点击后弹出 BottomSheet，内容完全自定义 使用 Dialog 实现，禁用外部点击关闭 */
@Composable
fun FormCustomPickerField(
        label: String,
        value: String,
        modifier: Modifier = Modifier,
        placeholder: String = "请选择",
        icon: ImageVector? = null,
        pickerTitle: String = "请选择",
        isRequired: Boolean = false,
        borderType: FormFieldBorderType = FormFieldBorderType.Full,
        dividerColor: Color = DividerDefaults.color,
        onConfirm: () -> Unit = {},
        onClear: (() -> Unit)? = null,
        labelStyle: TextStyle? = null,
        textStyle: TextStyle? = null,
        placeholderStyle: TextStyle? = null,
        rowHeight: Dp? = null,
        content: @Composable () -> Unit,
        dismissOnClickOutside: Boolean = true
) {
    var showPicker by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val config = LocalFormFieldConfig.current
    val effectiveRowHeight = rowHeight ?: config.rowHeight
    val effectiveTextStyle = textStyle ?: config.textStyle
    val effectivePlaceholderStyle = placeholderStyle ?: config.placeholderStyle

    if (showPicker) {
        Dialog(
                onDismissRequest = { /* 禁用点击外部关闭 */},
                properties =
                        DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                                usePlatformDefaultWidth = false
                        )
        ) {
            val window = (LocalView.current.parent as DialogWindowProvider).window
            window.setDimAmount(0f)
            Box(
                    modifier =
                            Modifier.fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.15f))
                                    .clickable(
                                            indication = null,
                                            interactionSource =
                                                    remember { MutableInteractionSource() }
                                    ) { if (dismissOnClickOutside) showPicker = false },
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
                    // Header
                    PickerHeader(
                            title = pickerTitle,
                            onCancel = { showPicker = false },
                            onConfirm = {
                                onConfirm()
                                showPicker = false
                            }
                    )

                    HorizontalDivider(thickness = 0.5.dp)

                    // Custom Content
                    Box(modifier = Modifier.fillMaxWidth()) { content() }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    Row(
            modifier =
                    modifier.fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                showPicker = true
                            }
                            .let {
                                if (effectiveRowHeight != null) it.height(effectiveRowHeight)
                                else it.padding(vertical = FormFieldDefaults.verticalPadding)
                            }
                            .padding(horizontal = FormFieldDefaults.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        FormFieldLabelSection(label = label, icon = icon, isRequired = isRequired, labelStyle = labelStyle)
        Spacer(modifier = Modifier.width(FormFieldDefaults.spacing))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                        text = placeholder,
                        style = config.placeholderStyle ?: MaterialTheme.typography.bodyMedium,
                        color = (config.placeholderStyle?.color ?: MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.5f)
                )
            } else {
                Text(
                        text = value,
                        style = config.textStyle ?: MaterialTheme.typography.bodyMedium,
                        color = config.textStyle?.color ?: MaterialTheme.colorScheme.onSurface
                )
            }
        }
        val showClear = config.clearButtonMode != FormClearButtonMode.Never
        if (value.isNotEmpty() && onClear != null && showClear) {
            Icon(
                imageVector = Icons.Filled.Cancel,
                contentDescription = "Clear",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp).clickable { onClear() }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = config.pickerIconColor ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(config.pickerIconSize ?: 20.dp)
        )
    }
    FormDivider(type = borderType, color = dividerColor)
}
