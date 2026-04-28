package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterStationeryTwoStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 文创分享 海报样式二
 */
class ShareStationeryTwoView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {


    private var contentBinding: LibFrameworkSharePosterStationeryTwoStyleBinding? = null

    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT)
    }


    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterStationeryTwoStyleBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            val titleName = shareObject.normalObject?.title
            val description = shareObject.normalObject?.desc
            val coverImageUrl = shareObject.normalObject?.coverUrl
            contentBinding?.apply {
                libSharePosterStationeryTwoStyleBookCover.loadSrcImage(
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

                libSharePosterStationeryTwoStyleBookName.text = titleName
                libSharePosterStationeryTwoStyleBookDes.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description
                qrcodeBitmap?.let {
                    libSharePosterStationeryTwoStyleBottomView.setRqcode(it, "发现适合你的好书")
                }
                val posterView = root
                setRatio(posterView)
                postDelayedView(posterView)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_TWO

}