package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterGoodOneStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.blur.BlurAlgorithm2FastBlur
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.getThemeColorTemplate
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * 书籍分享 海报样式一
 */
class ShareGoodOneView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkSharePosterGoodOneStyleBinding? = null

    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onDetachedFromWindow() {
        cancel()
        super.onDetachedFromWindow()
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterGoodOneStyleBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            val titleName = shareObject.normalObject?.title
            val coverImageUrl = shareObject.normalObject?.coverUrl
            val authorPress = shareObject.normalObject?.authorSpan
            contentBinding?.apply {

                if (LoginJumpUtils.isLoginJump(context, false)) {
                    libSharePosterGoodOneStyleDiv.visibility = View.GONE

                    libSharePosterGoodOneStyleUserAvatar.apply {
                        bindData(
                            UserEntity(
                                avatarUrl = Cache.userInfo?.avatarUrl
                            )
                        )
                        visibility = View.VISIBLE
                    }

                    libSharePosterGoodOneStylePersonName.apply {
                        text = "${Cache.userInfo?.nickName ?: ""} 推荐了一本好书"
                        visibility = View.VISIBLE
                    }
                } else {
                    libSharePosterGoodOneStyleDiv.visibility = View.VISIBLE
                    libSharePosterGoodOneStylePersonName.visibility = View.GONE
                    libSharePosterGoodOneStyleUserAvatar.visibility = View.GONE
                }

                libSharePosterGoodOneStyleBookCover.loadSrcImage(
                    url = coverImageUrl ?: "",
                    onResourceReady = { view, bitmap ->
                        val width = bitmap.width
                        val height = bitmap.height
                        if (width >= height) {
                            view.scaleType = ImageView.ScaleType.FIT_CENTER
                        } else {
                            view.scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                        view.setImageBitmap(bitmap)
                    },
                    onLoadCleared = { view ->
                        view.apply {
                            setImageResource(R.mipmap.lib_framework_new_book_pld)
                            scaleType = ImageView.ScaleType.FIT_XY
                        }
                    }
                )

                libSharePosterGoodOneStyleBookName.text = titleName
                libSharePosterGoodOneStyleBookAuthor.text = authorPress

                qrcodeBitmap?.let {
                    libSharePosterGoodOneStyleBottomView.setRqcode(it, "发现适合你的好书")
                }
                val posterView = root
                setRatio(posterView)
                libSharePosterGoodOneStyleBg.apply {
                    layoutParams = (layoutParams as LayoutParams).apply {
                        height = libSharePosterGoodOneStyleTopContentBg.measuredHeight + 105f.roundPx()
                    }
                }

                libSharePosterGoodOneStyleBg.loadSrcImage(url = coverImageUrl ?: "")

                val windowBackground = libSharePosterGoodOneStyleBg.background
                libSharePosterGoodOneStyleBlur.setupWith(libSharePosterGoodOneStyleBgContainer, BlurAlgorithm2FastBlur())
                    .setFrameClearDrawable(windowBackground)
                    .setBlurRadius(25f)

                libSharePosterGoodOneStyleBg.loadSrcImage(
                    url = coverImageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_new_book_pld,
                    errorResource = R.mipmap.lib_framework_new_book_pld,
                )

                coverImageUrl.getThemeColorTemplate {
                    launch(Dispatchers.Main) {
                        when (it) {
                            PaletteEnum.RED -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_red
                                )
                            }

                            PaletteEnum.YELLOW -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_yellow
                                )
                            }

                            PaletteEnum.BLUE -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_blue
                                )
                            }

                            PaletteEnum.GREEN -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_green
                                )
                            }

                            PaletteEnum.PURPLE -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_purple
                                )
                            }

                            else -> {
                                libSharePosterGoodOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_gray
                                )
                            }
                        }
                        postDelayedView(posterView)
                    }
                }
                //防止书封未加载完成
                postDelayedView(posterView)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}