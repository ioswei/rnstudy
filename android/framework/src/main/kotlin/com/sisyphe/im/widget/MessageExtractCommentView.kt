package com.sisyphe.im.widget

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
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageViewExtractCommentBinding
import com.sisyphe.framework.widget.TopAlignImageSpan
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class MessageExtractCommentView @JvmOverloads constructor(
        context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMessageViewExtractCommentBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    fun bindData(bookExtractCommentEntity: BookExtractCommentEntity, clickBlock: (() -> Unit)? = null) {
        val typeStr = if (bookExtractCommentEntity.reviewType == 2) {
            "书摘"
        } else {
            "书评"
        }
        binding.libMessageViewExtractCommentUser.apply {
            text = "我的${typeStr}:"
        }
        binding.libMessageViewExtractCommentContent.apply {
            setOpenSuffix(" 全部")
            maxLines = if (bookExtractCommentEntity.reviewType == 2) {
                3
            } else {
                4
            }
            if (bookExtractCommentEntity.reviewType == 2) {
                val ssb = SpannableStringBuilder("* ${bookExtractCommentEntity.reviewAbstract?.reviewTitle} *")
                ssb.setSpan(TopAlignImageSpan(context,
                        BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes_select)),
                        0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(TopAlignImageSpan(context,
                        BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes)),
                        ssb.length - 1, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setContentStr(ssb)
            } else {
                bookExtractCommentEntity.reviewComment?.let { comment->
                    val ssb = SpannableStringBuilder(if (comment.reviewTitle.isNotEmpty())"${comment.reviewTitle}\t" else "")
                    ssb.append(comment.reviewContext)
                    ssb.setSpan(ForegroundColorSpan(Color.BLACK), 0, comment.reviewTitle.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setContentStr(ssb)
                }
            }
            setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                override fun onClickContent() {
                    binding.root.performClick()
                }

                override fun onClickUser(user: String) {
                }

                override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                    binding.root.performClick()
                    return false
                }
            })
        }
        val goodsEntity = if (bookExtractCommentEntity.reviewType == 2) {
            bookExtractCommentEntity.reviewAbstract?.reviewGoodsInfo
        } else {
            bookExtractCommentEntity.reviewComment?.reviewGoodsInfo
        }
        binding.libMessageViewExtractCommentBookCover.apply {
            setImageUrl(
                    url = goodsEntity?.appImgUrl,
                    localDrawableRes = null,
                    spuType = goodsEntity?.spuType ?: 1
            )
        }
        binding.libMessageViewExtractCommentBookTitle.apply {
            text = goodsEntity?.appShowName ?: ""
        }
        binding.libMessageViewExtractCommentBookAuthor.apply {
            text = buildSpannedString {
                append(goodsEntity?.authorName ?: "")
                if (!goodsEntity?.authorName.isNullOrEmpty() && !goodsEntity?.pressName.isNullOrEmpty()) {
                    append(
                            " ",
                            ImageSpan(context, BitmapFactory.decodeResource(resources, R.drawable.lib_framework_ic_divide_gray_ugc, BitmapFactory.Options())),
                            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                }
                append(goodsEntity?.pressName ?: "")
            }
        }
        binding.root.setRepeatClickListener {
            clickBlock?.invoke() ?: run {
                ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                    .withString(CommonConstant.BundleKey.CATEGORY_ID, bookExtractCommentEntity.getId() ?: "")
                    .withInt(
                        CommonConstant.BundleKey.COMMENT_REFTYPE, if (bookExtractCommentEntity.reviewType == 1) {
                            8
                        } else {
                            9
                        }
                    )
                    .navigation()
            }
        }
    }
}