package com.bucket

import android.app.Application
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bucket.repository.IBucketDao
import com.bucket.repository.bucketDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object Bucket {

    internal lateinit var bucketDao: IBucketDao

    internal lateinit var application: Application

    fun register(application: Application) {
        if (!::application.isInitialized) {
            this.application = application
        }

        if (!::bucketDao.isInitialized) {
            bucketDao = bucketDao(application)
        }
    }

    fun collect(bucketSpacers: List<BucketSpacer>, appcompatActivity: AppCompatActivity) {
        appcompatActivity.lifecycleScope.launch(Dispatchers.IO) {
            bucketSpacers.forEach {
                TransferStation.createBucket(it)
            }

            withContext(Dispatchers.Main) {
                /* 收集完数据并且连接WIFI时即刻启动下载 */
                if (isWIFIConnected(appcompatActivity)) {
                    TransferStation.downloadBatch(appcompatActivity)
                }
            }
        }
    }

    fun extract(unique: String, lifecycleOwner: LifecycleOwner, extractSuccess: (filePath: String?) -> Unit) {
        lifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val bucketTableField = TransferStation.getSpacer(unique)

            withContext(Dispatchers.Main) {
                if (true == bucketTableField?.filePath?.isNotEmpty() && File(bucketTableField.filePath).exists()) {
                    extractSuccess(bucketTableField.filePath)
                } else {
                    extractSuccess(null)
                }
            }
        }
    }
}

data class BucketSpacer(
    /**
     * 远程文件地址
     */
    val url: String,
    /**
     * 远程文件类型
     */
    val bucketEnum: BucketEnum,
    /**
     * 远程文件索引唯一值（后期可通过该值匹配到文件详细信息）
     */
    val unique: String,
) {
    enum class BucketEnum {
        FONT,
        IMAGE,
        VIDEO,
        MUSIC,
        ZIP
    }
}