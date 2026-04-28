package com.sisyphe.mobile.activity.ai.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface AiMessageDao {

    /**
     * 查询会话列表数据
     */
    @Query("SELECT * FROM ai_conversation_entity ORDER BY create_time DESC")
    suspend fun queryConversation(): List<AiConversationEntity>

    /**
     * 查询会话数据
     */
    @Query("SELECT * FROM ai_conversation_entity WHERE id = :conversationId LIMIT 1")
    suspend fun queryConversation(conversationId: Long): AiConversationEntity?

    /**
     * 插入会话数据
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConversation(groupEntity: AiConversationEntity): Long

    /**
     * 更新会话数据
     */
    @Update
    suspend fun updateConversation(entity: AiConversationEntity)

    /**
     * 删除会话数据
     */
    @Query("DELETE FROM ai_conversation_entity WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: Long): Int

    /**
     * 清空会话数据
     */
    @Query("DELETE FROM ai_conversation_entity WHERE id > 0")
    suspend fun emptyConversation(): Int

    /**
     * 查询会话长度
     */
    @Query("SELECT COUNT(*) FROM ai_conversation_entity")
    suspend fun queryConversationCount(): Int

    @Transaction
    suspend fun insertOrUpdate(entity: AiConversationEntity) {
        val aiMessageEntity = queryConversation(entity.id)
        if (null != aiMessageEntity) {
            updateConversation(
                aiMessageEntity.copy(
                    messageBody = entity.messageBody,
                    updateTime = entity.updateTime
                )
            )
        } else {
            insertConversation(entity)
        }
    }
}