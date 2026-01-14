import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:intl/intl.dart';
import 'form_state.dart';

/// 表单常量配置
class FormFieldDefaults {
  static const double iconSize = 20.0;
  static const double labelWidth = 100.0;
  static const double horizontalPadding = 16.0;
  static const double verticalPadding = 12.0;
  static const double spacing = 12.0;
  static const double minRowHeight = 50.0;
}

/// 分割线类型
enum FormFieldBorderType {
  full, // 包含 Label (左右 Padding)
  half, // 一半：不包含 Label (从 Input 开始)
  none // 无分割线
}

/// 清除按钮模式
enum FormClearButtonMode { never, whileEditing, always }

/// 文本显示模式
enum FormTextDisplayMode {
  wrap, // 换行
  ellipsisEnd, // 结尾省略
  ellipsisStart // 头部省略
}

/// 通用分割线
class FormDivider extends StatelessWidget {
  final FormFieldBorderType type;
  final Color? color;

  const FormDivider({
    super.key,
    this.type = FormFieldBorderType.full,
    this.color,
  });

  @override
  Widget build(BuildContext context) {
    if (type == FormFieldBorderType.none) return const SizedBox.shrink();

    double startPadding = 0;
    if (type == FormFieldBorderType.full) {
      startPadding = FormFieldDefaults.horizontalPadding;
    } else if (type == FormFieldBorderType.half) {
      startPadding = FormFieldDefaults.horizontalPadding +
          FormFieldDefaults.labelWidth +
          FormFieldDefaults.spacing;
    }

    return Divider(
      height: 0.5,
      thickness: 0.5,
      indent: startPadding,
      endIndent: FormFieldDefaults.horizontalPadding,
      color: color ?? Theme.of(context).dividerColor,
    );
  }
}

/// 标签区域
class FormFieldLabelSection extends StatelessWidget {
  final String label;
  final IconData? icon;
  final bool isRequired;
  final TextStyle? labelStyle;

  const FormFieldLabelSection({
    super.key,
    required this.label,
    this.icon,
    this.isRequired = false,
    this.labelStyle,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final effectiveLabelStyle = labelStyle ?? theme.textTheme.bodyMedium;
    final color = effectiveLabelStyle?.color ??
        (isRequired
            ? theme.colorScheme.onSurface
            : theme.colorScheme.onSurfaceVariant);

    return SizedBox(
      width: FormFieldDefaults.labelWidth,
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          if (icon != null) ...[
            Icon(
              icon,
              size: FormFieldDefaults.iconSize,
              color: theme.colorScheme.onSurfaceVariant,
            ),
            const SizedBox(width: 8),
          ],
          Expanded(
            child: Text.rich(
              TextSpan(
                children: [
                  if (isRequired)
                    TextSpan(
                      text: "* ",
                      style: effectiveLabelStyle?.copyWith(color: color),
                    ),
                  TextSpan(
                    text: label,
                    style: effectiveLabelStyle?.copyWith(color: color),
                  ),
                ],
              ),
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
            ),
          ),
        ],
      ),
    );
  }
}

/// 通用文本输入框
class FormTextField extends StatefulWidget {
  final String label;
  final String value;
  final ValueChanged<String> onValueChange;
  final String placeholder;
  final IconData? icon;
  final bool isRequired;
  final int? maxLength;
  final bool showCharCount;
  final bool enabled;
  final String? errorMessage;
  final int maxLines;
  final int minLines;
  final TextInputType? keyboardType;
  final bool obscureText;
  final FormFieldBorderType borderType;
  final FormClearButtonMode clearButtonMode;
  final TextStyle? labelStyle;
  final TextStyle? textStyle;
  final TextStyle? placeholderStyle;
  final double? rowHeight;

  const FormTextField({
    super.key,
    required this.label,
    required this.value,
    required this.onValueChange,
    this.placeholder = "",
    this.icon,
    this.isRequired = false,
    this.maxLength,
    this.showCharCount = true,
    this.enabled = true,
    this.errorMessage,
    this.maxLines = 1,
    this.minLines = 1,
    this.keyboardType,
    this.obscureText = false,
    this.borderType = FormFieldBorderType.full,
    this.clearButtonMode = FormClearButtonMode.always,
    this.labelStyle,
    this.textStyle,
    this.placeholderStyle,
    this.rowHeight,
  });

  @override
  State<FormTextField> createState() => _FormTextFieldState();
}

class _FormTextFieldState extends State<FormTextField> {
  late TextEditingController _controller;
  final FocusNode _focusNode = FocusNode();
  bool _isFocused = false;

  @override
  void initState() {
    super.initState();
    _controller = TextEditingController(text: widget.value);
    _focusNode.addListener(() {
      setState(() {
        _isFocused = _focusNode.hasFocus;
      });
    });
  }

  @override
  void didUpdateWidget(covariant FormTextField oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.value != _controller.text) {
      // 保持光标位置
      final selection = _controller.selection;
      _controller.text = widget.value;
      if (selection.baseOffset >= 0 &&
          selection.baseOffset <= widget.value.length) {
        _controller.selection = selection;
      }
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    _focusNode.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final effectiveRowHeight =
        widget.rowHeight ?? FormFieldDefaults.minRowHeight;

    // 显示清除按钮逻辑
    bool showClear = false;
    if (widget.value.isNotEmpty) {
      switch (widget.clearButtonMode) {
        case FormClearButtonMode.never:
          showClear = false;
          break;
        case FormClearButtonMode.whileEditing:
          showClear = _isFocused;
          break;
        case FormClearButtonMode.always:
          showClear = true;
          break;
      }
    }

    return Column(
      children: [
        Container(
          constraints: BoxConstraints(minHeight: effectiveRowHeight),
          padding: const EdgeInsets.symmetric(
            horizontal: FormFieldDefaults.horizontalPadding,
            vertical: 4, // 略微调整 padding 以适应 TextField
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              // Label
              FormFieldLabelSection(
                label: widget.label,
                icon: widget.icon,
                isRequired: widget.isRequired,
                labelStyle: widget.labelStyle,
              ),
              const SizedBox(width: FormFieldDefaults.spacing),

              // Input
              Expanded(
                child: Stack(
                  alignment: Alignment.centerLeft,
                  children: [
                    TextField(
                      controller: _controller,
                      focusNode: _focusNode,
                      enabled: widget.enabled,
                      keyboardType: widget.keyboardType,
                      maxLines: widget.maxLines,
                      minLines: widget.minLines,
                      obscureText: widget.obscureText,
                      maxLength:
                          widget.maxLength, // Flutter 自带 maxLength 会显示 counter
                      buildCounter: (context,
                              {required currentLength,
                              required isFocused,
                              maxLength}) =>
                          null, // 禁用自带 counter
                      style: widget.textStyle ?? theme.textTheme.bodyMedium,
                      decoration: InputDecoration(
                        hintText: widget.placeholder,
                        hintStyle: widget.placeholderStyle ??
                            theme.textTheme.bodyMedium?.copyWith(
                                color: theme.colorScheme.onSurfaceVariant
                                    .withOpacity(0.5)),
                        border: InputBorder.none,
                        isDense: true,
                        contentPadding: EdgeInsets.symmetric(vertical: 12),
                      ),
                      onChanged: (val) {
                        widget.onValueChange(val);
                      },
                    ),

                    // Error Message (显示在右下角或下方)
                    if (widget.errorMessage != null &&
                        widget.errorMessage!.isNotEmpty)
                      Positioned(
                        bottom: 0,
                        right: 0,
                        child: Text(
                          widget.errorMessage!,
                          style: theme.textTheme.labelSmall?.copyWith(
                            color: theme.colorScheme.error,
                            fontSize: 10,
                          ),
                        ),
                      )
                  ],
                ),
              ),

              // Clear Button
              if (showClear && widget.enabled) ...[
                const SizedBox(width: 8),
                GestureDetector(
                  onTap: () {
                    widget.onValueChange("");
                    _controller.clear();
                  },
                  child: Icon(
                    Icons.cancel,
                    color: theme.colorScheme.onSurfaceVariant.withOpacity(0.5),
                    size: 20,
                  ),
                ),
              ],

              // Custom Char Count
              if (widget.maxLength != null &&
                  widget.showCharCount &&
                  widget.value.isNotEmpty) ...[
                const SizedBox(width: 8),
                Text(
                  "${widget.value.length}/${widget.maxLength}",
                  style: theme.textTheme.labelSmall?.copyWith(
                    color: widget.value.length >= widget.maxLength!
                        ? theme.colorScheme.error
                        : theme.colorScheme.onSurfaceVariant,
                  ),
                ),
              ],
            ],
          ),
        ),
        FormDivider(
          type: widget.borderType,
          color:
              (widget.errorMessage != null && widget.errorMessage!.isNotEmpty)
                  ? theme.colorScheme.error.withOpacity(0.5)
                  : null,
        ),
      ],
    );
  }
}

/// 数字输入框
class FormNumberField extends StatelessWidget {
  final String label;
  final String value;
  final ValueChanged<String> onValueChange;
  final String placeholder;
  final IconData? icon;
  final bool isRequired;
  final bool isDecimal;
  final int maxDecimalPlaces;
  final double? maxValue;
  final bool allowNegative;
  final String? errorMessage;
  final FormFieldBorderType borderType;

  const FormNumberField({
    super.key,
    required this.label,
    required this.value,
    required this.onValueChange,
    this.placeholder = "请输入数字",
    this.icon,
    this.isRequired = false,
    this.isDecimal = false,
    this.maxDecimalPlaces = 2,
    this.maxValue,
    this.allowNegative = false,
    this.errorMessage,
    this.borderType = FormFieldBorderType.full,
  });

  void _handleValueChange(String input) {
    if (input.isEmpty) {
      onValueChange("");
      return;
    }

    if (input == "-" && allowNegative) {
      onValueChange(input);
      return;
    }

    final integerPart = allowNegative ? r"-?(0|[1-9]\d*)" : r"(0|[1-9]\d*)";
    final decimalPart = isDecimal ? "(\\.\\d{0,$maxDecimalPlaces})?" : "";
    final regex = RegExp("^$integerPart$decimalPart\$");

    if (!regex.hasMatch(input)) return;

    if (maxValue != null) {
      final val = double.tryParse(input);
      if (val != null && val > maxValue!) return;
    }

    onValueChange(input);
  }

  @override
  Widget build(BuildContext context) {
    return FormTextField(
      label: label,
      value: value,
      onValueChange: _handleValueChange,
      placeholder: placeholder,
      icon: icon,
      isRequired: isRequired,
      errorMessage: errorMessage,
      keyboardType: TextInputType.numberWithOptions(
        decimal: isDecimal,
        signed: allowNegative,
      ),
      borderType: borderType,
      textStyle: const TextStyle(fontWeight: FontWeight.w500), // 数字加粗一点好看
    );
  }
}

/// 日期选择框
class FormDatePickerField extends StatelessWidget {
  final String label;
  final int? value; // Milliseconds
  final ValueChanged<int?> onValueChange;
  final String placeholder;
  final IconData? icon;
  final bool isRequired;
  final bool showTime; // Flutter CupertinoDatePicker mode
  final String? errorMessage;
  final FormFieldBorderType borderType;

  const FormDatePickerField({
    super.key,
    required this.label,
    required this.value,
    required this.onValueChange,
    this.placeholder = "yyyy/MM/dd",
    this.icon,
    this.isRequired = false,
    this.showTime = false,
    this.errorMessage,
    this.borderType = FormFieldBorderType.full,
  });

  void _showPicker(BuildContext context) {
    // Hidden keyboard if any
    FocusScope.of(context).unfocus();

    final initialDate = value != null
        ? DateTime.fromMillisecondsSinceEpoch(value!)
        : DateTime.now();

    showCupertinoModalPopup(
      context: context,
      builder: (ctx) {
        return Container(
          height: 300,
          color: Colors.white,
          child: Column(
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  CupertinoButton(
                    child: const Text("取消"),
                    onPressed: () => Navigator.pop(ctx),
                  ),
                  CupertinoButton(
                    child: const Text("确定"),
                    onPressed: () {
                      // 在滚动过程中 value 已经变更，如果不需确认再更像，这里可以什么都不做或者做最后确认
                      Navigator.pop(ctx);
                    },
                  ),
                ],
              ),
              Expanded(
                child: CupertinoDatePicker(
                  mode: showTime
                      ? CupertinoDatePickerMode.dateAndTime
                      : CupertinoDatePickerMode.date,
                  initialDateTime: initialDate,
                  use24hFormat: true,
                  onDateTimeChanged: (DateTime newDate) {
                    onValueChange(newDate.millisecondsSinceEpoch);
                  },
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    String displayValue = "";
    if (value != null) {
      final date = DateTime.fromMillisecondsSinceEpoch(value!);
      final format = showTime ? "yyyy/MM/dd HH:mm:ss" : "yyyy/MM/dd";
      displayValue = DateFormat(format).format(date);
    }

    return Column(
      children: [
        InkWell(
          onTap: () => _showPicker(context),
          child: Container(
            constraints:
                const BoxConstraints(minHeight: FormFieldDefaults.minRowHeight),
            padding: const EdgeInsets.symmetric(
              horizontal: FormFieldDefaults.horizontalPadding,
              vertical: FormFieldDefaults.verticalPadding,
            ),
            child: Row(
              children: [
                FormFieldLabelSection(
                    label: label, icon: icon, isRequired: isRequired),
                const SizedBox(width: FormFieldDefaults.spacing),
                Expanded(
                  child: Text(
                    displayValue.isEmpty
                        ? (showTime ? "yyyy/MM/dd HH:mm:ss" : placeholder)
                        : displayValue,
                    style: displayValue.isEmpty
                        ? theme.textTheme.bodyMedium?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant
                                .withOpacity(0.5))
                        : theme.textTheme.bodyMedium,
                  ),
                ),
                if (value != null) ...[
                  GestureDetector(
                    onTap: () => onValueChange(null),
                    child: Icon(
                      Icons.cancel,
                      color:
                          theme.colorScheme.onSurfaceVariant.withOpacity(0.5),
                      size: 20,
                    ),
                  ),
                  const SizedBox(width: 8),
                ],
                Icon(
                  Icons.date_range,
                  size: FormFieldDefaults.iconSize,
                  color: theme.colorScheme.onSurfaceVariant,
                )
              ],
            ),
          ),
        ),
        if (errorMessage != null)
          Container(
            width: double.infinity,
            padding: EdgeInsets.only(
                left: FormFieldDefaults.horizontalPadding +
                    FormFieldDefaults.labelWidth +
                    FormFieldDefaults.spacing,
                right: FormFieldDefaults.horizontalPadding,
                bottom: 4),
            alignment: Alignment.centerRight,
            child: Text(
              errorMessage!,
              style: theme.textTheme.labelSmall
                  ?.copyWith(color: theme.colorScheme.error),
            ),
          ),
        FormDivider(
            type: borderType,
            color: errorMessage != null
                ? theme.colorScheme.error.withOpacity(0.5)
                : null),
      ],
    );
  }
}

/// 通用选择器
class FormPickerField extends StatelessWidget {
  final String label;
  final String value;
  final List<String> options;
  final ValueChanged<String> onValueChange;
  final String placeholder;
  final IconData? icon;
  final bool isRequired;
  final String title;
  final FormFieldBorderType borderType;

  const FormPickerField({
    super.key,
    required this.label,
    required this.value,
    required this.options,
    required this.onValueChange,
    this.placeholder = "请选择",
    this.icon,
    this.isRequired = false,
    this.title = "请选择",
    this.borderType = FormFieldBorderType.full,
  });

  void _showPicker(BuildContext context) {
    FocusScope.of(context).unfocus();

    // Initial index
    int initialIndex = options.indexOf(value);
    if (initialIndex < 0) initialIndex = 0;

    // Temporary value to support "Confirm" action
    // But standard Cupertino picker updates realtime usually.
    // Let's implement realtime update for simplicity, or we can use stateful widget wrapper for "Confirm" logic.
    // For simplicity and standard iOS behavior, realtime update is often used, but here the Android version had Confirm.
    // Let's stick to simple realtime update or a local var.

    showCupertinoModalPopup(
      context: context,
      builder: (ctx) {
        String tempValue = options.isNotEmpty ? options[initialIndex] : "";

        return Container(
          height: 300,
          color: Colors.white,
          child: Column(
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  CupertinoButton(
                    child: const Text("取消"),
                    onPressed: () => Navigator.pop(ctx),
                  ),
                  Text(title,
                      style: const TextStyle(fontWeight: FontWeight.bold)),
                  CupertinoButton(
                    child: const Text("确定"),
                    onPressed: () {
                      onValueChange(tempValue);
                      Navigator.pop(ctx);
                    },
                  ),
                ],
              ),
              Expanded(
                child: CupertinoPicker(
                  itemExtent: 44,
                  scrollController:
                      FixedExtentScrollController(initialItem: initialIndex),
                  onSelectedItemChanged: (index) {
                    if (index >= 0 && index < options.length) {
                      tempValue = options[index];
                    }
                  },
                  children: options.map((e) => Center(child: Text(e))).toList(),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Column(
      children: [
        InkWell(
          onTap: () => _showPicker(context),
          child: Container(
            constraints:
                const BoxConstraints(minHeight: FormFieldDefaults.minRowHeight),
            padding: const EdgeInsets.symmetric(
              horizontal: FormFieldDefaults.horizontalPadding,
              vertical: FormFieldDefaults.verticalPadding,
            ),
            child: Row(
              children: [
                FormFieldLabelSection(
                    label: label, icon: icon, isRequired: isRequired),
                const SizedBox(width: FormFieldDefaults.spacing),
                Expanded(
                  child: Text(
                    value.isEmpty ? placeholder : value,
                    style: value.isEmpty
                        ? theme.textTheme.bodyMedium?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant
                                .withOpacity(0.5))
                        : theme.textTheme.bodyMedium,
                  ),
                ),
                if (value.isNotEmpty) ...[
                  GestureDetector(
                    onTap: () => onValueChange(""),
                    child: Icon(
                      Icons.cancel,
                      color:
                          theme.colorScheme.onSurfaceVariant.withOpacity(0.5),
                      size: 20,
                    ),
                  ),
                  const SizedBox(width: 8),
                ],
                Icon(
                  Icons.chevron_right,
                  size: FormFieldDefaults.iconSize,
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ],
            ),
          ),
        ),
        FormDivider(type: borderType),
      ],
    );
  }
}

// ==========================================
// Cascade Picker Support
// ==========================================

class CascadeItem {
  final String value;
  final List<CascadeItem> children;

  const CascadeItem(this.value, [this.children = const []]);
}

class CascadeOptions {
  final List<CascadeItem> level1;
  const CascadeOptions(this.level1);

  static CascadeOptions fromMap(Map<String, dynamic> map) {
    return CascadeOptions(
        map.entries.map((e) => _parseMapItem(e.key, e.value)).toList());
  }

  static CascadeItem _parseMapItem(String key, dynamic value) {
    List<CascadeItem> children = [];
    if (value is List) {
      children = value.map((e) => CascadeItem(e.toString())).toList();
    } else if (value is Map) {
      children = value.entries
          .map((e) => _parseMapItem(e.key.toString(), e.value))
          .toList();
    }
    return CascadeItem(key, children);
  }
}

/// 多级联动选择器
class FormCascadePickerField extends StatelessWidget {
  final String label;
  final List<String> value;
  final CascadeOptions options;
  final ValueChanged<List<String>> onValueChange;
  final String placeholder;
  final IconData? icon;
  final String title;
  final FormFieldBorderType borderType;
  final String separator;

  const FormCascadePickerField({
    super.key,
    required this.label,
    required this.value,
    required this.options,
    required this.onValueChange,
    this.placeholder = "请选择",
    this.icon,
    this.title = "请选择",
    this.borderType = FormFieldBorderType.full,
    this.separator = " ",
  });

  void _showPicker(BuildContext context) {
    FocusScope.of(context).unfocus();
    showCupertinoModalPopup(
      context: context,
      builder: (ctx) {
        return _CascadePickerPopup(
          title: title,
          options: options,
          initialValue: value,
          onConfirm: (val) {
            onValueChange(val);
            Navigator.pop(ctx);
          },
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final displayValue = value.join(separator);

    return Column(
      children: [
        InkWell(
          onTap: () => _showPicker(context),
          child: Container(
            constraints:
                const BoxConstraints(minHeight: FormFieldDefaults.minRowHeight),
            padding: const EdgeInsets.symmetric(
              horizontal: FormFieldDefaults.horizontalPadding,
              vertical: FormFieldDefaults.verticalPadding,
            ),
            child: Row(
              children: [
                FormFieldLabelSection(label: label, icon: icon),
                const SizedBox(width: FormFieldDefaults.spacing),
                Expanded(
                  child: Text(
                    displayValue.isEmpty ? placeholder : displayValue,
                    style: displayValue.isEmpty
                        ? theme.textTheme.bodyMedium?.copyWith(
                            color: theme.colorScheme.onSurfaceVariant
                                .withOpacity(0.5))
                        : theme.textTheme.bodyMedium,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
                if (value.isNotEmpty) ...[
                  GestureDetector(
                    onTap: () => onValueChange([]),
                    child: Icon(
                      Icons.cancel,
                      color:
                          theme.colorScheme.onSurfaceVariant.withOpacity(0.5),
                      size: 20,
                    ),
                  ),
                  const SizedBox(width: 8),
                ],
                Icon(
                  Icons.chevron_right,
                  size: FormFieldDefaults.iconSize,
                  color: theme.colorScheme.onSurfaceVariant,
                ),
              ],
            ),
          ),
        ),
        FormDivider(type: borderType),
      ],
    );
  }
}

class _CascadePickerPopup extends StatefulWidget {
  final String title;
  final CascadeOptions options;
  final List<String> initialValue;
  final ValueChanged<List<String>> onConfirm;

  const _CascadePickerPopup({
    required this.title,
    required this.options,
    required this.initialValue,
    required this.onConfirm,
  });

  @override
  State<_CascadePickerPopup> createState() => _CascadePickerPopupState();
}

class _CascadePickerPopupState extends State<_CascadePickerPopup> {
  late String _l1;
  late String _l2;
  late String _l3;

  // Levels count
  int get _levels {
    // Simple heuristic: check max depth
    bool hasL2 = widget.options.level1.any((e) => e.children.isNotEmpty);
    bool hasL3 = widget.options.level1
        .any((e) => e.children.any((c) => c.children.isNotEmpty));
    if (hasL3) return 3;
    if (hasL2) return 2;
    return 1;
  }

  @override
  void initState() {
    super.initState();
    // Initialize state
    _l1 = "";
    _l2 = "";
    _l3 = "";

    if (widget.initialValue.isNotEmpty) _l1 = widget.initialValue[0];
    if (widget.initialValue.length > 1) _l2 = widget.initialValue[1];
    if (widget.initialValue.length > 2) _l3 = widget.initialValue[2];

    _fixConsistency();
  }

  void _fixConsistency() {
    // Ensure l1 is valid
    if (_l1.isEmpty && widget.options.level1.isNotEmpty) {
      _l1 = widget.options.level1.first.value;
    } else if (widget.options.level1.every((e) => e.value != _l1) &&
        widget.options.level1.isNotEmpty) {
      _l1 = widget.options.level1.first.value;
    }

    // Ensure l2 is valid
    final l1Node = widget.options.level1.firstWhere((e) => e.value == _l1,
        orElse: () => widget.options.level1.first);
    final l2Options = l1Node.children;

    if (l2Options.isNotEmpty) {
      if (_l2.isEmpty || l2Options.every((e) => e.value != _l2)) {
        _l2 = l2Options.first.value;
      }
    } else {
      _l2 = "";
    }

    // Ensure l3 is valid
    final l2Node = l2Options.firstWhere((e) => e.value == _l2,
        orElse: () => CascadeItem(""));
    final l3Options = l2Node.children;

    if (l3Options.isNotEmpty) {
      if (_l3.isEmpty || l3Options.every((e) => e.value != _l3)) {
        _l3 = l3Options.first.value;
      }
    } else {
      _l3 = "";
    }
  }

  @override
  Widget build(BuildContext context) {
    int levels = _levels;

    // Data preparation
    final l1Node = widget.options.level1.firstWhere((e) => e.value == _l1,
        orElse: () => widget.options.level1.first);
    final l2Options = l1Node.children;
    final l2Node = l2Options.firstWhere((e) => e.value == _l2,
        orElse: () => CascadeItem(""));
    final l3Options = l2Node.children;

    // Indices
    int i1 = widget.options.level1.indexWhere((e) => e.value == _l1);
    if (i1 < 0) i1 = 0;
    int i2 = l2Options.indexWhere((e) => e.value == _l2);
    if (i2 < 0) i2 = 0;
    int i3 = l3Options.indexWhere((e) => e.value == _l3);
    if (i3 < 0) i3 = 0;

    return Container(
      height: 300,
      color: Colors.white,
      child: Column(
        children: [
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              CupertinoButton(
                child: const Text("取消"),
                onPressed: () => Navigator.pop(context),
              ),
              Text(widget.title,
                  style: const TextStyle(fontWeight: FontWeight.bold)),
              CupertinoButton(
                child: const Text("确定"),
                onPressed: () {
                  List<String> result = [];
                  if (levels >= 1) result.add(_l1);
                  if (levels >= 2) result.add(_l2);
                  if (levels >= 3) result.add(_l3);
                  widget.onConfirm(result);
                },
              ),
            ],
          ),
          Expanded(
            child: Row(
              children: [
                // Level 1
                Expanded(
                  child: CupertinoPicker(
                    itemExtent: 44,
                    scrollController:
                        FixedExtentScrollController(initialItem: i1),
                    onSelectedItemChanged: (idx) {
                      setState(() {
                        if (idx >= 0 && idx < widget.options.level1.length) {
                          _l1 = widget.options.level1[idx].value;
                          _fixConsistency();
                          // Reset scroll controllers for next levels?
                          // In flutter CupertinoPicker, changing children dynamically might need key or controller reset.
                          // We rely on key in build.
                        }
                      });
                    },
                    children: widget.options.level1
                        .map((e) => Center(
                            child: Text(e.value,
                                style: const TextStyle(fontSize: 16))))
                        .toList(),
                  ),
                ),

                // Level 2
                if (levels >= 2)
                  Expanded(
                    child: CupertinoPicker(
                      key:
                          ValueKey(_l1), // Keep state fresh when parent changes
                      itemExtent: 44,
                      scrollController:
                          FixedExtentScrollController(initialItem: i2),
                      onSelectedItemChanged: (idx) {
                        setState(() {
                          if (idx >= 0 && idx < l2Options.length) {
                            _l2 = l2Options[idx].value;
                            _fixConsistency();
                          }
                        });
                      },
                      children: l2Options
                          .map((e) => Center(
                              child: Text(e.value,
                                  style: const TextStyle(fontSize: 16))))
                          .toList(),
                    ),
                  ),

                // Level 3
                if (levels >= 3)
                  Expanded(
                    child: CupertinoPicker(
                      key: ValueKey("$_l1-$_l2"),
                      itemExtent: 44,
                      scrollController:
                          FixedExtentScrollController(initialItem: i3),
                      onSelectedItemChanged: (idx) {
                        setState(() {
                          if (idx >= 0 && idx < l3Options.length) {
                            _l3 = l3Options[idx].value;
                          }
                        });
                      },
                      children: l3Options
                          .map((e) => Center(
                              child: Text(e.value,
                                  style: const TextStyle(fontSize: 16))))
                          .toList(),
                    ),
                  ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
