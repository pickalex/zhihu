package com.example.zhihu.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalFocusManager

/**
 * 表单字段状态
 * 用于管理单个字段的值、验证状态、错误信息
 */
class FormFieldState(
    initialValue: String = "",
    private val validators: List<FormValidator> = emptyList()
) {
    var value by mutableStateOf(initialValue)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set
    
    var hasInteracted by mutableStateOf(false)
        private set
    
    /**
     * 是否有效（无错误）
     */
    val isValid: Boolean
        get() = errorMessage == null
    
    /**
     * 更新值
     */
    fun onValueChange(newValue: String) {
        value = newValue
        hasInteracted = true
        // 输入时清除错误
        errorMessage = null
    }
    
    /**
     * 执行验证，返回是否有效
     */
    fun validate(): Boolean {
        hasInteracted = true
        for (validator in validators) {
            val error = validator.validate(value)
            if (error != null) {
                errorMessage = error
                return false
            }
        }
        errorMessage = null
        return true
    }
    
    /**
     * 重置状态
     */
    fun reset(newValue: String = "") {
        value = newValue
        errorMessage = null
        hasInteracted = false
    }
}

/**
 * 表单验证器接口
 */
fun interface FormValidator {
    fun validate(value: String): String?
}

/**
 * 常用验证器
 */
object FormValidators {
    /**
     * 必填验证器
     */
    fun required(message: String = "此项为必填"): FormValidator {
        return FormValidator { value ->
            if (value.isBlank()) message else null
        }
    }
    
    /**
     * 最小长度验证器
     */
    fun minLength(min: Int, message: String? = null): FormValidator {
        return FormValidator { value ->
            if (value.length < min) {
                message ?: "最少需要${min}个字符"
            } else null
        }
    }
    
    /**
     * 最大长度验证器
     */
    fun maxLength(max: Int, message: String? = null): FormValidator {
        return FormValidator { value ->
            if (value.length > max) {
                message ?: "最多${max}个字符"
            } else null
        }
    }
    
    /**
     * 正则验证器
     */
    fun pattern(regex: Regex, message: String): FormValidator {
        return FormValidator { value ->
            if (value.isNotEmpty() && !regex.matches(value)) message else null
        }
    }
    
    /**
     * 邮箱验证器
     */
    fun email(message: String = "请输入有效的邮箱地址"): FormValidator {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return pattern(emailRegex, message)
    }
    
    /**
     * 手机号验证器
     */
    fun phone(message: String = "请输入有效的手机号"): FormValidator {
        val phoneRegex = Regex("^1[3-9]\\d{9}$")
        return pattern(phoneRegex, message)
    }
}

/**
 * 创建表单字段状态的 remember 函数
 */
@Composable
fun rememberFormFieldState(
    initialValue: String = "",
    validators: List<FormValidator> = emptyList()
): FormFieldState {
    return remember {
        FormFieldState(initialValue, validators)
    }
}

/**
 * 创建必填字段状态
 */
@Composable
fun rememberRequiredFieldState(
    initialValue: String = "",
    errorMessage: String = "此项为必填",
    validators: List<FormValidator> = emptyList()
): FormFieldState {
    return remember {
        FormFieldState(
            initialValue,
            listOf(FormValidators.required(errorMessage)) + validators
        )
    }
}

/**
 * 表单状态管理器
 * 用于统一管理多个字段的验证
 * 
 * @param fields 表单字段列表
 * @param focusManager 焦点管理器，用于在验证时清除焦点（类似 Flutter 的 FocusManager.instance.primaryFocus?.unfocus()）
 */
class FormState(
    private val fields: List<FormFieldState>,
    private val focusManager: FocusManager? = null
) {
    /**
     * 所有字段是否都有效
     */
    val isValid: Boolean
        get() = fields.all { it.isValid }
    
    /**
     * 是否有任何字段被修改过
     */
    val hasInteracted: Boolean
        get() = fields.any { it.hasInteracted }
    
    /**
     * 清除所有输入框的焦点
     * 类似 Flutter: FocusManager.instance.primaryFocus?.unfocus()
     */
    fun clearFocus() {
        focusManager?.clearFocus()
    }
    
    /**
     * 验证所有字段，返回是否全部有效
     * 会自动清除焦点（收起键盘）
     */
    fun validateAll(): Boolean {
        // 先清除焦点，收起键盘
        clearFocus()
        
        var allValid = true
        for (field in fields) {
            if (!field.validate()) {
                allValid = false
            }
        }
        return allValid
    }
    
    /**
     * 重置所有字段
     */
    fun resetAll() {
        fields.forEach { it.reset() }
    }
}

/**
 * 创建表单状态
 * 会自动获取 FocusManager 用于在验证时清除焦点
 */
@Composable
fun rememberFormState(vararg fields: FormFieldState): FormState {
    val focusManager = LocalFocusManager.current
    return remember(fields, focusManager) {
        FormState(fields.toList(), focusManager)
    }
}

