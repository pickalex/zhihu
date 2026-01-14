import 'dart:io';

import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart'; // Requires: image_picker: ^1.0.0
import 'form_state.dart';
import 'form_fields.dart';

/// 图片上传表单字段
/// 支持从相册或相机添加图片，网格显示，点击预览大图
class FormImagePickerField extends StatelessWidget {
  final String label;
  final List<String> images; // Image paths (local or network)
  final ValueChanged<List<String>> onImagesChange;
  final int maxImages;
  final int columnsPerRow;
  final bool isRequired;
  final FormFieldBorderType borderType;

  const FormImagePickerField({
    super.key,
    required this.label,
    required this.images,
    required this.onImagesChange,
    this.maxImages = 9,
    this.columnsPerRow = 3,
    this.isRequired = false,
    this.borderType = FormFieldBorderType.full,
  });

  Future<void> _pickImage(BuildContext context, ImageSource source) async {
    try {
      final picker = ImagePicker();
      // 这里简化处理，如果是 gallery 也可以支持 multi image，但为了 demo 先用 pickImage
      // 如果需要多选: picker.pickMultiImage()
      if (source == ImageSource.gallery) {
        final List<XFile> pickedFiles = await picker.pickMultiImage();
        if (pickedFiles.isNotEmpty) {
          final newPaths = pickedFiles.map((e) => e.path).toList();
          final result = [...images, ...newPaths];
          if (result.length > maxImages) {
            onImagesChange(result.sublist(0, maxImages));
          } else {
            onImagesChange(result);
          }
        }
      } else {
        final XFile? pickedFile = await picker.pickImage(source: source);
        if (pickedFile != null) {
          final result = [...images, pickedFile.path];
          if (result.length > maxImages) {
            onImagesChange(result.sublist(0, maxImages));
          } else {
            onImagesChange(result);
          }
        }
      }
    } catch (e) {
      debugPrint("Pick image failed: $e");
    }
  }

  void _showActionSheet(BuildContext context) {
    showCupertinoModalPopup(
      context: context,
      builder: (ctx) => CupertinoActionSheet(
        actions: [
          CupertinoActionSheetAction(
            child: const Text("从相册选择"),
            onPressed: () {
              Navigator.pop(ctx);
              _pickImage(context, ImageSource.gallery);
            },
          ),
          CupertinoActionSheetAction(
            child: const Text("拍照"),
            onPressed: () {
              Navigator.pop(ctx);
              _pickImage(context, ImageSource.camera);
            },
          ),
        ],
        cancelButton: CupertinoActionSheetAction(
          isDestructiveAction: true,
          child: const Text("取消"),
          onPressed: () => Navigator.pop(ctx),
        ),
      ),
    );
  }

  void _previewImage(BuildContext context, String path) {
    Navigator.of(context).push(
      MaterialPageRoute(
        builder: (ctx) => _ImagePreviewPage(imagePath: path),
        fullscreenDialog: true,
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final width = MediaQuery.of(context).size.width;
    final totalPadding = FormFieldDefaults.horizontalPadding * 2;
    // Calculate item size
    // spacing = 8 (internal grid spacing)
    final crossAxisCount = columnsPerRow;
    final double spacing = 8.0;
    final double itemSize =
        (width - totalPadding - (spacing * (crossAxisCount - 1))) /
            crossAxisCount;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(
              horizontal: FormFieldDefaults.horizontalPadding, vertical: 12),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Header
              Row(
                children: [
                  Text.rich(
                    TextSpan(
                      children: [
                        if (isRequired)
                          TextSpan(
                              text: "* ",
                              style: theme.textTheme.bodyMedium?.copyWith(
                                  color: theme.colorScheme.onSurface)),
                        TextSpan(
                            text: label,
                            style: theme.textTheme.bodyMedium?.copyWith(
                                color: isRequired
                                    ? theme.colorScheme.onSurface
                                    : theme.colorScheme.onSurfaceVariant)),
                      ],
                    ),
                  ),
                  const Spacer(),
                  Text(
                    "${images.length}/$maxImages",
                    style: theme.textTheme.labelSmall
                        ?.copyWith(color: theme.colorScheme.onSurfaceVariant),
                  )
                ],
              ),
              const SizedBox(height: 12),

              // Grid
              LayoutBuilder(builder: (ctx, constraints) {
                // Use Wrap or manual calculation because GridView inside Column needs height
                return Wrap(
                  spacing: spacing,
                  runSpacing: spacing,
                  children: [
                    ...images.asMap().entries.map((entry) {
                      final index = entry.key;
                      final path = entry.value;
                      return _buildImageItem(context, path, itemSize, () {
                        // Remove
                        final newImages = List<String>.from(images);
                        newImages.removeAt(index);
                        onImagesChange(newImages);
                      });
                    }),
                    if (images.length < maxImages)
                      _buildAddButton(context, itemSize),
                  ],
                );
              }),
            ],
          ),
        ),
        FormDivider(type: borderType),
      ],
    );
  }

  Widget _buildImageItem(
      BuildContext context, String path, double size, VoidCallback onDelete) {
    return GestureDetector(
      onTap: () => _previewImage(context, path),
      child: Container(
        width: size,
        height: size,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(8),
          color: Colors.grey[200],
        ),
        clipBehavior: Clip.antiAlias,
        child: Stack(
          children: [
            Positioned.fill(
              child: _buildImage(path),
            ),
            Positioned(
              top: 4,
              right: 4,
              child: GestureDetector(
                onTap: onDelete,
                child: Container(
                  padding: const EdgeInsets.all(4),
                  decoration: const BoxDecoration(
                    color: Colors.black54,
                    shape: BoxShape.circle,
                  ),
                  child: const Icon(Icons.close, size: 12, color: Colors.white),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildImage(String path) {
    if (path.startsWith("http")) {
      return Image.network(path, fit: BoxFit.cover);
    } else {
      return Image.file(File(path), fit: BoxFit.cover);
    }
  }

  Widget _buildAddButton(BuildContext context, double size) {
    final theme = Theme.of(context);
    return GestureDetector(
      onTap: () => _showActionSheet(context),
      child: Container(
        width: size,
        height: size,
        decoration: BoxDecoration(
          color: theme.colorScheme.surfaceVariant.withOpacity(0.3),
          borderRadius: BorderRadius.circular(8),
          border: Border.all(color: theme.colorScheme.primary.withOpacity(0.2)),
        ),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(Icons.add, color: theme.colorScheme.primary.withOpacity(0.8)),
            const SizedBox(height: 4),
            Text(
              "添加",
              style: theme.textTheme.labelSmall
                  ?.copyWith(color: theme.colorScheme.primary),
            ),
          ],
        ),
      ),
    );
  }
}

class _ImagePreviewPage extends StatelessWidget {
  final String imagePath;
  const _ImagePreviewPage({required this.imagePath});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      body: Stack(
        children: [
          Center(
            child: InteractiveViewer(
              child: imagePath.startsWith("http")
                  ? Image.network(imagePath)
                  : Image.file(File(imagePath)),
            ),
          ),
          Positioned(
            top: MediaQuery.of(context).padding.top + 10,
            left: 16,
            child: IconButton(
              icon: const Icon(Icons.close, color: Colors.white),
              onPressed: () => Navigator.pop(context),
            ),
          ),
        ],
      ),
    );
  }
}
