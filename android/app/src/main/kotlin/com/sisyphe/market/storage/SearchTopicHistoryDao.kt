package com.sisyphe.market.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchTopicHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(searchHistoryEntity: SearchTopicHistoryEntity)

    @Query("UPDATE SearchTopicHistory SET updateTime = :currentTime WHERE ID = :id")
    fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchTopicHistory WHERE keyword = :keyWord")
    fun queryWith(keyWord: String): MutableList<SearchTopicHistoryEntity>

    @Query("SELECT * FROM SearchTopicHistory ORDER BY updateTime DESC LIMIT 10")
    fun queryAll(): MutableList<SearchTopicHistoryEntity>

    @Query("DELETE FROM SearchTopicHistory WHERE keyword = :keyWord")
    fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchTopicHistory WHERE id > 0")
    fun clear()

    suspend fun insertIfNoExist(searchHistoryEntity: SearchTopicHistoryEntity) {
        val keyWord = searchHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isEmpty()) {
                insert(searchHistoryEntity)
            } else if (dataList.size > 0) {
                val entity = dataList[0]
                update(entity.id, System.currentTimeMillis())
            }
        }
    }

    /**
     * 将历史记录移动到顶层
     */
    suspend fun deleteOriginInsertNew(keyWord: String) {
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isNotEmpty()) {
                deleteWith(keyWord)
            }
            insert(SearchTopicHistoryEntity(keyword = keyWord))
        }
    }
}