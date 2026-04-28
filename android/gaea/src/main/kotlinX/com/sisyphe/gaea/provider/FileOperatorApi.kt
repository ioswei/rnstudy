package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.order.response.UploadFileResponse
import com.sisyphe.gaea.pojo.response.CalendarScanResponse
import com.sisyphe.gaea.pojo.response.GetOrcTextResponse
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.io.File

/**
 * 文件上传
 */
interface FileOperatorApi {

    /**
     * 校验敏感词
     */
    @POST("/app-application-common-api-v2/common/file/upload-picture")
    fun uploadFile(@Body multipartBody: MultipartBody): Call<UploadFileResponse>

    /**
     * 不校验敏感词
     */
    @POST("/app-application-common-api-v2/common/file/upload-picture-no-sensitive")
    fun uploadFile2NoSensitive(@Body multipartBody: MultipartBody): Call<UploadFileResponse>

    /**
     * 无需登录文件上传
     */
    @POST("/app-application-common-api-v2/anonymous/common/file/upload-picture")
    fun uploadFile2UnLogin(@Body multipartBody: MultipartBody): Call<UploadFileResponse>

    /**
     * OCR识别
     */
    @POST("/app-application-content-api-v2/anonymous/review/tool/getOrcText")
    fun getOrcText(@Body multipartBody: MultipartBody): Call<GetOrcTextResponse>

    /**
     * 惜福阅历扫码
     */
    @POST("/app-application-content-api-v2/anonymous/experience/recognition/scanCodeExperience")
    fun getCalendarScan(@Body multipartBody: MultipartBody): Call<CalendarScanResponse>

    /**
     * 下载文件
     */
    @GET
    @Streaming
    fun downloadFile(@Url url: String): Call<File>
}