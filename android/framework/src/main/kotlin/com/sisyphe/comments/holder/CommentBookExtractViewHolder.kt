package com.sisyphe.comments.holder

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsItemCommentBookExtractBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.widget.TopAlignImageSpan
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.toolkit.timeStampToFormat


/**
 * 全部评论对象-书摘
 */
class CommentBookExtractViewHolder(
    val mContext: Context,
    var styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    var themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    var objectType: CommentRefType = CommentRefType.REF_EMPTY,
    var sourceName: String = "",
    var binding: LibCommentsItemCommentBookExtractBinding
) : RecyclerView.ViewHolder(binding.root) {

    /**
     * 绑定对象
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: BookExtractCommentEntity, clickBlock: ((ClickType, BookExtractCommentEntity) -> Unit)) {
        entity.reviewUser?.let {
            binding.libCommentsItemCommentBookExtractUser.bindData(it) { type, _ ->
                when (type) {
                    0 -> {
                        /* 关注按钮 */
                        clickBlock.invoke(ClickType.TYPE_FALLOW, entity)
                    }
                }
            }
        }
        val extractCommentEntity: BookExtractCommentEntity.ExtractCommentEntity? = entity.reviewAbstract
        val bookName = if ((extractCommentEntity?.reviewGoodsInfo?.appShowName?.length ?: 0) > 16) {
            "${extractCommentEntity?.reviewGoodsInfo?.appShowName?.substring(0, 16)}..."
        } else {
            extractCommentEntity?.reviewGoodsInfo?.appShowName
        }

        binding.libReadAdapterFocusIndexSquareMarkFrom.text = if (extractCommentEntity?.pageNum?.isNotEmpty() == true) {
            String.format("摘自《%s》第%s页", bookName, extractCommentEntity.pageNum)
        } else {
            String.format("摘自《%s》", bookName)
        }

        binding.libCommentsItemCommentBookExtractContent.apply {
            val ssb = SpannableStringBuilder("* ${extractCommentEntity?.reviewTitle} *")
            ssb.setSpan(
                TopAlignImageSpan(
                    context,
                    BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes_select)
                ),
                0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            ssb.setSpan(
                TopAlignImageSpan(
                    context,
                    BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes)
                ),
                ssb.length - 1, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            text = ssb
        }
        binding.libCommentsItemCommentBookExtractComment.apply {
            val contentStr = "书摘随记：${extractCommentEntity?.reviewContext ?: ""}"
            val spannableString = SpannableString(contentStr)
            val boldSpan = StyleSpan(Typeface.BOLD)
            spannableString.setSpan(boldSpan, 0, 5, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            visibility = if (extractCommentEntity?.reviewContext.isNullOrEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
            text = spannableString
        }
        binding.libCommentsItemCommentBookExtractBook.apply {
            extractCommentEntity?.reviewGoodsInfo?.let { setBookData(it) }
            setClickBlock { goodsEntity ->
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            }
        }
        binding.libCommentsItemCommentBookExtractTime.apply {
            text = timeStampToFormat(extractCommentEntity?.createTime ?: 0, "yyyy-MM-dd HH:mm:ss")
        }
        binding.libCommentsItemCommentBookExtractIp.apply {
            text = "来自  ${extractCommentEntity?.ipRegion ?: ""}"
            visibility = if (!extractCommentEntity?.ipRegion.isNullOrEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    enum class ClickType(type: Int, describe: String) {
        TYPE_FALLOW(0, "关注按钮")
    }

}