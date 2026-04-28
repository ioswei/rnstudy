package com.sisyphe.mobile.activity.ai.repository

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 会话表
 */
@Entity(tableName = "ai_conversation_entity")
data class AiConversationEntity(

    /**
     * 主键
     */
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    /**
     * 会话标题
     */
    @ColumnInfo(name = "title")
    val title: String = "",

    /**
     * 会话摘要
     */
    @ColumnInfo(name = "summary")
    val summary: String = "",

    /**
     * 用户 id
     */
    @ColumnInfo(name = "user_id")
    val userId: String = "",

    /**
     * 消息体
     */
    @ColumnInfo(name = "message_body")
    val messageBody: String = "",

    /**
     * 会话创建时间
     */
    @ColumnInfo(name = "create_time")
    val createTime: Date = Date(),

    /**
     * 会话更新时间
     */
    @ColumnInfo(name = "update_time")
    val updateTime: Date = Date(),
)