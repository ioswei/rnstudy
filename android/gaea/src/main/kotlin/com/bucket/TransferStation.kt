package com.bucket

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bucket.Bucket.bucketDao
import com.bucket.repository.BucketTableField
import com.sisyphe.devtools.DevTools
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

internal object TransferStation : CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 创建桶
     */
    suspend fun createBucket(bucketSpacer: BucketSpacer) {
        withContext(Dispatchers.IO) {
            val spacerDir = when (bucketSpacer.bucketEnum) {
                BucketSpacer.BucketEnum.FONT -> {
                    File(Bucket.application.filesDir.absolutePath + "/fonts")
                }

                BucketSpacer.BucketEnum.IMAGE -> {
                    File(Bucket.application.filesDir.absolutePath + "/images")
                }

                BucketSpacer.BucketEnum.VIDEO -> {
                    File(Bucket.application.filesDir.absolutePath + "/videos")
                }

                BucketSpacer.BucketEnum.MUSIC -> {
                    File(Bucket.application.filesDir.absolutePath + "/musics")
                }

                BucketSpacer.BucketEnum.ZIP -> {
                    File(Bucket.application.filesDir.absolutePath + "/zips")
                }
            }

            if (!spacerDir.exists()) {
                spacerDir.mkdirs()
            }

            val fontFile = File(spacerDir.absolutePath + "/" + bucketSpacer.url.split("/").last())
//            if (!fontFile.exists()) {
//                fontFile.createNewFile()
//            }

            if (!Bucket.application.cacheDir.exists()) {
                Bucket.application.cacheDir.mkdirs()
            }

            saveSpacer(bucketSpacer, Bucket.application.cacheDir, fontFile)
        }
    }

    suspend fun getSpacer(unique: String): BucketTableField? {
        return withContext(Dispatchers.IO) {
            val bucketTableFieldList = bucketDao.query(unique)
            if (bucketTableFieldList.isNotEmpty()) {
                bucketTableFieldList[0]
            } else {
                null
            }
        }
    }

    /**
     * 存储
     */
    private suspend fun saveSpacer(bucketSpacer: BucketSpacer, cacheDir: File, fileDir: File) {
        withContext(Dispatchers.IO) {
            val count = bucketDao.count(bucketSpacer.url)
            if (0 == count) {
                bucketDao.insert(
                    BucketTableField(
                        remoteFileUrl = bucketSpacer.url,
                        fileName = fileDir.name,
                        cacheDirPath = cacheDir.absolutePath,
                        filePath = fileDir.absolutePath,
                        unique = bucketSpacer.unique
                    )
                )
            }
        }
    }

    /**
     * 获取文件的 md5 值
     */
    private fun getFileHash(file: File): String {
        val digest = MessageDigest.getInstance("MD5")
        val inputStream = FileInputStream(file)

        inputStream.use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }

        val hashBytes = digest.digest()
        return hashBytes.joinToString("") {
            String.format("%02x", it)
        }
    }

    /**
     * 线程池
     */
    private val threadPool by lazy { Executors.newFixedThreadPool(4) }

    /**
     * 启动批量下载
     */
    fun downloadBatch(lifecycleOwner: LifecycleOwner) {
        lifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            val bucketTableFieldList = bucketDao.query()
            bucketTableFieldList.forEach {
                withContext(threadPool.asCoroutineDispatcher()) {
                    val isExist = it.isExist
                    if (!isExist) {
                        val file = File(it.filePath)
                        try {
                            download(it, file)
                        } catch (e: Exception) {
                            trojan.exception(e)
                        } catch (e: RuntimeException) {
                            trojan.exception(e)
                        } catch (e: Error) {
                            trojan.exception(e)
                        }
                    }
                }
            }
        }
    }

    private val client by lazy {
        OkHttpClient.Builder()
            .proxy(DevTools.proxy())
            .connectTimeout(60L, TimeUnit.SECONDS)
            .callTimeout(60L, TimeUnit.SECONDS)
            .readTimeout(60L, TimeUnit.SECONDS)
            .writeTimeout(60L, TimeUnit.SECONDS)
            .build()
    }

    private suspend fun download(bucketTableField: BucketTableField, file: File) {
        val request = Request.Builder()
            .url(bucketTableField.remoteFileUrl)
            .build()

        val cacheDir = File(bucketTableField.cacheDirPath)
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }

        val cacheFile = File("${cacheDir.absolutePath}/${bucketTableField.fileName}")
        if (!cacheFile.exists()) {
            withContext(Dispatchers.IO) {
                cacheFile.createNewFile()
            }
        }

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Unexpected code $response")
            val responseBody = response.body ?: throw IOException("Empty response body")
            responseBody.byteStream().use { inputStream ->
                FileOutputStream(cacheFile).use { outputStream ->
                    inputStream.copyTo(outputStream)

                    if (cacheFile.exists() && 0L < cacheFile.length()) {
                        copyFile(cacheFile, file)

                        /* 清理缓存 */
                        if (cacheFile.exists()) {
                            cacheFile.delete()
                        }

                        withContext(Dispatchers.IO) {
                            bucketDao.update(
                                bucketTableField.copy(
                                    fileSize = file.length(),
                                    fileHash = getFileHash(file),
                                    isExist = file.exists() && 0L < file.length(),
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun copyFile(srcFile: File, destFile: File) {
    FileInputStream(srcFile).use { inputStream ->
        FileOutputStream(destFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }
}

fun isWIFIConnected(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val network = connectivityManager.activeNetwork
    val networkCapabilities = connectivityManager.getNetworkCapabilities(network)

    return true == networkCapabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
}
