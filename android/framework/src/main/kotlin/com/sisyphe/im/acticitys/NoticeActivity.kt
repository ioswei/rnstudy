package com.sisyphe.im.acticitys

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MessageViewModel
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.R

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageActivityNoticeLayoutBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode

import com.sisyphe.framework.utils.showCenterToast
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.gaea.pojo.request.NoticeMessageRequest
import com.sisyphe.gaea.pojo.response.NoticeMessageResponse
import com.sisyphe.im.adapter.NoticeAdapter

import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/12/28
 */
@Route(path = Router.ActivityScope.noticeActivity, name = "官方消息")
@AndroidEntryPoint
class NoticeActivity : AppCompatActivity() {

    companion object {
        const val NOTICE = 1
        const val ORDER = 2
        const val OFFICIAL = 3
    }

    private lateinit var noticeBinding: LibMessageActivityNoticeLayoutBinding

    @Inject
    lateinit var noticeAdapter: NoticeAdapter

    private var pageNum = 1

    private var tagList = arrayListOf<Int>()

    private val messageViewModel: MessageViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STYLE)
    @JvmField
    var pageType: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        noticeBinding = LibMessageActivityNoticeLayoutBinding.inflate(layoutInflater)
        setContentView(noticeBinding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        bindView()
        initFailView()
        getTagList()

        noticeBinding.libMessageIncludeHeadLayout.libMessageIncludeTitle.text = title
        noticeBinding.libMessageIncludeHeadLayout.libMessageIncludeBackBtn.setRepeatClickListener {
            onBackPressed()
        }

        noticeBinding.libMessageIncludeHeadLayout.root.layoutParams =
            (noticeBinding.libMessageIncludeHeadLayout.root.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        refreshData()
    }

    override fun onResume() {
        super.onResume()
        noticeAdapter.notifyDataSetChanged()
    }

    private fun bindView() {
        noticeBinding.libMessageIncludeHeadLayout.libMessageIncludeRightTv.visibility = View.GONE
        noticeBinding.libMessageIncludeHeadLayout.libMessageIncludeTitle.apply {
            paint.isFakeBoldText = false
        }

        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.apply {
            setOnRefreshListener {
                refreshData()
            }
            setOnLoadMoreListener {
                pageNum++
                requestNoticeMessage()
            }
        }

        with(noticeBinding.libMessageIncludeContentLayout.libMessageIncludeListView) {
            layoutManager = LinearLayoutManager(this@NoticeActivity)
            adapter = noticeAdapter.apply {
                setOnItemClickListener { _, noticeBean ->
                    requestReadMsg(noticeBean)
                }

                setOnItemDeleteListener { _, noticeBean ->
                    requestDeleteMsg(noticeBean)
                }
            }
            addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(this@NoticeActivity))
        }
    }

    private fun refreshData() {
        pageNum = 1
        requestNoticeMessage()
    }

    private fun getTagList() {
        when (pageType) {
            NOTICE -> {
                title = "通知"
                tagList = arrayListOf(2, 7)
            }

            ORDER -> {
                title = "订单消息"
                tagList = arrayListOf(5)
            }

            OFFICIAL -> {
                title = "官方消息"
                tagList = arrayListOf(1)
            }
        }
    }

    private fun requestNoticeMessage() {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.finishRefresh()
            noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.finishLoadMore()
        } else {
            val request = NoticeMessageRequest(pageNum = pageNum, tagList = tagList)
            messageViewModel.getNoticeMessage(request).observe(this) {
                if (it.response != null) {
                    val arrayList = it?.response?.data?.records
                    if (true == arrayList?.isNotEmpty()) {
                        if (pageNum == 1) {
                            noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.finishRefresh()
                            noticeAdapter.setData(arrayList)
                        } else {
                            noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.finishLoadMore()
                            noticeAdapter.addData(arrayList)
                        }
                    }

                    if (true == it.response?.data?.hasNextPage) {
                        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.setEnableLoadMore(true)
                    } else {
                        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.setEnableLoadMore(false)
                    }
                    onFailed(FailedView.FAILED_DEFAULT)
                } else {
                    onFailed(FailedView.V2_FAILED_FAIL)
                    noticeBinding.libMessageIncludeContentLayout.libMessageIncludeSmartRefresh.apply {
                        finishLoadMore()
                        finishRefresh()
                    }
                }
            }
        }

    }

    private fun requestReadMsg(bean: NoticeMessageResponse.NoticeBean) {
        jumpNewAction(linkType = bean.linkType, skipValue = bean.url, skipName = bean.title, sourceName = "站内信页")

        messageViewModel.getReadMessage(bean.id)
    }

    private fun requestDeleteMsg(bean: NoticeMessageResponse.NoticeBean) {
        messageViewModel.deleteMessage(bean.id).observe(this) {
            if (it.response != null) {
                showCenterToast(this, getString(R.string.lib_message_delete_success))
                noticeAdapter.deleteItem(bean)
                if (noticeAdapter.itemCount < 1) {
                    refreshData()
                }
            }
        }
    }

    private fun initFailView() {
        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setFailedDataTips("暂无内容，先看看别的吧")
        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setRefreshShow(true)
        noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                refreshData()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (noticeAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setFailedType(FailedView.V2_NO_DATA)
                }

            } else {
                noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            noticeBinding.libMessageIncludeContentLayout.libMessageIncludeNetFailed.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        }
    }

    override fun onBackPressed() {
        if (!noticeAdapter.checkMessageStatus()) {
            messageViewModel.getAllReadMessage(AllMessageCountRequest(tagList)).observe(this) {
                if (it.response != null) {
                    noticeAdapter.changeRedStatus()
                }
                super.onBackPressed()
            }
        } else {
            super.onBackPressed()
        }
    }
}