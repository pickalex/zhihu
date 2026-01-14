package com.example.zhihu.di

import android.content.Context
import androidx.room.Room
import com.example.zhihu.data.local.ZhihuDatabase
import com.example.zhihu.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据库依赖注入模块
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ZhihuDatabase {
        return Room.databaseBuilder(
            context,
            ZhihuDatabase::class.java,
            ZhihuDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    @Singleton
    fun provideUserDao(database: ZhihuDatabase): UserDao = database.userDao()
    
    @Provides
    @Singleton
    fun provideQuestionDao(database: ZhihuDatabase): QuestionDao = database.questionDao()
    
    @Provides
    @Singleton
    fun provideAnswerDao(database: ZhihuDatabase): AnswerDao = database.answerDao()
    
    @Provides
    @Singleton
    fun provideTopicDao(database: ZhihuDatabase): TopicDao = database.topicDao()
    
    @Provides
    @Singleton
    fun provideHotListDao(database: ZhihuDatabase): HotListDao = database.hotListDao()
    
    @Provides
    @Singleton
    fun provideCommentDao(database: ZhihuDatabase): CommentDao = database.commentDao()
    
    @Provides
    @Singleton
    fun provideNotificationDao(database: ZhihuDatabase): NotificationDao = database.notificationDao()
    
    @Provides
    @Singleton
    fun provideSearchHistoryDao(database: ZhihuDatabase): SearchHistoryDao = database.searchHistoryDao()
}
