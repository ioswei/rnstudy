package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentRefType

/**
 * 评论内容
 */
open class CommentStyleOneViewHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val oneBinding: LibCommentsItemCommentStyleOneBinding
) : CommentBaseHolder(mContext, styleType, themeType, objectType, oneBinding.root) {
    init {
        // 点赞按钮
        if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            // 黑色主题
            oneBinding.root.setBackgroundColor(Color.parseColor("#00000000"))
            oneBinding.libCommentsItemCommentStyleOneTitle.setTextColor(Color.parseColor("#FFDFD3C3"))
            oneBinding.libCommentsItemCommentStyleOneTitleNum.setTextColor(Color.parseColor("#FFDFD3C3"))
            oneBinding.libCommentsItemCommentStyleOneContent.setTextColor(Color.parseColor("#FFDFD3C3"))
            oneBinding.libCommentsItemCommentStyleOneTime.setTextColor(Color.parseColor("#FF999999"))
            oneBinding.libCommentsItemCommentStyleOneBgSymbol.setImageResource(R.drawable.lib_comments_ic_comment_bg_icon_two)
        }
        oneBinding.libCommentsItemCommentStyleOneOperate.setDrawableIconDirection(false)
//            oneBinding.libCommentsItemCommentStyleOneName.setThemeType(fromType, themeType)
    }
}