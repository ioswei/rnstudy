package com.bucket.repository

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "table_bucket")
internal data class BucketTableField(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "bucket_url")
    val remoteFileUrl: String = "",

    @ColumnInfo(name = "bucket_name")
    val fileName: String = "",

    @ColumnInfo(name = "bucket_size")
    val fileSize: Long = 0L,

    @ColumnInfo(name = "bucket_hash")
    val fileHash: String = "",

    @ColumnInfo(name = "bucket_cache_path")
    val cacheDirPath: String = "",

    @ColumnInfo(name = "bucket_path")
    val filePath: String = "",

    @ColumnInfo(name = "is_exist")
    val isExist: Boolean = false,

    @ColumnInfo(name = "bucket_unique")
    val unique: String = "",

    @ColumnInfo(name = "create_time")
    val createTime: Date = Date(),
)