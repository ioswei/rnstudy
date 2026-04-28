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
import com.sisyphe.framework.databinding.LibFrameworkSharePosterStationeryOneStyleBinding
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
 * 文创分享 海报样式一
 */
class ShareStationeryOneView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block), CoroutineScope by MainScope() {

    private var contentBinding: LibFrameworkSharePosterStationeryOneStyleBinding? = null

    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun onDetachedFromWindow() {
        cancel()
        super.onDetachedFromWindow()
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding =
            LibFrameworkSharePosterStationeryOneStyleBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            val titleName = shareObject.normalObject?.title
            val description = shareObject.normalObject?.desc
            val coverImageUrl = shareObject.normalObject?.coverUrl
            contentBinding?.apply {

                if (LoginJumpUtils.isLoginJump(context, false)) {
                    libSharePosterStationeryOneStyleDiv.visibility = View.GONE

                    libSharePosterStationeryOneStyleUserAvatar.apply {
                        bindData(
                            UserEntity(
                                avatarUrl = Cache.userInfo?.avatarUrl
                            )
                        )
                        visibility = View.VISIBLE
                    }

                    libSharePosterStationeryOneStylePersonName.apply {
                        text = String.format("%s 推荐了一件好物", Cache.userInfo?.nickName)
                        visibility = View.VISIBLE
                    }
                } else {
                    libSharePosterStationeryOneStyleDiv.visibility = View.VISIBLE
                    libSharePosterStationeryOneStylePersonName.visibility = View.GONE
                    libSharePosterStationeryOneStyleUserAvatar.visibility = View.GONE
                }

                libSharePosterStationeryOneStyleBookCover.loadSrcImage(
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
                            setImageResource(R.mipmap.lib_framework_new_book_pld_2)
                            scaleType = ImageView.ScaleType.FIT_XY
                        }
                    }
                )

                libSharePosterStationeryOneStyleBookName.text = titleName
                libSharePosterStationeryOneStyleBookDes.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description
                qrcodeBitmap?.let {
                    libSharePosterStationeryOneStyleBottomView.setRqcode(it, "发现适合你的好书")
                }
                val posterView = root
                setRatio(posterView)
                libSharePosterStationeryOneStyleBg.apply {
                    layoutParams = (layoutParams as LayoutParams).apply {
                        height = libSharePosterStationeryOneStyleTopContentBg.measuredHeight + 105f.roundPx()
                    }
                }

                libSharePosterStationeryOneStyleBg.loadSrcImage(url = coverImageUrl ?: "")

                val windowBackground = libSharePosterStationeryOneStyleBg.background
                libSharePosterStationeryOneStyleBlur.setupWith(libSharePosterStationeryOneStyleBgContainer, BlurAlgorithm2FastBlur())
                    .setFrameClearDrawable(windowBackground)
                    .setBlurRadius(25f)

                libSharePosterStationeryOneStyleBg.loadSrcImage(
                    url = coverImageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_new_book_pld,
                    errorResource = R.mipmap.lib_framework_new_book_pld,
                )

                coverImageUrl.getThemeColorTemplate {
                    launch(Dispatchers.Main) {
                        when (it) {
                            PaletteEnum.RED -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_red
                                )
                            }

                            PaletteEnum.YELLOW -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_yellow
                                )
                            }

                            PaletteEnum.BLUE -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_blue
                                )
                            }

                            PaletteEnum.GREEN -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_green
                                )
                            }

                            PaletteEnum.PURPLE -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_purple
                                )
                            }

                            else -> {
                                libSharePosterStationeryOneStyleTopContentBg.setBackgroundResource(
                                    R.drawable.lib_framework_product_gray
                                )
                            }
                        }
                        postDelayedView(posterView)
                    }
                }
                postDelayedView(posterView)
            }
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}