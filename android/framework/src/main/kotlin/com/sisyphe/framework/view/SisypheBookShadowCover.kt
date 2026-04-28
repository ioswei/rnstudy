package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSisypheBookShadowCoverBinding
import com.sisyphe.framework.image.loadImage
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

/**
 * 带阴影与预售标签的图片容器
 * 说明：
 * 普通图书    1、封面比例80：120  2、圆角：0dp 重阴影：（#808080  80% x 4 y 4 模糊 6） 轻阴影：（ #7A7A7A  15% x 0 y 4 模糊 6）
 * 文创书封
 * 少儿书封    1、封面比例100：118 2、圆角：8dp 阴影：（#7A7A7A  15% x 0 y 4 模糊 6）
 *
 * 注意：目前只支持from=3字段设置文创，from=1与currentShadowModel=3可以设置少儿，其他设置与不设置均按照图书展示
 */
class SisypheBookShadowCover @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private var binding =
        LibFrameworkSisypheBookShadowCoverBinding.inflate(LayoutInflater.from(context), this, true)

    //自定义参数是否有效
    private var currentShadowModel = 0

    //实际宽度
    private var widthWeight = 96f.roundPx()

    //书封圆角
    private var bookRadius = 2f.roundPx()

    private var showOperateTag = false// 是否显示运营标签（新品、人气）

    // 是否显示运营广告
    private var showAdTag = false
    private var adContentStr = ""

    //原始宽高
    private var widthOriginal = 80f.px()
    private var heightOriginal = 120f.px()

    //默认（兼容）
    private val shadowModelNormal = 0

    //重阴影
    private val shadowModelHeavy = 1

    //轻阴影
    private val shadowModelLight = 2

    //少儿
    private val shadowModeChild = 3

    private var showTopShadow = true
    private var showLeftShadow = true

    private val mShadowColorHeavy = "#66808080"
    private val mShadowColorLight = "#267A7A7A"
    private val mShadowLimit = 5.roundPx()
    private var mShadowOffX = 4.px()
    private val mShadowOffY = 4.px()


    init {
        val array = getContext().theme.obtainStyledAttributes(
            attrs,
            R.styleable.SisypheBookShadowCover,
            0,
            0
        )
        currentShadowModel = array.getInt(R.styleable.SisypheBookShadowCover_cover_shadow_model, 0)

        if (currentShadowModel != shadowModelNormal) {
            //默认样式，模式：书封
            bookRadius = if (currentShadowModel == shadowModeChild) {
                8f.roundPx()
            } else {
                0f.roundPx()
            }
            //原始宽高
            widthOriginal =
                array.getDimension(R.styleable.SisypheBookShadowCover_cover_shadow_width, 0f)
            heightOriginal =
                array.getDimension(
                    R.styleable.SisypheBookShadowCover_cover_shadow_height,
                    0f
                )
            //实际宽度
            widthWeight = widthOriginal.toInt()

            val showTopShadow =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_top_shadow, true)
            val showLeftShadow =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_left_shadow, true)
            val isOffset =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_is_offset, true)

            binding.libFrameworkSisypheBookShadowCoverShadow.apply {
                //默认会向左偏移5dp 设置isOffset后可取消
                if (isOffset) {
                    (layoutParams as LayoutParams).setMargins(
                        (-6).roundPx(),
                        0,
                        0,
                        0
                    )
                }
                setCornerRadius(bookRadius)
                setShadowLimit(mShadowLimit)
                setShadowColor(Color.parseColor(mShadowColorHeavy))
                setShadowOffsetX(mShadowOffX)
                setShadowOffsetY(mShadowOffY)
                setShadowHiddenTop(!showTopShadow)
                setShadowHiddenLeft(!showLeftShadow)
            }
            //设置默认占位图
            binding.libFrameworkSisypheBookShadowCoverImage.setImageDrawable(
                ResourcesCompat.getDrawable(
                    context.resources,
                    getDefaultDrawable(
                        from = null,
//                        spuType = 1,
                        placeDrawableRes = null
                    ), null
                )
            )
            //设置封面圆角与scaleType
            binding.libFrameworkSisypheBookShadowCoverImage.apply {
                cornerRadius = bookRadius.toFloat()
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            //设置比例
            binding.libFrameworkSisypheBookShadowCoverRectangle.apply {
                layoutParams.width = widthWeight
                if (widthOriginal == 0f || heightOriginal == 0f) {
                    setWeight(widthWeightValue = 80f, heightWeightValue = 120f)
                } else {
                    setWeight(widthWeightValue = widthOriginal, heightWeightValue = heightOriginal)
                }
            }
        } else {
            //兼容模式，参数样式，参数：书封
            bookRadius = array.getDimension(
                R.styleable.SisypheBookShadowCover_cover_shadow_radius,
                2.px()
            ).toInt()


            val width =
                array.getDimension(R.styleable.SisypheBookShadowCover_cover_shadow_width, 96f.px())
            val height = array.getDimension(
                R.styleable.SisypheBookShadowCover_cover_shadow_height,
                144f.px()
            )
            widthWeight = width.toInt()

            val shadowLimit =
                array.getDimension(R.styleable.SisypheBookShadowCover_cover_shadow_limit, 5.px()).toInt()

            val shadowColor = array.getColor(
                R.styleable.SisypheBookShadowCover_cover_shadow_color,
                Color.parseColor("#66808080")
            )

            val shadowOffX = array.getDimension(
                R.styleable.SisypheBookShadowCover_cover_shadow_offset_x,
                4f.px()
            )
            val shadowOffY = array.getDimension(
                R.styleable.SisypheBookShadowCover_cover_shadow_offset_y,
                4f.px()
            )

            val showTopShadow =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_top_shadow, true)
            val showLeftShadow =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_left_shadow, true)
            val isOffset =
                array.getBoolean(R.styleable.SisypheBookShadowCover_cover_show_is_offset, true)

            binding.libFrameworkSisypheBookShadowCoverShadow.apply {
                //默认会向左偏移5dp 设置isOffset后可取消
                if (isOffset) {
                    (layoutParams as LayoutParams).setMargins(
                        (-6).roundPx(),
                        0,
                        0,
                        0
                    )
                }
                setCornerRadius(bookRadius)
                setShadowLimit(shadowLimit)
                setShadowColor(shadowColor)
                setShadowOffsetX(shadowOffX)
                setShadowOffsetY(shadowOffY)
                setShadowHiddenTop(!showTopShadow)
                setShadowHiddenLeft(!showLeftShadow)
            }

            binding.libFrameworkSisypheBookShadowCoverImage.apply {
                cornerRadius = bookRadius.toFloat()
                scaleType = ImageView.ScaleType.FIT_CENTER
            }

            binding.libFrameworkSisypheBookShadowCoverRectangle.apply {
                layoutParams.width = width.toInt()
                setWeight(
                    widthWeightValue = width,
                    heightWeightValue = height
                )
            }
        }
    }

    /**
     *         <!--阴影模式-->
     *         <attr name="cover_shadow_model" format="enum">
     *             <enum name="NORMAL" value="0" />
     *             <enum name="HEAVY" value="1" />
     *             <enum name="LIGHT" value="2" />
     *             <enum name="CHILD" value="3" />
     *         </attr>
     */
    fun setShadowModel(model: Int) {
        currentShadowModel = model
    }

    /**
     * 设置宽高比
     */
    fun setWeight(widthWeight: Float, heightWeight: Float) {
        binding.libFrameworkSisypheBookShadowCoverRectangle.apply {
            layoutParams.width = widthWeight.toInt()
            setWeight(widthWeight, heightWeight)
        }
    }

    /**
     * 设置书封圆角
     */
    fun setBookCoverRadius(bookRadius: Float) {
        this.bookRadius = bookRadius.toInt()
        binding.libFrameworkSisypheBookShadowCoverImage.apply {
            cornerRadius = bookRadius
        }
    }

    /**
     * 设置阴影圆角
     */
    fun setShadowCoverRadius(shadowRadius: Float) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            setCornerRadius(shadowRadius.toInt())
        }
    }


    /**
     *设置自适应宽度的比列
     */
    fun setWarpWeight(widthWeight: Float, heightWeight: Float) {
        binding.libFrameworkSisypheBookShadowCoverRectangle.apply {
            layoutParams.width = LayoutParams.MATCH_PARENT
            setWeight(widthWeight, heightWeight)
        }
    }

    /**
     * 设置控件宽度，只针对模式下生效
     */
    fun setWidth2Model(width: Float) {
        if (currentShadowModel != 0) {
            this.widthWeight = width.toInt()
        }
    }

    /**
     * 设置阴影
     * @param cornerRadius：阴影圆角，shadowLimit：阴影扩散区域，shadowColor：阴影颜色，shadowOffX：x轴阴影偏移量，shadowOffY：y轴阴影偏移量，showTopShadow：是否显示顶部阴影
     */
    fun setShadow(
        cornerRadius: Int?,
        shadowLimit: Int?,
        shadowColor: Int?,
        shadowOffX: Float?,
        shadowOffY: Float?,
        showTopShadow: Boolean?
    ) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            cornerRadius?.let { setCornerRadius(it) }
            shadowLimit?.let { setShadowLimit(it) }
            shadowColor?.let { setShadowColor(it) }
            shadowOffX?.let { setShadowOffsetX(it) }
            shadowOffY?.let { setShadowOffsetY(it) }
            showTopShadow?.let { setShadowHiddenTop(!showTopShadow) }
        }
    }

    fun isShowLeftShadow(showLeftShadow: Boolean?) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            showLeftShadow?.let { setShadowHiddenLeft(!it) }
        }
    }


    fun isShowTopShadow(showTopShadow: Boolean?) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            showTopShadow?.let { setShadowHiddenTop(!it) }
        }
    }

    fun isShowRightShadow(showRightShadow: Boolean?) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            showRightShadow?.let { setShadowHiddenRight(!it) }
        }
    }


    fun isShowBottomShadow(showBottomShadow: Boolean?) {
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            showBottomShadow?.let { setShadowHiddenBottom(!it) }
        }
    }


    /**
     * 是否显示预售
     */
    fun setShowPresale(showPresale: Boolean) {
        binding.libFrameworkSisypheBookShadowCoverMark.visibility = if (showPresale) {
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
        binding.libFrameworkSisypheBookShadowCoverMarkTag.apply {
            text = tagName
            visibility = if (showOperateTag && tagName != "") {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * 设置运营广告位内容
     */
    fun setShowAdTag(adContentStr: String = "") {
        this.showAdTag = adContentStr.isNotEmpty()
        this.adContentStr = adContentStr
        binding.libFrameworkSisypheBookShadowCoverAd.apply {
            setBottomLeftRadius(bookRadius.toFloat())
            setBottomRightRadius(bookRadius.toFloat())
            visibility = if (showAdTag) {
                View.VISIBLE
            } else {
                View.GONE
            }
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, if (widthWeight < 80f.roundPx()) 8f else 9f)
            text = adContentStr
        }
    }


    /**
     * 设置封面的填充模式
     */
    fun setScaleType(scaleType: ImageView.ScaleType) {
        binding.libFrameworkSisypheBookShadowCoverImage.scaleType = scaleType
    }

    /**
     * 模式参数
     * radius:圆角
     * widthScale：比例宽度
     * heightScale：比例高度
     * width：实际宽度
     * shadowLimit：阴影扩散
     * shadowX：阴影X
     * shadowY：阴影Y
     * shadowColor：阴影颜色
     */
    private fun setShadowParams2Model(
        widthScale: Float,
        heightScale: Float,
        shadowColor: String
    ) {
        //默认样式，模式：书封
        binding.libFrameworkSisypheBookShadowCoverShadow.apply {
            setCornerRadius(bookRadius)
            setShadowLimit(mShadowLimit)
            setShadowColor(Color.parseColor(shadowColor))
            setShadowOffsetX(mShadowOffX)
            setShadowOffsetY(mShadowOffY)
            setShadowHiddenTop(!showTopShadow)
            setShadowHiddenLeft(!showLeftShadow)
        }
        //设置封面圆角与scaleType
        binding.libFrameworkSisypheBookShadowCoverImage.apply {
            cornerRadius = bookRadius.toFloat()
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        //设置比例
        binding.libFrameworkSisypheBookShadowCoverRectangle.apply {
            layoutParams.width = widthWeight
            setWeight(widthWeightValue = widthScale, heightWeightValue = heightScale)
        }
    }


    /**
     * 设置封面图片
     * @param spuType 商品类型，用于展示指定的展位图和错误图，和placeDrawableRes、placeDrawableRes互斥
     * @param placeDrawableRes 加载默认图，和spuType互斥，优先级高于spuType
     * @param errorDrawableRes 错误默认图，和spuType互斥，优先级高于spuType
     * @param from 来源位置  1 少儿馆,3 文创
     */
    fun setImageUrl(
        url: Any?,
        local: Drawable? = null,
        spuType: Int?,
        from: Int = 0,
        placeDrawableRes: Int? = null,
        errorDrawableRes: Int? = null
    ) {
        if (currentShadowModel != 0) {
            val widthScale: Float
            val heightScale: Float
            var shadowColor = mShadowColorHeavy
            //新模式
            if (from == 1 || currentShadowModel == shadowModeChild) {//|| spuType == 4
                //处理少儿馆图书封面圆角、阴影和比例
                bookRadius = 8.roundPx()
                widthScale = 100f
                heightScale = 118f
                mShadowOffX = 2.px()
                shadowColor = mShadowColorLight
            } else if (from == 3) {//|| spuType == 3
                //处理文创封面圆角、阴影和比例
                widthScale = 1f
                heightScale = 1f
                if (currentShadowModel == shadowModelHeavy) {
                    bookRadius = 2.roundPx()
                    mShadowOffX = 2.px()
                    shadowColor = mShadowColorHeavy
                } else if (currentShadowModel == shadowModelLight) {
                    bookRadius = 8.roundPx()
                    mShadowOffX = 2.px()
                    shadowColor = mShadowColorLight
                }
            } else {
                //处理图书封面圆角、阴影和比例
                bookRadius = 0.roundPx()
                widthScale = 80f
                heightScale = 120f
                if (currentShadowModel == shadowModelHeavy) {
                    mShadowOffX = 2.px()
                    shadowColor = mShadowColorHeavy
                } else if (currentShadowModel == shadowModelLight) {
                    mShadowOffX = 2.px()
                    shadowColor = mShadowColorLight
                }
            }
            setShadowParams2Model(
                widthScale = widthScale,
                heightScale = heightScale,
                shadowColor = shadowColor
            )
        }
        loadingCoverImage(
            url = url,
            spuType = spuType,
            from = from,
            placeDrawableRes = placeDrawableRes,
            errorDrawableRes = errorDrawableRes
        )
    }

    /**
     * 加载封面
     */
    private fun loadingCoverImage(
        url: Any?,
        spuType: Int?,
        from: Int = 0,
        placeDrawableRes: Int? = getDefaultDrawable(from, spuType),
        errorDrawableRes: Int? = getDefaultDrawable(from, spuType)
    ) {
        binding.libFrameworkSisypheBookShadowCoverImage.setImageDrawable(
            ResourcesCompat.getDrawable(
                context.resources,
                getDefaultDrawable(from = from, placeDrawableRes = placeDrawableRes),
                null
            )
        )
        if (url is String) {
            binding.libFrameworkSisypheBookShadowCoverImage.apply {
                loadImage(
                    url = url,
                    placeResource = placeDrawableRes ?: R.mipmap.lib_framework_pld_book_corner,
                    errorResource = errorDrawableRes ?: R.mipmap.lib_framework_pld_book_corner,
                    block = { isSuccess, drawable ->
                        scaleType = if (isSuccess) {
                            val bitmap = drawable?.toBitmap()
                            val width = bitmap?.width ?: 0
                            val height = bitmap?.height ?: 0
                            if (width >= height) {
                                ImageView.ScaleType.FIT_CENTER
                            } else {
                                ImageView.ScaleType.CENTER_CROP
                            }
                        } else {
                            ImageView.ScaleType.FIT_XY
                        }
                    }
                )
            }
        }
    }

    /**
     * 获取默认图片
     */
    private fun getDefaultDrawable(from: Int?, placeDrawableRes: Int? = null): Int {
        return placeDrawableRes
            ?: if (from == 1 || currentShadowModel == shadowModeChild) {// || spuType == 4
                //少儿
                R.mipmap.lib_framework_ic_book_default
            } else if (from == 3) {// || spuType == 3
                //文创
                R.mipmap.lib_framework_ic_stationery_default
            } else {
                //图书
                R.mipmap.lib_framework_pld_book_corner
            }
    }
}