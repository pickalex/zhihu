# 知乎 App 仿制版

这是一个使用现代 Android 技术栈仿制的知乎 App，用于学习原生 Android 开发。

## 📱 功能特性

### 已实现功能

- ✅ **首页 Feed 流** - 关注、推荐、热榜三个 Tab
- ✅ **热榜** - 展示热门话题，支持下拉刷新
- ✅ **回答详情** - 查看完整回答内容、点赞、收藏、评论
- ✅ **搜索功能** - 搜索问题，搜索历史记录、热门搜索
- ✅ **消息通知** - 赞同、评论、关注等通知展示
- ✅ **个人中心** - 用户信息、回答列表、收藏列表
- ✅ **设置页面** - 深色模式切换、缓存清理等
- ✅ **本地缓存** - 使用 Room 数据库缓存数据
- ✅ **离线支持** - 优先显示缓存数据

## 🛠 技术栈

| 技术                         | 说明                                 |
| ---------------------------- | ------------------------------------ |
| **Kotlin**                   | 100% Kotlin 编写                     |
| **Jetpack Compose**          | 声明式 UI 框架                       |
| **Material Design 3**        | 现代化 UI 设计规范                   |
| **Hilt**                     | 依赖注入框架                         |
| **Room**                     | 本地数据库                           |
| **Retrofit + OkHttp**        | 网络请求（模拟数据）                 |
| **Coil**                     | 图片加载库                           |
| **Navigation Compose**       | 页面导航                             |
| **DataStore**                | 键值对存储（替代 SharedPreferences） |
| **Kotlin Coroutines + Flow** | 异步和响应式编程                     |
| **KSP**                      | Kotlin Symbol Processing             |

## 📁 项目架构

```
app/src/main/java/com/example/zhihu/
├── ZhihuApplication.kt          # Application 类
├── MainActivity.kt              # 主 Activity
├── data/                        # 数据层
│   ├── datastore/              # DataStore 偏好设置
│   │   └── UserPreferences.kt
│   ├── local/                  # 本地数据
│   │   ├── ZhihuDatabase.kt    # Room 数据库
│   │   ├── dao/                # 数据访问对象
│   │   └── entity/             # 数据库实体
│   ├── remote/                 # 远程数据
│   │   ├── api/               # Retrofit API
│   │   ├── model/             # 网络数据模型
│   │   ├── DataMapper.kt      # 数据转换器
│   │   └── MockDataProvider.kt # 模拟数据
│   └── repository/             # Repository 层
├── di/                          # Hilt 依赖注入模块
│   ├── DatabaseModule.kt
│   └── NetworkModule.kt
└── ui/                          # UI 层
    ├── components/             # 可复用组件
    │   ├── FeedCard.kt        # Feed 卡片
    │   ├── HotListItem.kt     # 热榜条目
    │   ├── CommentItem.kt     # 评论项
    │   └── ...
    ├── navigation/            # 导航配置
    │   └── ZhihuNavGraph.kt
    ├── screens/               # 页面屏幕
    │   ├── MainScreen.kt      # 主页面（底部导航）
    │   ├── HomeScreen.kt      # 首页
    │   ├── SearchScreen.kt    # 搜索页
    │   ├── AnswerDetailScreen.kt
    │   ├── ProfileScreen.kt   # 个人中心
    │   └── SettingsScreen.kt  # 设置页
    ├── theme/                 # 主题配置
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    └── viewmodel/             # ViewModel
        ├── HomeViewModel.kt
        ├── HotListViewModel.kt
        ├── SearchViewModel.kt
        └── ...
```

## 🏗 架构模式

本项目采用 **MVVM (Model-View-ViewModel)** 架构模式：

```
┌─────────────────────────────────────────────────────────┐
│                        UI Layer                          │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐  │
│  │   Screens   │    │  Components │    │   Theme     │  │
│  └──────┬──────┘    └─────────────┘    └─────────────┘  │
│         │                                                │
│         ▼                                                │
│  ┌─────────────────────────────────────────────────────┐│
│  │                   ViewModels                        ││
│  │  (StateFlow, UiState, Events)                       ││
│  └──────┬──────────────────────────────────────────────┘│
└─────────┼───────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────┐
│                      Domain Layer                        │
│  ┌─────────────────────────────────────────────────────┐│
│  │                   Repositories                      ││
│  │  (Single source of truth)                           ││
│  └──────┬──────────────────────────────┬───────────────┘│
└─────────┼──────────────────────────────┼────────────────┘
          │                              │
          ▼                              ▼
┌─────────────────────────┐   ┌─────────────────────────┐
│      Local Data         │   │      Remote Data        │
│  ┌─────────────────┐    │   │  ┌─────────────────┐    │
│  │   Room Database │    │   │  │   Retrofit API  │    │
│  │   DataStore     │    │   │  │   Mock Data     │    │
│  └─────────────────┘    │   │  └─────────────────┘    │
└─────────────────────────┘   └─────────────────────────┘
```

## 🔧 关键技术点学习

### 1. Hilt 依赖注入

```kotlin
// Application 类标注 @HiltAndroidApp
@HiltAndroidApp
class ZhihuApplication : Application()

// Activity 标注 @AndroidEntryPoint
@AndroidEntryPoint
class MainActivity : ComponentActivity()

// ViewModel 使用 @HiltViewModel
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val feedRepository: FeedRepository
) : ViewModel()
```

### 2. Room 数据库

```kotlin
// Entity 定义
@Entity(tableName = "answers")
data class AnswerEntity(
    @PrimaryKey val id: String,
    val title: String,
    // ...
)

// DAO 接口
@Dao
interface AnswerDao {
    @Query("SELECT * FROM answers")
    fun getAllAnswers(): Flow<List<AnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswers(answers: List<AnswerEntity>)
}

// Database
@Database(entities = [AnswerEntity::class], version = 1)
abstract class ZhihuDatabase : RoomDatabase()
```

### 3. Compose UI

```kotlin
@Composable
fun FeedCard(
    answer: AnswerEntity,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.clickable(onClick = onCardClick)) {
        Column {
            Text(text = answer.title)
            // ...
        }
    }
}
```

### 4. StateFlow + Compose

```kotlin
// ViewModel
class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    fun refreshFeed() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // ...
        }
    }
}

// Compose Screen
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        LoadingIndicator()
    } else {
        FeedList(feeds = uiState.feeds)
    }
}
```

### 5. Navigation Compose

```kotlin
@Composable
fun ZhihuNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = Routes.MAIN) {
        composable(Routes.MAIN) { MainScreen() }
        composable(
            route = "answer/{answerId}",
            arguments = listOf(navArgument("answerId") { type = NavType.StringType })
        ) {
            AnswerDetailScreen()
        }
    }
}
```

## 🚀 运行项目

1. 使用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. 连接 Android 设备或启动模拟器
4. 点击 Run 按钮运行项目

## 📝 注意事项

- 本项目使用模拟数据，没有连接真实后端 API
- 所有图片使用 [Lorem Picsum](https://picsum.photos/) 随机图片服务
- 项目主要用于学习目的，展示各种 Android 开发技术的使用方式

## 🎓 学习资源

- [Jetpack Compose 官方文档](https://developer.android.com/jetpack/compose)
- [Hilt 依赖注入](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room 数据库](https://developer.android.com/training/data-storage/room)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)
- [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)

## 📄 License

MIT License
