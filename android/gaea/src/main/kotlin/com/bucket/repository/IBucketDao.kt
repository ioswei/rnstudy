package com.bucket.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
internal interface IBucketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bucketTableField: BucketTableField)

    @Query("SELECT * FROM table_bucket")
    suspend fun query(): List<BucketTableField>

    @Query("SELECT * FROM table_bucket WHERE bucket_unique = :unique")
    suspend fun query(unique: String): List<BucketTableField>

    @Query("SELECT COUNT(*) FROM table_bucket WHERE bucket_url = :url")
    suspend fun count(url: String): Int

    @Query("DELETE FROM table_bucket WHERE id > 0")
    suspend fun delete(): Int

    @Update
    suspend fun update(bucketTableField: BucketTableField): Int
}