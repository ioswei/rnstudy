package com.sisyphe.search.storage

interface SearchHistoryBaseDao<T: SearchHistoryBaseEntity> {

    fun insert(t: T)

    fun update(id: Long, currentTime: Long)

    fun queryWith(keyWord: String): MutableList<T>

    fun queryAll(): MutableList<T>

    fun deleteWith(keyWord: String)

    fun clear()

}