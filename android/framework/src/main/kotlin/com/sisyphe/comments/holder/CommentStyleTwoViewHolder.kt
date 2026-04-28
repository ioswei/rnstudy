package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleTwoBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.toolkit.roundPx

/**
 * 全部评论-样式二
 *
 * @param styleType 在哪里使用 0全部评论 1评论详情
 * @param themeType 主题样式 0白色主题 1黑色主题
 */
class CommentStyleTwoViewHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    var binding: LibCommentsItemCommentStyleTwoBinding
) : CommentBaseHolder(mContext, styleType, themeType, objectType, binding.root) {

    init {
        // 点赞按钮
        if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            // 黑色主题
            binding.root.setBackgroundColor(Color.parseColor("#00000000"))
            binding.libCommentsItemCommentStyleTwoContent.setTextColor(Color.parseColor("#FFDFD3C3"))
            binding.libCommentsItemCommentStyleTwoTime.setTextColor(Color.parseColor("#FF999999"))
        }
        binding.libCommentsItemCommentStyleTwoName.setThemeType(styleType, themeType)
    }

    fun bindData(entity: CommentEntity, position: Int, allList: MutableList<Any?>, commentObjectType: CommentRefType?) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        bindCommentViewHolder(this, entity, position, commentObjectType)
        val preEntity = if (allList[position - 1] is CommentEntity) allList[position - 1] as CommentEntity else null
        val nextEntity = if (position < allList.size - 1 && (allList[position + 1] is CommentEntity)) allList[position + 1] as CommentEntity else null
        if ((preEntity?.commentLevel ?: "1") == "1" && (nextEntity?.commentLevel ?: "1") == "1") {
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_framework_shape_gray_corners_4_seven)
            } else {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_comments_shape_gray_radius_4_two)
            }
            binding.libCommentsItemCommentStyleTwoClContent.setPadding(
                12f.roundPx(),
                12f.roundPx(),
                12f.roundPx(),
                12f.roundPx()
            )
            binding.root.setPadding(
                64f.roundPx(),
                4f.roundPx(),
                16f.roundPx(),
                4f.roundPx()
            )
        } else if ((preEntity?.commentLevel ?: "1") == "1" && (nextEntity?.commentLevel ?: "1") != "1") {
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_comments_shape_gray_radius_top_4)
            } else {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_comments_shape_gray_radius_top_4_two)
            }
            binding.libCommentsItemCommentStyleTwoClContent.setPadding(
                12f.roundPx(),
                12f.roundPx(),
                12f.roundPx(),
                4f.roundPx()
            )
            binding.root.setPadding(64f.roundPx(), 4f.roundPx(), 16f.roundPx(), 0)
        } else if ((preEntity?.commentLevel ?: "1") != "1" && (nextEntity?.commentLevel ?: "1") == "1") {
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_comments_shape_gray_radius_bottom_4)
            } else {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundResource(R.drawable.lib_comments_shape_gray_radius_bottom_4_two)
            }
            binding.libCommentsItemCommentStyleTwoClContent.setPadding(
                12f.roundPx(),
                4f.roundPx(),
                12f.roundPx(),
                12f.roundPx()
            )
            binding.root.setPadding(64f.roundPx(), 0, 16f.roundPx(), 4f.roundPx())
        } else {
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundColor(
                    Color.parseColor(
                        "#F5F5F5"
                    )
                )
            } else {
                binding.libCommentsItemCommentStyleTwoClContent.setBackgroundColor(
                    Color.parseColor(
                        "#1A1A1A"
                    )
                )
            }
            binding.libCommentsItemCommentStyleTwoClContent.setPadding(
                12f.roundPx(),
                4f.roundPx(),
                12f.roundPx(),
                4f.roundPx()
            )
            binding.root.setPadding(64f.roundPx(), 0, 16f.roundPx(), 0)
        }
    }

}
