package com.sisyphe.search.storage


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchHistoryCulturalDao : SearchHistoryBaseDao<SearchHistoryCulturalEntity> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    override fun insert(searchHistoryEntity: SearchHistoryCulturalEntity)

    @Query("UPDATE SearchHistoryCulturalEntity SET updateTime = :currentTime WHERE ID = :id")
    override fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchHistoryCulturalEntity WHERE keyword = :keyWord")
    override fun queryWith(keyWord: String): MutableList<SearchHistoryCulturalEntity>

    @Query("SELECT * FROM SearchHistoryCulturalEntity ORDER BY updateTime DESC LIMIT 20")
    override fun queryAll(): MutableList<SearchHistoryCulturalEntity>

    @Query("DELETE FROM SearchHistoryCulturalEntity WHERE keyword = :keyWord")
    override fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchHistoryCulturalEntity WHERE id > 0")
    override fun clear()

    suspend fun insertIfNoExist(searchHistoryEntity: SearchHistoryCulturalEntity) {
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
            insert(SearchHistoryCulturalEntity(keyword = keyWord))
        }
    }

    suspend fun searchKeyWord(searchHistoryEntity: SearchHistoryCulturalEntity) {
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