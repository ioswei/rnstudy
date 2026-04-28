package com.sisyphe.search.storage


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SearchHistoryChildrenDao : SearchHistoryBaseDao<SearchHistoryChildrenEntity> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    override fun insert(searchHistoryEntity: SearchHistoryChildrenEntity)

    @Query("UPDATE SearchHistoryChildrenEntity SET updateTime = :currentTime WHERE ID = :id")
    override fun update(id: Long, currentTime: Long)

    @Query("SELECT * FROM SearchHistoryChildrenEntity WHERE keyword = :keyWord")
    override fun queryWith(keyWord: String): MutableList<SearchHistoryChildrenEntity>

    @Query("SELECT * FROM SearchHistoryChildrenEntity ORDER BY updateTime DESC LIMIT 20")
    override fun queryAll(): MutableList<SearchHistoryChildrenEntity>

    @Query("DELETE FROM SearchHistoryChildrenEntity WHERE keyword = :keyWord")
    override fun deleteWith(keyWord: String)

    @Query("DELETE FROM SearchHistoryChildrenEntity WHERE id > 0")
    override fun clear()

    suspend fun insertIfNoExist(searchHistoryEntity: SearchHistoryChildrenEntity) {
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
            insert(SearchHistoryChildrenEntity(keyword = keyWord))
        }
    }

    suspend fun searchKeyWord(searchHistoryEntity: SearchHistoryChildrenEntity) {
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