import 'package:flutter/material.dart';

/// 表单字段状态
/// 用于管理单个字段的值、验证状态、错误信息
class FormFieldState<T> extends ChangeNotifier {
  T _value;
  String? _errorMessage;
  bool _hasInteracted = false;
  final List<FormValidator<T>> validators;

  FormFieldState({
    required T initialValue,
    this.validators = const [],
  }) : _value = initialValue;

  T get value => _value;
  String? get errorMessage => _errorMessage;
  bool get hasInteracted => _hasInteracted;

  /// 是否有效（无错误）
  bool get isValid => _errorMessage == null;

  /// 更新值
  void didChange(T newValue) {
    if (_value != newValue) {
      _value = newValue;
      _hasInteracted = true;
      // 输入时清除错误
      if (_errorMessage != null) {
        _errorMessage = null;
      }
      notifyListeners();
    }
  }
  
  /// 设置错误信息（外部强制设置）
  void setError(String? error) {
    if (_errorMessage != error) {
      _errorMessage = error;
      notifyListeners();
    }
  }

  /// 执行验证，返回是否有效
  bool validate() {
    _hasInteracted = true;
    for (final validator in validators) {
      final error = validator(_value);
      if (error != null) {
        _errorMessage = error;
        notifyListeners();
        return false;
      }
    }
    
    if (_errorMessage != null) {
      _errorMessage = null;
      notifyListeners();
    }
    return true;
  }

  /// 重置状态
  void reset([T? newValue]) {
    if (newValue != null) {
      _value = newValue;
    }
    _errorMessage = null;
    _hasInteracted = false;
    notifyListeners();
  }
}

/// 表单验证器类型定义
typedef FormValidator<T> = String? Function(T value);

/// 常用验证器
class FormValidators {
  /// 必填验证器
  static FormValidator<String> required({String message = "此项为必填"}) {
    return (value) {
      if (value.trim().isEmpty) return message;
      return null;
    };
  }

  /// 必选验证器 (针对 Object/List 等)
  static FormValidator<T> requiredValue<T>({String message = "此项为必填"}) {
    return (value) {
      if (value == null) return message;
      if (value is List && value.isEmpty) return message;
      return null;
    };
  }

  /// 最小长度验证器
  static FormValidator<String> minLength(int min, {String? message}) {
    return (value) {
      if (value.length < min) {
        return message ?? "最少需要$min个字符";
      }
      return null;
    };
  }

  /// 最大长度验证器
  static FormValidator<String> maxLength(int max, {String? message}) {
    return (value) {
      if (value.length > max) {
        return message ?? "最多$max个字符";
      }
      return null;
    };
  }

  /// 正则验证器
  static FormValidator<String> pattern(RegExp regex, {required String message}) {
    return (value) {
      if (value.isNotEmpty && !regex.hasMatch(value)) return message;
      return null;
    };
  }

  /// 邮箱验证器
  static FormValidator<String> email({String message = "请输入有效的邮箱地址"}) {
    final emailRegex = RegExp(r"^[a-zA-Z0-9.a-zA-Z0-9.!#$%&'*+-/=?^_`{|}~]+@[a-zA-Z0-9]+\.[a-zA-Z]+");
    return pattern(emailRegex, message: message);
  }

  /// 手机号验证器
  static FormValidator<String> phone({String message = "请输入有效的手机号"}) {
    final phoneRegex = RegExp(r"^1[3-9]\d{9}$");
    return pattern(phoneRegex, message: message);
  }
}

/// 表单状态管理器
/// 用于统一管理多个字段的验证
class FormStateHelper extends ChangeNotifier {
  final List<FormFieldState> fields;
  
  FormStateHelper(this.fields) {
    for (var field in fields) {
      // 监听每个字段的变化，以便 FormStateHelper 的监听者也能收到通知（可选）
      field.addListener(notifyListeners);
    }
  }

  @override
  void dispose() {
    for (var field in fields) {
      field.removeListener(notifyListeners);
    }
    super.dispose();
  }

  /// 所有字段是否都有效
  bool get isValid => fields.every((field) => field.isValid);

  /// 是否有任何字段被修改过
  bool get hasInteracted => fields.any((field) => field.hasInteracted);

  /// 验证所有字段，返回是否全部有效
  /// 会自动清除焦点（收起键盘）
  bool validateAll(BuildContext context) {
    // 收起键盘
    FocusScope.of(context).unfocus();

    var allValid = true;
    for (var field in fields) {
      if (!field.validate()) {
        allValid = false;
      }
    }
    return allValid;
  }

  /// 重置所有字段
  void resetAll() {
    for (var field in fields) {
      field.reset();
    }
  }
}
