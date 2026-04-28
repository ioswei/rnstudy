package com.sisyphe.comments.dialog

import android.os.Bundle
import android.text.TextUtils
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.comments.adapter.CommentsReportAdapter
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.databinding.LibCommentsDialogCommentReportBinding
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.gaea.pojo.request.CommentReportRequest
import com.sisyphe.gaea.pojo.request.TipOffReviewRequest
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 评论举报
 */
@AndroidEntryPoint
class CommentReportDialog : BaseDialog() {

    @Inject
    lateinit var viewModel: CommentViewModel

    private val readViewModel: ReadViewModel by viewModels()

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    init {
        ARouter.getInstance().inject(this)
    }

    private var bookExtractCommentId: String = "" // 书摘（评）id
    private var commentId: String = "" // 评论id

    private val reportItems by lazy { ArrayList<RefundReasonListResponseX.DataBean>() }

    private val reportAdapter by lazy { context?.let { CommentsReportAdapter(reportItems, it) } }

    private var binding: LibCommentsDialogCommentReportBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCommentsDialogCommentReportBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val dm = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(dm)
        dialog?.window?.attributes?.height?.let { dialog?.window?.setLayout(dm.widthPixels, it) }
        dialog?.window?.setGravity(Gravity.BOTTOM)
        dialog?.setCanceledOnTouchOutside(true)
        initViewData()
    }

    private fun initViewData() {
        commentId = arguments?.getString("commentId") ?: ""
        bookExtractCommentId = arguments?.getString("bookExtractCommentId") ?: ""

        binding?.libCommentsRvContent?.apply {
            adapter = reportAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        }
        reportAdapter?.mViewClickListener = object : BaseAdapter.OnViewClickListener<RefundReasonListResponseX.DataBean> {
            override fun onClick(position: Int, item: RefundReasonListResponseX.DataBean, view: View?) {
                if (TextUtils.equals("1", item.editStatus)) {
                    showOtherReport(item)
                } else {
                    if (commentId.isNotEmpty()) {
                        val params = item.id?.let { item.content?.let { it1 -> CommentReportRequest(commentId, it, it1) } }
                        params?.let { reportComment(it) }
                    } else if (bookExtractCommentId.isNotEmpty()) {
                        val params = item.id?.let { item.content?.let { it1 -> TipOffReviewRequest(bookExtractCommentId, it, it1) } }
                        params?.let { reportDynamic(it) }
                    }
                }
            }
        }
        getRefundReasonList()
    }

    /**
     * 获取举报类型列表
     */
    private fun getRefundReasonList() {
        context?.showLoading()
        afterSaleViewModel.getRefundReasonList("3").observe(this.viewLifecycleOwner) {
            val response = it.response
            if (response != null) {
                response.data?.let { it1 -> setContentData(it1) }
            } else {
                val errorMsg = it.errorResponse?.errorMessage ?: "获取数据失败"
                context?.toast(errorMsg)
            }
            context?.dismissLoading()
        }
    }

    private fun setContentData(mData: MutableList<RefundReasonListResponseX.DataBean>) {
        reportItems.clear()
        reportItems += mData
        reportAdapter?.notifyDataSetChanged()
    }

    /**
     * 举报评论
     */
    private fun reportComment(params: CommentReportRequest) {
        context?.showLoading()
        viewModel.commentReport(params).observe(this.viewLifecycleOwner) {
            val response = it.response
            if (response != null) {
                reportSuccess()
            } else {
                val errorMsg = it.errorResponse?.errorMessage ?: "举报失败"
                reportFailed(errorMsg)
            }
            context?.dismissLoading()
        }
    }

    /**
     * 举报动态
     */
    private fun reportDynamic(params: TipOffReviewRequest) {
        context?.showLoading()
        readViewModel.tipOffReview(params).observe(this.viewLifecycleOwner) {
            val response = it.response
            if (response != null) {
                reportSuccess()
            } else {
                val errorMsg = it.errorResponse?.errorMessage ?: "举报失败"
                reportFailed(errorMsg)
            }
            context?.dismissLoading()
        }
    }

    private fun reportSuccess() {
        context?.toast("感谢你的举报")
        this.dismiss()
    }

    private fun reportFailed(errorMsg: String) {
        context?.toast(errorMsg)
        this.dismiss()
    }

    /**
     * 显示其他原因
     */
    private fun showOtherReport(item: RefundReasonListResponseX.DataBean) {
        val otherReportDialog = CommentOtherReportDialog()
        val data = Bundle()
        data.putString("commentId", commentId)
        data.putString("bookExtractCommentId", bookExtractCommentId)
        data.putParcelable("reportBean", item)
        otherReportDialog.arguments = data
        activity?.supportFragmentManager?.let { otherReportDialog.show(it, "CommentOtherReportDialog") }
        this.dismiss()
    }

}