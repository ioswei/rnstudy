package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareCommentSingleBinding
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 单条书评
 */
class ShareCommentSingleView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkViewShareCommentSingleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareCommentSingleBinding.inflate(LayoutInflater.from(context))

        contentBinding?.libFrameworkViewShareCommentSingleSubjectAll?.visibility = View.GONE
        contentBinding?.libFrameworkViewShareCommentSingleSubjectDynamicBookList?.visibility = View.GONE
        contentBinding?.libFrameworkViewShareCommentSingleSubjectDynamicRead?.visibility = View.GONE

        when (data?.commentObject?.commentedObject?.type) {
            10 -> {
                contentBinding?.libFrameworkViewShareCommentSingleSubjectDynamicBookList?.apply {
                    visibility = View.VISIBLE
                    data.singleCommentObject?.commentObj?.let { bindData(it) }
                }
            }

            11 -> {
                contentBinding?.libFrameworkViewShareCommentSingleSubjectDynamicRead?.apply {
                    visibility = View.VISIBLE
                    data.singleCommentObject?.commentObj?.let { bindData(it) }
                }
            }

            else -> {
                contentBinding?.libFrameworkViewShareCommentSingleSubjectAll?.apply {
                    visibility = View.VISIBLE
                    data?.commentObject?.commentedObject?.let { bindData(it) }
                }
            }
        }
        if (data?.commentObject?.commentedObject?.type == 4) {
            contentBinding?.libFrameworkViewShareCommentSingleShareBg?.setRepeatDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.mipmap.lib_share_ic_comment_card_bg,
                    null
                )
            )
            contentBinding?.libFrameworkViewShareCommentSingleBgViewTwo?.visibility = View.INVISIBLE
            contentBinding?.libFrameworkViewShareCommentSingleBg?.setRepeatDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    R.mipmap.lib_share_ic_comment_card_bg,
                    null
                )
            )
            contentBinding?.libFrameworkViewShareCommentSingleBgIcon?.visibility = View.VISIBLE
            contentBinding?.libFrameworkViewShareCommentSingleBgView?.visibility = View.VISIBLE
            contentBinding?.libFrameworkViewShareCommentSingleBgView?.setBackgroundResource(R.drawable.lib_share_shape_gradient_orange_transparent)
        }

        var mName = data?.commentObject?.commentorObject?.userName
        val ipAddress = String.format("来自%s", data?.commentObject?.commentorObject?.ipAddress ?: "")
        contentBinding?.libFrameworkViewShareCommentSingleIp?.apply {
            text = ipAddress
            visibility = if (
                ipAddress == "来自"
                || data?.commentObject?.commentedObject?.type == 10
                || data?.commentObject?.commentedObject?.type == 11
            ) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        if (data?.commentObject?.commentorObject?.status == "WRITE_OFF") {
            /*用户注销*/
            contentBinding?.libFrameworkViewShareCommentSingleUsername?.setTextColor(Color.parseColor("#FF7A7A7A"))
            contentBinding?.libFrameworkViewShareCommentSingleCancelLabel?.root?.visibility = View.VISIBLE
            mName = data.commentObject.commentorObject.userCode
        }
        val userEntity = UserEntity(
            avatarUrl = data?.commentObject?.commentorObject?.avatarUrl,
            status = data?.commentObject?.commentorObject?.status ?: "NORMAL",
            gender = data?.commentObject?.commentorObject?.gender,
            userIdentityInfoResponses = data?.commentObject?.commentorObject?.userIdentityInfoResponses,
        )
        contentBinding?.libFrameworkViewShareCommentSingleHead?.apply {
            bindData(userEntity = userEntity)
        }
        contentBinding?.libFrameworkViewShareCommentSingleUsername?.apply {
            text = mName
        }
        contentBinding?.libFrameworkViewShareCommentSingleIcon?.apply {
            bindData(userEntity)
        }
        val length = data?.commentObject?.commentorObject?.content?.length ?: 0
        if (length > 64) {
            contentBinding?.libFrameworkViewShareCommentSingleContent?.textSize = 14f
        } else {
            contentBinding?.libFrameworkViewShareCommentSingleContent?.textSize = 18f
        }
        contentBinding?.libFrameworkViewShareCommentSingleContent?.text = data?.commentObject?.commentorObject?.content

        rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareCommentSingleQr?.setRqcode(it, "看更多精彩评论") }

        contentBinding?.apply {
            val posterView = root
            setRatio(posterView)
            postDelayedView(posterView)
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}