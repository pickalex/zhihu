package com.example.zhihu.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.zhihu.ui.screens.*
import com.example.zhihu.ui.components.QRCodeScannerScreen

object Routes {
    const val MAIN = "main"
    const val SEARCH = "search"
    const val NOTIFICATION = "notification"
    const val SETTINGS = "settings"
    const val EDIT_PROFILE = "edit_profile"
    const val ANSWER_DETAIL = "answer/{answerId}"
    const val USER_PROFILE = "user/{userId}"
    const val LOGIN = "login"
    const val REGISTER = "register"
    
    // Create content routes
    const val CREATE_QUESTION = "create_question"
    const val CREATE_ANSWER = "create_answer"
    const val CREATE_ARTICLE = "create_article"
    const val CREATE_IDEA = "create_idea"
    
    // Settings sub-routes
    const val ACCOUNT_SETTINGS = "account_settings"
    const val PRIVACY_SETTINGS = "privacy_settings"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val LANGUAGE_SETTINGS = "language_settings"
    const val ABOUT = "about"
    
    // Profile sub-routes
    const val CREATOR_CENTER = "creator_center"
    const val BROWSING_HISTORY = "browsing_history"
    const val MY_FAVORITES = "my_favorites"
    const val MY_LIKES = "my_likes"
    const val OFFLINE_DOWNLOADS = "offline_downloads"
    const val MY_BOOKSHELF = "my_bookshelf"
    const val MY_COURSES = "my_courses"
    const val HELP_FEEDBACK = "help_feedback"
    const val PRIVACY_POLICY = "privacy_policy"
    
    // Social routes
    const val FOLLOWERS_LIST = "followers_list"
    const val FOLLOWING_LIST = "following_list"
    const val MESSAGE_LIST = "message_list"
    const val PRIVATE_MESSAGE = "private_message/{userId}"
    
    // Scanner route
    const val QR_SCANNER = "qr_scanner"
    
    fun answerDetail(answerId: String) = "answer/$answerId"
    fun userProfile(userId: String) = "user/$userId"
    fun privateMessage(userId: String) = "private_message/$userId"
}

@Composable
fun ZhihuNavGraph(
    navController: NavHostController,
    startDestination: String = Routes.MAIN,
    userPreferences: com.example.zhihu.data.datastore.UserPreferences? = null
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.MAIN) {
            MainScreen()
        }
        
        composable(Routes.SEARCH) {
            SearchScreen()
        }
        
        // 二维码扫描全屏页面
        composable(Routes.QR_SCANNER) {
            QRCodeScannerScreen(
                onScanResult = { result ->
                    navController.navigateUp()
                    // 处理扫描结果 - 可以是URL或用户ID等
                    if (result.startsWith("http")) {
                        // TODO: 打开浏览器或内部页面
                    } else {
                        navController.navigate(Routes.userProfile(result))
                    }
                },
                onDismiss = {
                    navController.popBackStack()
                },
                onPickFromGallery = {
                    // TODO: 从相册选择图片并识别二维码
                }
            )
        }
        
        composable(Routes.NOTIFICATION) {
            NotificationScreen(
                onBackClick = { navController.navigateUp() },
                onNotificationClick = { navController.navigate(Routes.answerDetail(it)) }
            )
        }
        
        composable(
            route = Routes.ANSWER_DETAIL,
            arguments = listOf(
                navArgument("answerId") { type = NavType.StringType }
            )
        ) {
            AnswerDetailScreen()
        }
        
        composable(
            route = Routes.USER_PROFILE,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType }
            )
        ) {
            ProfileScreen()
        }
        
        composable(Routes.EDIT_PROFILE) {
            EditProfileScreen()
        }
        
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }

        composable(Routes.LOGIN) {
            LoginScreen()
        }

        composable(Routes.REGISTER) {
            RegisterScreen()
        }

        composable(Routes.CREATE_QUESTION) {
            CreateQuestionScreen()
        }

        composable(Routes.CREATE_ANSWER) {
            CreateAnswerScreen()
        }

        composable(Routes.CREATE_ARTICLE) {
            CreateArticleScreen()
        }

        composable(Routes.CREATE_IDEA) {
            CreateIdeaScreen()
        }

        composable(Routes.ACCOUNT_SETTINGS) { AccountSettingsScreen() }
        composable(Routes.PRIVACY_SETTINGS) { PrivacySettingsScreen() }
        composable(Routes.NOTIFICATION_SETTINGS) { NotificationSettingsScreen() }
        composable(Routes.LANGUAGE_SETTINGS) { 
            LanguageSettingsScreen(userPreferences = userPreferences) 
        }
        composable(Routes.ABOUT) { AboutScreen() }

        composable(Routes.CREATOR_CENTER) { CreatorCenterScreen() }
        composable(Routes.BROWSING_HISTORY) { BrowsingHistoryScreen() }
        composable(Routes.MY_FAVORITES) { MyFavoritesScreen() }
        composable(Routes.MY_LIKES) { MyLikesScreen() }
        composable(Routes.OFFLINE_DOWNLOADS) { OfflineDownloadsScreen() }
        composable(Routes.MY_BOOKSHELF) { MyBookshelfScreen() }
        composable(Routes.MY_COURSES) { MyCoursesScreen() }
        composable(Routes.HELP_FEEDBACK) { HelpFeedbackScreen() }
        composable(Routes.PRIVACY_POLICY) { PrivacyPolicyScreen() }

        composable(Routes.FOLLOWERS_LIST) { FollowersListScreen() }
        composable(Routes.FOLLOWING_LIST) { FollowingListScreen() }
        composable(Routes.MESSAGE_LIST) { MessageListScreen() }

        composable(
            route = Routes.PRIVATE_MESSAGE,
            arguments = listOf(
                navArgument("userId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            PrivateMessageScreen(userId = userId)
        }
    }
}
