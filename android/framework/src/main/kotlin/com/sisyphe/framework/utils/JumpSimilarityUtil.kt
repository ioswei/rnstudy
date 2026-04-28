package com.sisyphe.framework.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.PixelCopy
import android.view.View
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityOptionsCompat
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream


/**
 * 找相似，带转场动画的页面跳转
 */
object JumpSimilarityUtil {

    /**
     * 找相似跳转：
     * 1、外部调用
     * 2、缩放带动画效果
     */
    fun jumpPage2Animation(
        context: Context,
        animationView: View?,
        sharedElement: View?,
        spuCode: String,
        appShowName: String,
        imageUrl: String
    ) {
        //长按后禁用找相似引导提示
        Poseidon.putBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_ENABLE, false)
        if (animationView != null) {
            val duration = 250L
            val animation = ScaleAnimation(
                1f,
                0.8f,
                1f,
                0.8f,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
            animation.duration = duration
//            animation.fillAfter = true
            animation.setAnimationListener(object : Animation.AnimationListener {

                override fun onAnimationStart(animation: Animation?) {
                    animationView.postDelayed({
                        jumpSimilarity(
                            context = context,
                            sharedElement = sharedElement,
                            spuCode = spuCode,
                            appShowName = appShowName,
                            imageUrl = imageUrl
                        )
                    }, (duration * 0.7f).toLong())
                }

                override fun onAnimationEnd(animation: Animation?) {
                }

                override fun onAnimationRepeat(animation: Animation?) {
                }

            })
            animationView.startAnimation(
                animation
            )
        } else {
            jumpSimilarity(
                context = context,
                sharedElement = sharedElement,
                spuCode = spuCode,
                appShowName = appShowName,
                imageUrl = imageUrl
            )
        }
    }

    /**
     * 跳转找相似页面时：
     * 1、处理转场动画
     * 2、高斯页面截图
     */
    private fun jumpSimilarity(
        context: Context, sharedElement: View?, spuCode: String, appShowName: String, imageUrl: String
    ) {
        //长按后记录
        Poseidon.putBoolean(CommonConstant.GeneralConfig.SIMILARITY_LONG_CLICK, true)
        var ctx = context
        var i = 0
        while (i < 4 && ctx !is Activity && ctx is ContextWrapper) {
            ctx = ctx.baseContext
            i++
        }
        val activityDecorView: View? = if (ctx is Activity) {
            ctx.window.decorView
        } else {
            null
        }

        val location = IntArray(2)
        activityDecorView?.getLocationInWindow(location)
        val bitmap = Bitmap.createBitmap(
            screenWidth, screenHeight - 58.roundPx(), Bitmap.Config.ARGB_8888, true
        )
        if (ctx is Activity) {
            PixelCopy.request(
                ctx.window, Rect(
                    location[0],
                    location[1],
                    location[0] + activityDecorView?.width!!,
                    location[1] + activityDecorView.height - 58.roundPx()
                ), bitmap, { copyResult ->
                    if (copyResult == PixelCopy.SUCCESS) {
                        FileUtil.saveImage(context, bitmap)
                        if (sharedElement == null) {
                            //无法获取共享元素，故该页面跳转无法展示转场动画
                            ARouter.getInstance().build(Router.ActivityScope.similarityActivity)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_SPU_CODE, spuCode)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_SPU_NAME, appShowName)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_IMAGE_URL, imageUrl)
                                .navigation(context)
                        } else {
                            //带共享元素转场动画的页面跳转
                            val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                                ctx, sharedElement, "shareImage"
                            )

                            ARouter.getInstance().build(Router.ActivityScope.similarityActivity)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_SPU_CODE, spuCode)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_SPU_NAME, appShowName)
                                .withString(CommonConstant.BundleKey.PRODUCT_WITH_IMAGE_URL, imageUrl)
                                .withOptionsCompat(options).navigation(context)
                        }
                    }
                }, Handler(Looper.getMainLooper())
            )
        }
    }

    fun activity2Context(context: Context): Activity? {
        var ctx = context
        var i = 0
        while (i < 4 && ctx !is Activity && ctx is ContextWrapper) {
            ctx = ctx.baseContext
            i++
        }
        return if (ctx is Activity) {
            ctx
        } else {
            null
        }
    }

    fun vibratorCompose(
        context: Context,
        animationView: View?,
        sharedElement: View?,
        spuCode: String,
        appShowName: String,
        imageUrl: String
    ) {
        // 处理长按事件
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java).defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }
        vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
        jumpPage2Animation(
            context = context,
            animationView = animationView,
            sharedElement = sharedElement,
            spuCode = spuCode,
            appShowName = appShowName,
            imageUrl = imageUrl
        )
    }


    //private var windowBinding: LibFrameworkGuideSimilarityBinding? = null
    /**
     * 找相似引导层
     */
    /*
    fun guideSimilarity(context: Context, anchorView: View, blurView: View) {
        val popupWindow = PopupWindow(context)
        windowBinding =
            LibFrameworkGuideSimilarityBinding.inflate(LayoutInflater.from(context), null, false)
//        windowBinding?.libFrameworkGuideSimilarityBlur.apply {
//            //高斯加载器（高斯核心算法部分选择）
//            val algorithm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                BlurAlgorithm2REBlur()
//            } else {
//                BlurAlgorithm2QuirksBlur(context)
//            }
//            this!!.setupWith(blurView as ViewGroup, algorithm)
//                //?.setFrameClearDrawable(window?.decorView?.background)
//                ?.setBlurEnabled(true)
//                ?.setBlurRadius(15f)
//        }
        windowBinding?.libFrameworkGuideSimilarityBlur?.refreshView(
            ShapeBlurView.build(context).setBlurMode(BlurMode.MODE_RECTANGLE)
                .setCornerRadius(4.px())
        )

        //PopupWindow布局
        //val contentView =
        //    LayoutInflater.from(context).inflate(R.layout.lib_framework_guide_similarity, null)
        //popupWindow.contentView = contentView
        //可设置PopupWindow宽高
        popupWindow.width =
            (anchorView.layoutParams.width + anchorView.layoutParams.width * 0.8f).roundToInt()
        popupWindow.height = anchorView.layoutParams.height + 5.roundPx()
        //PopupWindow动画
        //popupWindow.animationStyle = R.style.lib_framework_theme_popup_scale_animation
        //显示位置
        //popupWindow.showAtLocation(sourceView, Gravity.TOP, 0, 0)
        val drawable =
            ResourcesCompat.getDrawable(context.resources, android.R.color.transparent, null)
        popupWindow.apply {
            setBackgroundDrawable(drawable)
            contentView = windowBinding?.root
            isOutsideTouchable = false
            isFocusable = false

            val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            windowBinding?.root?.measure(w, h)
            //animationStyle = R.style.lib_framework_theme_popup_scale_animation
        }
        val height = anchorView.layoutParams.height

        // 为anchorView设置触摸监听器
        anchorView.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var dx = 0f
            private var dy = 0f

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        // 记录按下时的位置
                        initialX = event.rawX.toInt()
                        initialY = event.rawY.toInt()
                    }

                    MotionEvent.ACTION_MOVE -> {
                        // 计算移动的偏移量
                        dx = event.rawX - initialX
                        dy = event.rawY - initialY
                        initialX = event.rawX.toInt()
                        initialY = event.rawY.toInt()


                        // 更新PopupWindow的位置
                        popupWindow.update(
                            (popupWindow.contentView.x + dx).toInt(),
                            (popupWindow.contentView.y + dy).toInt(),
                            -1, -1
                        )
                    }

                    MotionEvent.ACTION_UP -> {}
                }
                return true
            }
        })

        anchorView.postDelayed({
            popupWindow.showAsDropDown(anchorView, 0, -height)
        }, 1000)
    }
     */
}


/**
 * 用于高斯模糊的素材文件存储获取
 */
object FileUtil {
    private const val file_path = "/pixel_copy.png"

    /**
     * 存储图片
     */
    fun saveImage(context: Context, bitmap: Bitmap) {
        try {
            val file = File("${context.cacheDir}${file_path}")
            //outputStream获取文件的输出流对象
            val fos: OutputStream = file.outputStream()
            //压缩格式为JPEG图像，压缩质量为80%
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos)
            fos.flush()
            fos.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    /**
     * 获取图片
     */
    fun readImage(context: Context): Bitmap? {
        return try {
            BitmapFactory.decodeStream(FileInputStream("${context.cacheDir}${file_path}"))
        } catch (e: Exception) {
            null
        }
    }

}


@Composable
fun GuideLongClickComponent(
    content: @Composable (view: View, context: Context) -> Unit
) {
    AndroidView(factory = { context ->
        ComposeView(context).apply {
            setContent {
                val view = LocalView.current
                Box {
                    content(view, context)
                }
            }
        }
    })
}