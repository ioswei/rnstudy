package com.sisyphe.read.view

import android.content.Context
import android.util.AttributeSet

import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.FragmentManager
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.view.CommentInputView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimCommentBinding

/**
 * 阅历评论
 */
class CalendarAnimCommentView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadViewCalendarAnimCommentBinding.inflate(LayoutInflater.from(context), this)
    private var bottomCommentScrollView: NestedScrollView? = null

    // 列表排序方式 1：默认 2：最新
    private var sortOrder = 1

    /**
     * 评论总数
     */
    private var commentNum = 0

    init {
        binding.libCommentsItemCommentStyleOneTabDefault.apply {
            setRepeatClickListener {
                sortOrder = 1
                setFilterView()
                binding.libReadViewCalendarAnimCommentAll.setFilters(orderType = sortOrder)
            }
        }
        binding.libCommentsItemCommentStyleOneTabNew.apply {
            setRepeatClickListener {
                sortOrder = 2
                setFilterView()
                binding.libReadViewCalendarAnimCommentAll.setFilters(orderType = sortOrder)
            }
        }
        setFilterView()
    }

    fun bindData(
        refId: String,
        refType: CommentRefType,
        isSelectTop: Boolean = false,
        showTheme: AllCommentAdapterX.ShowTheme,
        fragmentManager: FragmentManager,
        commentInputView: CommentInputView? = null,
        isKeyboard: Boolean? = false,
        bottomCommentScrollView: NestedScrollView? = null,
        goDetailBlock: ((refId: String, refType: CommentRefType, commentCode: String) -> Unit)? = null,
        commentTotalNumBlock: ((commentTotalNum: Int) -> Unit)? = null,
        failedBlock: ((failedView: Int) -> Unit)? = null,
    ) {
        this.bottomCommentScrollView = bottomCommentScrollView
        binding.libReadViewCalendarAnimCommentAll.apply {
            bindData(
                refId = refId,
                refType = refType,
                isSelectTop = isSelectTop,
                showTheme = showTheme,
                fragmentManager = fragmentManager,
                commentInputView = commentInputView,
                isKeyboard = isKeyboard,
                usePage = AllCommentAdapterX.UsePage.CALENDAR_ANIM,
                goDetailBlock = goDetailBlock,
                commentTotalNumBlock = {
                    commentTotalNumBlock?.invoke(it)
                    setCommentNum(it)
                },
                failedBlock = failedBlock,
                isShowCommentObject = false
            )
            setRefreshState(isOpenRefresh = false, isOpenLoadMore = true)
            setAddCommentLocationBlock {
                this@CalendarAnimCommentView.bottomCommentScrollView?.smoothScrollTo(0, it)
            }
        }
    }

    /**
     * 获取评论总数
     */
    fun getCommentNum(): Int {
        return commentNum
    }

    /**
     * 设置筛选展示样式
     */
    private fun setFilterView() {
        binding.libCommentsItemCommentStyleOneTabDefault.apply {
            isSelected = sortOrder == 1
            isEnabled = sortOrder != 1
        }
        binding.libCommentsItemCommentStyleOneTabNew.apply {
            isSelected = sortOrder == 2
            isEnabled = sortOrder != 2
        }
    }

    /**
     * 设置评论数量展示
     */
    private fun setCommentNum(num: Int) {
        commentNum = num
        binding.libCommentsItemCommentStyleOneTitleNum.apply {
            text = String.format("($num)")
            visibility = if (num > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

}