package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterNoBottomStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 分享-无底部样式
 */
class ShareNoBottomView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterNoBottomStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterNoBottomStyleBinding.inflate(LayoutInflater.from(context))

        contentBinding?.apply {
            libSharePosterGoodTwoStyleBookCover.loadSrcImage(
                url = data?.normalObject?.coverUrl ?: "",
                errorResource = R.mipmap.lib_framework_new_book_pld,
                placeResource = R.mipmap.lib_framework_new_book_pld,
            )

            setRationAndPostDelayed(this.root)
        }

    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE
}