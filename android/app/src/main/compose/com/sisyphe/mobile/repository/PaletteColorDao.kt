package com.sisyphe.mobile.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PaletteColorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(paletteColorTable: PaletteColorTable)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(paletteColorTable: PaletteColorTable): Int

    /**
     * 查询数据总长度
     */
    @Query("SELECT COUNT(*) FROM palette_color")
    suspend fun count(): Int

    /**
     * 按条件查询数据长度
     */
    @Query("SELECT COUNT(*) FROM palette_color WHERE remote_url = :url")
    suspend fun count(url: String): Int

    @Query("SELECT * FROM palette_color WHERE remote_url = :url LIMIT 1")
    suspend fun query(url: String): PaletteColorTable?
}