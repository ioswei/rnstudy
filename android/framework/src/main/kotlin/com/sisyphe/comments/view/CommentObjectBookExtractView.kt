package com.sisyphe.comments.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsViewCommentObjectBookExtractBinding
import com.sisyphe.gaea.entity.CommentObjEntity

/**
 * 评论对象-书摘（评）
 */
class CommentObjectBookExtractView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibCommentsViewCommentObjectBookExtractBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: CommentObjEntity) {
        val bookExtractCommentEntity = entity.review
        binding.libCommentsItemCommentObjectExtractUser.apply {
            text = "${bookExtractCommentEntity?.reviewUser?.nickName} 的${bookExtractCommentEntity?.getReviewTypeStr()}:"
        }
        binding.libCommentsItemCommentObjectExtractContent.apply {
            if (bookExtractCommentEntity?.reviewType == 2) {
                text = bookExtractCommentEntity.reviewAbstract?.reviewTitle ?: ""
            } else {
                bookExtractCommentEntity?.reviewComment?.apply {
                    val ssb = SpannableStringBuilder(if (reviewTitle.isNotEmpty())"${reviewTitle}\t" else "")
                    ssb.append(reviewContext)
                    ssb.setSpan(ForegroundColorSpan(Color.BLACK), 0, reviewTitle.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    text = ssb
                } ?:let {
                    text = ""
                }
            }
        }
        val goodsEntity = if (bookExtractCommentEntity?.reviewType == 2) {
            bookExtractCommentEntity.reviewAbstract?.reviewGoodsInfo
        } else {
            bookExtractCommentEntity?.reviewComment?.reviewGoodsInfo
        }
        binding.libCommentsItemCommentObjectExtractBookCover.apply {
            setImageUrl(
                url = goodsEntity?.appImgUrl,
                localDrawableRes = null,
                spuType = goodsEntity?.spuType ?: 1
            )
        }
        binding.libCommentsItemCommentObjectExtractBookTitle.apply {
            text = goodsEntity?.appShowName ?: ""
        }
        binding.libCommentsItemCommentObjectExtractBookAuthor.apply {
            text = buildSpannedString {
                append(goodsEntity?.authorName ?: "")
                if (!goodsEntity?.authorName.isNullOrEmpty() && !goodsEntity?.pressName.isNullOrEmpty()) {
                    append(" ", ImageSpan(context, BitmapFactory.decodeResource(resources, R.drawable.lib_framework_ic_divide_gray_ugc,  BitmapFactory.Options())), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
                append(goodsEntity?.pressName ?: "")
            }
        }
    }

}