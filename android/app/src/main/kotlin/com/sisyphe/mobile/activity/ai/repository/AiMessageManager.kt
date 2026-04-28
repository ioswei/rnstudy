package com.sisyphe.mobile.activity.ai.repository

import android.app.Application

internal class AiMessageManager(application: Application) {

    private val aiMessageDao by lazy { aiMessageDao(application) }

    suspend fun saveConversation(aiConversationEntity: AiConversationEntity): Long {
        return aiMessageDao.insertConversation(aiConversationEntity)
    }

    suspend fun insertOrUpdateConversation(aiConversationEntity: AiConversationEntity) {
        aiMessageDao.insertOrUpdate(aiConversationEntity)
    }

    suspend fun queryConversationList(): List<AiConversationEntity> {
        return aiMessageDao.queryConversation()
    }

    suspend fun queryConversation(conversationId: Long): AiConversationEntity? {
        return aiMessageDao.queryConversation(conversationId)
    }

    suspend fun deleteConversation(conversationId: Long): Int {
        return aiMessageDao.deleteConversation(conversationId)
    }

    suspend fun emptyConversation(): Int {
        return aiMessageDao.emptyConversation()
    }

    suspend fun queryConversationCount(): Int {
        return aiMessageDao.queryConversationCount()
    }

    /**
     * 更新会话摘要
     */
    suspend fun updateConversationSummary(title: String, conversationId: Long) {
        val conversationEntity = aiMessageDao.queryConversation(conversationId)
        if (null != conversationEntity) {
            aiMessageDao.updateConversation(
                conversationEntity.copy(
                    title = title,
                )
            )
        }
    }
}