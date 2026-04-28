package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterUserStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 个人主页分享海报
 */
class ShareUserView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterUserStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterUserStyleBinding.inflate(LayoutInflater.from(context))
        var mHead = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_man, null)
        if (data?.userObject?.gender == "FEMALE") {
            mHead = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_woman, null)
        }
        mHead?.let {
            contentBinding?.libShareUserHead?.loadSrcImage(
                url = data?.userObject?.avatarUrl ?: "",
                placeDrawable = it,
                errorDrawable = it
            )
        }

        contentBinding?.libShareUserNick?.text = data?.userObject?.userName
        contentBinding?.libShareUserAutograph?.text = data?.userObject?.desc ?: "这个人很懒，什么都没有介绍。"

        // 二维码
        qrcodeBitmap?.let {
            contentBinding?.libShareUserQr?.setImageBitmap(it)
        }
        contentBinding?.root?.let {
            setRationAndPostDelayed(it)
        }

    }


    override fun getPosterStyleWay(): PosterStyleWay = PosterStyleWay.STYLE_ONE

}