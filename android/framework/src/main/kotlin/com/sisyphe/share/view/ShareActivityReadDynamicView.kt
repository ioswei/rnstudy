package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterActivityReadDynamicStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 4.23活动 阅读动态 分享
 */
class ShareActivityReadDynamicView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {
    private var posterBinding: LibFrameworkSharePosterActivityReadDynamicStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding = LibFrameworkSharePosterActivityReadDynamicStyleBinding.inflate(LayoutInflater.from(context))

        posterBinding?.apply {

            libSharePosterActivityReadDynamicAvatar.loadSrcImage(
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
            libSharePosterActivityReadDynamicIdentity.bindData(userEntity = userEntity)

            libSharePosterActivityReadDynamicLongTitle.text = data?.userObject?.userName ?: ""
            libSharePosterActivityReadDynamicPosition.text = "在${data?.bookDigestObject?.digestNote ?: ""}读书"
            libSharePosterActivityReadDynamicDescription.text = buildSpannedString {
                append("#${data?.bookDigestObject?.commentTitle}", ForegroundColorSpan(Color.parseColor("#C5B378")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                setSpan(StyleSpan(Typeface.BOLD), 0, (data?.bookDigestObject?.commentTitle ?: "").length + 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(" ")
                append(data?.bookDigestObject?.commentContent ?: "")
            }

            if (data?.bookDigestObject?.isShowBook == true) {
                libSharePosterActivityReadDynamicBookContainer.visibility = View.VISIBLE
                libSharePosterActivityReadDynamicBookCover.loadSrcImage(
                    url = data.bookDigestObject.coverImageUrl ?: "",
                    errorResource = R.mipmap.lib_framework_pld_book_corner,
                    placeResource = R.mipmap.lib_framework_pld_book_corner
                )

                libSharePosterActivityReadDynamicBookName.text = "《${data.bookDigestObject.title ?: ""}》"
                libSharePosterActivityReadDynamicBookAuthor.text = data.bookDigestObject.authorName ?: ""
                libSharePosterActivityReadDynamicBookPress.text = data.bookDigestObject.pressName ?: ""
            } else {
                libSharePosterActivityReadDynamicBookContainer.visibility = View.GONE
            }

            qrcodeBitmap?.let {
                libSharePosterActivityReadDynamicBottomView.setRqcode(it, "查看更多活动内容")
            }

            libSharePosterActivityReadDynamicCover.loadSrcImage(
                url = data?.normalObject?.coverUrl ?: "",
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