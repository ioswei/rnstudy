package com.sisyphe.search.storage


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchChildrenHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(searchHistoryEntity: SearchHistoryEntity)

    @Query("UPDATE SearchHistory SET updateTime = :currentTime WHERE ID = :id")
    fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchHistory WHERE keyword = :keyWord")
    fun queryWith(keyWord: String): MutableList<SearchHistoryEntity>

    @Query("SELECT * FROM SearchHistory ORDER BY updateTime DESC LIMIT 20")
    fun queryAll(): MutableList<SearchHistoryEntity>

    @Query("DELETE FROM SearchHistory WHERE keyword = :keyWord")
    fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchHistory WHERE id > 0")
    fun clear()

    suspend fun insertIfNoExist(searchHistoryEntity: SearchHistoryEntity) {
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
            insert(SearchHistoryEntity(keyword = keyWord))
        }
    }

    suspend fun searchKeyWord(searchHistoryEntity: SearchHistoryEntity) {
        val keyWord = searchHistoryEntity.keyword
        if (keyWord.isNotEmpty()) {
            val dataList = queryWith(keyWord)
            if (dataList.isNotEmpty()) {
                deleteWith(keyWord)
            }
            insert(searchHistoryEntity)
        }
    }

}