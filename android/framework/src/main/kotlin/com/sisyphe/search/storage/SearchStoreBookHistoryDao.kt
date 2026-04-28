package com.sisyphe.search.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchStoreBookHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(searchStoreBookHistoryEntity: SearchStoreBookHistoryEntity)

    @Query("UPDATE SearchStoreBookHistory SET updateTime = :currentTime WHERE ID = :id")
    fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchStoreBookHistory WHERE keyword = :keyWord")
    fun queryWith(keyWord: String): MutableList<SearchStoreBookHistoryEntity>

    @Query("SELECT * FROM SearchStoreBookHistory ORDER BY updateTime DESC LIMIT 20")
    fun queryAll(): MutableList<SearchStoreBookHistoryEntity>

    @Query("DELETE FROM SearchStoreBookHistory WHERE keyword = :keyWord")
    fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchStoreBookHistory WHERE id > 0")
    fun clear()

    suspend fun insertIfNoExist(searchStoreBookHistoryEntity: SearchStoreBookHistoryEntity) {
        val keyWord = searchStoreBookHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isNotEmpty()) {
                val entity = dataList[0]
                update(entity.id, System.currentTimeMillis())
            } else {
                insert(searchStoreBookHistoryEntity)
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
            insert(SearchStoreBookHistoryEntity(keyword = keyWord))
        }
    }

    suspend fun searchKeyWord(searchStoreBookHistoryEntity: SearchStoreBookHistoryEntity) {
        val keyWord = searchStoreBookHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isNotEmpty()) {
                deleteWith(keyWord)
            }
            insert(searchStoreBookHistoryEntity)
        }
    }

}