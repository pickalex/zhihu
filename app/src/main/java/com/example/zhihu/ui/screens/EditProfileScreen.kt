package com.example.zhihu.ui.screens

import android.net.Uri
import android.widget.Toast.makeText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.zhihu.ui.components.*
import com.example.zhihu.ui.components.CommonAppBar
import com.example.zhihu.ui.components.ImagePickerDialog
import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.theme.*

/** 编辑个人资料屏幕 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(initialData: ProfileEditData = ProfileEditData()) {
    val navController = LocalNavController.current
    val context = LocalContext.current

    // 使用 FormState 管理表单状态
    val nameState =
        rememberRequiredFieldState(
            initialValue = initialData.name,
            errorMessage = "昵称不能为空",
            validators = listOf(FormValidators.maxLength(20))
        )
    val headlineState = rememberFormFieldState(initialData.headline)
    val bioState = rememberFormFieldState(initialData.bio)
    val locationState = rememberFormFieldState(initialData.location)
    val professionState = rememberFormFieldState(initialData.profession)
    val companyState = rememberFormFieldState(initialData.company)

    val formState =
        rememberFormState(
            nameState,
            headlineState,
            bioState,
            locationState,
            professionState,
            companyState
        )

    var avatarUrl by remember { mutableStateOf(initialData.avatarUrl) }

    // 图片选择对话框状态
    var showImagePicker by remember { mutableStateOf(false) }

    // 职业列表
    val professionList = remember {
        listOf(
            "学生",
            "软件工程师",
            "产品经理",
            "设计师",
            "运营",
            "市场营销",
            "人力资源",
            "财务",
            "法务",
            "医生",
            "教师",
            "律师",
            "记者",
            "作家",
            "摄影师",
            "创业者",
            "自由职业",
            "其他"
        )
    }

    // 2级联动状态 - 行业
    var industry by remember { mutableStateOf(listOf<String>()) }

    // 3级联动状态 - 家乡
    var hometown by remember { mutableStateOf(listOf<String>()) }

    // 2级联动数据
    val industryOptions = remember {
        CascadeOptions(
            level1 =
                listOf(
                    CascadeItem(
                        "互联网",
                        listOf(
                            CascadeItem("研发"),
                            CascadeItem("产品"),
                            CascadeItem("设计"),
                            CascadeItem("运营")
                        )
                    ),
                    CascadeItem(
                        "金融",
                        listOf(
                            CascadeItem("银行"),
                            CascadeItem("基金"),
                            CascadeItem("保险"),
                            CascadeItem("信托")
                        )
                    ),
                    CascadeItem(
                        "医疗",
                        listOf(
                            CascadeItem("临床"),
                            CascadeItem("护理"),
                            CascadeItem("药剂"),
                            CascadeItem("公卫")
                        )
                    ),
                    CascadeItem(
                        "教育",
                        listOf(
                            CascadeItem("K12"),
                            CascadeItem("高等教育"),
                            CascadeItem("职业培训")
                        )
                    )
                )
        )
    }

    // 3级联动数据
    val hometownOptions = remember {
        CascadeOptions(
            level1 =
                listOf(
                    CascadeItem(
                        "北京市",
                        listOf(
                            CascadeItem(
                                "市辖区",
                                listOf(
                                    CascadeItem("朝阳区"),
                                    CascadeItem("海淀区"),
                                    CascadeItem("东城区"),
                                    CascadeItem("西城区")
                                )
                            )
                        )
                    ),
                    CascadeItem(
                        "上海市",
                        listOf(
                            CascadeItem(
                                "市辖区",
                                listOf(
                                    CascadeItem("浦东新区"),
                                    CascadeItem("黄浦区"),
                                    CascadeItem("徐汇区"),
                                    CascadeItem("静安区")
                                )
                            )
                        )
                    ),
                    CascadeItem(
                        "浙江省",
                        listOf(
                            CascadeItem(
                                "杭州市",
                                listOf(
                                    CascadeItem("西湖区"),
                                    CascadeItem("上城区"),
                                    CascadeItem("余杭区")
                                )
                            ),
                            CascadeItem(
                                "宁波市",
                                listOf(
                                    CascadeItem("海曙区"),
                                    CascadeItem("江北区"),
                                    CascadeItem("鄞州区")
                                )
                            )
                        )
                    ),
                    CascadeItem(
                        "广东省",
                        listOf(
                            CascadeItem(
                                "广州市",
                                listOf(
                                    CascadeItem("天河区"),
                                    CascadeItem("越秀区"),
                                    CascadeItem("海珠区")
                                )
                            ),
                            CascadeItem(
                                "深圳市",
                                listOf(
                                    CascadeItem("南山区"),
                                    CascadeItem("福田区"),
                                    CascadeItem("罗湖区")
                                )
                            )
                        )
                    )
                )
        )
    }

    // 3级联动测试 - 教育背景（长文字测试）
    var education by remember { mutableStateOf(listOf<String>()) }
    val educationOptions = remember {
        CascadeOptions(
            level1 =
                listOf(
                    CascadeItem(
                        "本科及以上学历",
                        listOf(
                            CascadeItem(
                                "计算机科学与技术专业",
                                listOf(
                                    CascadeItem("人工智能与机器学习方向"),
                                    CascadeItem("软件工程与系统架构方向"),
                                    CascadeItem("网络安全与信息保护方向")
                                )
                            ),
                            CascadeItem(
                                "电子信息工程专业",
                                listOf(
                                    CascadeItem("通信与信号处理方向"),
                                    CascadeItem("集成电路设计方向"),
                                    CascadeItem("嵌入式系统开发方向")
                                )
                            )
                        )
                    ),
                    CascadeItem(
                        "硕士研究生学历",
                        listOf(
                            CascadeItem(
                                "工商管理学硕士MBA",
                                listOf(
                                    CascadeItem("企业战略与创新管理"),
                                    CascadeItem("金融与资本运营管理"),
                                    CascadeItem("市场营销与品牌管理")
                                )
                            ),
                            CascadeItem(
                                "法律专业硕士JM",
                                listOf(
                                    CascadeItem("民商法与经济法方向"),
                                    CascadeItem("国际法与知识产权方向"),
                                    CascadeItem("刑事法律与诉讼方向")
                                )
                            )
                        )
                    ),
                    CascadeItem(
                        "博士研究生学历",
                        listOf(
                            CascadeItem(
                                "理学博士学位PhD",
                                listOf(
                                    CascadeItem("理论物理与量子计算"),
                                    CascadeItem("生物医学与基因工程"),
                                    CascadeItem("材料科学与纳米技术")
                                )
                            )
                        )
                    )
                )
        )
    }

    // 新增字段 state
    val ageState = rememberFormFieldState()
    var birthday by remember { mutableStateOf<Long?>(null) }
    var rangeStart by remember { mutableStateOf<Long?>(null) }
    var rangeEnd by remember { mutableStateOf<Long?>(null) }
    var customMood by remember { mutableStateOf("") } // 自定义心情选择

    // 图片上传状态
    var uploadedImages by remember { mutableStateOf(listOf<Uri>()) }

    // 监听是否有修改
    var hasChanges by remember { mutableStateOf(false) }

    // 检测变化
    LaunchedEffect(
        nameState.value,
        headlineState.value,
        bioState.value,
        locationState.value,
        professionState.value,
        companyState.value
    ) {
        hasChanges =
            nameState.value != initialData.name ||
                    headlineState.value != initialData.headline ||
                    bioState.value != initialData.bio ||
                    locationState.value != initialData.location ||
                    professionState.value != initialData.profession ||
                    companyState.value != initialData.company
    }

    Scaffold(
        topBar = {
            CommonAppBar(
                title = "编辑个人资料",
                // onBackClick use default (debounced)
                actions = {
                    TextButton(
                        onClick = {
                            // 统一校验
                            if (!formState.validateAll()) {
                                return@TextButton
                            }

                            // 校验通过，保存
                            makeText(context, "保存成功", android.widget.Toast.LENGTH_SHORT)
                                .show()
                            navController.popBackStack()
                        },
                        enabled = true // 只要有变化就可以点击
                    ) {
                        Text(
                            text = "保存",
                            color =
                                if (hasChanges) ZhihuBlue
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
        ) {
            // 头像编辑区域
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(
                            brush =
                                androidx.compose.ui.graphics.Brush
                                    .verticalGradient(
                                        colors =
                                            listOf(
                                                ZhihuBlue.copy(
                                                    alpha =
                                                        0.1f
                                                ),
                                                MaterialTheme
                                                    .colorScheme
                                                    .surface
                                            )
                                    )
                        )
                        .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.clickable { showImagePicker = true }) {
                    AsyncImage(
                        model = avatarUrl.ifEmpty { "https://picsum.photos/seed/profile/200" },
                        contentDescription = "头像",
                        modifier =
                            Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(
                                    4.dp,
                                    ZhihuBlue.copy(alpha = 0.3f),
                                    CircleShape
                                ),
                        contentScale = ContentScale.Crop
                    )

                    // 相机图标
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(ZhihuBlue)
                                .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "更换头像",
                            tint = Color.White,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 编辑字段列表
            val formConfig = FormFieldConfig(
                labelStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                rowHeight = 56.dp,
                clearButtonMode = FormClearButtonMode.Never,
                pickerIconColor = ZhihuBlue
            )

            ProvideFormFieldConfig(config = formConfig) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                FormTextField(
                    label = "昵称",
                    value = nameState.value,
                    onValueChange = nameState::onValueChange,
                    placeholder = "请输入昵称",
                    isRequired = true,
                    maxLength = 20,
                    errorMessage = nameState.errorMessage,
                    // 测试自定义配置：蓝色加粗标签和文本，增高行高
                    labelStyle = MaterialTheme.typography.bodyLarge.copy(color = ZhihuBlue, fontWeight = FontWeight.Bold),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = ZhihuBlue),
                    rowHeight = 60.dp
                )

                FormTextField(
                    label = "一句话介绍",
                    value = headlineState.value,
                    onValueChange = headlineState::onValueChange,
                    placeholder = "用一句话介绍自己",
                    maxLength = 50,
                    errorMessage = headlineState.errorMessage
                )

                FormTextField(
                    label = "居住地",
                    value = locationState.value,
                    onValueChange = locationState::onValueChange,
                    placeholder = "如：北京",
                    icon = Icons.Outlined.LocationOn,
                    showCharCount = false, // 不需要显示字数
                    errorMessage = locationState.errorMessage
                )

                FormPickerField(
                    label = "职业",
                    value = professionState.value,
                    options = professionList,
                    onValueChange = { professionState.onValueChange(it) },
                    placeholder = "请选择职业",
                    pickerTitle = "选择职业",
                    icon = Icons.Outlined.Work,
                    // 测试自定义配置：红色标签
                    labelStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.Red)
                )

                // 2级联动测试
                FormCascadePickerField(
                    label = "行业领域",
                    value = industry,
                    options = industryOptions,
                    onValueChange = { industry = it },
                    placeholder = "选择行业 (2级联动)",
                    pickerTitle = "选择行业领域",
                    separator = " - ",
                    icon = Icons.Outlined.Category
                )

                FormTextField(
                    label = "公司/组织",
                    value = companyState.value,
                    onValueChange = companyState::onValueChange,
                    placeholder = "如：某某科技有限公司",
                    icon = Icons.Outlined.Business,
                    showCharCount = false, // 不需要显示字数
                    errorMessage = companyState.errorMessage
                )

                // 3级联动测试
                FormCascadePickerField(
                    label = "家乡",
                    value = hometown,
                    options = hometownOptions,
                    onValueChange = { hometown = it },
                    placeholder = "选择家乡 (3级联动)",
                    pickerTitle = "选择家乡地区",
                    separator = " / ",
                    icon = Icons.Outlined.Home
                )

                // 3级联动测试 - 长文字
                FormCascadePickerField(
                    label = "教育背景",
                    value = education,
                    options = educationOptions,
                    onValueChange = { education = it },
                    placeholder = "选择教育背景 (长文字测试)",
                    pickerTitle = "选择教育背景",
                    separator = " > ",
                    icon = Icons.Outlined.School,
                    displayMode = FormTextDisplayMode.EllipsisStart
                )

                // 数字输入测试 (年龄)
                FormNumberField(
                    label = "年龄",
                    value = ageState.value,
                    onValueChange = ageState::onValueChange,
                    placeholder = "限制 0-150 岁",
                    maxValue = 150.0,
                    errorMessage = ageState.errorMessage
                )

                // 日期选择测试 (生日)
                FormDatePickerField(
                    label = "生日",
                    value = birthday,
                    onValueChange = { birthday = it },
                    placeholder = "选择出生日期"
                )

                // 日期范围测试 (经历)
                FormDateRangePickerField(
                    label = "项目经历",
                    startDate = rangeStart,
                    endDate = rangeEnd,
                    onValueChange = { start, end ->
                        rangeStart = start
                        rangeEnd = end
                    }
                )

                // 自定义 BottomSheet 内容测试
                FormCustomPickerField(
                    label = "今日心情",
                    value = customMood,
                    placeholder = "点击选择心情 (Custom Sheet)",
                    pickerTitle = "选择今日心情",
                    onClear = { customMood = "" },
                    content = {
                        Column(modifier = Modifier.padding(16.dp)) {
                            listOf("开心 😄", "难过 😭", "平静 😐", "愤怒 😡").forEach { mood ->
                                Text(
                                    text = mood,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                customMood = mood
                                                // 可以在这里做自动关闭逻辑，或者点击确定关闭
                                            }
                                            .padding(vertical = 12.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color =
                                        if (customMood == mood) ZhihuBlue
                                        else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
            }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 个人简介（多行）
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "个人简介",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "${bioState.value.length}/200",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                ) {
                    if (bioState.value.isEmpty()) {
                        Text(
                            text = "介绍一下你自己吧...",
                            style = MaterialTheme.typography.bodyMedium,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = 0.6f
                                )
                        )
                    }

                    BasicTextField(
                        value = bioState.value,
                        onValueChange = { if (it.length <= 200) bioState.onValueChange(it) },
                        modifier = Modifier.fillMaxSize(),
                        textStyle =
                            MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                        cursorBrush = SolidColor(ZhihuBlue)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 图片上传区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                FormImagePickerField(
                    label = "相册展示",
                    images = uploadedImages,
                    onImagesChange = { uploadedImages = it },
                    maxImages = 9,
                    columnsPerRow = 4
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // 图片选择对话框
    ImagePickerDialog(
        isVisible = showImagePicker,
        onDismiss = { showImagePicker = false },
        onImageSelected = { uri ->
            uri?.let {
                // 更新头像URL（实际应用中需要上传到服务器）
                avatarUrl = it.toString()
                hasChanges = true
                ToastManager.success("头像已更新")
            }
        }
    )
}

/** 个人资料编辑数据 */
data class ProfileEditData(
    val name: String = "",
    val headline: String = "",
    val bio: String = "",
    val location: String = "",
    val profession: String = "",
    val company: String = "",
    val avatarUrl: String = ""
)
