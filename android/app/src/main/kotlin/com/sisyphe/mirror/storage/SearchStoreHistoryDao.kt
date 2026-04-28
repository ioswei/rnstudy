package com.sisyphe.mirror.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchStoreHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(searchStoreHistoryEntity: SearchStoreHistoryEntity)

    @Query("UPDATE MirrorSearchStoreHistory SET updateTime = :currentTime WHERE ID = :id")
    fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM MirrorSearchStoreHistory WHERE keyword = :keyWord")
    fun queryWith(keyWord: String): MutableList<SearchStoreHistoryEntity>

    @Query("SELECT * FROM MirrorSearchStoreHistory ORDER BY updateTime DESC LIMIT 10")
    fun queryAll(): MutableList<SearchStoreHistoryEntity>

    @Query("DELETE FROM MirrorSearchStoreHistory WHERE keyword = :keyWord")
    fun deleteWith(keyWord: String)

    @Query("DELETE FROM MirrorSearchStoreHistory WHERE id > 0")
    fun clear()

    suspend fun insertIfNoExist(searchStoreHistoryEntity: SearchStoreHistoryEntity) {
        val keyWord = searchStoreHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isEmpty()) {
                insert(searchStoreHistoryEntity)
            } else if (dataList.size > 0) {
                update(dataList[0].id, System.currentTimeMillis())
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
            insert(SearchStoreHistoryEntity(keyword = keyWord))
        }
    }

}