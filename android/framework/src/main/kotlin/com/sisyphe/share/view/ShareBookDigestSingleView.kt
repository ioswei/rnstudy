package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewShareBookDigestSingleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 单条书评
 */
class ShareBookDigestSingleView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkViewShareBookDigestSingleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }


    override fun bindPosterData(data: ShareObject?, rqcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkViewShareBookDigestSingleBinding.inflate(LayoutInflater.from(context))
        contentBinding?.libFrameworkViewShareBookDigestSingleUserBarName?.text = data?.singleCommentObject?.userName
        val userEntity = UserEntity(
            avatarUrl = data?.singleCommentObject?.avatarUrl,
            status = data?.commentObject?.commentorObject?.status ?: "NORMAL",
            gender = data?.commentObject?.commentorObject?.gender,
            userIdentityInfoResponses = data?.commentObject?.commentorObject?.userIdentityInfoResponses,
        )
        contentBinding?.libFrameworkViewShareBookDigestSingleIdentity?.apply {
            bindData(userEntity)
        }
        contentBinding?.libFrameworkViewShareBookDigestSingleUserBarAvatar?.loadSrcImage(
            url = data?.singleCommentObject?.avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man,
            isCircleCrop = true,
        )
        contentBinding?.libFrameworkViewShareBookDigestSingleContent?.text = data?.singleCommentObject?.commentContent

        contentBinding?.libFrameworkViewShareBookDigestSingleContentObject?.apply {
            // 绑定书摘单条评论数据
            data?.singleCommentObject?.commentObj?.let { bindData(it) }
        }
        rqcodeBitmap?.let { contentBinding?.libFrameworkViewShareBookDigestSingleQr?.setRqcode(it, "看更多精彩评论") }

        contentBinding?.apply {
            val posterView = root
            setRatio(posterView)
            postDelayedView(posterView)
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}