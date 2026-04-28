package com.sisyphe.mobile.repository

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.bucket.repository.Converters
import java.util.Date

/**
 * 调色盘缓存表
 */
@Entity(tableName = "palette_color")
@TypeConverters(Converters::class)
data class PaletteColorTable(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    /**
     * 远程图片链接地址
     */
    @ColumnInfo(name = "remote_url")
    val remoteUrl: String = "",

    /**
     * 调色盘色值
     */
    @ColumnInfo(name = "palette_color_enum")
    val paletteColorEnum: PaletteColorEnum = PaletteColorEnum.DEFAULT,

    /**
     * 创建时间
     */
    @ColumnInfo(name = "create_time")
    val createTime: Date = Date(),

    /**
     * 上次使用时间
     */
    @ColumnInfo(name = "last_use_time")
    var lastUseTime: Date = Date(),

    /**
     * 使用次数
     */
    @ColumnInfo(name = "use_count")
    var useCount: Int = 1,
) {

    enum class PaletteColorEnum {
        A,
        B,
        C,
        D,
        E,
        F,
        G,
        H,
        I,
        J,
        DEFAULT,
    }
}