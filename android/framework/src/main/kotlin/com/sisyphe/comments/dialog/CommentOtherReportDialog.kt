package com.sisyphe.comments.dialog

import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsDialogOtherReportBinding
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.gaea.pojo.request.CommentReportRequest
import com.sisyphe.gaea.pojo.request.TipOffReviewRequest
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 评论举报其他原因
 */
@AndroidEntryPoint
class CommentOtherReportDialog : BaseDialog() {

    @Inject
    lateinit var viewModel: CommentViewModel

    private val readViewModel: ReadViewModel by viewModels()

    init {
        ARouter.getInstance().inject(this)
    }

    private var reportBean: RefundReasonListResponseX.DataBean? = null

    private var commentId = ""
    private var bookExtractCommentId = ""

    private var binding: LibCommentsDialogOtherReportBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCommentsDialogOtherReportBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val dm = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(dm)
        dialog?.window?.attributes?.height?.let { dialog?.window?.setLayout(dm.widthPixels, it) }
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.setCanceledOnTouchOutside(true)
        initViewData()
    }

    private fun initViewData() {
        reportBean = arguments?.getParcelable("reportBean")
        commentId = arguments?.getString("commentId") ?: ""
        bookExtractCommentId = arguments?.getString("bookExtractCommentId") ?: ""

        binding?.libCommentsTvTitle?.text = reportBean?.content

        binding?.libCommentsTvCancel?.setRepeatClickListener {
            this.dismiss()
        }

        binding?.libCommentsTvSure?.setRepeatClickListener {
            if (commentId.isNotEmpty()) {
                val params = CommentReportRequest(
                    commentId, reportBean?.id ?: "0",
                    "${reportBean?.content ?: "其他"}：${binding?.libCommentsEtReportContent?.text?.trim()}"
                )
                reportComment(params)
            } else if (bookExtractCommentId.isNotEmpty()) {
                val params = reportBean?.id?.let {
                    TipOffReviewRequest(
                        bookExtractCommentId,
                        it,
                        "${reportBean?.content ?: "其他"}：${binding?.libCommentsEtReportContent?.text?.trim()}"
                    )
                }
                params?.let { reportDynamic(it) }
            }
        }
    }

    /**
     * 举报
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
}