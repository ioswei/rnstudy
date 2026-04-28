package com.sisyphe.framework.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.core.content.FileProvider
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object BitmapUtils {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * 图片持久化存储
     * 适配android11，解决fileProvider文件共享权限问题
     */
    fun bitmap2Storage(context: Context, bmp: Bitmap): File? {
        var file: File? = null
        try {
            val fileName = System.currentTimeMillis().toString() + ".jpg"
            val screenshotsDir = File(context.getExternalFilesDir(null), "screenshots")
            if (!screenshotsDir.exists()) { //如果该文件夹不存在，则进行创建
                screenshotsDir.mkdirs()//创建文件夹
            } else {
                val files = screenshotsDir.listFiles()
                for (index in 0 until (files.size)) {
                    if (files[index].isFile) {
                        files[index].delete() // 删除所有文件
                    }
                }
            }
            file = File(screenshotsDir, fileName)
            val fos = FileOutputStream(file)
            //通过io流的方式来压缩保存图片
            bmp.compress(Bitmap.CompressFormat.JPEG, 60, fos)
            fos.flush()
            fos.close()
            trojan.debug("onComplete:${file.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return file
    }

    /**
     * 持久化图片URI获取（微信）
     * 适配android11，解决fileProvider文件共享权限问题
     */
    fun getFileUriForWechat(context: Context, file: File?): String {
        if (file == null || !file.exists()) {
            return ""
        }
        // 要与`AndroidManifest.xml`里配置的`authorities`一致，假设你的应用包名为com.example.app
        val contentUri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileProvider", file)

        // 授权给微信访问路径,这里填微信包名
        context.grantUriPermission("com.tencent.mm", contentUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        //即是以"content://"开头的用于共享的路径
        return contentUri.toString()
    }

    /**
     * 微信无法处理图片转png格式，存在jpeg无法渲染透明色问题
     * 解决方案：
     * 1、顶部图片颜色不可控，将顶部5个像素圆角高度截掉
     * 2、底部圆角由于底色为白色，背景处理成白色
     * */
    fun bitmapByBg(bitmap: Bitmap?): Bitmap? {
        try {
            if (bitmap == null) {
                return null
            }
            //先剪切掉顶部圆角部分像素
            val topVal = 5f.roundPx()
            val cutBitmap = Bitmap.createBitmap(
                bitmap,
                0,
                topVal,
                bitmap.width,
                bitmap.height - topVal,
                null,
                false
            )
            if (bitmap != cutBitmap && !bitmap.isRecycled) {
                bitmap.recycle()
            }

            //将底部圆角部分背景渲染成白色（底部分享二维码底色未白色）
            val newBitmap =
                Bitmap.createBitmap(cutBitmap.width, cutBitmap.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(newBitmap)
            canvas.drawColor(Color.parseColor("#FFFFFF"))
            val paint = Paint()
            canvas.drawBitmap(cutBitmap, 0f, 0f, paint)
            if (cutBitmap != null && cutBitmap != newBitmap && !cutBitmap.isRecycled) {
                cutBitmap.recycle()
            }

            //循环判断如果压缩后图片是否大于mbSize,大于继续压缩
            trojan.debug("Bitmap size:" + BitmapUtil.byte2MB(BitmapUtil.getBitmapSize(newBitmap).toLong()))
            return newBitmap
        } catch (ignore: Exception) {
            return null
        }
    }
}