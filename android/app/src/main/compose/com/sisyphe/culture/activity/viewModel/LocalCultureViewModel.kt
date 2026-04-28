package com.sisyphe.culture.activity.viewModel

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.net.URLConnection
import java.text.SimpleDateFormat
import java.util.Locale

class LocalCultureViewModel(application: Application) : CultureViewModel(application) {

    private val _previewPhotoList = MutableLiveData(arrayListOf<PreviewEntity>())

    val previewPhotoList: MutableLiveData<ArrayList<PreviewEntity>>
        get() = _previewPhotoList

    fun update(previewEntityList: ArrayList<PreviewEntity>) {
        _previewPhotoList.value = previewEntityList
    }

    private var _previewPhotoIndex = mutableIntStateOf(0)

    val previewPhotoIndex = _previewPhotoIndex

    fun updatePreviewPhotoIndex(index: Int) {
        _previewPhotoIndex.intValue = index
    }

    private var _previewPhotoDescriptionVisibility = mutableStateOf(true)

    val previewPhotoDescriptionVisibility = _previewPhotoDescriptionVisibility

    fun togglePreviewPhotoDescriptionVisibility(isVisibility: Boolean) {
        _previewPhotoDescriptionVisibility.value = isVisibility
    }

    fun downloadPicture(activity: AppCompatActivity, fileOperatorViewModel: FileOperatorViewModel, block: (Boolean) -> Unit) {
        val url = _previewPhotoList.value?.get(_previewPhotoIndex.intValue)?.url
//        val url = "https://c-ssl.duitang.com/uploads/item/201903/17/20190317110157_qqyoj.jpg"
//        val url = "https://obs-sisyspzt.obs.cn-north-1.myhuaweicloud.com/2020/APP_IMG_202004/14974.jpg"
        if (true == url?.isNotEmpty()) {
            fileOperatorViewModel.downloadFile(url = url, extension = "jpg").observe(activity) {
                FileInputStream(it).saveToAlbum(activity, block)
            }
        }
    }

    private fun Long.format(pattern: String = "yyyyMMdd_HHmmss"): String = SimpleDateFormat(pattern, Locale.CHINA).format(this)

    /**
     * 将图片文件流保存到相册
     */
    private fun InputStream.saveToAlbum(context: Context, block: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val fileName = "SISYPHE_" + System.currentTimeMillis().format() + ".jpg"
            val mimeType = URLConnection.getFileNameMap().getContentTypeFor(fileName) ?: "multipart/form-data"
            ContentValues().run {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM)
                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, this)
            }?.also { uri ->
                context.contentResolver.openOutputStream(uri)?.let { outputStream ->
                    try {
                        val buffer = byteArrayOf(1024.toByte())
                        var length: Int
                        while (-1 != this@saveToAlbum.read(buffer).apply { length = this }) {
                            outputStream.write(buffer, 0, length)
                        }
                    } catch (e: FileNotFoundException) {
                        withContext(Dispatchers.Main) {
                            block(false)
                        }
                    } finally {
                        try {
                            outputStream.flush()
                            outputStream.close()
                            withContext(Dispatchers.Main) {
                                block(true)
                            }
                        } catch (e: IOException) {
                            withContext(Dispatchers.Main) {
                                block(false)
                            }
                        }
                    }
                }
            }
        }
    }
}