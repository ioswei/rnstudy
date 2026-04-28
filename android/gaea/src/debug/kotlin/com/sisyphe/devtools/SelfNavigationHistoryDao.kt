package com.sisyphe.devtools

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SelfNavigationHistoryItem::class], version = 1)
abstract class SelfNavigationHistoryDatabase : RoomDatabase() {
    abstract fun selfNavigationHistoryDao(): SelfNavigationHistoryDao
}

@Dao
interface SelfNavigationHistoryDao {

    @Query("SELECT * FROM self_navigation_history_item ORDER BY hot")
    fun getAll(): List<SelfNavigationHistoryItem>

    @Insert
    fun insert(item: SelfNavigationHistoryItem)

    @Query("DELETE FROM self_navigation_history_item WHERE uid = :id")
    fun delete(id: Int): Int

    @Query("UPDATE self_navigation_history_item SET hot = :hot WHERE uid = :id")
    fun updateById(id: Int, hot: Int)
}

@Entity(tableName = "self_navigation_history_item")
data class SelfNavigationHistoryItem(

    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,

    @ColumnInfo(name = "module_name")
    val moduleName: String,

    @ColumnInfo(name = "props")
    val props: String?,

    @ColumnInfo(name = "hot")
    val hot: Int = 0
)

fun selfNavigationHistoryDB(context: Context) = Room.databaseBuilder(
    context,
    SelfNavigationHistoryDatabase::class.java,
    "self-navigation-history"
).build()