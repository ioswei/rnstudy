package com.bucket.repository

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

@Database(
    entities = [BucketTableField::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(Converters::class)
internal abstract class BucketDatabase : RoomDatabase() {
    abstract fun bucketDao(): IBucketDao
}

internal fun bucketDao(application: Application) = run {
    Room.databaseBuilder(
        application.applicationContext,
        BucketDatabase::class.java,
        "database-bucket"
    ).build().bucketDao()
}

class Converters {

    @TypeConverter
    fun fromTimestamp(value: Long): Date {
        return Date(value)
    }

    @TypeConverter
    fun dateToTimestamp(date: Date): Long {
        return date.time
    }
}