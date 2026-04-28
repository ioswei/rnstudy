package com.sisyphe.comments.dialog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.comments.viewModel.CommentViewModel
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsDialogCommentMoreBinding
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.UGCDeleteEvent
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.pojo.request.CommentDeleteRequest
import com.sisyphe.gaea.pojo.request.RemoveReviewRequest
import com.sisyphe.share.BasePosterShareDialog
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.ShareConverterUtil
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon.getString
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.qualifiers.ActivityContext
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 * 评论-更多
 *
 */
class CommentMoreDialog @Inject constructor(@ActivityContext private val injectContext: Context) : BaseDialog() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @Inject
    lateinit var viewModel: CommentViewModel

    private val readViewModel: ReadViewModel by viewModels()

    private var commentEntity: CommentEntity? = null
    private var bookExtractCommentEntity: BookExtractCommentEntity? = null
    private var shareIsShow = true
    private var copyIsShow = true
    private var reportIsShow = true
    private var deleteIsShow = true
    private var mContext: Context? = null
    private var deleteTipTitle: String = "是否删除该内容"
    private var confirmDeleteText: String = "删除"
    private var binding: LibCommentsDialogCommentMoreBinding? = null
    private var clickClock: ((ClickType, Any) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCommentsDialogCommentMoreBinding.inflate(inflater, container, false)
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

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initViewData() {
        commentEntity = arguments?.getParcelable("commentEntity")
        bookExtractCommentEntity = arguments?.getParcelable("bookExtractCommentEntity")
        shareIsShow = arguments?.getBoolean("shareIsShow", true) ?: true
        copyIsShow = arguments?.getBoolean("copyIsShow", true) ?: true
        reportIsShow = arguments?.getBoolean("reportIsShow", true) ?: true
        deleteIsShow = arguments?.getBoolean("deleteIsShow", true) ?: true
        deleteTipTitle = arguments?.getString("deleteTipTitle", "是否删除该内容") ?: "是否删除该内容"
        confirmDeleteText = arguments?.getString("deleteConfirmText", "删除") ?: "删除"
        mContext = activity?.applicationContext
        val token = getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) { // 已登录
            if (TextUtils.equals(Cache.userInfo?.userCode ?: " ", commentEntity?.userCode ?: "  ")
                || TextUtils.equals(Cache.userInfo?.userCode ?: " ", bookExtractCommentEntity?.reviewUser?.userCode ?: "  ")
            ) { // 主人态
                reportIsShow = false
            } else { // 客人态
                deleteIsShow = false
            }
        } else { // 未登录
            deleteIsShow = false
            reportIsShow = false
        }

        if ((commentEntity?.appCommentMainDTO?.refId.isNullOrEmpty() && bookExtractCommentEntity?.getId().isNullOrEmpty())
            || (!commentEntity?.appCommentMainDTO?.refId.isNullOrEmpty() && commentEntity?.appCommentMainDTO?.show != true)
            || (!bookExtractCommentEntity?.getId().isNullOrEmpty() && bookExtractCommentEntity?.examineState != 1)
        ) {
            /* （评论主体被删除 && 书摘（评）为空）||（评论主题未被删除 && 评论主体不可展示）||（书评、书摘不为空 && 书评、书摘未审核通过） */
            shareIsShow = false
        }

        // 书摘（评\视频）调用处理
        if (commentEntity == null && bookExtractCommentEntity != null) {
            copyIsShow = false
            if (bookExtractCommentEntity?.reviewType == 1 || bookExtractCommentEntity?.reviewType == 2) {
                /* 书评、书摘 */
                deleteTipTitle = "是否确认删除该动态？"
                confirmDeleteText = "确认"
                if (1 != bookExtractCommentEntity?.examineState) {
                    /* 审核未通过时显示不能分享的按钮 */
                    shareIsShow = true
                    binding?.libCommentsTvShare?.text = "内容审核中，暂时无法分享"
                }
            } else if (bookExtractCommentEntity?.reviewType == 3) {
                /* 视频类型 */
                deleteIsShow = false
                shareIsShow = true
                reportIsShow = false
            } else if ((bookExtractCommentEntity?.reviewType == 4 || bookExtractCommentEntity?.reviewType == 5)) {
                /* 动态书单、阅读 */
                if (1 != bookExtractCommentEntity?.examineState) {
                    /* 审核未通过时显示不能分享的按钮 */
                    shareIsShow = true
                    binding?.libCommentsTvShare?.text = "内容审核中，暂时无法分享"
                }
            }
        } else if (2 != commentEntity?.auditStatus) {
            binding?.libCommentsTvShare?.text = "内容审核中，暂时无法分享"
        }

        binding?.libCommentsTvShare?.visibility = if (shareIsShow) View.VISIBLE else View.GONE
        binding?.libCommentsTvCopy?.visibility = if (copyIsShow) View.VISIBLE else View.GONE
        binding?.libCommentsTvReport?.visibility = if (reportIsShow) View.VISIBLE else View.GONE
        binding?.libCommentsTvDelete?.visibility = if (deleteIsShow) View.VISIBLE else View.GONE

        binding?.libCommentsTvShare?.apply {
            setRepeatClickListener {
                if (text.toString() == "分享") {
                    bookExtractCommentEntity?.let {
                        // 书摘书评评论分享
                        clickClock?.invoke(ClickType.CLICK_SHARE, it) ?: run {
                            // 回调为空分享
                            bookExtractCommentEntity?.let { it1 -> shareBookExtract(it1) }
                        }
                    } ?: run {
                        // 其它类型评论分享
                        shareComment()
                    }
                }
            }
        }
        binding?.libCommentsTvCopy?.setRepeatClickListener { // 复制
            copy()
        }
        binding?.libCommentsTvReport?.setRepeatClickListener { // 举报
            report()
        }
        binding?.libCommentsTvDelete?.setRepeatClickListener { // 删除（删除成功通过backOff的callback返回Bundle中的index=“3”代表删除成功）
            delete()
        }
    }

    /**
     * 复制
     */
    private fun copy() {
        //获取剪贴板管理器：
        val cm: ClipboardManager? = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager?
        // 创建普通字符型ClipData
        val mClipData = ClipData.newPlainText("Label", commentEntity?.content ?: "")
        // 将ClipData内容放到系统剪贴板里。
        cm?.setPrimaryClip(mClipData)
        context?.toast("已复制")
        this.dismiss()
    }

    /**
     * 分享书摘（书评）
     */
    private fun shareBookExtract(bookExtractCommentEntity: BookExtractCommentEntity) {
        when (bookExtractCommentEntity.reviewType) {
            1 -> {
                // 书评分享
                ShareNaviBarDialog(
                    shareObject = ShareConverterUtil.bookCommentDataConverter(dataEntity = bookExtractCommentEntity),
                    isCanceledOnTouchOutside = true,
                    activity = activity as AppCompatActivity
                ).open()
            }

            2 -> {
                // 书摘分享
                ShareNaviBarDialog(
                    shareObject = ShareConverterUtil.bookDigestDataConverter(dataEntity = bookExtractCommentEntity),
                    isCanceledOnTouchOutside = true,
                    activity = activity as AppCompatActivity
                ).open()
            }

            3 -> {
                // 视频分享
                ShareNaviBarDialog(
                    ShareConverterUtil.videoDataConverter(dataEntity = bookExtractCommentEntity),
                    isCanceledOnTouchOutside = true,
                    activity = activity as AppCompatActivity
                ).open()
            }

            4 -> {
                // 动态书单分享
            }

            5 -> {
                // 阅读瞬间分享
            }
        }
        this.dismiss()
    }

    /**
     * 分享评论
     */
    private fun shareComment() {
        //8书摘9书评
        when (commentEntity?.refType) {
            8 -> {
                activity?.supportFragmentManager?.let { supportFragmentManager ->
                    BasePosterShareDialog(
                        pagePosterType = PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_SINGLE,
                        data = commentEntity?.let { entity -> ShareConverterUtil.bookDigestSingleCommentDataConverter(dataEntity = entity) },
                        shareListener = null,
                        activity = activity as AppCompatActivity
                    ).open(supportFragmentManager)
                }
            }

            9 -> {
                activity?.supportFragmentManager?.let { supportFragmentManager ->
                    BasePosterShareDialog(
                        pagePosterType = PagePosterType.PAGE_TYPE_POSTER_BOOK_DIGEST_SINGLE,
                        data = commentEntity?.let { entity -> ShareConverterUtil.bookCommentSingleCommentDataConverter(dataEntity = entity) },
                        shareListener = null,
                        activity = activity as AppCompatActivity
                    ).open(supportFragmentManager)
                }
            }

            else -> {
                activity?.supportFragmentManager?.let { supportFragmentManager ->
                    BasePosterShareDialog(
                        pagePosterType = PagePosterType.PAGE_TYPE_POSTER_COMMENT_SINGLE,
                        data = commentEntity?.let { entity -> ShareConverterUtil.normalSingleCommentDataConverter(dataEntity = entity) },
                        shareListener = null,
                        activity = activity as AppCompatActivity,
                        block = { shareStatistics(it) }
                    ).open(supportFragmentManager)
                }
            }
        }
        this.dismiss()
    }

    /**
     * 分享统计
     */
    private fun shareStatistics(destType: ShareEnum.DestType) {
        when (destType) {
            ShareEnum.DestType.POSTER_INSIDE -> {

            }

            ShareEnum.DestType.POSTER_WECHAT -> {

            }

            ShareEnum.DestType.POSTER_MOMENTS -> {

            }

            ShareEnum.DestType.POSTER_WEIBO -> {

            }

            ShareEnum.DestType.POSTER_DOWNLOAD -> {

            }

            else -> {}
        }
    }

    /**
     * 举报
     */
    private fun report() {
        val reportDialog = CommentReportDialog()
        val data = Bundle()
        if (commentEntity != null) {
            data.putString("commentId", commentEntity?.commentCode)
        } else if (bookExtractCommentEntity != null) {
            data.putString("bookExtractCommentId", bookExtractCommentEntity?.getId())
        }
        reportDialog.arguments = data
        activity?.supportFragmentManager?.let { reportDialog.show(it, "CommentReportDialog") }
        this.dismiss()
    }

    /**
     * 删除
     */
    private fun delete() {
        activity?.supportFragmentManager?.let { sfm ->
            showNormalDialog(contentStr = deleteTipTitle, cancelStr = "取消", confirmStr = confirmDeleteText, mFragmentManager = sfm) {
                if (it) {
                    commentEntity?.commentCode?.let { it1 ->
                        trojan.warn("delete:$it1")
                        val params = CommentDeleteRequest(it1)
                        delComment(params)
                    } ?: bookExtractCommentEntity?.getId()?.let { it1 ->
                        val params = RemoveReviewRequest(it1)
                        delDynamic(params)
                    }
                } else {
                    this.dismiss()
                }
            }
        }
    }

    /**
     * 删除评论
     */
    private fun delComment(params: CommentDeleteRequest) {
        context?.showLoading()
        viewModel.delComment(params).observe(viewLifecycleOwner) {
            this.dismiss()
            val response = it.response
            if (response != null) {
                delSuccess()
            } else {
                val errorMessage = it.errorResponse?.errorMessage ?: "删除失败"
                delFailed(errorMessage)
            }
            context?.dismissLoading()
        }
    }

    /**
     * 删除书摘
     */
    private fun delDynamic(params: RemoveReviewRequest) {
        context?.showLoading()
        readViewModel.removeReview(params).observe(viewLifecycleOwner) {
            this.dismiss()
            val response = it.response
            if (response != null) {
                delSuccess()
                EventBus.getDefault().post(params.reviewId?.let { it1 -> UGCDeleteEvent(it1) })
            } else {
                val errorMessage = it.errorResponse?.errorMessage ?: "删除失败"
                delFailed(errorMessage)
            }
            context?.dismissLoading()
        }
    }

    private fun delSuccess() {
        context?.toast("已删除")
        val data = Bundle()
        data.putString("index", "3")
        backOff?.callback(data)
        clickClock?.invoke(ClickType.CLICK_DELETE, data)
    }

    private fun delFailed(errorMessage: String) {
        context?.toast(errorMessage)
    }

    fun setClickBlock(clickClock: ((ClickType, Any) -> Unit)) {
        this.clickClock = clickClock
    }

    enum class ClickType(val type: Int, val describe: String) {
        CLICK_SHARE(0, "分享"),
        CLICK_DELETE(1, "删除")
    }

}