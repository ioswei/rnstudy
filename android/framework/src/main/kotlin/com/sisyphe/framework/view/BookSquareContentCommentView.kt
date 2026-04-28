package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.databinding.LibFrameworkBookSquareContentCommentBinding
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.GoodsEntity

class BookSquareContentCommentView @JvmOverloads constructor(
        context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val binding = LibFrameworkBookSquareContentCommentBinding.inflate(LayoutInflater.from(context), this, true)
    private var longClickBlock: (() -> Boolean)? = null
    fun setViewData(item: BookExtractCommentEntity.ExtractCommentEntity, block: ((GoodsEntity) -> Unit)? = null) {
        binding.libFrameworkBookSquareContentViewComment.apply {
            setOpenSuffix(" 全部")
            maxLines = 6

            val ssb = SpannableStringBuilder(if (item.reviewTitle.isNotEmpty()) "${item.reviewTitle}\t" else "")
            ssb.append(item.reviewContext)
            ssb.setSpan(ForegroundColorSpan(Color.BLACK), 0, item.reviewTitle.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            setContentStr(ssb)

            setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                override fun onClickContent() {
                    item.reviewGoodsInfo?.let { block?.invoke(it) }
                }

                override fun onClickUser(user: String) {
                }

                override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                    item.reviewGoodsInfo?.let { block?.invoke(it) }
                    return false
                }
            })
            setOnLongClickListener {
                item.reviewGoodsInfo?.let { longClickBlock?.invoke() }
                true
            }
        }
        binding.libFrameworkBookSquareContentViewBook.apply {
            setClickBlock(block)
            setBookTitleColor(Color.parseColor("#333333"))
            item.reviewGoodsInfo?.let { setBookData(it) }
        }
    }

    fun setLongClickBlock(
            longClickBlock: () -> Boolean = { true }
    ) {
        this.longClickBlock = longClickBlock
    }
}