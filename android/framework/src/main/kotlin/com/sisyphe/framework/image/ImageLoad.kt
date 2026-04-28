package com.sisyphe.framework.image

/**
 * 注意：
 *     请勿随意修改，已优化部分兼容
 */
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.IntRange
import androidx.core.content.res.ResourcesCompat
import androidx.vectordrawable.graphics.drawable.Animatable2Compat
import coil3.ImageLoader
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.DecodeFormat.PREFER_ARGB_8888
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.view.blur.ScaleMultiSchemeBlur
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import jp.wasabeef.glide.transformations.CropSquareTransformation
import jp.wasabeef.glide.transformations.RoundedCornersTransformation

private val trojan by lazy { Trojan.Companion.getFactory(ImageLoader::class.java) }

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 * @param isCropSquareTran 是否方形裁剪
 * @param radius 设置圆角半径（仅isCropSquareTran=false有效）
 */
fun <T : ImageView> T.loadImage(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null,
    isCropSquareTran: Boolean = false,
    radius: Int = 0
) = loadImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
    isCropSquareTran = isCropSquareTran,
    radius = radius
)

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeDrawable 占位图
 * @param errorDrawable 错误图片占位图
 * @param isCropSquareTran 是否方形裁剪
 * @param radius 设置圆角半径（仅isCropSquareTran=false有效）
 */
fun <T : ImageView> T.loadImage(
    url: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    isCropSquareTran: Boolean = false,
    radius: Int = 0
) {
    val options = if (isCropSquareTran) {
        RequestOptions().transform(CropSquareTransformation())
    } else {
        RequestOptions.bitmapTransform(RoundedCorners(radius))
    }
    try {
        Glide.with(this)
            .load(url.thumbnail(width = width))
            .override(this.width, this.height)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(this.drawable ?: placeDrawable)
            .error(errorDrawable)
            .apply(options)
            .fitCenter()
            .into(this)
    } catch (e: Exception) {
        trojan.exception(e)
    }
}

/**
 *  通用图片加载方式-加载图片
 *  AppCompatImageView/View->src/background图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 * @param block 回调数据 Boolean:加载成功/失败，Drawable:加载图片
 * @param isLoadBackground 是否以背景模式加载
 */
fun <T : ImageView> T.loadImage(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null,
    block: (Boolean, Drawable?) -> Unit = { _, _ -> },
    isLoadBackground: Boolean = false
) = loadImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
    block = block,
    isLoadBackground = isLoadBackground
)

/**
 *  通用图片加载方式-加载图片
 *  AppCompatImageView/View->src/background图片加载
 *  @param url 加载图片地址
 *  @param placeDrawable 占位图
 *  @param errorDrawable 错误图片占位图
 *  @param block 回调数据 Boolean:加载成功/失败，Drawable:加载图片
 *  @param isLoadBackground 是否以背景模式加载
 */
fun <T : ImageView> T.loadImage(
    url: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    block: (Boolean, Drawable?) -> Unit = { _, _ -> },
    isLoadBackground: Boolean = false
) {
    Glide.with(this)
        .asBitmap()
        .load(url.thumbnail(width = width))
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .placeholder(placeDrawable)
        .error(errorDrawable)
        .into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                if (isLoadBackground) {
                    background = BitmapDrawable(context.resources, resource)
                } else {
                    setImageBitmap(resource)
                }
                block.invoke(true, BitmapDrawable(context.resources, resource))
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                if (isLoadBackground) {
                    background = placeholder
                } else {
                    setImageDrawable(placeholder)
                }
                block.invoke(false, placeholder)
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                if (isLoadBackground) {
                    background = errorDrawable
                } else {
                    setImageDrawable(errorDrawable)
                }
                block.invoke(false, errorDrawable)
            }
        })
}


/**
 *  问闻书店图片替换
 *  @param name 加载图片名称
 *  @param placeDrawable 占位图
 *  @param errorDrawable 错误图片占位图
 */
fun <T : ImageView> T.loadOSSWinWillImage(
    name: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
) {
    val baseUrl = "https://fts.sisyphe.cn/resources/winwill/"
    Glide.with(this)
        .load(baseUrl + name.thumbnail(width = width))
        .override(this.width, this.height)
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .placeholder(this.drawable ?: placeDrawable)
        .error(errorDrawable)
        .fitCenter()
        .into(this)
}

/**
 *  通用图片加载方式-加载OSS上的静态资源图片
 *  AppCompatImageView/View->src/background图片加载
 *  @param url 加载图片地址
 *  @param placeDrawable 占位图
 *  @param errorDrawable 错误图片占位图
 *  @param block 回调数据 Boolean:加载成功/失败，Drawable:加载图片
 *  @param isLoadBackground 是否以背景模式加载
 */
fun <T : ImageView> T.loadOSSImage(
    name: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    block: (Boolean, Drawable?) -> Unit = { _, _ -> },
    isLoadBackground: Boolean = false
) {
    val baseUrl = "https://fts.sisyphe.cn/resources/image/"
    Glide.with(this)
        .asBitmap()
        .load("$baseUrl$name.png")
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .placeholder(placeDrawable)
        .error(errorDrawable)
        .into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                if (isLoadBackground) {
                    background = BitmapDrawable(context.resources, resource)
                } else {
                    setImageBitmap(resource)
                }
                block.invoke(true, BitmapDrawable(context.resources, resource))
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                if (isLoadBackground) {
                    background = placeholder
                } else {
                    setImageDrawable(placeholder)
                }
                block.invoke(false, placeholder)
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                if (isLoadBackground) {
                    background = errorDrawable
                } else {
                    setImageDrawable(errorDrawable)
                }
                block.invoke(false, errorDrawable)
            }
        })
}


fun Context.loadSrcImage(
    url: String,
    radius: Int = 0,
    onResourceReady: (Bitmap) -> Unit = { _ -> },
    onLoadCleared: () -> Unit = {},
    transform: ((Bitmap) -> Bitmap)? = null
) = View(this).loadSrcImage(url = url, radius = radius, onResourceReady = { _, bitmap -> onResourceReady(bitmap) }, onLoadCleared = { _ -> onLoadCleared() }, transform = transform)

fun <T : ImageView> T.loadSrcImage(
    url: String,
    radius: Int = 0,
) = loadSrcImage(
    url = url,
    placeDrawable = null,
    errorDrawable = null,
    radius = radius
)

fun <T : View> T.loadSrcImage(
    url: String,
    radius: Int = 0,
    onResourceReady: (T, Bitmap) -> Unit = { _, _ -> },
    onLoadCleared: (T) -> Unit = {},
    transform: ((Bitmap) -> Bitmap)? = null
) {
    val myOptions = RoundedCornersTransformation(radius.roundPx(), 0, RoundedCornersTransformation.CornerType.ALL)
    val multi = MultiTransformation(CenterCrop(), myOptions)

    Glide.with(this)
        .asBitmap()
        .load(url.thumbnail(width = width))
        .override(this.width, this.height)
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .apply(RequestOptions.bitmapTransform(multi))
        .fitCenter()
        .into(object : CustomTarget<Bitmap>() {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                if (null != transform) {
                    onResourceReady(this@loadSrcImage, transform(resource))
                } else {
                    onResourceReady(this@loadSrcImage, resource)
                }
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                onLoadCleared(this@loadSrcImage)
            }
        })
}

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 */
fun <T : ImageView> T.loadSrcImage(url: String) = loadSrcImage(url = url, placeDrawable = null, errorDrawable = null)

/**
 * ImageView->src图片加载
 * @param resourceId 加载本地资源图片
 */
fun <T : ImageView> T.loadSrcImage(resourceId: Int) = setImageResource(resourceId)

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 */
fun <T : ImageView> T.loadSrcImage(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null
) = loadSrcImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
)

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 * @param isCache 是否使用缓存
 */
fun <T : ImageView> T.loadSrcImage(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null,
    isCache: Boolean = false
) = loadSrcImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
    isCache = isCache
)

fun <T : ImageView> T.loadSrcImage(
    url: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    isCache: Boolean = false
) {
    try {
        if (isCache) {
            Glide.with(this)
                .setDefaultRequestOptions(RequestOptions().diskCacheStrategy(DiskCacheStrategy.AUTOMATIC))
                .load(url.thumbnail(width = width))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(placeDrawable)
                .error(errorDrawable)
                .into(this)
        } else {
            Glide.with(this)
                .load(url.thumbnail(width = width))
                .override(this.width, this.height)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(placeDrawable)
                .error(errorDrawable)
                .into(this)
        }
    } catch (e: Exception) {
        trojan.exception(e)
    }
}

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 * @param isCircleCrop 是否圆形裁剪
 * @param radius 设置圆角半径（仅isCircleCrop=false有效）
 */
fun <T : ImageView> T.loadSrcImage(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null,
    isCircleCrop: Boolean = false,
    radius: Int = 0
) = loadSrcImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
    isCircleCrop = isCircleCrop,
    radius = radius
)

/**
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeDrawable 占位图
 * @param errorDrawable 错误图片占位图
 * @param isCircleCrop 是否圆形裁剪
 * @param radius 设置圆角半径（仅isCircleCrop=false有效）
 */
fun <T : ImageView> T.loadSrcImage(
    url: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    isCircleCrop: Boolean = false,
    radius: Int = 0
) {
    val options = if (isCircleCrop) {
        RequestOptions.circleCropTransform()
    } else {
        RequestOptions.bitmapTransform(RoundedCorners(radius))
    }
    try {
        Glide.with(this)
            .load(url.thumbnail(width = width))
            .override(this.width, this.height)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(placeDrawable)
            .error(errorDrawable)
            .apply(options)
            .into(this)
    } catch (e: Exception) {
        trojan.exception(e)
    }
}

/**
 * 加载图片并支持GIF
 * ImageView->src图片加载
 * @param url 加载图片地址
 */
fun <T : ImageView> T.loadSrcSupportGif(url: String) = loadSrcSupportGif(
    url = url,
    placeResource = null,
    errorResource = null
)

/**
 * 加载图片并支持GIF
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeResource 占位图
 * @param errorResource 错误图片占位图
 */
fun <T : ImageView> T.loadSrcSupportGif(
    url: String,
    placeResource: Int? = null,
    errorResource: Int? = null,
) = loadSrcSupportGif(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null
)

/**
 * 加载图片并支持GIF
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param placeDrawable 占位图
 * @param errorDrawable 错误图片占位图
 */
fun <T : ImageView> T.loadSrcSupportGif(
    url: String,
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null
) {
    try {
        Glide.with(this)
            .setDefaultRequestOptions(RequestOptions().format(PREFER_ARGB_8888))
            .load(url.thumbnail(width = width))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .addListener(object : RequestListener<Drawable> {
                override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean): Boolean = false

                override fun onResourceReady(resource: Drawable, model: Any, target: Target<Drawable>?, dataSource: DataSource, isFirstResource: Boolean): Boolean {
                    if (resource is GifDrawable) {
                        //设置次数，这里设置循环播放
                        resource.setLoopCount(GifDrawable.LOOP_INTRINSIC)
                    }
                    return false
                }

            })
            .placeholder(placeDrawable)
            .error(errorDrawable)
            .into(this)
    } catch (e: Exception) {
        trojan.exception(e)
    }

}

/**
 * 加载图片并支持GIF
 * ImageView->src图片加载
 * @param url 加载图片地址
 * @param loopCount GIF图片播放次数
 * @param block GIF图片播放完设定次数后回调
 */
fun <T : ImageView> T.loadSrcSupportGif(url: String, @IntRange(from = 0) loopCount: Int = 0, block: (Boolean, Drawable) -> Unit = { _, _ -> }) {
    try {
        Glide.with(this)
            .setDefaultRequestOptions(
                RequestOptions()
                    .format(PREFER_ARGB_8888)
                    .skipMemoryCache(true)
            )
            .load(url.thumbnail(width = width))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .addListener(object : RequestListener<Drawable> {
                override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean): Boolean = false

                override fun onResourceReady(resource: Drawable, model: Any, target: Target<Drawable>?, dataSource: DataSource, isFirstResource: Boolean): Boolean {
                    if (resource is GifDrawable) {
                        //设置次数，这里设置循环播放
                        resource.setLoopCount(loopCount)
                        resource.registerAnimationCallback(object : Animatable2Compat.AnimationCallback() {
                            override fun onAnimationEnd(drawable: Drawable) {
                                super.onAnimationEnd(drawable)
                                resource.unregisterAnimationCallback(this)
                                //动画播放结束
                                block.invoke(true, resource)
                            }
                        })
                    }
                    return false
                }

            })
            .into(this)
    } catch (e: Exception) {
        trojan.exception(e)
    }
}

fun <T : ImageView> T.blurSrcImage(
    url: String = "",
    placeResource: Int? = null,
    errorResource: Int? = null,
    blurRadius: Int,
    scale: Int
) = blurSrcImage(
    url = url,
    placeDrawable = if (null != placeResource) context.convertToDrawable(placeResource) else null,
    errorDrawable = if (null != errorResource) context.convertToDrawable(errorResource) else null,
    blurRadius = blurRadius,
    scale = scale
)

fun <T : ImageView> T.blurSrcImage(
    url: String = "",
    placeDrawable: Drawable? = null,
    errorDrawable: Drawable? = null,
    blurRadius: Int,
    scale: Int
) {
    if (url.isEmpty()) {
        val resource = BitmapUtil.drawable2Bitmap(placeDrawable)
        setImageBitmap(
            ScaleMultiSchemeBlur(context)
                .policy(ScaleMultiSchemeBlur.BlurPolicy.FAST_BLUR)
                .bitmap(resource)
                .radius(blurRadius)
                .scale(scale)
                .blur()
        )
    } else {
        val options = RequestOptions().error(errorDrawable).placeholder(placeDrawable)
        Glide.with(this)
            .asBitmap()
            .load(url.thumbnail(width = width))
            .apply(options)
            .dontAnimate()
            .fitCenter()
//            .into(this)
            .into(object : CustomTarget<Bitmap>() {
                override fun onLoadCleared(placeholder: Drawable?) {
                    Thread {
                        val mBitmap = ScaleMultiSchemeBlur(context)
                            .policy(ScaleMultiSchemeBlur.BlurPolicy.FAST_BLUR)
                            .bitmap(BitmapUtil.drawable2Bitmap(errorDrawable))
                            .radius(blurRadius)
                            .scale(scale)
                            .blur()
                        post { setImageBitmap(mBitmap) }
                    }.start()
                }

                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    Thread {
                        val mBitmap = ScaleMultiSchemeBlur(context)
                            .policy(ScaleMultiSchemeBlur.BlurPolicy.FAST_BLUR)
                            .bitmap(resource)
                            .radius(blurRadius)
                            .scale(scale)
                            .blur()
                        post { setImageBitmap(mBitmap) }
                    }.start()
                }
            })
    }
}

/**
 * 裁剪
 *
 * @param bitmap 原图
 * @return 裁剪后的图像
 */
fun cropBitmap(bitmap: Bitmap, width: Float, height: Float): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    val startX: Int
    val cropWidth: Int
    var cropHeight: Int
    val pValue = if (w / width > h / height) {
        h / height
    } else {
        w / width
    }
    startX = ((w - width * pValue) / 2).toInt()
    cropWidth = (pValue * width).toInt()
    val startY = 0
    cropHeight = (pValue * height).toInt()
    if (cropHeight == 0) {
        cropHeight = 300
    }
    if (h in 1 until cropHeight) {
        cropHeight = h
    }
    return Bitmap.createBitmap(bitmap, startX, startY, cropWidth, cropHeight, null, false)
}

private fun Context.convertToDrawable(@DrawableRes drawableResource: Int): Drawable? = ResourcesCompat.getDrawable(resources, drawableResource, null)

/**
 * 启用远程压缩
 */
private fun String.thumbnail(width: Int, quality: Int = 60) = if (0 < width) "${this}?x-oss-process=image/resize,w_$width/quality,q_$quality" else this
