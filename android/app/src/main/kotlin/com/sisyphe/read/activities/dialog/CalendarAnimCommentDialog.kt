package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.getCommentRefType
import com.sisyphe.mobile.databinding.LibReadDialogCalendarAnimCommentBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.roundPx


class CalendarAnimCommentDialog : BaseDialogFragment() {

    private var binding: LibReadDialogCalendarAnimCommentBinding? = null

    //关联ID
    var refId: String = ""

    // 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情,7视频详情,8书评9书摘
    private var refType = 1

    private var commentCode: String = "0"

    /**
     * 折叠屏幕后顶部动画布局高度
     */
    private var topAnimViewHeight = 100f.roundPx()

    /**
     * 折叠屏幕后顶部动画布局距离顶部高度
     */
    private var topAnimViewMarginTop = 34f.roundPx()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarAnimCommentBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_UNSPECIFIED)
        refId = arguments?.getString(CommonConstant.BundleKey.CATEGORY_ID, "") ?: ""
        refType = arguments?.getInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 1) ?: 1
        commentCode = arguments?.getString(CommonConstant.BundleKey.COMMENT_ID, "0") ?: "0"

        initView()
        initData()
    }

    private fun initView() {
        binding?.libReadViewCalendarAnimCommentRoot?.apply {
            val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
            mLayoutParams.setMargins(0, topAnimViewHeight - (statusBarHeight() - topAnimViewMarginTop), 0, 0)
            layoutParams = mLayoutParams
        }
        binding?.libReadViewCalendarAnimCommentClose?.apply {
            setRepeatClickListener {
                dismiss()
            }
        }
    }

    private fun initData() {
        initCommentData()
        initCommentInput()
    }

    /**
     * 置顶
     */
    private fun initCommentData() {
        binding?.libReadViewCalendarAnimCommentOne?.apply {
            refType.getCommentRefType()?.let {
                bindData(
                    refId = refId,
                    refType = it,
                    showTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                    fragmentManager = childFragmentManager,
                    commentCode = commentCode,
                    commentInputView = binding?.libReadDialogCalendarAnimCommentInput,
                    isShowCommentObject = false,
                    usePage = AllCommentAdapterX.UsePage.CALENDAR_ANIM,
                    commentTotalNumBlock = { num ->
                        setCommentNum(num)
                    },
                )
            }
            setRefreshState(isOpenRefresh = false, isOpenLoadMore = true)
        }
    }

    private fun initCommentInput() {
        binding?.libReadDialogCalendarAnimCommentInput?.apply {
            refType.getCommentRefType()?.let {
                bindData(
                    refId = refId,
                    refType = it,
                    showTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                )
            }
        }
    }

    /**
     * 设置评论数量展示
     */
    private fun setCommentNum(num: Int) {
        binding?.libCommentsItemCommentStyleOneTitleNum?.apply {
            text = String.format("($num)")
            visibility = if (num > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

}