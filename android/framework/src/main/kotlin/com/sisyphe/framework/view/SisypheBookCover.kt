package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewTreeObserver
import android.widget.ImageView.ScaleType
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.get
import androidx.core.view.setMargins
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.SuperImageView
import com.sisyphe.framework.widget.card.CardView
import com.sisyphe.framework.widget.supertext.SuperTextView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.roundPx

/**
 * 带阴影与预售标签的图片容器
 * 左右边距 = cardElevation
 * 上下边距 = cardElevation*1.5
 *  book_width: 图片的宽度(传0dp或者不设置,默认宽度 MATCH_PARENT)
 *  book_radius: 图片圆角(默认4dp)
 *  book_ratio: 图片 高度/宽度 的比例 (默认1.5125f)
 *  setImageUrl: 设置图片链接
 */
@Deprecated("已经弃用，逐步迁移至SisypheBookShadowCover")
class SisypheBookCover @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : CardView(context, attrs) {

    private val imageView: SuperImageView
    private var preSale: SuperTextView? = null

    /**
     * 运营标签（人气、新品）
     */
    private var operateTagView: SuperTextView? = null
    private var replenish: SuperTextView? = null

    // 运营广告标签
    private var adView: SuperTextView? = null

    private var showPresale = false// 是否显示预售
    private var showOperateTag = false// 是否显示运营标签（新品、人气）
    private var showReplenish = false// 是否显示补货

    // 是否运营广告
    private var showAd = false

    // 运营广告内容
    private var adContentStr = ""


    // 宽高比
    private var bookRatio = 1.5125f

    // 圆角
    private var bookRadius = 4f.roundPx().toFloat()

    // 图书宽度
    private var bookWidth: Float

    init {
        val array =
            getContext().theme.obtainStyledAttributes(attrs, R.styleable.SisypheBookCover, 0, 0)
        bookWidth = array.getDimension(R.styleable.SisypheBookCover_book_width, 0f)
        bookRadius = array.getDimension(R.styleable.SisypheBookCover_book_radius, 4f.roundPx().toFloat())
        bookRatio = array.getFloat(R.styleable.SisypheBookCover_book_ratio, 1.5125f)
        val pld = array.getDrawable(R.styleable.SisypheBookCover_book_pld)

        setCardBackgroundColor(Color.WHITE)
        preventCornerOverlap = false
        useCompatPadding = false

        imageView = SuperImageView(context)
        if (pld != null) {
            imageView.setImageDrawable(pld)
        } else {
            imageView.setImageResource(R.mipmap.lib_framework_pld_book_corner)
        }
        imageView.setmRatio(bookRatio)
        imageView.setRadius(bookRadius)
        imageView.scaleType = ScaleType.FIT_CENTER

        val imageParams = if (bookWidth == 0f) {
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        } else {
            LayoutParams(bookWidth.toInt(), LayoutParams.WRAP_CONTENT)
        }

        addView(imageView, 0, imageParams)

        initStatic()
        viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                viewTreeObserver.removeOnGlobalLayoutListener(this)
                initStatic()
            }
        })
    }

    fun setPlaceholderImageResource(@DrawableRes drawableRes: Int) {
        imageView.setImageResource(drawableRes)
    }

    private fun initStatic() {
        if (preSale == null) {
            preSale = SuperTextView(context)
            preSale?.text = "预售"
            preSale?.textSize = 9f
            preSale?.setTextColor_(Color.WHITE)
            preSale?.setTextPressedColor_(Color.WHITE)
            preSale?.gravity = Gravity.CENTER
            preSale?.setBackgroundColor_(
                resources.getColor(
                    R.color.lib_framework_price_color,
                    null
                )
            )
            preSale?.setBackgroundPressedColor(
                resources.getColor(
                    R.color.lib_framework_price_color,
                    null
                )
            )
            preSale?.setRadius(2f.roundPx().toFloat())
            preSale?.setPadding(6f.roundPx(), (0.5).roundPx(), 6f.roundPx(), (0.5).roundPx())
            val preSaleParams =
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(4f.roundPx())
                }
            preSaleParams.gravity = Gravity.TOP
            preSale?.isClickable = false
            addView(preSale, 1, preSaleParams)
            setShowPresale(showPresale)
        }

        //运营标签
        if (operateTagView == null) {
            operateTagView = SuperTextView(context)
            operateTagView?.text = ""
            operateTagView?.textSize = 8f
            operateTagView?.setTextColor_(Color.WHITE)
            operateTagView?.setTextPressedColor_(Color.WHITE)
            operateTagView?.gravity = Gravity.CENTER
            operateTagView?.setBackgroundColor_(
                resources.getColor(
                    R.color.lib_framework_price_color,
                    null
                )
            )
            operateTagView?.setBackgroundPressedColor(
                resources.getColor(
                    R.color.lib_framework_price_color,
                    null
                )
            )
            //operateTagView?.setRadius(2f.roundPx().toFloat())
            operateTagView?.setPadding(6f.roundPx(), 1f.roundPx(), 6f.roundPx(), 1f.roundPx())
            val operateTagParams =
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(0, 8f.roundPx(), 0, 0)
                }
            operateTagParams.gravity = Gravity.TOP
            operateTagView?.isClickable = false
            addView(operateTagView, 1, operateTagParams)
            setShowOperateTag(showOperateTag, GoodsEntity.SpuSubjectTag())
        }
        if (replenish == null) {
            replenish = SuperTextView(context)
            replenish?.text = "补货中"
            replenish?.textSize = 10f
            replenish?.setTextColor_(Color.WHITE)
            replenish?.gravity = Gravity.CENTER
            replenish?.setBackgroundColor_(Color.parseColor("#80000000"))
            replenish?.setBackgroundPressedColor(Color.parseColor("#80000000"))
            replenish?.setRadius(2f.roundPx().toFloat())
            replenish?.setPadding(6f.roundPx(), 3f.roundPx(), 6f.roundPx(), 3f.roundPx())
            val replenishParams =
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    setMargins(4f.roundPx())
                }
            replenishParams.gravity = Gravity.BOTTOM
            addView(replenish, 2, replenishParams)
            setShowRep(showReplenish)
        }
        /* 运营广告 */
        if (adView == null) {
            adView = SuperTextView(context)
            adView?.text = adContentStr
            adView?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, if (bookWidth < 80f.roundPx()) 8f else 9f)
            adView?.setTextColor_(Color.WHITE)
            adView?.gravity = Gravity.CENTER
            adView?.setBackgroundColor_(Color.parseColor("#66000000"))
            adView?.setBackgroundPressedColor(Color.parseColor("#66000000"))
            adView?.setBottomLeftRadius(bookRadius)
            adView?.setBottomRightRadius(bookRadius)
            adView?.setPadding(0, 5f.roundPx(), 0, 5f.roundPx())
            val advParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            advParams.gravity = Gravity.BOTTOM
            addView(adView, 3, advParams)
            setShowAdTag(adContentStr)
        }
    }

    /**
     * 设置封面图片
     * @param spuType 商品类型，用于展示指定的展位图和错误图，和placeDrawableRes、placeDrawableRes互斥
     * @param placeDrawableRes 加载默认图，和spuType互斥，优先级高于spuType
     * @param errorDrawableRes 错误默认图，和spuType互斥，优先级高于spuType
     * @param isChildrenHall 是否是少儿馆
     */
    fun setImageUrl(
        url: Any?,
        localDrawableRes: Int? = null,
        spuType: Int?,
        placeDrawableRes: Int? = null,
        errorDrawableRes: Int? = null,
        isChildrenHall: Boolean = false,
    ) {
        /* 这边的逻辑会导致图片被下载两次，实在没办法改了，等以后优化 */
        val mLocalDrawableRes = getResData(localDrawableRes, spuType, localDrawableRes, isChildrenHall)
        val mPlaceDrawableRes = getResData(localDrawableRes, spuType, placeDrawableRes, isChildrenHall)
        val mErrorDrawableRes = getResData(localDrawableRes, spuType, errorDrawableRes, isChildrenHall)
        val defaultDrawableRes = if (isChildrenHall) {
            when (spuType) {
                1 -> localDrawableRes ?: R.mipmap.lib_framework_ic_book_default
                else -> R.mipmap.lib_framework_ic_book_default
            }
        } else {
            when (spuType) {
                1 -> localDrawableRes ?: R.mipmap.lib_framework_pld_book_corner
                3 -> R.mipmap.lib_framework_ic_book_default_two
                else -> {
                    R.mipmap.lib_framework_pld_book_corner
                }
            }
        }

        imageView.setImageBitmap(ResourcesCompat.getDrawable(context.resources, defaultDrawableRes, null)?.toBitmap())

        if (null != url && url is String && url.isNotEmpty()) {
            imageView.loadSrcImage(
                url = url,
                placeResource = mPlaceDrawableRes,
                errorResource = mErrorDrawableRes
            )
            if (spuType == 3) {
                imageView.scaleType = ScaleType.CENTER_CROP
            } else {
                try {
                    imageView.scaleType = ScaleType.FIT_CENTER
                    Glide.with(context).load(url).override(imageView.width, imageView.height).placeholder(mPlaceDrawableRes).error(mErrorDrawableRes).addListener(object : RequestListener<Drawable> {
                        override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>, isFirstResource: Boolean): Boolean {
                            return false
                        }

                        override fun onResourceReady(resource: Drawable, model: Any, target: Target<Drawable>?, dataSource: DataSource, isFirstResource: Boolean): Boolean {
                            if ((resource.toBitmap().width) >= (resource.toBitmap().height)) {
                                imageView.scaleType = ScaleType.FIT_CENTER
                            } else {
                                imageView.scaleType = ScaleType.CENTER_CROP
                            }
                            return false
                        }

                    }).into(imageView)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            imageView.apply {
                //launch(data = defaultDrawableRes)
                setImageResource(mLocalDrawableRes)
                scaleType = if (spuType == 3) {
                    ScaleType.CENTER_CROP
                } else {
                    ScaleType.FIT_XY
                }
            }
        }
    }

    fun getResData(
        localDrawableRes: Int? = null,
        spuType: Int?,
        drawableRes: Int? = null,
        isChildrenHall: Boolean = false
    ): Int {
        return if (isChildrenHall) {
            drawableRes ?: localDrawableRes ?: R.mipmap.lib_framework_ic_book_default
        } else {
            when (spuType) {
                3 -> R.mipmap.lib_framework_ic_book_default_two
                else -> {
                    drawableRes ?: localDrawableRes ?: R.mipmap.lib_framework_pld_book_corner
                }
            }
        }
    }

    fun setBookWidth(bookWidth: Float) {
        this.bookWidth = bookWidth
        val imageParams = when (bookWidth) {
            0f -> {
                LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            }

            -1f -> {
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
            }

            else -> {
                LayoutParams(bookWidth.toInt(), LayoutParams.WRAP_CONTENT)
            }
        }
        imageView.layoutParams = imageParams
    }

    /**
     * 设置图片宽高比
     */
    fun setBookRatio(ratio: Float = 1.5125f) {
        val imageView = get(0)
        if (imageView is SuperImageView) {
            imageView.setmRatio(ratio)
        }
    }

    /**
     * 设置图片圆角
     */
    fun setBookRadius(radius: Float) {
        val imageView = get(0)
        if (imageView is SuperImageView) {
            imageView.setRadius(radius)
        }
    }

    /**
     * 设置图片高比、圆角
     */
    fun setBookRatioRadius(ratio: Float = 1.5125f, radius: Float) {
        val imageView = get(0)
        if (imageView is SuperImageView) {
            imageView.setRatioRadius(ratio, radius)
        }
    }

    /**
     * 是否显示预售
     */
    fun setShowPresale(show_presale: Boolean) {
        showPresale = show_presale
        preSale?.visibility = if (showPresale) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    /**
     * 是否显示运营标签（人气、新品）
     */
    fun setShowOperateTag(isShow: Boolean, tagBean: GoodsEntity.SpuSubjectTag) {
        showOperateTag = isShow
        val tagName = if (tagBean.hasPopularity) {
            "人气"
        } else if (tagBean.hasNew) {
            "新品"
        } else {
            ""
        }
        operateTagView?.text = tagName
        operateTagView?.textSize = 9f
        operateTagView?.visibility = if (showOperateTag && tagName != "") {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    /**
     * 设置运营广告位内容
     */
    fun setShowAdTag(adContentStr: String = "") {
        this.showAd = adContentStr.isNotEmpty()
        this.adContentStr = adContentStr
        adView?.visibility = if (showAd) {
            View.VISIBLE
        } else {
            View.GONE
        }
        adView?.text = adContentStr
    }

    /**
     *
     */
    fun setScaleType(scaleType: ScaleType) {
        imageView.scaleType = scaleType
    }

    /**
     * 设置最新展示样式（高度相同）
     *
     * xxxxx    xxxxxxx
     * x   x    xxxxxxx
     * xxxxx    xxxxxxx
     *
     */
    fun setShowStyleOne(spuType: Int) {
        if (spuType == 3 || spuType == 1 || 4 == spuType) {
            if (spuType == 3) {
                val imageParams =
                    LayoutParams((bookWidth * 1.5125f).toInt(), LayoutParams.WRAP_CONTENT)
                imageView.layoutParams = imageParams
                setBookRatioRadius(ratio = 1f, radius = 4f.roundPx().toFloat())
                radius = 4f.roundPx().toFloat()
            } else {
                val imageParams = LayoutParams(bookWidth.toInt(), LayoutParams.WRAP_CONTENT)
                imageView.layoutParams = imageParams
                setBookRatioRadius(radius = 2f.roundPx().toFloat())
                radius = 2f.roundPx().toFloat()
            }
        }
    }

    /**
     * 设置最新展示样式（宽度相同）
     *
     * xxxxx
     * x   x
     * xxxxx
     *
     * xxxxx
     * xxxxx
     */
    fun setShowStyleTwo(spuType: Int, isCustom: Boolean? = false) {
        if (spuType == 3 || spuType == 1 || 4 == spuType) {
            if (bookWidth == 0f) {
                val imageParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                imageView.layoutParams = imageParams
            } else {
                val imageParams = LayoutParams(bookWidth.toInt(), LayoutParams.WRAP_CONTENT)
                imageView.layoutParams = imageParams
            }
            if (spuType == 3) {
                setBookRatioRadius(
                    ratio = 1f, radius = if (isCustom == true) {
                        radius
                    } else {
                        2f.roundPx().toFloat()
                    }
                )
            } else {
                setBookRatioRadius(
                    radius = if (isCustom == true) {
                        radius
                    } else {
                        2f.roundPx().toFloat()
                    }
                )
            }
            radius = if (isCustom == true) {
                radius
            } else {
                2f.roundPx().toFloat()
            }
        }
    }

    /**
     * 是否显示补货
     */
    private fun setShowRep(show_rep: Boolean) {
        showReplenish = show_rep
        replenish?.visibility = if (showReplenish) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }
}