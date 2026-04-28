package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterActivityStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx


/**
 * 文化活动 海报样式
 */
class ShareActivityView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterActivityStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterActivityStyleBinding.inflate(LayoutInflater.from(context))
        contentBinding?.apply {
            libSharePosterActivityStyleTopView.setTitle("文化活动")
            val titleName = data?.marketingObject?.title
            val subTitleName = data?.marketingObject?.subTitle
            val time = data?.marketingObject?.time
            val address = data?.marketingObject?.address
            libSharePosterActivityStyleTitle.text = titleName
            libSharePosterActivityStyleDescripe.text = subTitleName
            libSharePosterActivityStyleTime.text = time
            libSharePosterActivityStyleAddr.text = address

            libSharePosterActivityStyleCover.loadSrcImage(
                url = data?.marketingObject?.coverUrl ?: "",
                placeResource = R.mipmap.lib_framework_new_book_pld,
                errorResource = R.mipmap.lib_framework_new_book_pld,
                radius = 8
            )

            rqcodeBitmap?.let {
                libSharePosterActivityStyleBottomView.setQrcode(it, "参加丰富文化活动")
            }
            setRationAndPostDelayed(root)
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}