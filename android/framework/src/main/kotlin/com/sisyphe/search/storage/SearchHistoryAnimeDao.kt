package com.sisyphe.search.storage


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchHistoryAnimeDao : SearchHistoryBaseDao<SearchHistoryAnimeEntity> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    override fun insert(searchHistoryEntity: SearchHistoryAnimeEntity)

    @Query("UPDATE SearchHistoryAnimeEntity SET updateTime = :currentTime WHERE ID = :id")
    override fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchHistoryAnimeEntity WHERE keyword = :keyWord")
    override fun queryWith(keyWord: String): MutableList<SearchHistoryAnimeEntity>

    @Query("SELECT * FROM SearchHistoryAnimeEntity ORDER BY updateTime DESC LIMIT 20")
    override fun queryAll(): MutableList<SearchHistoryAnimeEntity>

    @Query("DELETE FROM SearchHistoryAnimeEntity WHERE keyword = :keyWord")
    override fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchHistoryAnimeEntity WHERE id > 0")
    override fun clear()

    suspend fun insertIfNoExist(searchHistoryEntity: SearchHistoryAnimeEntity) {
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
            insert(SearchHistoryAnimeEntity(keyword = keyWord))
        }
    }

    suspend fun searchKeyWord(searchHistoryEntity: SearchHistoryAnimeEntity) {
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