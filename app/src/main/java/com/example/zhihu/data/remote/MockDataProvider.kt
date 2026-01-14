package com.example.zhihu.data.remote

import com.example.zhihu.data.local.entity.*
import kotlin.random.Random

/**
 * 模拟数据提供者
 * 由于没有真实后端，使用模拟数据来演示 App 功能
 */
object MockDataProvider {
    
    private val avatars = listOf(
        "https://picsum.photos/seed/user1/200",
        "https://picsum.photos/seed/user2/200",
        "https://picsum.photos/seed/user3/200",
        "https://picsum.photos/seed/user4/200",
        "https://picsum.photos/seed/user5/200",
        "https://picsum.photos/seed/user6/200",
        "https://picsum.photos/seed/user7/200",
        "https://picsum.photos/seed/user8/200"
    )
    
    private val userNames = listOf(
        "张三", "李四", "王五", "赵六", "钱七", "孙八",
        "周九", "吴十", "郑十一", "王小明", "李华",
        "程序员小王", "产品经理小张", "设计师小李"
    )
    
    private val headlines = listOf(
        "前端开发工程师",
        "产品经理，关注用户体验",
        "后端开发，热爱技术",
        "Android 开发者",
        "iOS 开发工程师",
        "全栈工程师",
        "数据分析师",
        "机器学习研究员",
        "创业者，终身学习者",
        "自由职业者",
        "学生，正在学习中"
    )
    
    private val questionTitles = listOf(
        "如何看待 2024 年 Android 开发的发展趋势？",
        "Jetpack Compose 和传统 View 系统相比有哪些优势？",
        "作为程序员，有哪些必备的效率工具推荐？",
        "如何从零开始学习 Kotlin 语言？",
        "大厂面试一般会问哪些 Android 相关的问题？",
        "如何理解 MVVM 架构模式？",
        "Room 数据库和 SQLite 有什么区别？",
        "什么是依赖注入？Hilt 是如何实现的？",
        "如何优化 Android 应用的启动速度？",
        "协程和 RxJava 应该如何选择？",
        "如何设计一个高性能的 RecyclerView？",
        "有哪些值得关注的 Android 开源项目？",
        "如何成为一名优秀的 Android 开发者？",
        "Flutter 和原生开发应该如何选择？",
        "如何理解 Android 的 Handler 消息机制？",
        "年轻人应该如何规划自己的职业发展？",
        "如何培养良好的学习习惯？",
        "有哪些让你相见恨晚的高效学习方法？",
        "程序员如何保持持续学习的动力？",
        "如何看待「35岁程序员危机」这个说法？",
        "远程办公对工作效率有什么影响？",
        "如何平衡工作与生活？",
        "读书对一个人的成长有多重要？",
        "如何提高自己的表达能力？",
        "有哪些越早知道越好的人生道理？",
        "如何看待当前的AI技术发展？",
        "ChatGPT 会取代程序员吗？",
        "机器学习入门应该学习哪些知识？",
        "Python 和 Java 哪个更适合初学者？",
        "如何评价 Kotlin Multiplatform？"
    )
    
    private val answerContents = listOf(
        """
        这是一个很好的问题。作为一名从业多年的 Android 开发者，我想从以下几个方面来回答：
        
        **1. Jetpack Compose 将成为主流**
        
        Google 已经明确表示 Compose 是 Android UI 开发的未来。越来越多的公司开始在新项目中采用 Compose，老项目也在逐步迁移。Compose 的声明式 UI 开发模式确实能够显著提高开发效率。
        
        **2. Kotlin 优先**
        
        Kotlin 作为 Android 开发的首选语言已经是既定事实。如果你还在使用 Java，建议尽快学习 Kotlin，它能让你的代码更加简洁、安全。
        
        **3. 架构规范化**
        
        Google 推荐的应用架构（Clean Architecture + MVVM）已经被广泛接受。Hilt 作为官方推荐的依赖注入框架，配合 ViewModel、LiveData/Flow，能够构建出可维护性很高的应用。
        
        希望我的回答对你有所帮助！
        """.trimIndent(),
        
        """
        关于这个问题，我有一些个人见解想分享：
        
        首先，要明确一点，技术选型没有绝对的好坏之分，关键是要根据项目需求和团队情况来决定。
        
        **从学习成本来看：**
        - 如果团队成员对响应式编程比较熟悉，那么学习曲线会相对平缓
        - 建议从官方文档开始，配合一些优质的教程和开源项目来学习
        
        **从实际应用来看：**
        - 新项目推荐直接使用新技术栈
        - 老项目可以采用渐进式迁移的策略
        
        总之，保持学习的心态，跟上技术发展的步伐是最重要的。
        """.trimIndent(),
        
        """
        我来分享一下我的经验：
        
        作为一个工作了5年的Android开发，我认为最重要的是打好基础。很多人追求新技术，但往往忽视了基础知识的重要性。
        
        **建议学习路线：**
        
        1. Java/Kotlin 基础语法
        2. Android 四大组件
        3. View 绑定和布局
        4. 网络请求和数据存储
        5. 多线程和并发
        6. 架构模式（MVC -> MVP -> MVVM）
        7. Jetpack 组件
        8. 性能优化
        
        希望对你有帮助，欢迎继续交流！
        """.trimIndent()
    )
    
    private val topicNames = listOf(
        "Android 开发", "Kotlin", "Jetpack Compose", "移动开发",
        "编程", "技术", "程序员", "软件工程", "互联网",
        "架构设计", "性能优化", "开源项目"
    )
    
    /**
     * 生成模拟用户
     */
    fun generateUsers(count: Int = 10): List<UserEntity> {
        return (1..count).map { index ->
            UserEntity(
                id = "user_$index",
                name = userNames.random(),
                avatarUrl = avatars.random(),
                headline = headlines.random(),
                followerCount = Random.nextInt(100, 100000),
                followingCount = Random.nextInt(10, 1000),
                answerCount = Random.nextInt(0, 500),
                articleCount = Random.nextInt(0, 100),
                isFollowed = Random.nextBoolean(),
                gender = Random.nextInt(0, 3)
            )
        }
    }
    
    /**
     * 生成当前用户（已登录用户）
     */
    fun generateCurrentUser(): UserEntity {
        return UserEntity(
            id = "current_user",
            name = "知乎用户",
            avatarUrl = "https://picsum.photos/seed/current/200",
            headline = "Android 开发者，热爱技术",
            followerCount = 1234,
            followingCount = 567,
            answerCount = 89,
            articleCount = 12
        )
    }
    
    /**
     * 生成模拟问题
     */
    fun generateQuestions(count: Int = 20): List<QuestionEntity> {
        val users = generateUsers(5)
        return (1..count).map { index ->
            val user = users.random()
            QuestionEntity(
                id = "question_$index",
                title = questionTitles[index % questionTitles.size],
                content = "这是问题的详细描述内容...",
                authorId = user.id,
                authorName = user.name,
                authorAvatar = user.avatarUrl,
                answerCount = Random.nextInt(1, 500),
                followerCount = Random.nextInt(10, 5000),
                viewCount = Random.nextInt(100, 100000),
                topicNames = topicNames.shuffled().take(Random.nextInt(1, 4)).joinToString(","),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 30L * 24 * 60 * 60 * 1000)
            )
        }
    }
    
    /**
     * 生成模拟回答
     */
    fun generateAnswers(count: Int = 30, startIndex: Int = 0): List<AnswerEntity> {
        val users = generateUsers(8)
        val questions = generateQuestions(10)
        return (1..count).map { index ->
            val user = users.random()
            val question = questions.random()
            val content = answerContents.random()
            val finalIndex = startIndex + index
            AnswerEntity(
                id = "answer_$finalIndex",
                questionId = question.id,
                questionTitle = question.title,
                content = content,
                excerpt = content.take(100) + "...",
                authorId = user.id,
                authorName = user.name,
                authorAvatar = user.avatarUrl,
                authorHeadline = headlines.random(),
                voteUpCount = Random.nextInt(0, 10000),
                commentCount = Random.nextInt(0, 500),
                isVotedUp = Random.nextBoolean(),
                isFavorited = Random.nextBoolean(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 7L * 24 * 60 * 60 * 1000)
            )
        }
    }
    
    /**
     * 生成热榜数据
     */
    fun generateHotList(count: Int = 50): List<HotListEntity> {
        val questions = generateQuestions(count)
        val labels = listOf("新", "热", "沸", null, null, null) // null 表示没有标签
        return questions.mapIndexed { index, question ->
            HotListEntity(
                id = "hot_$index",
                rank = index + 1,
                title = question.title,
                excerpt = "这是热榜话题的简介，描述了话题的核心内容和讨论要点...",
                imageUrl = if (Random.nextBoolean()) "https://picsum.photos/seed/hot$index/400/300" else null,
                hotValue = Random.nextLong(1000000, 50000000),
                answerCount = question.answerCount,
                questionId = question.id,
                labelType = labels.random()
            )
        }
    }
    
    /**
     * 生成评论
     */
    fun generateComments(targetId: String, count: Int = 20): List<CommentEntity> {
        val users = generateUsers(10)
        return (1..count).map { index ->
            val user = users.random()
            CommentEntity(
                id = "comment_${targetId}_$index",
                targetId = targetId,
                targetType = "answer",
                content = listOf(
                    "说得太好了，学到了！",
                    "这个观点很有道理",
                    "感谢分享，非常有帮助",
                    "能详细讲讲吗？",
                    "我有不同的看法...",
                    "收藏了，以后慢慢看",
                    "终于有人说出了我想说的话",
                    "这正是我一直想了解的",
                    "👍👍👍",
                    "受益匪浅"
                ).random(),
                authorId = user.id,
                authorName = user.name,
                authorAvatar = user.avatarUrl,
                likeCount = Random.nextInt(0, 1000),
                replyCount = Random.nextInt(0, 50),
                isLiked = Random.nextBoolean(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 24L * 60 * 60 * 1000)
            )
        }
    }
    
    /**
     * 生成通知
     */
    fun generateNotifications(count: Int = 15): List<NotificationEntity> {
        val users = generateUsers(5)
        val types = listOf("like", "comment", "follow", "system")
        return (1..count).map { index ->
            val user = users.random()
            val type = types.random()
            NotificationEntity(
                id = "notification_$index",
                type = type,
                title = when (type) {
                    "like" -> "${user.name} 赞了你的回答"
                    "comment" -> "${user.name} 评论了你的回答"
                    "follow" -> "${user.name} 关注了你"
                    else -> "系统通知"
                },
                content = when (type) {
                    "like" -> "你的回答「如何看待...」收到了 ${user.name} 的赞同"
                    "comment" -> "\"这个观点很有道理，学到了！\""
                    "follow" -> "${user.name} 开始关注你"
                    else -> "知乎社区规范更新，请查看详情"
                },
                senderAvatar = user.avatarUrl,
                senderName = user.name,
                isRead = Random.nextBoolean(),
                createdAt = System.currentTimeMillis() - Random.nextLong(0, 7L * 24 * 60 * 60 * 1000)
            )
        }
    }
    
    /**
     * 生成话题
     */
    fun generateTopics(count: Int = 20): List<TopicEntity> {
        return topicNames.take(count).mapIndexed { index, name ->
            TopicEntity(
                id = "topic_$index",
                name = name,
                avatarUrl = "https://picsum.photos/seed/topic$index/200",
                introduction = "这是关于「$name」的话题，汇集了该领域的精彩问答和讨论。",
                questionCount = Random.nextInt(1000, 100000),
                followerCount = Random.nextInt(10000, 1000000),
                isFollowed = Random.nextBoolean()
            )
        }
    }
}
