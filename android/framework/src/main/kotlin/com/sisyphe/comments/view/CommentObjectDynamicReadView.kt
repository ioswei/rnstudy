package com.sisyphe.comments.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsViewCommentObjectDynamicReadBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CommentObjEntity

/**
 * 评论对象-阅读瞬间
 */
class CommentObjectDynamicReadView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibCommentsViewCommentObjectDynamicReadBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: CommentObjEntity) {
        val bookExtractCommentEntity = entity.review
        binding.libCommentsItemCommentObjectDynamicReadUser.apply {
            text = buildSpannedString {
                append("${bookExtractCommentEntity?.reviewUser?.nickName} ", StyleSpan(Typeface.BOLD), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append("的${bookExtractCommentEntity?.getReviewTypeStr()}:")
            }
        }
        binding.libCommentsItemCommentObjectDynamicReadContent.apply {
            text = bookExtractCommentEntity?.readTrendsInfo?.remarks ?: ""
        }
        binding.libCommentsItemCommentObjectDynamicReadCover.apply {
            loadSrcImage(
                url = bookExtractCommentEntity?.readTrendsInfo?.trendsImage ?: "",
                placeResource = R.drawable.lib_comments_video_comment_pld,
                errorResource = R.drawable.lib_comments_video_comment_pld,
            )
        }
    }

}