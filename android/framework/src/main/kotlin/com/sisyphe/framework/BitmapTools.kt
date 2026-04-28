package com.sisyphe.framework

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.FileNotFoundException
import java.io.IOException
import java.net.URLConnection


class BitmapTools {
    companion object {
        /**
         * 创建添加水印图片
         */
        private fun createWaterMaskBitmap(
            src: Bitmap?,
            markBmp: Bitmap?
        ): Bitmap? {
            if (src == null) {
                return null
            }
            val width = src.width
            val height = src.height
            //创建一个bitmap
            val newBmp =
                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888) // 创建一个新的和SRC长度宽度一样的位图
            //将该图片作为画布
            val canvas = Canvas(newBmp)
            //在画布 0，0坐标上开始绘制原始图片
            canvas.drawBitmap(src, 0f, 0f, null)
            //水印缩放大小(设计稿比例80:17)
            val zoomWith = src.width / (80f / 17f)
            val zoomHeight = zoomWith / (80f / 17f)
            val startX = src.width / 2 - zoomWith / 2
            val startY = src.height / (812f / 32f)
            val zoomBmp = markBmp?.let { zoomBitmap(it, zoomWith.toInt(), zoomHeight.toInt()) }
            //处理顶部padding
            val paddingTop = zoomBmp?.let { src.height - it.height - startY } ?: 0f
            //在画布上绘制水印图片
            zoomBmp?.let { canvas.drawBitmap(it, startX, paddingTop, null) }
            // 保存
            canvas.save()
            // 存储
            canvas.restore()
            return newBmp
        }

        /**
         * 设置水印图片居中
         */
        fun createWaterMask2CenterBottom(
            src: Bitmap,
            markBmp: Bitmap,
        ): Bitmap? {
            return createWaterMaskBitmap(
                src,
                markBmp
            )
        }

        /**
         * 保存到相册
         */
        fun savePhotoAlbum(context: Context, src: Bitmap, block: (Boolean) -> Unit) {
            val fileName = "sisyphe_" + System.currentTimeMillis() + ".jpg"
            val mimeType = URLConnection.getFileNameMap().getContentTypeFor(fileName) ?: "multipart/form-data"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues().run {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM)
                    context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, this)
                }?.also { uri ->
                    context.contentResolver.openOutputStream(uri)?.let { outputStream ->
                        try {
                            src.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                        } catch (e: FileNotFoundException) {
                            e.printStackTrace()
                        } finally {
                            try {
                                outputStream.close()
                            } catch (e: IOException) {
                                e.printStackTrace()
                            }
                            src.recycle()
                            //Toast.makeText(context,"保存到相册成功",Toast.LENGTH_SHORT).show()
                            block(true)
                        }
                    }
                }
            } else {
                val insertImage = MediaStore.Images.Media.insertImage(
                    context.contentResolver,
                    src, fileName, null
                )
                //得到绝对地址
                val absolutePath = getAbsolutePathFromURI(Uri.parse(insertImage), context)
                MediaScannerConnection.scanFile(
                    context, arrayOf(absolutePath), arrayOf(mimeType)
                ) { path, uri ->
                    //Toast.makeText(context, "保存到相册成功", Toast.LENGTH_SHORT).show()
                    block(true)
                }
            }
        }

        private fun getAbsolutePathFromURI(contentUri: Uri, context: Context): String {
            val proj = arrayOf(MediaStore.Images.Media.DATA)
            val cursor: Cursor? = context.contentResolver.query(contentUri, proj, null, null, null)
            cursor?.let {
                val columnIndex: Int = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                cursor.moveToFirst()
                val fileStr: String = cursor.getString(columnIndex)
                cursor.close()
                return fileStr
            }
            return ""
        }

        private fun zoomBitmap(bm: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap? {
            val srcWidth = bm.width
            val srcHeight = bm.height
            val widthScale = targetWidth * 1.0f / srcWidth
            val heightScale = targetHeight * 1.0f / srcHeight
            val matrix = Matrix()
            matrix.postScale(widthScale, heightScale, 0f, 0f)
            // 如需要可自行设置 Bitmap.Config.RGB_8888 等等
            val bmpRet = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmpRet)
            val paint = Paint()
            canvas.drawBitmap(bm, matrix, paint)
            return bmpRet
        }
    }


}