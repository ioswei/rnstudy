package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterActivityBooksStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 4.23活动书单 分享
 */
class ShareActivityBooksView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var posterBinding: LibFrameworkSharePosterActivityBooksStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding = LibFrameworkSharePosterActivityBooksStyleBinding.inflate(LayoutInflater.from(context), null, false)
        posterBinding?.apply {

            libSharePosterActivityBooksAvatar.loadSrcImage(
                url = data?.userObject?.avatarUrl ?: "",
                errorResource = R.drawable.lib_framework_man,
                placeResource = R.drawable.lib_framework_man
            )

            val userEntity = UserEntity(
                avatarUrl = data?.userObject?.avatarUrl,
                status = data?.userObject?.status ?: "NORMAL",
                gender = data?.userObject?.gender,
                userIdentityInfoResponses = data?.userObject?.userIdentityInfoResponses,
            )
            libSharePosterActivityBooksIdentity.bindData(userEntity = userEntity)
            libSharePosterActivityBooksTitle.text = data?.userObject?.userName ?: ""
            libSharePosterActivityBooksDescription.text = buildSpannedString {
                append("#${data?.bookDigestObject?.title}", ForegroundColorSpan(Color.parseColor("#C5B378")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                setSpan(StyleSpan(Typeface.BOLD), 0, (data?.bookDigestObject?.title ?: "").length + 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(" ")
                append(data?.bookDigestObject?.commentContent ?: "")
            }
            qrcodeBitmap?.let {
                libSharePosterActivityBooksBottomView.setRqcode(it, "查看更多活动内容")
            }
            //如果封面数据只有1条，则显示112dp，否则显示254dp
            val lp = libSharePosterActivityBooksCover.layoutParams
            if (data?.goodsInfoSize!! <= 1) {
                lp.width = 112.roundPx()
            } else {
                lp.width = 254.roundPx()
            }
            libSharePosterActivityBooksCover.layoutParams = lp

            libSharePosterActivityBooksCover.loadSrcImage(
                url = data.bookDigestObject?.coverImageUrl ?: "",
                onResourceReady = { view, bitmap ->
                    view.setImageBitmap(bitmap)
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