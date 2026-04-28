package com.sisyphe.mirror.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchGoodsHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(searchGoodsHistoryEntity: SearchGoodsHistoryEntity)

    @Query("UPDATE MirrorSearchGoodsHistory SET updateTime = :currentTime WHERE ID = :id")
    fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM MirrorSearchGoodsHistory WHERE keyword = :keyWord")
    fun queryWith(keyWord: String): MutableList<SearchGoodsHistoryEntity>

    @Query("SELECT * FROM MirrorSearchGoodsHistory ORDER BY updateTime DESC LIMIT 10")
    fun queryAll(): MutableList<SearchGoodsHistoryEntity>

    @Query("DELETE FROM MirrorSearchGoodsHistory WHERE keyword = :keyWord")
    fun deleteWith(keyWord: String)

    @Query("DELETE FROM MirrorSearchGoodsHistory WHERE id > 0")
    fun clear()

    suspend fun insertIfNoExist(searchGoodsHistoryEntity: SearchGoodsHistoryEntity) {
        val keyWord = searchGoodsHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isEmpty()) {
                insert(searchGoodsHistoryEntity)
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
            insert(SearchGoodsHistoryEntity(keyword = keyWord))
        }
    }

}