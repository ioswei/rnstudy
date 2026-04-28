package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterVideoStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx


/**
 * 视频 海报样式
 */
class ShareVideoView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterVideoStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterVideoStyleBinding.inflate(LayoutInflater.from(context))
        contentBinding?.apply {
            libSharePosterVideoStyleTopView.setTitle("视频")
            //绑定数据
            val title = data?.normalObject?.title
            val description = data?.normalObject?.desc
            val coverImageUrl = data?.normalObject?.coverUrl
            libSharePosterVideoStyleTitle.text = title
            libSharePosterVideoStyleTro.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description
            val timeStr = data?.personalLetterObject?.videoObject?.duration ?: ""
            libSharePosterVideoStyleTime.text = timeStr

            libSharePosterVideoStyleCover.loadSrcImage(
                url = coverImageUrl ?: "",
                placeResource = R.mipmap.lib_framework_new_book_pld,
                errorResource = R.mipmap.lib_framework_new_book_pld,
                radius = 8
            )

            rqcodeBitmap?.let {
                libSharePosterVideoStyleBottomView.setQrcode(it, "发现更多精彩视频")
            }

            setRationAndPostDelayed(root)
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}