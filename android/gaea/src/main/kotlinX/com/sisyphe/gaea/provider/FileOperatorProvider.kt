package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.order.response.UploadFileResponse
import com.sisyphe.gaea.pojo.response.CalendarScanResponse
import com.sisyphe.gaea.pojo.response.GetOrcTextResponse
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileOperatorProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    suspend fun upload(fileName: String, fileExtension: String, byteArray: ByteArray): Call<UploadFileResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileOperatorApi.uploadFile(MultipartBody.Builder().apply {
                setType(MultipartBody.FORM)
                addFormDataPart("file", fileName, byteArray.toRequestBody("image/$fileExtension".toMediaType(), 0, byteArray.size))
            }.build())
        }
    }

    suspend fun uploadFile2NoSensitive(fileName: String, fileExtension: String, byteArray: ByteArray): Call<UploadFileResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileOperatorApi.uploadFile2NoSensitive(MultipartBody.Builder().apply {
                setType(MultipartBody.FORM)
                addFormDataPart("file", fileName, byteArray.toRequestBody("image/$fileExtension".toMediaType(), 0, byteArray.size))
            }.build())
        }
    }

    suspend fun upload2UnLogin(fileName: String, fileExtension: String, byteArray: ByteArray): Call<UploadFileResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileOperatorApi.uploadFile2UnLogin(MultipartBody.Builder().apply {
                setType(MultipartBody.FORM)
                addFormDataPart("file", fileName, byteArray.toRequestBody("image/$fileExtension".toMediaType(), 0, byteArray.size))
            }.build())
        }
    }

    suspend fun getOrcText(fileName: String, fileExtension: String, byteArray: ByteArray): Call<GetOrcTextResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileOperatorApi.getOrcText(MultipartBody.Builder().apply {
                setType(MultipartBody.FORM)
                addFormDataPart("file", fileName, byteArray.toRequestBody("image/$fileExtension".toMediaType(), 0, byteArray.size))
            }.build())
        }
    }

    suspend fun getCalendarScan(fileName: String, fileExtension: String, byteArray: ByteArray): Call<CalendarScanResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileOperatorApi.getCalendarScan(MultipartBody.Builder().apply {
                setType(MultipartBody.FORM)
                addFormDataPart("file", fileName, byteArray.toRequestBody("image/$fileExtension".toMediaType(), 0, byteArray.size))
            }.build())
        }
    }

    suspend fun downloadFile(url: String): Call<File> {
        return withContext(Dispatchers.IO) {
            retrofitClient.fileDownloadOperatorApi.downloadFile(url)
        }
    }
}