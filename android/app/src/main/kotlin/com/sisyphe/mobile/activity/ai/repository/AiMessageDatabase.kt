package com.sisyphe.mobile.activity.ai.repository

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.Date

@Database(
    entities = [AiConversationEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
internal abstract class AiMessageDatabase : RoomDatabase() {

    override fun internalInitInvalidationTracker(db: SupportSQLiteDatabase) {
        super.internalInitInvalidationTracker(db)
        db.execSQL("PRAGMA foreign_keys = ON")
    }

    abstract fun aiMessageDao(): AiMessageDao
}

internal fun aiMessageDao(application: Application) = run {
    Room.databaseBuilder(
        application,
        AiMessageDatabase::class.java,
        "ai-message-snapshot.db"
    )
        .fallbackToDestructiveMigration()
        .build().aiMessageDao()
}

internal class Converters {

    @TypeConverter
    fun fromTimestamp(value: Long): Date {
        return Date(value)
    }

    @TypeConverter
    fun dateToTimestamp(date: Date): Long {
        return date.time
    }
}