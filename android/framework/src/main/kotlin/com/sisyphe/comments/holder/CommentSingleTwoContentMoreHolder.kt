package com.sisyphe.comments.holder

import android.content.Context
import android.view.View
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.toolkit.toast

/**
 * 单条评论-样式二-更多
 */
class CommentSingleTwoContentMoreHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val binding: LibCommentsItemCommentStyleOneBinding
) : CommentStyleOneViewHolder(mContext, styleType, themeType, objectType, binding) {

    init {
        binding.libCommentsItemCommentStyleOneBgSymbol.visibility = View.GONE
        binding.libCommentsItemCommentStyleOneTop.visibility = View.VISIBLE
        binding.libCommentsItemCommentStyleOneFold.visibility = View.VISIBLE
        binding.libCommentsItemCommentStyleOneBody.visibility = View.GONE
    }

    /**
     * @param singleCommentTwoFoldTopItems 单条评论详情-全部评论（折叠顶部）
     * @param singleCommentOneItems 单条评论详情-一级评论
     */
    fun bindData(
        entity: CommentEntity, position: Int,
        singleCommentTwoFoldTopItems: MutableList<CommentEntity> = mutableListOf(),
        singleCommentOneItems: MutableList<CommentEntity> = mutableListOf(),
        commentObjectType: CommentRefType?
    ) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        bindCommentViewHolder(this, entity, position, commentObjectType)
        binding.libCommentsItemCommentStyleOneTop.visibility = View.VISIBLE
        if (singleCommentTwoFoldTopItems.isEmpty()) {
            var replyNum = 0
            if (singleCommentOneItems.isNotEmpty()) {
                replyNum = singleCommentOneItems[0].allReply ?: 0
            }
            binding.libCommentsItemCommentStyleOneTitle.apply {
                visibility = View.VISIBLE
                text = String.format("%s", "全部回复")
            }
            binding.libCommentsItemCommentStyleOneTitleNum.apply {
                visibility = View.VISIBLE
                text = String.format("%s", if (replyNum > 0) "$replyNum" else "")
            }
            binding.libCommentsItemCommentStyleOneBgSymbol.visibility = View.GONE
            binding.libCommentsItemCommentStyleOneTab.visibility = View.GONE
        } else {
            binding.libCommentsItemCommentStyleOneTitle.apply {
                visibility = View.GONE
                text = ""
            }
            binding.libCommentsItemCommentStyleOneTitleNum.apply {
                visibility = View.GONE
                text = ""
            }
            binding.libCommentsItemCommentStyleOneBgSymbol.visibility = View.GONE
            binding.libCommentsItemCommentStyleOneTab.visibility = View.GONE
        }
        if (singleCommentTwoFoldTopItems.isEmpty()) {
            binding.libCommentsItemCommentStyleOneTop.visibility = View.VISIBLE
        }
        binding.libCommentsItemCommentStyleOneFold.setRepeatClickListener {
            if (singleCommentOneItems.size > 0) {
                val entity = singleCommentOneItems[0]
                mClickBlock?.invoke(AllCommentAdapterX.COMMENT_LOAD_MORE, entity, position)
            } else {
                mContext.toast("评论数据异常")
            }
        }
    }

}