package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkBookListCardViewBinding
import com.sisyphe.framework.widget.InteractionView
import com.sisyphe.gaea.entity.read.ArticleRecommendCardInfo
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx


/***
 * 组件化ui开发
 * 2023-8-17  需求app app v16.2
 * 墨客地址 https://app.mockplus.cn/s/AOTq92zi1Jw
 * 所有横排书单组件确认
 * 总计3种类型，即M-L-S
 * 是否有互动数据类型
 * 使用方式，代码使用
 * build().setData()
 */
class BookListCardView : ConstraintLayout {

    /**
     * 大小类型
     */
    private var mSizeType = CoverSizeEnums.L

    /**
     * 是否有互动数据（是否显示底部点赞，收藏）
     */

    private var mHasInteractiveData = true

    /**
     * 卡片背景
     */
    private var mBgColor = CoverBg.WHITE

    /**
     * 卡片固定宽度，如果不设置默认最大，
     * 设置后以设置的为准
     */
    private var mWidth = 0

    /**
     * 来源页面
     */
    private var mSourceFrom = ""

    private val mBinding = LibFrameworkBookListCardViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var mOnItemClickListener: OnItemClickListener? = null

    private var mArticleRecommendCardInfo: ArticleRecommendCardInfo? = null

    private var mCleanMargin = false

    private var mCleanPadding = false

    constructor(context: Context) : super(context)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        val array = getContext().theme.obtainStyledAttributes(attrs, R.styleable.BookListCard, defStyle, 0)
        val coverBg = array.getInt(R.styleable.BookListCard_coverBg, 0)
        mBgColor = when (coverBg) {
            0 -> {
                CoverBg.WHITE
            }

            1 -> {
                CoverBg.GRAY
            }

            else -> {
                CoverBg.NONE
            }
        }

        val sizeType = array.getInt(R.styleable.BookListCard_sizeType, 0)
        mSizeType = when (sizeType) {
            0 -> {
                CoverSizeEnums.L
            }

            1 -> {
                CoverSizeEnums.M
            }

            else -> {
                CoverSizeEnums.S
            }
        }
        mHasInteractiveData = array.getBoolean(R.styleable.BookListCard_hasInteractiveData, true)
        array.recycle()
        initView()
    }


    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }


    /**
     * hasInteractiveData:是否有互动数据（是否显示底部点赞，收藏）
     * coverSizeEnums:书本封面大小
     * coverBg:背景颜色
     * viewWidth：view 的宽
     * sourceFrom：来源页面
     * articleRecommendCardInfo ：数据
     */
    fun build(
        hasInteractiveData: Boolean = true,
        coverSizeEnums: CoverSizeEnums = CoverSizeEnums.L,
        coverBg: CoverBg = CoverBg.WHITE,
        viewWidth: Int = 0,
        sourceFrom: String = "",
        articleRecommendCardInfo: ArticleRecommendCardInfo,
        onItemClickListener: OnItemClickListener? = null,
        cleanMargin: Boolean = false,
        cleanPadding: Boolean = false,
    ) {
        mHasInteractiveData = hasInteractiveData
        mSizeType = coverSizeEnums
        mBgColor = coverBg
        mWidth = viewWidth
        mSourceFrom = sourceFrom
        mArticleRecommendCardInfo = articleRecommendCardInfo
        mOnItemClickListener = onItemClickListener
        mCleanMargin = cleanMargin
        mCleanPadding = cleanPadding
    }


    private fun initView() {
        cleanPadding()
        cleanMargin()
        setViewWidth()
        setCoverSize()
        setInteractiveData()
        setBackgroundColor()
        setSubTitleMaxLine()
        setTextColor()
    }


    fun start() {
        initView()
        setData(mArticleRecommendCardInfo)
    }

    private fun setData(articleRecommendCardInfo: ArticleRecommendCardInfo?) {
        articleRecommendCardInfo?.let {

            mBinding.libFrameworkBookListCardViewTitle.text = articleRecommendCardInfo.title
            mBinding.libFrameworkBookListCardViewDescribe.text = articleRecommendCardInfo.description
            val imageUrl = (articleRecommendCardInfo.showImgDTO?.listImg?.split(",")?.get(0) ?: "").split(",")[0]
            setImageView(imageUrl)

            mBinding.libFrameworkBookListCardViewNum.apply {
                text = String.format("%s本", articleRecommendCardInfo.goodsCount)
                visibility = if ((articleRecommendCardInfo.goodsCount ?: 0) > 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            mBinding.root.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.bookListDetail)
                    .withString(CommonConstant.Args.ARTICLE_ID, articleRecommendCardInfo.articleId)
                    .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, mSourceFrom)
                    .navigation()
                mOnItemClickListener?.click(articleRecommendCardInfo.articleId)
            }

            if (!mHasInteractiveData) {
                return
            }

            mBinding.libFrameworkBookListCardViewInteractionView.setData(
                InteractionView.InteractionEntity(
                    browseNumber = articleRecommendCardInfo.viewNum.toLong(),
                    commentNum = articleRecommendCardInfo.commentNum.toLong(),
                    thumbsNumber = articleRecommendCardInfo.thumbsUpNum.toLong(),
                    collectionNum = articleRecommendCardInfo.collectionNum.toLong()
                ), true
            )
        }
    }


    /**
     * 临时解决方案
     * 后续应该自己封装成控件
     */
    private fun setImageView(imageUrl: String) {
        Glide.with(context)
            .asBitmap()
            .load(imageUrl)
            .placeholder(R.mipmap.lib_framework_pld_book_corner)
            .error(R.mipmap.lib_framework_pld_book_corner)
            .fitCenter()
            .into(object : SimpleTarget<Bitmap>() {
                override fun onResourceReady(
                    resource: Bitmap,
                    transition: Transition<in Bitmap>?
                ) {
                    mBinding.libFrameworkBookListCardViewCover.setImageBitmap(resource)
                    if (resource.width >= resource.height) {
                        mBinding.libFrameworkBookListCardViewCover.scaleType = ImageView.ScaleType.FIT_CENTER
                    } else {
                        mBinding.libFrameworkBookListCardViewCover.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                }
            })
    }


    private fun setTextColor() {
        when (mSizeType) {
            CoverSizeEnums.L -> {
                mBinding.libFrameworkBookListCardViewTitle.setTextColor(Color.parseColor("#000000"))
            }

            else -> {
                mBinding.libFrameworkBookListCardViewTitle.setTextColor(Color.parseColor("#333333"))
            }
        }
    }


    /**
     * 动态设置整个view最大宽度
     */
    private fun setViewWidth() {
        if (mWidth == 0) {
            return
        }
        val params = mBinding.root.layoutParams
        params.width = mWidth.roundPx()
    }


    /**
     * 清除margin
     * CoverBg.WHITE不生效，仅没阴影的时候生效
     */
    private fun cleanMargin() {
        if (!mCleanMargin) {
            return
        }

        if (mBgColor == CoverBg.WHITE) {
            return
        }
        val lp = mBinding.libFrameworkBookListCardViewBg.layoutParams as LayoutParams
        lp.leftMargin = 0
        lp.rightMargin = 0
        lp.topMargin = 0
        lp.bottomMargin = 0
        mBinding.libFrameworkBookListCardViewBg.layoutParams = lp
    }


    private fun cleanPadding() {
        if (!mCleanPadding) {
            return
        }

        if (mBgColor == CoverBg.WHITE) {
            return
        }

        mBinding.libFrameworkBookListCardViewBg.setPadding(0, 0, 0, 0)
    }


    /**
     * 动态设置padding
     */
    fun setViewPadding(value: Int) {
        mBinding.libFrameworkBookListCardViewBg.setPadding(value, value, value, value)
    }


    /**
     * 动态设置Margin
     */
    fun setViewMargin(leftMargin: Int, rightMargin: Int, topMargin: Int, bottomMargin: Int) {
        val lp = mBinding.libFrameworkBookListCardViewBg.layoutParams as LayoutParams
        lp.leftMargin = leftMargin
        lp.rightMargin = rightMargin
        lp.topMargin = topMargin
        lp.bottomMargin = bottomMargin
        mBinding.libFrameworkBookListCardViewBg.layoutParams = lp
    }


    /**
     * 设置封面大小
     */
    private fun setCoverSize() {
        val cover = mBinding.libFrameworkBookListCardViewCover
        val coverShadow = mBinding.libFrameworkBookListCardViewCoverShadow
        when (mSizeType) {
            CoverSizeEnums.L -> {
                cover.layoutParams.width = 80.px().toInt()
                cover.layoutParams.height = 120.px().toInt()
                coverShadow.layoutParams.width = 9.px().toInt()
                coverShadow.layoutParams.height = 116.px().toInt()
            }

            CoverSizeEnums.M -> {
                cover.layoutParams.width = 66.px().toInt()
                cover.layoutParams.height = 99.px().toInt()
                coverShadow.layoutParams.width = 9.px().toInt()
                coverShadow.layoutParams.height = 95.px().toInt()
            }

            else -> {
                cover.layoutParams.width = 56.px().toInt()
                cover.layoutParams.height = 84.px().toInt()
                coverShadow.layoutParams.width = 8.px().toInt()
                coverShadow.layoutParams.height = 81.px().toInt()
            }
        }
    }


    /***
     * 是否有互动数据
     * 无，最大行数显示为3行
     * 有，最大行数显示为2行
     * 仅L型号有互动数据
     */
    private fun setInteractiveData() {
        if (mHasInteractiveData && mSizeType == CoverSizeEnums.L) {
            mBinding.libFrameworkBookListCardViewInteractionView.visibility = View.VISIBLE
        } else {
            mBinding.libFrameworkBookListCardViewInteractionView.visibility = View.GONE
        }
    }


    /**
     * 副标题最大行数设置
     */
    private fun setSubTitleMaxLine() {
        if (mHasInteractiveData && mSizeType == CoverSizeEnums.L) {
            mBinding.libFrameworkBookListCardViewDescribe.maxLines = 2
            mBinding.libFrameworkBookListCardViewDescribe.setLines(2)
        } else if (mSizeType == CoverSizeEnums.S || mSizeType == CoverSizeEnums.M) {
            mBinding.libFrameworkBookListCardViewDescribe.maxLines = 2
            mBinding.libFrameworkBookListCardViewDescribe.setLines(2)
        } else {
            mBinding.libFrameworkBookListCardViewDescribe.maxLines = 3
            mBinding.libFrameworkBookListCardViewDescribe.setLines(3)
        }
    }


    /**
     * 背景颜色设置
     */
    private fun setBackgroundColor() {
        when (mBgColor) {
            CoverBg.WHITE -> {
                mBinding.libFrameworkBookListCardViewBg.setBackgroundResource(R.drawable.lib_framework_book_list_card_bg_white)
                mBinding.libFrameworkBookListCardView.visibility = View.VISIBLE
            }

            CoverBg.GRAY -> {
                mBinding.libFrameworkBookListCardViewBg.setBackgroundResource(R.drawable.lib_framework_book_list_card_bg_gray)
                mBinding.libFrameworkBookListCardView.visibility = View.GONE
            }

            else -> {
                mBinding.libFrameworkBookListCardView.visibility = View.GONE
                mBinding.libFrameworkBookListCardViewBg.setBackgroundResource(R.color.ps_color_transparent)
            }
        }
    }


    interface OnItemClickListener {
        fun click(articleId: String)
    }


    /***
     * 书本封面大小
     */
    enum class CoverSizeEnums {

        /**
         * 大号
         */
        L,

        /**
         * 中号
         */
        M,

        /**
         * 小号
         */
        S,
    }

    /***
     * 背景颜色
     */
    enum class CoverBg {

        /**
         * 白色
         */
        WHITE,

        /**
         * 中号
         */
        GRAY,

        /**
         * 小号
         */
        NONE,
    }


}