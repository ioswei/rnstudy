package com.sisyphe.comments.holder

import android.content.Context
import android.view.View
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType

/**
 * 全部评论-样式一-非第一条
 */
class CommentAllOneContentOtherHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val binding: LibCommentsItemCommentStyleOneBinding
) : CommentStyleOneViewHolder(mContext, styleType, themeType, objectType, binding) {

    init {
        binding.libCommentsItemCommentStyleOneTitle.apply {
            visibility = View.GONE
            text = ""
        }
        binding.libCommentsItemCommentStyleOneTitleNum.apply {
            visibility = View.GONE
            text = ""
        }
    }

    fun bindData(entity: CommentEntity, position: Int, commentObjectType: CommentRefType?) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        bindCommentViewHolder(this, entity, position, commentObjectType)
    }
}