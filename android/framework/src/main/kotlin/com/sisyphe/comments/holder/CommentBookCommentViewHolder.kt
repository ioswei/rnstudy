package com.sisyphe.comments.holder

import android.content.Context
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.databinding.LibCommentsItemCommentBookCommentBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.toolkit.timeStampToFormat

class CommentBookCommentViewHolder(
    val mContext: Context,
    var binding: LibCommentsItemCommentBookCommentBinding
) : RecyclerView.ViewHolder(binding.root) {

    /**
     * 绑定对象
     */
    fun bindData(entity: BookExtractCommentEntity, clickBlock: ((CommentBookExtractViewHolder.ClickType, BookExtractCommentEntity) -> Unit)) {
        entity.reviewUser?.let {
            binding.libCommentsItemCommentBookExtractUser.bindData(it) { type, _ ->
                when (type) {
                    0 -> {
                        /* 关注按钮 */
                        clickBlock.invoke(CommentBookExtractViewHolder.ClickType.TYPE_FALLOW, entity)
                    }
                }
            }
        }
        val extractCommentEntity = entity.reviewComment
        binding.libCommentsItemCommentBookExtractContent.apply {
            visibility = if (extractCommentEntity?.reviewTitle?.isNotEmpty() == true) {
                text = extractCommentEntity.reviewTitle
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libCommentsItemCommentBookExtractComment.apply {
            text = extractCommentEntity?.reviewContext ?: ""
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
}