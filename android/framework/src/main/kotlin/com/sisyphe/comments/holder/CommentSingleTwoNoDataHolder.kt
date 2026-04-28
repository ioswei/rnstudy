package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import android.view.View
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsItemNoDataBinding
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.gaea.entity.CommentRefType

/**
 * 评论详情-无数据
 */
class CommentSingleTwoNoDataHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val usePage: AllCommentAdapterX.UsePage = AllCommentAdapterX.UsePage.OTHER_PAGE,
    val binding: LibCommentsItemNoDataBinding,
) : CommentBaseHolder(mContext, styleType, themeType, objectType, binding.root) {

    fun bindData(commentObjectType: CommentRefType?) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        binding.libCommentsItemNoDataTitle.apply {
            text = String.format("全部${if (styleType == AllCommentAdapterX.ShowStyle.ALL_COMMENT) getShowCommentStr(commentObjectType) else "回复"}")
            visibility = if (usePage == AllCommentAdapterX.UsePage.CALENDAR_ANIM) View.GONE else View.VISIBLE
        }
        if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            binding.root.setBackgroundColor(Color.parseColor("#FF1C1C1E"))
            binding.libCommentsItemNoDataContent.apply {
                setTextColor(Color.parseColor("#FFDFD3C3"))
                setDrawableRes(topDrawableRes = R.mipmap.lib_framework_v2_no_data_two)
            }
            binding.libCommentsItemNoDataIcon.setImageResource(R.drawable.lib_comments_ic_comment_bg_icon_two)
            binding.libCommentsItemNoDataTitle.setTextColor(Color.parseColor("#FFDFD3C3"))
        } else {
            binding.root.setBackgroundColor(Color.parseColor("#FFFFFFFF"))
            binding.libCommentsItemNoDataContent.apply {
                setTextColor(Color.parseColor("#40000000"))
                if (usePage == AllCommentAdapterX.UsePage.CALENDAR_ANIM) {
                    setDrawableRes(topDrawableRes = R.mipmap.lib_framework_v2_no_comment)
                } else {
                    setDrawableRes(topDrawableRes = R.mipmap.lib_framework_v2_no_data)
                }
            }
            binding.libCommentsItemNoDataIcon.setImageResource(R.drawable.lib_comments_ic_comment_bg_icon_two)
            binding.libCommentsItemNoDataTitle.setTextColor(Color.parseColor("#FF000000"))
        }
        binding.libCommentsItemNoDataContent.apply {
            text = String.format("还没有${getShowCommentStr(commentObjectType)}，写下你想说的吧")
        }
    }

}