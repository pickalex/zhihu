package com.example.zhihu

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 知乎 App Application 类
 * 使用 @HiltAndroidApp 注解启用 Hilt 依赖注入
 */
@HiltAndroidApp
class ZhihuApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // 初始化全局配置
    }
}
