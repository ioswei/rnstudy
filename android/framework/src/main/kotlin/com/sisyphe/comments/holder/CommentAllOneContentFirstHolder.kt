package com.sisyphe.comments.holder

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType

/**
 * 全部评论-样式一-第一条
 */
class CommentAllOneContentFirstHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    usePage: AllCommentAdapterX.UsePage = AllCommentAdapterX.UsePage.OTHER_PAGE,
    val binding: LibCommentsItemCommentStyleOneBinding,
) : CommentStyleOneViewHolder(mContext, styleType, themeType, objectType, binding) {

    /**
     * 全部评论排序方式 1默认 2最新
     */
    private var sortOrder = 1

    init {
        binding.libCommentsItemCommentStyleOneTop.visibility = View.VISIBLE
        binding.libCommentsItemCommentStyleOneTitle.apply {
            visibility = if (usePage == AllCommentAdapterX.UsePage.CALENDAR_ANIM) View.GONE else View.VISIBLE
            text = "全部评论"
        }
        binding.libCommentsItemCommentStyleOneTitleNum.apply {
            visibility = View.VISIBLE
            setTextColor(Color.parseColor("#7A7A7A"))
            text = ""
        }
        binding.libCommentsItemCommentStyleOneBgSymbol.visibility = View.GONE
        binding.libCommentsItemCommentStyleOneTab.apply {
            visibility = if (usePage == AllCommentAdapterX.UsePage.CALENDAR_ANIM) View.GONE else View.VISIBLE
        }
        val tabColor = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            mContext.resources?.let {
                ResourcesCompat.getColorStateList(
                    it,
                    R.color.lib_comments_orange_gray_two,
                    null
                )
            }
        } else {
            mContext.resources?.let {
                ResourcesCompat.getColorStateList(
                    it,
                    R.color.lib_comments_black_gray_two,
                    null
                )
            }
        }
        if (tabColor != null) {
            binding.libCommentsItemCommentStyleOneTabDefault.setTextColor(tabColor)
            binding.libCommentsItemCommentStyleOneTabNew.setTextColor(tabColor)
        }
    }

    @SuppressLint("SetTextI18n")
    fun bindData(entity: CommentEntity, position: Int, commentObjectType: CommentRefType?) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }

        binding.libCommentsItemCommentStyleOneTitle.apply {
            text = "全部${getShowCommentStr(commentObjectType)}"
        }
        binding.libCommentsItemCommentStyleOneTitleNum.apply {
            visibility = if (
                commentObjectType == CommentRefType.REF_BOOK_EXCERPTS
                || commentObjectType == CommentRefType.REF_REVIEW
                || commentObjectType == CommentRefType.REF_DYNAMIC_BOOK_LISTS
                || commentObjectType == CommentRefType.REF_READ_MOMENT
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
            text = String.format("%s", "（${entity.appCommentMainDTO?.commentNum}）")
        }

        bindCommentViewHolder(this, entity, position, commentObjectType)

        binding.libCommentsItemCommentStyleOneTabDefault.apply {
            isSelected = sortOrder == 1
            isEnabled = sortOrder != 1
            setRepeatClickListener {
                sortOrder = 1
                mClickBlock?.invoke(AllCommentAdapterX.COMMENT_SORT_ORDER, 1, position)
            }
        }
        binding.libCommentsItemCommentStyleOneTabNew.apply {
            isSelected = sortOrder == 2
            isEnabled = sortOrder != 2
            setRepeatClickListener {
                sortOrder = 2
                mClickBlock?.invoke(AllCommentAdapterX.COMMENT_SORT_ORDER, 2, position)
            }
        }
    }

}