package com.sisyphe.mobile.jsBridge

import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.BitmapTools
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.callback.ErrorCode
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLConnection
import java.net.URLDecoder


@JsRegister
class DownloadFile : JsApi() {

    enum class FileType(val raw: String) {
        VIDEO("video"),
        IMAGE("image"),
        FILE("file"),
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        // 下载文件
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())

        val url = jsonObject.getString("url")
        val fileTypeValue = jsonObject.getString("type")
        val ext = jsonObject.optString("ext")
        val fileType = FileType.values().find { it.raw == fileTypeValue } ?: FileType.FILE
        val showLoading = jsonObject.optBoolean("showLoading", false)

        if (showLoading) {
            webView.context.showLoading()
        }

        when (fileType) {
            FileType.VIDEO -> {
                // 下载视频并保存到系统相册
                downloadVideoAndSaveToGallery(webView, jsCallParam, url, ext)
            }

            FileType.IMAGE -> {
                // 下载图片并保存到系统相册
                downloadImageAndSaveToGallery(webView, jsCallParam, url, ext)
            }

            FileType.FILE -> {
                // 下载文件
                downloadFileAndSaveToFileManager(webView, jsCallParam, url, ext)
            }
        }

    }


    private fun <T : View, S> downloadFileAndSaveToFileManager(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam, fileUrl: String, ext: String? = null) {
        //下载文件到本地download文件夹
        val context = webView.context as AppCompatActivity
        Thread {
            try {
                val url = URL(fileUrl)
                val connection: HttpURLConnection = url.openConnection() as HttpURLConnection
                connection.doInput = true
                connection.connect()
                val input: InputStream = connection.inputStream

                val ext = ext ?: URLConnection.guessContentTypeFromName(fileUrl)?.split("/")?.last() ?: "file"
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, "downloaded_file.$ext")
                    put(MediaStore.Downloads.MIME_TYPE, "application/$ext")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }

                val resolver = context.contentResolver
                val uri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI
                } else {
                    MediaStore.Files.getContentUri("external")
                }

                val insertedUri = resolver.insert(uri, contentValues)

                insertedUri?.let {
                    resolver.openOutputStream(it).use { outputStream ->
                        if (outputStream != null) {
                            input.copyTo(outputStream)
                            context.runOnUiThread {
                                jsCallParam.mCallback.callback(webView, null)
                                context.dismissLoading()
                                context.toast("下载文件成功")
                            }
                        }
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                context.runOnUiThread {
                    context.dismissLoading()
                    context.toast("下载文件失败")
                    jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                    jsCallParam.mCallback.errMsg = "下载文件失败"
                    jsCallParam.mCallback.callback(webView, null)
                }
            }
        }.start()
    }

    private fun <T : View, S> downloadImageAndSaveToGallery(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam, imageUrl: String, ext: String?) {
        val context = webView.context as AppCompatActivity
        Thread {
            try {
                val bitmap = Glide.with(context)
                    .asBitmap()
                    .load(imageUrl)
                    .submit()
                    .get()

                BitmapTools.savePhotoAlbum(context, bitmap) { success ->
                    if (success) {
                        context.runOnUiThread {
                            context.dismissLoading()
                            context.toast("保存图片成功")
                            jsCallParam.mCallback.callback(webView, null)
                        }
                    } else {
                        context.runOnUiThread {
                            context.dismissLoading()
                            context.toast("保存图片失败")
                            jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                            jsCallParam.mCallback.errMsg = "保存图片失败"
                            jsCallParam.mCallback.callback(webView, null)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                context.runOnUiThread {
                    context.dismissLoading()
                    context.toast("保存图片失败")
                    jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                    jsCallParam.mCallback.errMsg = "保存图片失败"
                    jsCallParam.mCallback.callback(webView, null)
                }
            }
        }.start()
    }

    private fun <T : View, S> downloadVideoAndSaveToGallery(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam, videoUrl: String, ext: String? = null) {
        val ext = ext ?: "mp4"
        val context = webView.context as AppCompatActivity

        Thread {
            try {
                // Download the video
                val url = URL(videoUrl)
                val connection: HttpURLConnection = url.openConnection() as HttpURLConnection
                connection.doInput = true
                connection.connect()
                val input: InputStream = connection.inputStream

                // Save the video to the gallery
                val contentValues = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, "downloaded_video.$ext")
                    put(MediaStore.Video.Media.MIME_TYPE, "video/$ext")
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES)
                }

                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

                uri?.let {
                    resolver.openOutputStream(it).use { outputStream ->
                        if (outputStream != null) {
                            input.copyTo(outputStream)
                            context.runOnUiThread {
                                jsCallParam.mCallback.callback(webView, null)
                                context.dismissLoading()
                                context.toast("保存视频成功")
                            }
                        }
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
                context.runOnUiThread {
                    context.dismissLoading()
                    context.toast("保存视频失败")
                    jsCallParam.mCallback.ret = ErrorCode.ERROR_BUSINESS
                    jsCallParam.mCallback.errMsg = "保存视频失败"
                    jsCallParam.mCallback.callback(webView, null)
                }
            }
        }.start()
    }
}
