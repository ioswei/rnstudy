package com.sisyphe.framework.workmanager.viewModel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.pojo.order.response.UploadFileResponse
import com.sisyphe.gaea.pojo.response.CalendarScanResponse
import com.sisyphe.gaea.pojo.response.GetOrcTextResponse
import com.sisyphe.gaea.provider.FileOperatorProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileOperatorViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: FileOperatorProvider

    @Inject
    lateinit var executor: IExecutor

    fun uploadFile(file: File): MutableLiveData<RemoteWrapResponse<UploadFileResponse>> {
        return MutableLiveData<RemoteWrapResponse<UploadFileResponse>>().also {
            viewModelScope.launch {
                val compressByteArray = compressImage(file, 10)
                val response = executor.run(
                    UploadFileResponse.serializer(),
                    provider.upload(
                        fileName = file.name,
                        fileExtension = file.splitExtension(),
                        byteArray = compressByteArray
                    )
                )
                it.value = response
            }
        }
    }

    fun uploadUserImage(file: File): MutableLiveData<RemoteWrapResponse<UploadFileResponse>> {
        return MutableLiveData<RemoteWrapResponse<UploadFileResponse>>().also {
            viewModelScope.launch {
                val compressByteArray = compressImage(file, 1)
                val response = executor.run(
                    UploadFileResponse.serializer(),
                    provider.upload(
                        fileName = file.name,
                        fileExtension = file.splitExtension(),
                        byteArray = compressByteArray
                    )
                )
                it.value = response
            }
        }
    }


    fun uploadFile2UnLogin(file: File): MutableLiveData<RemoteWrapResponse<UploadFileResponse>> {
        return MutableLiveData<RemoteWrapResponse<UploadFileResponse>>().also {
            viewModelScope.launch {
                val compressByteArray = compressImage(file, 10)
                val response = executor.run(
                    UploadFileResponse.serializer(),
                    provider.upload2UnLogin(
                        fileName = file.name,
                        fileExtension = file.splitExtension(),
                        byteArray =compressByteArray
                    )
                )
                it.value = response
            }
        }
    }

    fun getOrcText(file: File): MutableLiveData<RemoteWrapResponse<GetOrcTextResponse>> {
        return MutableLiveData<RemoteWrapResponse<GetOrcTextResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    GetOrcTextResponse.serializer(),
                    provider.getOrcText(
                        fileName = file.name,
                        fileExtension = file.splitExtension(),
                        byteArray = file.readBytes()
                    )
                )
                it.value = response
            }
        }
    }

    fun getCalendarScan(file: File): MutableLiveData<RemoteWrapResponse<CalendarScanResponse>> {
        return MutableLiveData<RemoteWrapResponse<CalendarScanResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(
                    CalendarScanResponse.serializer(),
                    provider.getCalendarScan(
                        fileName = file.name,
                        fileExtension = file.splitExtension(),
                        byteArray = file.readBytes()
                    )
                )
                it.value = response
            }
        }
    }

    fun uploadFile(bitmap: Bitmap): MutableLiveData<RemoteWrapResponse<UploadFileResponse>> {
        return MutableLiveData<RemoteWrapResponse<UploadFileResponse>>().also {
            viewModelScope.launch {
                val response =
                    executor.run(
                        UploadFileResponse.serializer(),
                        provider.upload(
                            fileName = "${bitmap.hashCode()}.png",
                            fileExtension = "png",
                            byteArray = bitmap.toByteArray()
                        )
                    )
                it.value = response
            }
        }
    }

    fun uploadFile2NoSensitive(bitmap: Bitmap): MutableLiveData<RemoteWrapResponse<UploadFileResponse>> {
        return MutableLiveData<RemoteWrapResponse<UploadFileResponse>>().also {
            viewModelScope.launch {
                val response =
                    executor.run(
                        UploadFileResponse.serializer(),
                        provider.uploadFile2NoSensitive(
                            fileName = "${bitmap.hashCode()}.png",
                            fileExtension = "png",
                            byteArray = bitmap.toByteArray()
                        )
                    )
                it.value = response
            }
        }
    }

    /**
     * 下载文件
     *
     * @param url 文件地址
     * @param extension 文件后缀，如果为空则文件没有后缀
     */
    fun downloadFile(url: String, extension: String = ""): MutableLiveData<File> {
        return MutableLiveData<File>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val executor = provider.downloadFile(url)
                val response = executor.execute()
                if (response.isSuccessful && 200 == response.code()) {
                    val file = response.body()
                    withContext(Dispatchers.Main) {
                        if (true == file?.exists()) {
                            if (extension.isNotEmpty()) {
                                val destinationFile = File("${file.absolutePath}.$extension")
                                if (file.renameTo(destinationFile)) {
                                    it.value = destinationFile
                                    file.delete()
                                } else {
                                    it.value = file
                                }
                            } else {
                                it.value = file
                            }
                        } else {
                            it.value = null
                        }
                    }
                }
            }
        }
    }

    /**
     * 将图片转成字节数组
     */
    private fun Bitmap.toByteArray(): ByteArray {
        val baos = ByteArrayOutputStream()
        this.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        return baos.toByteArray()
    }

    private fun File.splitExtension(): String {
        return name.replace("${nameWithoutExtension}.", "")
    }


    private fun compressImage(file: File, maxSizeInMb: Int): ByteArray {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        val outputStream = ByteArrayOutputStream()
        var compressQuality = 100
        var streamLength: Int

        // 首先进行一次初始压缩
        bitmap.compress(Bitmap.CompressFormat.JPEG, compressQuality, outputStream)
        streamLength = outputStream.size()

        // 如果初始压缩后仍然大于目标大小，则继续压缩
        while (streamLength / 1024 > maxSizeInMb * 1024 && compressQuality > 5) {
            compressQuality -= 5
            outputStream.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, compressQuality, outputStream)
            streamLength = outputStream.size()
        }

        return outputStream.toByteArray()
    }
}