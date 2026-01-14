package com.example.zhihu.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.zhihu.data.local.dao.*
import com.example.zhihu.data.local.entity.*

/**
 * 知乎 App Room 数据库
 */
@Database(
    entities = [
        UserEntity::class,
        QuestionEntity::class,
        AnswerEntity::class,
        TopicEntity::class,
        HotListEntity::class,
        CommentEntity::class,
        NotificationEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZhihuDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun questionDao(): QuestionDao
    abstract fun answerDao(): AnswerDao
    abstract fun topicDao(): TopicDao
    abstract fun hotListDao(): HotListDao
    abstract fun commentDao(): CommentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    
    companion object {
        const val DATABASE_NAME = "zhihu_database"
    }
}
