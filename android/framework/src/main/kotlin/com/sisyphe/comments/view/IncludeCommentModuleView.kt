package com.sisyphe.comments.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.adapter.CommentModuleAdapter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsIncludeCommentModuleBinding
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.util.Locale

/**
 * 其它界面中包含的评论模块
 */
class IncludeCommentModuleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(),
    ViewModelAccessor by ViewModelInjector(context) {

    private var binding: LibCommentsIncludeCommentModuleBinding? = null

    // 点击事件回调 参数：类型|
    private var mClickBlock: ((Int) -> Unit)? = null

    private val commentAdapter by lazy { CommentModuleAdapter() }

    init {
        binding = LibCommentsIncludeCommentModuleBinding.inflate(LayoutInflater.from(context), this, true)

        binding?.libCommentsIncludeCommentModule?.setRepeatClickListener {
            mClickBlock?.invoke(0)
        }

        binding?.libCommentsIncludeCommentModuleList?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = commentAdapter
            itemAnimator = null
        }

        commentAdapter.setClickBlock { type, entity, position ->
            when (type) {
                AllCommentAdapterX.COMMENT_ADD_FABULOUS, AllCommentAdapterX.COMMENT_DEL_FABULOUS -> {
                    /*点赞*/ /*取消点赞*/
                    if (entity is CommentEntity) {
                        requestFabulous(entity, position)
                    }
                }

                else -> {
                    mClickBlock?.invoke(0)
                }
            }
        }

        binding?.libCommentsIncludeCommentModuleMore?.visibility = View.GONE
        binding?.libCommentsIncludeCommentModuleList?.visibility = View.GONE
        binding?.libCommentsIncludeCommentModuleNoData?.visibility = View.VISIBLE
    }

    fun setClickBlock(clickBlock: ((Int) -> Unit)? = null) {
        mClickBlock = clickBlock
    }

    fun setData(commentNum: Int? = 0, comments: MutableList<CommentEntity>? = null) {
        comments?.let {
            commentAdapter.insertData(it)
        }
        if (commentAdapter.itemCount > 0) {
            binding?.libCommentsIncludeCommentModuleList?.visibility = View.VISIBLE
            binding?.libCommentsIncludeCommentModuleMore?.visibility = View.VISIBLE
            binding?.libCommentsIncludeCommentModuleNoData?.visibility = View.GONE
        } else {
            binding?.libCommentsIncludeCommentModuleList?.visibility = View.GONE
            binding?.libCommentsIncludeCommentModuleMore?.visibility = View.GONE
            binding?.libCommentsIncludeCommentModuleNoData?.visibility = View.VISIBLE
        }
        when {
            (commentNum ?: 0) > 999 -> {
                binding?.libCommentsIncludeCommentModuleNum?.text = String.format(Locale.CHINA, "%d+", 999)
            }

            (commentNum ?: 0) > 0 -> {
                binding?.libCommentsIncludeCommentModuleNum?.text = "$commentNum"
            }

            else -> {
                binding?.libCommentsIncludeCommentModuleNum?.text = "0"
            }
        }
    }

    /**
     * 请求点赞操作
     */
    private fun requestFabulous(entity: CommentEntity, position: Int) {
        val params = CommentThumbUpRequest(
            entity.commentCode ?: "",
            if (entity.hasThumbsUp == 0) "2" else "1"
        )
        commentsViewModel.delOrAddFabulousComment(params).observe(activity) { it1 ->
            val response = it1.response
            if (response != null) {
                entity.hasThumbsUp = if (entity.hasThumbsUp == 0) 1 else 0
                if (entity.hasThumbsUp == 0) {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it + 1
                    }
                } else {
                    entity.thumbsUp?.let {
                        entity.thumbsUp = it - 1
                    }
                }
                commentAdapter.notifyItemChanged(position)
            } else {
                val errorMessage = it1.errorResponse?.errorMessage ?: "点赞失败"
                activity.toast(errorMessage)
            }
        }
    }

}