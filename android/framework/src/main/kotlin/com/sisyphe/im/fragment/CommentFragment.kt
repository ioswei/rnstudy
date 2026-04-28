package com.sisyphe.im.fragment

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.MessageViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibMessageIncludeListViewBinding
import com.sisyphe.framework.fragment.BaseLazyFragment
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.framework.utils.showCenterToast
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.request.BaseRequest
import com.sisyphe.gaea.pojo.response.NewCommentResponse
import com.sisyphe.im.acticitys.CommentActivity
import com.sisyphe.im.adapter.CommentAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.util.getHeavyDetail
import dagger.hilt.android.AndroidEntryPoint

/**
 *Created by chm
 *on 2020/12/30
 */

@Route(path = Router.FragmentScope.commentFragment, name = "评论与赞")
@AndroidEntryPoint
class CommentFragment : BaseLazyFragment() {

    companion object {
        const val COMMENT = 1
        const val PRAISE = 2
    }

    private val messageModel: MessageViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STYLE)
    @JvmField
    var type: Int = 0

    private var isFirstLoad = false

    private lateinit var commentBinding: LibMessageIncludeListViewBinding
    private val commentAdapter by lazy { context?.let { CommentAdapter(it) } }
    private var pageNum = 1

    override fun initPrepare() {
    }

    override fun onInvisible() {
    }

    override fun onVisible() {
    }

    // fragment是否显示中
    private var isShow = true

    override fun setUserVisibleHint(isVisibleToUser: Boolean) {
        super.setUserVisibleHint(isVisibleToUser)
        isShow = isVisibleToUser
    }

    override fun initData() {
        initFailView()
        if (isVisibled) {
            if (type == 2) {
                isFirstLoad = true
            }
            refreshData()
        }
    }


    override fun initVariables() {
        ARouter.getInstance().inject(this)
    }

    override fun initView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        commentBinding = LibMessageIncludeListViewBinding.inflate(inflater, container, false)
        return commentBinding.root
    }

    override fun loadView(view: View, savedInstanceState: Bundle?) {
        bindView()
        initFailView()
    }

    private fun bindView() {

        commentBinding.libMessageIncludeSmartRefresh.apply {
            setOnRefreshListener {
                refreshData()
            }
            setOnLoadMoreListener {
                pageNum++
                when (type) {
                    COMMENT -> {
                        requestCommentList()
                    }

                    PRAISE -> {
                        requestPraiseList()
                    }
                }
            }
        }
        with(commentBinding.libMessageIncludeListView) {
            this.layoutManager = LinearLayoutManager(context)
            setBackgroundColor(Color.WHITE)
            adapter = commentAdapter?.apply {
                setType(type)
            }
            addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(context))
        }
        with(commentAdapter) {
            this?.listener = object : CommentAdapter.OnDeleteClickListener {
                override fun onDelete(bean: NewCommentResponse.BaseCommentBean) {
                    requestDeleteMsg(bean)
                }

                override fun onActionJump(bean: NewCommentResponse.BaseCommentBean, actionType: Int, tabType: Int) {
                    goToOtherPage(bean, actionType, tabType)
                }

            }
        }
    }

    private fun initFailView() {
        commentBinding.libMessageIncludeNetFailed.setFailedDataTips("暂无内容，先看看别的吧")
        commentBinding.libMessageIncludeNetFailed.setRefreshShow(true)
        commentBinding.libMessageIncludeNetFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                commentBinding.libMessageIncludeSmartRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun requestDeleteMsg(bean: NewCommentResponse.BaseCommentBean) {
        messageModel.deleteMessage(bean.id).observe(this) {
            if (it.response != null) {
                if (bean.status == 0) {
                    (activity as CommentActivity).changeTitleNumber(false, type)
                }
                context?.let { it1 -> showCenterToast(it1, getString(R.string.lib_message_delete_success)) }
                commentAdapter?.deleteItem(bean)
                if ((commentAdapter?.itemCount ?: 0) < 1) {
                    refreshData()
                }
            }
        }
    }


    private fun refreshData() {
        pageNum = 1
        when (type) {
            COMMENT -> {
                requestCommentList()
            }

            PRAISE -> {
                requestPraiseList()
            }
        }

    }

    private fun requestCommentList() {

        if (!context.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            commentBinding.libMessageIncludeSmartRefresh.finishRefresh()
            commentBinding.libMessageIncludeSmartRefresh.finishLoadMore()
        } else {
            messageModel.getCommentMessage(
                BaseRequest(pageNum = pageNum, pageSize = 10)
            ).observe(this) {
                setRequestData(it)
            }
        }

    }

    private fun requestPraiseList() {
        if (!context.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            commentBinding.libMessageIncludeSmartRefresh.finishRefresh()
            commentBinding.libMessageIncludeSmartRefresh.finishLoadMore()
        } else {
            messageModel.getPraiseMessage(
                BaseRequest(pageNum = pageNum, pageSize = 10)
            ).observe(this) {
                setRequestData(it)
            }
        }
    }

    private fun setRequestData(wrapResponse: RemoteWrapResponse<NewCommentResponse>) {
        if (wrapResponse.response != null) {
            if (pageNum == 1) {
                commentBinding.libMessageIncludeSmartRefresh.finishRefresh()
                commentBinding.libMessageIncludeListView.layoutManager?.scrollToPosition(0)
                commentAdapter?.setData(wrapResponse.response?.data?.records)
            } else {
                commentBinding.libMessageIncludeSmartRefresh.finishLoadMore()
                commentAdapter?.addData(wrapResponse.response?.data?.records)
            }
            if (true == wrapResponse.response?.data?.hasNextPage) {
                commentBinding.libMessageIncludeSmartRefresh.setEnableLoadMore(true)
            } else {
                commentBinding.libMessageIncludeSmartRefresh.setEnableLoadMore(false)
            }
            onFailed(FailedView.FAILED_DEFAULT)
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
            commentBinding.libMessageIncludeSmartRefresh.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    /**
     * 跳转到用户首页或者评论点赞详情
     */
    private fun goToOtherPage(bean: NewCommentResponse.BaseCommentBean, actionType: Int, tabType: Int) {
        val actionBean = if (tabType == 1) {
            bean.appComment?.parentDTO ?: bean.appComment
        } else {
            if (type == COMMENT) {
                bean.appComment
            } else {
                bean.commentThumbup
            }
        }
        makeReadMessage(bean) {
            when (actionType) {
                1 -> {
                    //跳转个人主页
                    actionBean?.userCode?.let { context?.let { it1 -> jumpPersonal(it, it1) } }
                }

                2 -> {
                    //跳转其它详情页
                    actionBean?.let { it1 -> jumpOtherDetail(bean, it1) }
                }

                3 -> {
                    if (bean.appComment?.refType == CommentRefType.REF_HEAVY.type) {
                        //跳转重磅详情页
                        jumpHeavyDetail(bean)
                    } else {
                        //跳转单条评论详情页
                        actionBean?.let { it1 -> jumpCommentDetail(it1) }
                    }
                }
            }
        }
    }

    /**
     * 标记消息已读
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun makeReadMessage(bean: NewCommentResponse.BaseCommentBean, block: () -> Unit) {
        if (bean.status == 0) {
            messageModel.getReadMessage(bean.id).observe(this@CommentFragment) {
                if (it.response != null) {
                    bean.status = 1
                    commentAdapter?.notifyDataSetChanged()
                }
                block.invoke()
            }
        } else block.invoke()
    }

    /**
     * 跳转重磅详情
     */
    private fun jumpHeavyDetail(bean: NewCommentResponse.BaseCommentBean) {
        /* 重磅 */
        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
            .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(bean.appComment?.refId?.toInt() ?: 0, bean.appComment?.commentCode))
            .navigation()
    }

    /**
     * 跳转单条评论详情
     */
    private fun jumpCommentDetail(commentEntity: CommentEntity) {
        ARouter.getInstance().build(Router.ActivityScope.oneCommentX)
            .withString(CommonConstant.BundleKey.COMMENT_ID, commentEntity.commentCode)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, commentEntity.refId)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, commentEntity.refType ?: 1)
            .navigation()
    }

    private fun jumpOtherDetail(bean: NewCommentResponse.BaseCommentBean, actionBean: CommentEntity) {
        if (bean.review != null) {
            if (bean.show) {
                if (bean.review?.reviewType == 3) {
                    /* 视频详情 */
                    ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                        .withString(CommonConstant.BundleKey.VIDEO_ID, bean.review?.getId() ?: "")
                        .navigation()
                } else {
                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_ID, bean.review?.getId() ?: "")
                        .withString(CommonConstant.BundleKey.COMMENT_SOURCE_FROM, "评论与赞")
                        .withInt(
                            CommonConstant.BundleKey.COMMENT_REFTYPE, when (bean.review?.reviewType) {
                                1 -> 8 /* 书评 */
                                4 -> 10 /* 动态列表 */
                                5 -> 11 /* 阅读瞬间 */
                                else -> 9 /* 书摘 */
                            }
                        )
                        .navigation()
                }
            }
        } else if (bean.appComment?.refType == CommentRefType.REF_HEAVY.type) {
            /* 重磅 */
            jumpHeavyDetail(bean)
        } else {
            if (actionBean.showStatus == 1) {
                context?.toast(actionBean.hideReason)
            } else {
                if (LinkEnums.ACTIVITY_LINK.name == bean.linkType) {
                    val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
                    val url = if (token.isNotEmpty()) {
                        bean.url + "&token=$token"
                    } else {
                        bean.url
                    }
                    jumpNewAction(
                        linkType = bean.linkType,
                        skipValue = url
                    )
                } else {
                    jumpCommentDetail(actionBean)
                }
            }
        }
    }

    override fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            //有网络
            if (commentAdapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    commentBinding.libMessageIncludeNetFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    commentBinding.libMessageIncludeNetFailed.setFailedType(FailedView.V2_NO_DATA)
                }

            } else {
                commentBinding.libMessageIncludeNetFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            //没有网络
            if (commentAdapter?.itemCount == 0) {
                commentBinding.libMessageIncludeNetFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}