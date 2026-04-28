package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterAnniversaryMedalStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 分享30周年虚拟勋章
 */
class ShareAnniversaryMedalView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private val posterBinding = LibFrameworkSharePosterAnniversaryMedalStyleBinding.inflate(LayoutInflater.from(context), null, false)

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding.libSharePosterUserMedalStyleAvatar.loadSrcImage(
            url = Cache.userInfo?.avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man
        )

        posterBinding.libSharePosterUserMedalStyleUserName.text = String.format("%s\u0020获得了此勋章", Cache.userInfo?.nickName)
        posterBinding.libSharePosterUserMedalStyleLogo.loadSrcImage(
            url = data?.normalObject?.coverUrl ?: "",
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            placeResource = R.mipmap.lib_framework_pld_banner_square
        )

        posterBinding.libSharePosterUserMedalStyleName.text = data?.normalObject?.title
        posterBinding.libSharePosterUserMedalStyleDescription.text = data?.normalObject?.desc
        posterBinding.libSharePosterUserMedalStyleGetTime.text = String.format("%s\u0020获得", SimpleDateFormat("yyyy.MM.dd", Locale.CHINA).format(data?.normalObject?.authorPress?.toLong() ?: 0L))
        val ranking = data?.normalObject?.shareText
        if (true == ranking?.isNotEmpty()) {
            posterBinding.libFrameworkLibSharePosterUserMedalStyleRanking.text = String.format("全国第\u0020%s\u0020位获得该勋章的西西弗书友", ranking)
            posterBinding.libFrameworkLibSharePosterUserMedalStyleRanking.visibility = View.VISIBLE
        } else {
            posterBinding.libFrameworkLibSharePosterUserMedalStyleRanking.visibility = View.INVISIBLE
        }

        qrcodeBitmap?.let { bitmap ->
            posterBinding.libSharePosterUserMedalStyleBottomView.setRqcode(bitmap)
        }
        setRationAndPostDelayed(posterBinding.root)
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}