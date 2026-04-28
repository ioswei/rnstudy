package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterUserMedalStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx
import java.text.SimpleDateFormat

/**
 * 分享勋章
 */
class ShareUserMedalView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var posterBinding: LibFrameworkSharePosterUserMedalStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding = LibFrameworkSharePosterUserMedalStyleBinding.inflate(LayoutInflater.from(context), null, false)

        posterBinding?.apply {
            data?.let {
                libSharePosterUserMedalStyleAvatar.loadSrcImage(
                    url = Cache.userInfo?.avatarUrl ?: "",
                    errorResource = R.drawable.lib_framework_man,
                    placeResource = R.drawable.lib_framework_man
                )

                libSharePosterUserMedalStyleUserName.text = "${Cache?.userInfo?.nickName} 获得了此勋章"
                libSharePosterUserMedalStyleLogo.loadSrcImage(
                    url = data?.normalObject?.coverUrl ?: "",
                    errorResource = R.mipmap.lib_framework_pld_banner_square,
                    placeResource = R.mipmap.lib_framework_pld_banner_square
                )

                libSharePosterUserMedalStyleName.text = it.normalObject?.title
                libSharePosterUserMedalStyleGetTime.text = "${SimpleDateFormat("yyyy.MM.dd").format(it.normalObject?.authorPress?.toLong() ?: 0L)}  获得"
                libSharePosterUserMedalStyleDescription.text = it.normalObject?.desc

                qrcodeBitmap?.let { bitmap ->
                    libSharePosterUserMedalStyleBottomView.setRqcode(bitmap, data.normalObject?.shareText ?: "")
                }
                setRationAndPostDelayed(this.root)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE


}