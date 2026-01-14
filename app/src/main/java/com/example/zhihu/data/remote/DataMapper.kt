package com.example.zhihu.data.remote

import com.example.zhihu.data.local.entity.*
import com.example.zhihu.data.remote.model.*

/**
 * 数据转换器 - DTO 转 Entity
 */
object DataMapper {

    /**
     * 将一个 UserDto 实例转换为 UserEntity 实例。
     * 这是一个普通的扩展函数，需要一个 UserDto 对象来调用。
     * 用法: val entity = userDto.toEntity()
     */
    fun UserDto.toEntity(): UserEntity = UserEntity(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        headline = headline,
        followerCount = followerCount,
        followingCount = followingCount,
        answerCount = answerCount,
        articleCount = articleCount,
        isFollowed = isFollowed,
        gender = gender,
        badge = badge
    )

    /**
     * 为 UserDto 的伴生对象添加一个“静态”扩展函数。
     * 它不需要 UserDto 的实例，可以直接通过类名调用，
     * 用来创建一个预设的“游客”用户 DTO。
     * 用法: val guest = UserDto.createGuest()
     */
    fun UserDto.Companion.createGuest(): UserDto {
        return UserDto(
            id = "guest_001",
            name = "游客",
            avatarUrl = "https://pic1.zhimg.com/da8e974dc_xs.jpg", // 一个默认头像
            headline = "随便看看",
            followerCount = 0,
            followingCount = 0,
            answerCount = 0,
            articleCount = 0,
            isFollowed = false,
            gender = 0,
            badge = null
        )
    }

    fun QuestionDto.toEntity(): QuestionEntity = QuestionEntity(
        id = id,
        title = title,
        content = detail,
        authorId = author?.id ?: "",
        authorName = author?.name ?: "匿名用户",
        authorAvatar = author?.avatarUrl ?: "",
        answerCount = answerCount,
        followerCount = followerCount,
        viewCount = viewCount,
        isAnonymous = isAnonymous,
        topicIds = topics.joinToString(",") { it.id },
        topicNames = topics.joinToString(",") { it.name },
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun AnswerDto.toEntity(): AnswerEntity = AnswerEntity(
        id = id,
        questionId = question?.id ?: "",
        questionTitle = question?.title ?: "",
        content = content,
        excerpt = excerpt,
        authorId = author?.id ?: "",
        authorName = author?.name ?: "匿名用户",
        authorAvatar = author?.avatarUrl ?: "",
        authorHeadline = author?.headline ?: "",
        voteUpCount = voteUpCount,
        commentCount = commentCount,
        isVotedUp = isVotedUp,
        isFavorited = isFavorited,
        imageUrls = thumbnail ?: "",
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    fun TopicDto.toEntity(): TopicEntity = TopicEntity(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        introduction = introduction,
        questionCount = questionsCount,
        followerCount = followersCount,
        isFollowed = isFollowed
    )

    fun HotListDto.toEntity(): HotListEntity = HotListEntity(
        id = id,
        rank = rank,
        title = target.title,
        excerpt = target.excerpt,
        imageUrl = target.thumbnail,
        hotValue = 0,
        answerCount = target.answerCount,
        questionId = target.id,
        labelType = label?.type
    )

    fun CommentDto.toEntity(targetId: String, targetType: String): CommentEntity = CommentEntity(
        id = id,
        targetId = targetId,
        targetType = targetType,
        content = content,
        authorId = author.id,
        authorName = author.name,
        authorAvatar = author.avatarUrl,
        likeCount = likeCount,
        replyCount = replyCount,
        isLiked = isLiked,
        parentId = replyTo?.id,
        createdAt = createdAt
    )
}
