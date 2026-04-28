package com.sisyphe.comments.holder

import android.content.Context
import android.view.View
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.databinding.LibCommentsItemCommentStyleOneBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import kotlinx.coroutines.*

/**
 * 评论详情-样式二-第一条
 */
class CommentSingleTwoContentFirstHolder(
    mContext: Context,
    styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val binding: LibCommentsItemCommentStyleOneBinding
) : CommentStyleOneViewHolder(mContext, styleType, themeType, objectType, binding), CoroutineScope by MainScope() {

    init {
        binding.libCommentsItemCommentStyleOneTop.visibility = View.VISIBLE
        binding.libCommentsItemCommentStyleOneBgSymbol.visibility = View.GONE
        binding.libCommentsItemCommentStyleOneTitle.apply {
            visibility = View.VISIBLE
            text = "全部回复"
        }
        binding.libCommentsItemCommentStyleOneTitleNum.apply {
            visibility = View.VISIBLE
            text = ""
        }
    }

    /**
     * @param singleCommentOneItems 单条评论详情-一级评论
     */
    fun bindData(
        entity: CommentEntity, position: Int, lightPosition: Int?,
        singleCommentOneItems: MutableList<CommentEntity> = mutableListOf(), commentObjectType: CommentRefType?
    ) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        bindCommentViewHolder(this, entity, position, commentObjectType)
        var replyNum = 0
        if (singleCommentOneItems.isNotEmpty()) {
            replyNum = singleCommentOneItems[0].allReply ?: 0
        }
        binding.libCommentsItemCommentStyleOneTitle.text = String.format("%s", "全部回复")
        binding.libCommentsItemCommentStyleOneTitleNum.text =
            String.format("%s", "（${if (replyNum > 0) "$replyNum" else ""}）")

        // 设置高亮
        if (position == lightPosition) {
            binding.libCommentsItemCommentStyleOneBgLight.visibility = View.VISIBLE
            launch(Dispatchers.IO) {
                delay(1500)
                withContext(Dispatchers.Main) {
                    binding.libCommentsItemCommentStyleOneBgLight.visibility = View.GONE
                }
            }
        } else {
            binding.libCommentsItemCommentStyleOneBgLight.visibility = View.GONE
        }
    }

}