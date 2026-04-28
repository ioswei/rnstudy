package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.databinding.LibFrameworkSharePosterHeavyStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

class ShareHeavyView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private val contentBinding = LibFrameworkSharePosterHeavyStyleBinding.inflate(LayoutInflater.from(context), this, false)

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding.libSharePosterBooksStyleTopView.setTitle("重磅推荐")

        contentBinding.libSharePosterBooksStyleBg.loadSrcImage(url = data?.normalObject?.coverUrl ?: "")

        contentBinding.libSharePosterBooksStyleTitle.text = data?.normalObject?.title

        val description = data?.normalObject?.desc
        contentBinding.libSharePosterBooksStyleDescrip.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description

        qrcodeBitmap?.let {
            contentBinding.libSharePosterBooksStyleBottomView.setQrcode(it, "查看更多书单")
        }

        setRationAndPostDelayed(contentBinding.root)
    }

    override fun getPosterStyleWay(): PosterStyleWay {
        return PosterStyleWay.STYLE_ONE
    }
}