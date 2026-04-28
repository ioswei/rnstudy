package com.sisyphe.culture.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureLayoutCultureArticleReviewBinding
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.toolkit.roundPx

/**
 * 文化活动详情文章回顾
 */
class CultureArticleReviewView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibCultureLayoutCultureArticleReviewBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        visibility = View.GONE
    }

    fun setData(articleReviewEntity: CultureDetailResponse.CultureInfoBean.CultureReviewEntity.ArticleReviewEntity?) {
        if (null != articleReviewEntity) {
            visibility = if (articleReviewEntity.subSkipValue.isNotEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }

            binding.libCultureLayoutCultureReviewBanner.loadSrcImage(
                url = articleReviewEntity.subSkipValue,
                placeResource = R.drawable.lib_comments_video_comment_pld,
                errorResource = R.drawable.lib_comments_video_comment_pld,
                radius = 4
            )

            binding.libCultureLayoutCultureReviewBanner.setRepeatClickListener {
                jumpNewAction(
                    linkType = articleReviewEntity.linkType,
                    skipName = articleReviewEntity.skipName,
                    skipValue = articleReviewEntity.skipValue,
                    subSkipType = articleReviewEntity.subSkipType,
                    subSkipValue = articleReviewEntity.subSkipValue
                )
            }
        } else {
            visibility = View.GONE
        }
    }

}