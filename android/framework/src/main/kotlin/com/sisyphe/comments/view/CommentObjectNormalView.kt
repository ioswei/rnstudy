package com.sisyphe.comments.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.*
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibShareIncludeCommentSubjectBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.share.bean.ShareObject.CommentObject.CommentedObject
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx

/**
 * 评论对象-阅读瞬间
 */
class CommentObjectNormalView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareIncludeCommentSubjectBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: CommentedObject) {
        binding.tvCommentsTvSubjectTimeTwo.visibility = View.GONE
        binding.tvCommentsTvSubjectTime.visibility = View.GONE

        if (TextUtils.isEmpty(entity.id)) {
            binding.libShareClSubject.visibility = View.GONE
            binding.libShareClNoSubject.visibility = View.VISIBLE
        } else {
            binding.libShareClSubject.visibility = View.VISIBLE
            binding.libShareClNoSubject.visibility = View.GONE
        }
        binding.libShareIvSubjectCoverShadow.visibility = View.VISIBLE
        binding.tvCommentsTvSubjectTimeCl.visibility = View.GONE
        when (entity.type) {
            CommentRefType.REF_ARTICLE.type -> {
                // 文章
                var mDrawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_ic_default_one, null)
                val coverUrl = entity.coverUrl ?: ""
                if (coverUrl == "-1") {
                    mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_ic_sx_cover, null)

                    mDrawable?.let {
                        binding.libShareIvSubjectCover.loadSrcImage(
                            url = "",
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                } else {
                    mDrawable?.let {
                        binding.libShareIvSubjectCover.loadSrcImage(
                            url = coverUrl,
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                }

                binding.libShareTvSubjectContent.text = entity.content

                binding.libShareTvSubjectType.apply {
                    text = "文章"
                    setTextColor(Color.parseColor("#FFD7A462"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                }
            }
            CommentRefType.REF_EXPERIENCE.type -> { // 阅历
                binding.tvCommentsTvSubjectTimeCl.visibility = View.VISIBLE
                val time = entity.time ?: 0
                val mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_ic_subject_cover_calendar, null)
                val coverUrl = entity.coverUrl
                mDrawable?.let {
                    binding.libShareIvSubjectCover.loadSrcImage(
                        url = coverUrl?:"",
                        placeDrawable = it,
                        errorDrawable = it,
                        radius = 4
                    )
                }
                binding.tvCommentsTvSubjectTimeTwo.visibility = View.VISIBLE
                binding.tvCommentsTvSubjectTime.visibility = View.VISIBLE
                binding.tvCommentsTvSubjectTime.text = TimeUtil.getYMD(time, 3)
                binding.libShareTvSubjectContent.text = entity.content
                val month = TimeUtil.getShareDateTwo(time, 2)
                val week = TimeUtil.getWeekEnglish(time)
                if (TimeUtil.isWeekend(time)) {
                    binding.tvCommentsTvSubjectTimeTwo.text =
                            Html.fromHtml(String.format("<font color=\"#FFFFFFFF\">$month</font>/ <font color=\"#FFFFFFFF\">$week</font>"))
                    binding.tvCommentsTvSubjectTime.setTextColor(Color.parseColor("#FFFFFFFF"))
                } else {
                    binding.tvCommentsTvSubjectTimeTwo.text =
                            Html.fromHtml(String.format("<font color=\"#FFFFFFFF\">$month</font>/ <font color=\"#FFFFFFFF\">$week</font>"))
                    binding.tvCommentsTvSubjectTime.setTextColor(Color.parseColor("#FFFFFFFF"))
                }
                binding.libShareTvSubjectType.apply {
                    text = "阅历"
                    setTextColor(Color.parseColor("#046626"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_one, null)
                }
            }
            CommentRefType.REF_COMMODITY.type -> {
                val mDrawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_ic_default_one, null)
                val coverUrl = entity.coverUrl
                mDrawable?.let {
                    binding.libShareIvSubjectCover.loadSrcImage(
                        url = coverUrl?:"",
                        placeDrawable = it,
                        errorDrawable = it,
                        radius = 4
                    )
                }
                binding.libShareTvSubjectContent.text = entity.content
                binding.libShareTvSubjectType.apply {
                    text = "商品"
                    setTextColor(Color.parseColor("#FFC50000"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_three, null)
                }
            }
            CommentRefType.REF_ASKED.type -> {
                // 分享时使用控件，无圆角样式
                binding.libShareIvSubjectCover.setImageResource(R.drawable.lib_share_ic_subject_cover_listen_ask)
                binding.libShareClSubject.setBackgroundResource(R.drawable.lib_framework_share_shape_yellow_line_bg)
                binding.libShareTvSubjectContent.text = entity.content
                binding.libShareTvSubjectType.apply {
                    text = "天地千问"
                    setTextColor(Color.parseColor("#FFDFA450"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_four, null)
                }
                //设置分享封面
            }
            CommentRefType.REF_CULTURAL.type -> {
                val mDrawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_ic_default_one, null)
                val coverUrl = entity.coverUrl
                mDrawable?.let {
                    binding.libShareIvSubjectCover.loadSrcImage(
                        url = coverUrl?:"",
                        placeDrawable = it,
                        errorDrawable = it,
                        radius = 4
                    )
                }
                binding.libShareTvSubjectContent.text = entity.content
                binding.libShareTvSubjectType.apply {
                    text = "文化活动"
                    setTextColor(Color.parseColor("#FFE1A953"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                }
                //设置分享封面
                val bgDrawable = context.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_calendar_bg, null) }
            }
            CommentRefType.REF_WRITER.type -> {
                val mDrawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_ic_default_one, null)
                val coverUrl = entity.coverUrl
                mDrawable?.let {
                    binding.libShareIvSubjectCover.loadSrcImage(
                        url = coverUrl?:"",
                        placeDrawable = it,
                        errorDrawable = it,
                        radius = 4
                    )
                }
                binding.libShareIvSubjectCoverShadow.visibility = View.INVISIBLE
                binding.libShareTvSubjectContent.text = entity.content
                binding.libShareTvSubjectType.apply {
                    text = "作者"
                    setTextColor(Color.parseColor("#FFE1A953"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_two, null)
                }
                //设置分享封面
                val bgDrawable = context.let { ResourcesCompat.getDrawable(it.resources, R.mipmap.lib_framework_calendar_bg, null) }
            }
            CommentRefType.REF_VIDEO.type -> { // 视频详情
                binding.libShareIvSubjectCoverVideo.visibility = View.VISIBLE
                binding.libShareIvSubjectCoverShadow.visibility = View.GONE
                binding.libShareTvSubjectType.apply {
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_comments_shape_object_tag_bg_green, null)
                    setTextColor(Color.parseColor("#046626"))
                    text = "视频"
                }
                binding.libShareIvSubjectCover.apply {
                    layoutParams.height = 68.roundPx()
                    layoutParams.width = 121.roundPx()
                    (layoutParams as LayoutParams).leftMargin = 10.roundPx()
                    (layoutParams as LayoutParams).topMargin = 8.roundPx()
                    (layoutParams as LayoutParams).bottomMargin = 8.roundPx()
                }

                binding.libShareTvSubjectContent.text = entity.content

                val mDrawable = context.let { ResourcesCompat.getDrawable(it.resources, R.drawable.lib_comments_video_comment_pld, null) }
                val coverUrl = entity.coverUrl
                mDrawable?.let {
                    binding.libShareIvSubjectCover.loadSrcImage(
                        url = coverUrl?:"",
                        placeDrawable = it,
                        errorDrawable = it,
                        radius = 4
                    )
                }
            }
            CommentRefType.REF_HEAVY.type -> { // 重磅
                var mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_ic_subject_cover_calendar, null)
                val coverUrl = entity.coverUrl ?: ""
                binding.libShareIvSubjectCover.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 60f.roundPx()
                    mLayoutParams.height = 60f.roundPx()
                    layoutParams = mLayoutParams
                    mDrawable?.let {
                        this.loadSrcImage(
                            url = coverUrl,
                            placeDrawable = it,
                            errorDrawable = it,
                            radius = 4
                        )
                    }
                }
                binding.libShareIvSubjectCoverShadow.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.height = 56f.roundPx()
                    layoutParams = mLayoutParams
                    visibility = View.INVISIBLE
                }
                binding.libShareTvSubjectContent.apply {
                    maxLines = 2
                    text = entity.content
                }
                binding.libShareTvSubjectType.apply {
                    text = entity.tag
                    visibility = View.GONE
                    setTextColor(Color.parseColor("#046626"))
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_shape_comment_subject_type_one, null)
                }
            }
        }
    }

}