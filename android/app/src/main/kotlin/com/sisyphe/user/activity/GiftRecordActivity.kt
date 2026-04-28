package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.UserViewModel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.GiftCancelRequest
import com.sisyphe.gaea.pojo.request.GiftRecordRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.GiftRecordAdapter
import com.sisyphe.mobile.databinding.LibUserActivityGiftRecordBinding
import com.totoro.Totoro
import com.totoro.config.doCopy
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl
import dagger.hilt.android.AndroidEntryPoint

/**
 * 赠送记录（Kotlin版本）
 */
@Route(path = Router.ActivityScope.giftRecord, name = "我的赠送记录")
@AndroidEntryPoint
class GiftRecordActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityGiftRecordBinding

    private val userViewModel: UserViewModel by viewModels()

    private val giftRecordRequest by lazy { GiftRecordRequest() }
    private val mAdapter by lazy {
        GiftRecordAdapter { type, bean ->
            when (type) {
                0 -> {
                    // 再次分享
                    Totoro.openLink<LinkShareTracker>(context = this) {
                        doCopy {
                            copyClipboard(content = bean.shareLink)
                        }

                        setLinkShareEntityWrapper(
                            wechatWrapper = {
                                WechatWebPageShareEntityImpl(
                                    webPageUrl = bean.shareLink,
                                    //{用户昵称}赠送了你西西弗优惠券
                                    webPageTitle = "${bean.sendUserName}赠送了你西西弗优惠券",
                                    webPageDescription = "快来领取吧！~",
                                    webPageThumbRes = R.drawable.lib_user_gift_share_icon,
                                )
                            }
                        )
                        setShareTitle("将优惠券赠送链接发送给好友")
                    }
                }

                1 -> {
                    // 取消分享
                    showNormalDialog(
                        contentStr = "是否取消本次赠送？", confirmStr = "确认取消", cancelStr = "不取消",
                        mFragmentManager = supportFragmentManager
                    ) {
                        if (it) {
                            //确认取消
                            requestCancelGift(bean.donateId)
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityGiftRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        binding.libUserActivityGiftRecordTitle.apply {
            setTitleContent(contentStr = "我的赠送记录", fontSize = 18f)
            setClickBlock {
                finish()
            }
        }

        requestRefresh()
        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)

        binding.libUserActivityGiftRecordRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
        binding.libUserActivityGiftRecordRefresh.setOnRefreshLoadMoreListener(object : OnRefreshLoadMoreListener {
            override fun onRefresh(refreshLayout: RefreshLayout) {
                requestRefresh()
            }

            override fun onLoadMore(refreshLayout: RefreshLayout) {
                giftRecordRequest.pageNum += 1
                requestRecord(giftRecordRequest)
            }
        })
    }

    /**
     * 复制到剪切板
     */
    @SuppressLint("UseGetLayoutInflater")
    private fun copyClipboard(content: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText(
            "Label", content
        )
        //复制到剪切板成功提示
        cm.setPrimaryClip(mClipData)
        toast("链接已复制")
    }

    /**
     * 请求取消转载
     */
    private fun requestCancelGift(id: String) {
        userViewModel.cancelGift(GiftCancelRequest(donateId = id)).observe(this) {
            val message = if (it.response != null) {
                "取消成功"
            } else if (it.errorResponse == null) {
                it.errorResponse?.errorMessage
            } else {
                "取消失败"
            }
            toast(message)
            requestRefresh()
        }

    }

    /**
     * 请求记录列表数据
     */
    private fun requestRecord(request: GiftRecordRequest) {
        userViewModel.giftRecord(request).observe(this) {
            binding.libUserActivityGiftRecordRefresh.finishRefresh()
            binding.libUserActivityGiftRecordRefresh.finishLoadMore()
            if (it.response != null) {
                if ((it.response?.data?.records?.size ?: 0) > 0) {
                    val data = it.response?.data
                    if (data?.hasNextPage != true) {
                        binding.libUserActivityGiftRecordRefresh.setNoMoreData(true)
                    }
                    if (data?.current == 1) {
                        mAdapter.refresh(recordBeans = data.records, supportFragmentManager = supportFragmentManager)
                    } else {
                        mAdapter.add(recordBeans = data?.records ?: mutableListOf())
                    }
                } else if (mAdapter.itemCount == 0 && (it.response?.data?.records?.size ?: 0) == 0) {
                    onFailed(FailedView.V2_NO_DATA)
                }
            } else if (it.errorResponse != null) {
                toast(it.errorResponse?.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }

//            mAdapter.refresh(recordBeans = mockData(), supportFragmentManager = supportFragmentManager)
        }
    }

//    private fun mockData(): MutableList<GiftRecord> {
//        val giftRecords = mutableListOf<GiftRecord>()
//        val giftRecord1 = GiftRecord(
//            donateStatus = "",
//            receiveTime = "2024-01-07 15：12：07",
//            receiveUserName = "张三",
//            sendTime = "2024-01-02 15：22：30",
//            memberCouponInfoDTO = GiftRecordCoupon(visibleName = "西西弗APP全场满80减8")
//        )
//        val giftRecord2 = GiftRecord(
//            donateStatus = "DONATE_CANCEL",
//            receiveTime = "",
//            receiveUserName = "",
//            sendTime = "2023-01-07 10：10：10",
//            memberCouponInfoDTO = GiftRecordCoupon(visibleName = "西西弗APP全场满80送20")
//        )
//        val giftRecord3 = GiftRecord(
//            donateStatus = "DONATE_RECEIVE",
//            receiveTime = "",
//            receiveUserName = "",
//            sendTime = "2024-10-01 09：50：00",
//            memberCouponInfoDTO = GiftRecordCoupon(visibleName = "西西弗APP领券送好礼")
//        )
//        giftRecords.add(giftRecord1)
//        giftRecords.add(giftRecord2)
//        giftRecords.add(giftRecord3)
//        return giftRecords
//    }

    private fun initFailed() {
//        val drawable =
//            ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_integral, null)
//        binding.libUserActivityGiftRecordFail.setFailedDataIco(drawable)
        binding.libUserActivityGiftRecordFail.setRefreshShow(true)
        binding.libUserActivityGiftRecordFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libUserActivityGiftRecordRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            //没有网络
            binding.libUserActivityGiftRecordRefresh.finishRefresh()
            onFailed(FailedView.FAILED_NORMAL)
            toast("网络不可用，请稍后再试")
        } else {//有网
            requestRecord(giftRecordRequest.apply { pageNum = 1 })
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libUserActivityGiftRecordFail.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mAdapter.itemCount == 0) {
                binding.libUserActivityGiftRecordFail.setFailedType(failType)
            } else {
                binding.libUserActivityGiftRecordFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}