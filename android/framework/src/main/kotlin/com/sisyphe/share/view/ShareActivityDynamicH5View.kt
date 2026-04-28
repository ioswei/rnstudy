package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterActivityDynamicH5StyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 4.23活动 H5 分享
 */
class ShareActivityDynamicH5View(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var posterBinding: LibFrameworkSharePosterActivityDynamicH5StyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding = LibFrameworkSharePosterActivityDynamicH5StyleBinding.inflate(LayoutInflater.from(context))

        posterBinding?.apply {
            qrcodeBitmap?.let {
                libSharePosterActivityDynamicH5BottomView.setRqcode(it, "查看更多活动内容")
            }

            libSharePosterActivityDynamicH5Content.loadSrcImage(
                url = data?.normalObject?.coverUrl ?: "",
                onResourceReady = { view, bitmap ->
                    view.apply {
                        val mLayoutParams = layoutParams
                        mLayoutParams.width = 375f.roundPx()
                        mLayoutParams.height = (bitmap.height / bitmap.width * 375).roundPx()
                        layoutParams = mLayoutParams

                        setImageBitmap(bitmap)
                    }
                    setRationAndPostDelayed(root)
                },
                onLoadCleared = { view ->
                    view.setImageResource(R.mipmap.lib_framework_pld_banner_square)
                    setRationAndPostDelayed(root)
                }
            )

            libSharePosterActivityDynamicH5Content.loadSrcImage(
                url = data?.normalObject?.coverUrl ?: "",
                onResourceReady = { view, bitmap ->
                    view.apply {
                        val mLayoutParams = layoutParams
                        mLayoutParams.width = 375f.roundPx()
                        mLayoutParams.height = (bitmap.height / bitmap.width * 375).roundPx()
                        layoutParams = mLayoutParams

                        setImageBitmap(bitmap)
                    }
                    setRationAndPostDelayed(root)
                },
                onLoadCleared = { view ->
                    view.setImageResource(R.mipmap.lib_framework_pld_banner_square)
                    setRationAndPostDelayed(root)
                }
            )
        }
    }

    override fun getPosterStyleWay(): PosterStyleWay = PosterStyleWay.STYLE_ONE
}