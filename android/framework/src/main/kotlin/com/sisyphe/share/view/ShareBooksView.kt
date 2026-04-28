package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterBooksStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.SisypheBookShadowCover
import com.sisyphe.framework.view.blur.BlurAlgorithm2FastBlur
import com.sisyphe.framework.widget.ShadowDrawable
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx


/**
 * 书单 海报样式
 */
class ShareBooksView(context: Context, private val posterType: PosterType, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding = LibFrameworkSharePosterBooksStyleBinding.inflate(LayoutInflater.from(context))

    enum class PosterType {
        /**
         * 多书样式
         */
        MULTI_BOOKS,

        /**
         * 主图样式
         */
        HOME_BOOK
    }

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding.libSharePosterBooksStyleTopView.setTitle("书单")
        //绑定数据
        val title = data?.normalObject?.title
        val description = data?.normalObject?.desc
        val coverImageUrl = when (posterType) {
            PosterType.MULTI_BOOKS -> {
                data?.normalObject?.coverUrl?.ifEmpty {
                    if (data.normalObject.imageUrls?.isNotEmpty() == true) data.normalObject.imageUrls[0] else ""
                }
            }

            PosterType.HOME_BOOK -> {
                data?.normalObject?.majorImageUrl
            }
        }
        //分类
        val cate = data?.normalObject?.authorPress
        contentBinding.libSharePosterBooksStyleTitle.text = title
        contentBinding.libSharePosterBooksStyleDescrip.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description
        contentBinding.libSharePosterBooksStyleCate.text = cate
        val posterView = contentBinding.root
        setRatio(posterView)
        contentBinding.libSharePosterBooksStyleBg.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                height = contentBinding.libSharePosterBooksStyleContent.measuredHeight
            }
        }

        contentBinding.libSharePosterBooksStyleBg.loadSrcImage(
            url = coverImageUrl ?: "",
            placeResource = R.mipmap.lib_framework_new_book_pld,
            errorResource = R.mipmap.lib_framework_new_book_pld,
            radius = 8
        )

        if (posterType == PosterType.MULTI_BOOKS) {
            val windowBackground = contentBinding.libSharePosterBooksStyleBg.background
            contentBinding.libSharePosterBooksStyleBlur.setupWith(contentBinding.libSharePosterBooksStyleBgContainer, BlurAlgorithm2FastBlur())
                .setFrameClearDrawable(windowBackground)
                .setBlurRadius(8f)

            contentBinding.libFrameworkLibSharePosterBooksStyleBgIcMasker.visibility = View.GONE
        } else {
            contentBinding.libFrameworkLibSharePosterBooksStyleBgIcMasker.visibility = View.VISIBLE
        }

        //设置书封
        val imageUrls = data?.normalObject?.imageUrls
        val count = if ((imageUrls?.size ?: 0) > 7) 7 else imageUrls?.size ?: 0
        val ids = resources.obtainTypedArray(R.array.coverIds)
        val guideIds = resources.obtainTypedArray(R.array.guideIds)
        //根据倍数获取每门书的右间距
        var tempCount = 0
        if (count > 0) {
            for (i in 0 until count) {
                val imageView = SisypheBookShadowCover(context).apply {
                    id = ids.getResourceId(i, 0)
                    setScaleType(ImageView.ScaleType.CENTER_CROP)
                    setImageUrl(imageUrls?.get(i), null, null)
                    setShadow(
                        shadowOffX = 4f.px(),
                        shadowOffY = 4f.px(),
                        showTopShadow = false,
                        cornerRadius = 0,
                        shadowLimit = 4f.roundPx(),
                        shadowColor = Color.parseColor("#4D000000")
                    )
                    isShowLeftShadow(false)
                }
                var height = 96f.roundPx()
                var width = 64f.roundPx()
                if (i % 2 == 0) {
                    height = 105f.roundPx()
                    width = 70f.roundPx()
                }
                imageView.setWeight(width.toFloat(), height.toFloat())
                if (i == 0) {
                    contentBinding.libSharePosterBooksStyleCoversContainer.addView(imageView, 0, LayoutParams(width + 8f.roundPx(), height + 4f.roundPx()).apply {
                        bottomToBottom = LayoutParams.PARENT_ID
                        leftToLeft = LayoutParams.PARENT_ID
                    })
                } else {
                    contentBinding.libSharePosterBooksStyleCoversContainer.addView(imageView, 0, LayoutParams(width + 8f.roundPx(), height + 4f.roundPx()).apply {
                        bottomToBottom = LayoutParams.PARENT_ID
                        leftToRight = guideIds.getResourceId(i - 1, 0)
                    })
                }
                if (i < count - 1) {
                    val guideLine = View(context).apply {
                        id = guideIds.getResourceId(i, 0)
                    }
                    if (i == 5) {
                        contentBinding.libSharePosterBooksStyleCoversContainer.addView(guideLine, 0, LayoutParams(0, 0).apply {
                            bottomToBottom = LayoutParams.PARENT_ID
                            rightToRight = ids.getResourceId(i, 0)
                            setMargins(0, 0, 52f.roundPx(), 0)
                        })
                    } else {
                        if (i % 2 == 0) {
                            contentBinding.libSharePosterBooksStyleCoversContainer.addView(guideLine, 0, LayoutParams(0, 0).apply {
                                bottomToBottom = LayoutParams.PARENT_ID
                                rightToRight = ids.getResourceId(i, 0)
                                setMargins(0, 0, (10 * tempCount + 13).roundPx(), 0)
                            })
                            tempCount++
                        } else {
                            contentBinding.libSharePosterBooksStyleCoversContainer.addView(guideLine, 0, LayoutParams(0, 0).apply {
                                bottomToBottom = LayoutParams.PARENT_ID
                                rightToRight = ids.getResourceId(i, 0)
                                setMargins(0, 0, (10 * tempCount + 19).roundPx(), 0)
                            })
                        }
                    }
                }
            }
        }

        rqcodeBitmap?.let {
            contentBinding.libSharePosterBooksStyleBottomView.setQrcode(it, "查看更多书单")
        }
        postDelayedView(posterView)
    }

    fun setPosterImage(coverImage: ImageView?, bmp: Bitmap?) {
        coverImage?.setImageBitmap(bmp)
        try {
            //处理书封阴影
            ShadowDrawable.setShadowDrawable(
                coverImage, 8 * 3,
                Color.parseColor("#80000000"), 15, 4, 4
            )
        } catch (e: Exception) {
            e.stackTrace
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}