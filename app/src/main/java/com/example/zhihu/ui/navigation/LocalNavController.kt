package com.example.zhihu.ui.navigation

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation.NavController

/**
 * Global CompositionLocal for NavController.
 * This allows any composable in the hierarchy to access the NavController
 * without passing it down as a parameter.
 *
 * Usage:
 * val navController = LocalNavController.current
 */
val LocalNavController = staticCompositionLocalOf<NavController> {
    error("No NavController provided")
}
