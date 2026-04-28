package com.sisyphe.share.utils

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import com.sina.weibo.sdk.share.WbShareCallback
import com.sisyphe.framework.R
import com.sisyphe.framework.manager.PhotoManager
import com.sisyphe.mobile.wxapi.WeiBoShareUtil
import com.sisyphe.mobile.wxapi.WxShareUtil
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.getThemeColorTemplate
import com.sisyphe.toolkit.roundPx
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * 分享处理
 */
object ShareUtils {

    /**分享微信  */
    const val SHARE_WX = 1

    /**分享朋友圈  */
    const val SHARE_FR = 2

    /**分享微博  */
    const val SHARE_WB = 3

    /**下载图片  */
    const val SHARE_DW = 4

    /**
     * 文字链接分享
     */
    fun shareTarget(context: Activity, type: Int, shareUrl: String?, title: String?, desc: String?, sharePicUrl: String?, sharePicBt: Bitmap? = null) {
        when (type) {
            SHARE_WX -> WxShareUtil.getInstance(context).shareUrlToWx(shareUrl, title, desc, "", SendMessageToWX.Req.WXSceneSession, sharePicUrl, sharePicBt)
            SHARE_FR -> WxShareUtil.getInstance(context).shareUrlToWx(shareUrl, title, desc, "", SendMessageToWX.Req.WXSceneTimeline, sharePicUrl, sharePicBt)
            SHARE_WB -> WeiBoShareUtil.getInstance(context).shareWeiBo(title, desc, shareUrl, sharePicUrl, sharePicBt)
            SHARE_DW -> {
            }

            else -> {
            }
        }
    }

    /**
     * 图片分享
     */
    fun shareTargetPic(context: Activity, type: Int, bitmap: Bitmap?) {
        when (type) {
            SHARE_WX -> WxShareUtil.getInstance(context).sharePic(context, bitmapByBg(bitmap), SendMessageToWX.Req.WXSceneSession)
            SHARE_FR -> WxShareUtil.getInstance(context).sharePic(context, bitmapByBg(bitmap), SendMessageToWX.Req.WXSceneTimeline)
            SHARE_WB -> WeiBoShareUtil.getInstance(context).sharePicToWeb(bitmapByBg(bitmap))
            SHARE_DW -> {//下载以png格式下载，不存在jpeg无法渲染透明色问题
                val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    PhotoManager.saveImage2Gallery(context, bitmap, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                } else {
                    PhotoManager.saveBmp2Gallery(context, bitmap, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                }
            }

            else -> {
            }
        }
    }

    /**
     * 本地图片分享
     */
    fun shareTargetPic(context: Activity, type: Int, bitmap: Bitmap?, sharePicturePath: String) {
        when (type) {
            SHARE_WX -> WxShareUtil.getInstance(context).sharePic(context, bitmapByBg(bitmap), sharePicturePath, SendMessageToWX.Req.WXSceneSession)
            SHARE_FR -> WxShareUtil.getInstance(context).sharePic(context, bitmapByBg(bitmap), sharePicturePath, SendMessageToWX.Req.WXSceneTimeline)
            SHARE_WB -> WeiBoShareUtil.getInstance(context).sharePicToWeb(bitmapByBg(bitmap))
            SHARE_DW -> {
                //下载以png格式下载，不存在jpeg无法渲染透明色问题
                val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    PhotoManager.saveImage2Gallery(context, bitmap, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                } else {
                    PhotoManager.saveBmp2Gallery(context, bitmap, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                }
            }

            else -> Unit
        }
    }

    fun weiboShareResult(context: Activity, data: Intent?, callback: WbShareCallback) {
        WeiBoShareUtil.getInstance(context).wbApi.doResultIntent(data, callback)
    }

    /**
     * 微信无法处理图片转png格式，存在jpeg无法渲染透明色问题
     * 解决方案：
     * 1、顶部图片颜色不可控，将顶部5个像素圆角高度截掉
     * 2、底部圆角由于底色为白色，背景处理成白色
     * */
    private fun bitmapByBg(bitmap: Bitmap?): Bitmap? {
        if (bitmap == null) {
            return null
        }
        //先剪切掉顶部圆角部分像素
        val topVal = 15f.roundPx()
        val cutBitmap = Bitmap.createBitmap(bitmap, 0, topVal, bitmap.width, bitmap.height - topVal, null, false)
        if (bitmap != cutBitmap && !bitmap.isRecycled) {
            bitmap.recycle()
        }

        //将底部圆角部分背景渲染成白色（底部分享二维码底色未白色）
        val newBitmap = Bitmap.createBitmap(cutBitmap.width, cutBitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(newBitmap)
        canvas.drawColor(Color.parseColor("#FFFFFF"))
        val paint = Paint()
        canvas.drawBitmap(cutBitmap, 0f, 0f, paint)
        if (cutBitmap != null && cutBitmap != newBitmap && !cutBitmap.isRecycled) {
            cutBitmap.recycle()
        }
        return newBitmap
    }

    /**
     * 获取UGC分享主题色色值
     */
    suspend fun getUgcShareThemeColor(url: String): Array<Int> {
        return when (url.getThemeColorTemplate()) {
            PaletteEnum.BLUE -> {
                arrayOf(Color.parseColor("#FF1068AF"), Color.parseColor("#FF19609E"))
            }

            PaletteEnum.GREEN -> {
                arrayOf(Color.parseColor("#FF246B38"), Color.parseColor("#FF1A6032"))
            }

            PaletteEnum.PURPLE -> {
                arrayOf(Color.parseColor("#FF6B57A6"), Color.parseColor("#FF594989"))
            }

            PaletteEnum.RED -> {
                arrayOf(Color.parseColor("#FFC33B0B"), Color.parseColor("#FFB53D13"))
            }

            PaletteEnum.YELLOW -> {
                arrayOf(Color.parseColor("#FFBD9205"), Color.parseColor("#FFA2842C"))
            }

            PaletteEnum.DEFAULT -> {
                arrayOf(Color.parseColor("#FF757575"), Color.parseColor("#FF424242"))
            }
        }
    }

    /**
     * 获取UGC分享主题框
     */
    fun getUgcShareThemeStroke(palette: Int): Int {
        return when (palette) {
            Color.parseColor("#FF19609E") -> {
                R.drawable.lib_framework_share_shape_stroke_blue
            }

            Color.parseColor("#FF1A6032") -> {
                R.drawable.lib_framework_share_shape_stroke_green
            }

            Color.parseColor("#FF594989") -> {
                R.drawable.lib_framework_share_shape_stroke_purple
            }

            Color.parseColor("#FFB53D13") -> {
                R.drawable.lib_framework_share_shape_stroke_red
            }

            Color.parseColor("#FFA2842C") -> {
                R.drawable.lib_framework_share_shape_stroke_yellow
            }

            Color.parseColor("#FF424242") -> {
                R.drawable.lib_framework_share_shape_stroke_default
            }

            else -> {
                R.drawable.lib_framework_share_shape_stroke_default
            }
        }
    }
}
