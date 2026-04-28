package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import android.view.View
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType

/**
 * 评论详情-样式一
 */
class CommentSingleOneContentHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val binding: LibCommentsItemCommentStyleOneBinding
) : CommentStyleOneViewHolder(mContext, styleType, themeType, objectType, binding) {

    fun bindData(entity: CommentEntity, position: Int, commentObjectType: CommentRefType?) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        bindCommentViewHolder(this, entity, position, commentObjectType)
        binding.root.setPadding(0, 8, 0, 0)
        binding.libCommentsItemCommentStyleOneClContent.setBackgroundColor(
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
                Color.parseColor("#000000")
            } else {
                Color.parseColor("#FFFFFF")
            }
        )
        binding.libCommentsItemCommentStyleOneDivide.visibility = View.VISIBLE
    }

}