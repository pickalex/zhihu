package com.example.zhihu

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.navigation.compose.rememberNavController
import com.example.zhihu.data.datastore.UserPreferences
import com.example.zhihu.ui.components.CupertinoProgressIndicator
import com.example.zhihu.ui.components.ToastHost
import com.example.zhihu.ui.navigation.LocalNavController
import com.example.zhihu.ui.navigation.Routes
import com.example.zhihu.ui.navigation.ZhihuNavGraph
import com.example.zhihu.ui.theme.ZhihuTheme
import com.example.zhihu.util.LocalizedContent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 知乎 App 主 Activity (Main Activity)
 *
 * 这是应用程序的入口点 (Entry Point)。 在 Android 中，Activity 是用户交互的主要容器。
 *
 * @AndroidEntryPoint: 这是 Hilt 依赖注入框架的注解。 它告诉 Hilt 这个 Activity 需要接收依赖注入（例如下面的 userPreferences）。
 * 如果没有这个注解，@Inject 将不会工作。
 *
 * 注意：使用 AppCompatActivity 而非 ComponentActivity， 这是 Per-App Language Preferences
 * (AppCompatDelegate.setApplicationLocales) 正常工作的必要条件。
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    // @Inject: 告诉 Hilt 我们主要使用 UserPreferences 这个类的实例。
    // Hilt 会自动创建并赋值给这个变量，我们不需要手动 new UserPreferences()。
    // UserPreferences 用于读取用户的设置，比如是否登录、是否开启深色模式。
    @Inject lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // enableEdgeToEdge: 开启全面屏模式（边缘到边缘）。
        // 这允许应用的内容延伸到状态栏（顶部时间电量栏）和导航栏（底部横条）的后面，
        // 提供更加沉浸式的视觉体验。
        enableEdgeToEdge()

        // setContent: 这是 Jetpack Compose 的入口。
        // 在这里我们不再使用传统的 XML 布局 (setContentView(R.layout...))，
        // 而是直接使用 Kotlin 代码 (Composable 函数) 来定义 UI。
        setContent {
            // collectAsState: 这是一个非常重要的函数。
            // 它将 Kotlin 的 Flow (数据流) 转换为 Compose 的 State (状态)。
            // 当 userPreferences.isDarkMode 发出新值时，isDarkMode 变量会自动更新，
            // 并且依赖这个变量的 UI 会自动重新刷新 (Recompose)。
            // initial = false: 在 Flow 发出第一个值之前的默认值。
            val isDarkMode by userPreferences.isDarkMode.collectAsState(initial = false)

            // ZhihuTheme: 这是我们自定义的主题组件 (定义在 Theme.kt 中)。
            // 它负责应用全局的颜色、字体、形状等样式。
            // 我们将 isDarkMode 传递给它，让它自动切换深色/浅色主题的颜色方案。
            ZhihuTheme(darkTheme = isDarkMode) {

                // LocalizedContent: 提供响应式的语言切换
                // 通过观察 LanguageManager.currentLanguageTag 状态，在语言变化时触发重组
                // 配合 manifest 中的 configChanges，Activity 不会重建，实现无闪烁切换
                LocalizedContent {

                    // 为什么要这样做？(Why do this?)
                    // 这里我们要强制控制应用的字体缩放比例 (Font Scale)。
                    // 系统允许用户并在设置中调整字体大小，如果字体过大，可能会导致我们精心设计的布局错乱。
                    // 通过 LocalDensity，我们可以获取当前的屏幕密度信息。
                    val density = LocalDensity.current

                    // remember: 用于在 Recomposition (重组/刷新) 期间保存对象。
                    // 只有当 keys (这里是 density) 发生变化时，block 中的代码才会重新执行。
                    val customDensity =
                            remember(density) {
                                // Density: 创建一个新的密度对象。
                                // density.density: 保持屏幕像素密度不变。
                                // fontScale = 1.0f: 强制字体缩放比例为 1.0 (标准大小)，忽略系统的设置。
                                Density(density.density, fontScale = 1.0f)
                            }
                    val navController = rememberNavController()

                    // CompositionLocalProvider: 这是一个强大的机制，用于在组件树中隐式传递数据。
                    // 这里我们将系统默认的 LocalDensity 替换成了我们自定义的 customDensity。
                    // 这样，Surface 及其内部的所有组件都会使用我们定义的 1.0f 字体缩放。
                    CompositionLocalProvider(
                            LocalDensity provides customDensity,
                            LocalNavController provides navController
                    ) {

                        // Surface: Material Design 的基础容器。
                        // 它设置了背景颜色 (color) 和内容颜色。
                        // fillMaxSize(): 这是一个 Modifier (修饰符)，告诉 Surface 占满整个屏幕空间。
                        Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.background
                        ) {

                            // 使用 Box 包裹内容，以便在顶层放置 ToastHost
                            Box(modifier = Modifier.fillMaxSize()) {
                                // 监听登录状态
                                // 这也是一个 Flow 转 State 的过程。
                                // initial = null: 初始值为 null，表示我们还不知道用户是否登录 (正在读取中)。
                                val isLoggedInState =
                                        userPreferences.isLoggedIn.collectAsState(initial = null)
                                val isLoggedIn = isLoggedInState.value

                                // 逻辑判断：
                                // 1. 如果 isLoggedIn 为 null，说明还在读取 DataStore，显示加载圈。
                                // 2. 如果不为 null，说明读取完毕，根据 true/false 决定显示主页还是登录页。
                                if (isLoggedIn == null) {
                                    // Box: 一个简单的堆叠布局容器。
                                    // contentAlignment = Alignment.Center: 让内部的内容居中显示。
                                    Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                    ) {
                                        // CupertinoProgressIndicator: iOS 风格的加载进度条
                                        CupertinoProgressIndicator()
                                    }
                                } else {
                                    // rememberNavController: 创建并记住 NavController。
                                    // NavController 是 Navigation 组件的核心，负责页面的跳转和返回栈管理。

                                    // 决定初始页面 (Start Destination)
                                    // 如果已登录 -> Routes.MAIN (主页)
                                    // 如果未登录 -> Routes.LOGIN (登录页)
                                    val startDestination =
                                            if (isLoggedIn) Routes.MAIN else Routes.LOGIN

                                    // ZhihuNavGraph: 这是我们定义的导航及其路由表 (在 ZhihuNavGraph.kt 中)。
                                    // 我们将 navController 和 startDestination 传给它，
                                    // 让它负责根据路由渲染对应的屏幕。
                                    // CompositionLocalProvider: 将 navController 提供给全局
                                    // 这样任何子组件都可以通过 LocalNavController.current 访问到它。
                                    ZhihuNavGraph(
                                            navController = navController,
                                            startDestination = startDestination,
                                            userPreferences = userPreferences
                                    )
                                }

                                // ToastHost: 全局 Toast 通知，放在最上层
                                ToastHost()
                            }
                        }
                    }
                } // 关闭 LocalizedContent
            }
        }
    }
}
