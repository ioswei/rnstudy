package com.sisyphe.user.activity.card

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MoneyCardViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.request.FamilyCardRecordRequest
import com.sisyphe.gaea.pojo.response.QueryFamilyCardRecordListResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.adapter.FamilyCardRecordAdapter
import com.sisyphe.user.activity.card.dialog.FamilyCardGiveDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardShareDialog
import com.sisyphe.mobile.databinding.LibUserActivityFamilyCardRecordBinding
import com.sisyphe.user.event.FamilyCardGiftingEvent
import com.sisyphe.user.event.FamilyCardSelectUpdateEvent
import com.totoro.Totoro
import com.totoro.config.doCopy
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.familyCardRecord, name = "亲情卡赠送记录")
@AndroidEntryPoint
class FamilyCardRecordActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityFamilyCardRecordBinding

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    private val mAdapter by lazy {
        FamilyCardRecordAdapter(this, block = { type, recordBean, countDownTimer ->
            when (type) {
                0 -> {
                    //删除
                    showNormalDialog(
                        titleStr = "提示",
                        contentStr = "删除后无法恢复，确认删除吗？",
                        cancelStr = "取消",
                        confirmStr = "确认",
                        mFragmentManager = supportFragmentManager
                    ) { isConfirm ->
                        if (isConfirm) {
                            requestDelFamilyCardRecord(recordBean.inviteId)
                        }
                    }
                }

                1 -> {
                    //取消赠送
                    showNormalDialog(
                        titleStr = "取消赠送",
                        contentStr = "取消赠送后，该用户将无法领取您送出的亲情卡，确认取消吗？",
                        cancelStr = "取消",
                        confirmStr = "确认",
                        mFragmentManager = supportFragmentManager
                    ) { isConfirm ->
                        if (isConfirm) {
                            requestCancelFamilyCard(recordBean.inviteId)
                        }
                    }
                }

                2 -> {
                    // 再次分享，再次分享页
                    Totoro.openLink<LinkShareTracker>(context = this) {
                        doCopy {
                            copyClipboard(recordBean.url)
                        }

                        setLinkShareEntityWrapper(
                            wechatWrapper = {
                                WechatWebPageShareEntityImpl(
                                    webPageUrl = recordBean.url,
                                    //{用户昵称（用户脱敏实名）}赠送了你一张西西弗亲情卡
                                    webPageTitle = "${recordBean.nickName}(${recordBean.name})赠送了你一张西西弗亲情卡",
                                    webPageDescription = "快来领取吧！~",
                                    webPageThumbRes = R.drawable.lib_user_family_share_icon,
                                )
                            }
                        )
                        setShareTitle("将亲情卡赠送链接分享给亲友")
                    }
                }

                3 -> {
                    //重新赠送
                    getCardDetail(recordBean)
                }
            }
        })
    }

    @Autowired(name = CommonConstant.BundleKey.CODE)
    @JvmField
    var certificateCode: String = ""


    //编辑信息卡片（亲情卡弹窗）
    private var editorFamilyCardDialog: FamilyCardGiveDialog? = null

    //支付密码卡片（亲情卡弹窗）
    private var passwordFamilyCardDialog: FamilyCardGiveDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        binding = LibUserActivityFamilyCardRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }


        initView()
    }

    override fun onResume() {
        super.onResume()
        //请求数据
        requestRefresh()
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        mAdapter.cancelAllTimers()
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is FamilyCardGiftingEvent -> {
                requestRefresh()
            }
        }
    }

    private fun initView() {
        binding.libUserActivityFamilyCardRecordTitleBar.apply {
            setTitleContent("赠送记录")
            setStateBarVisible(View.VISIBLE)
            setBgTransparency(0f)
            setClickBlock {
                when (it) {
                    0 -> {
                        onBackPressed()
                    }
                }
            }
        }
        initFailed()
        onFailed(FailedView.FAILED_NORMAL)

        binding.libUserActivityFamilyCardRecordRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }

    }

    /**
     * 切换请情况弹窗
     */
    private fun switchFamilyCardGiveDialog(
        viewType: ViewType,
        selectList: MutableList<StoredValueCardEntity>,
        transparentValue: TransparentData? = null
    ) {
        if (viewType == ViewType.WriteCard && editorFamilyCardDialog?.isAdded == true) {
            return
        }
        val giveDialog = FamilyCardGiveDialog(
            block = { childViewType, cardBean, transparentData ->
                val selectCardBeanList = mutableListOf<StoredValueCardEntity>()
                cardBean?.let { bean -> selectCardBeanList.add(bean) }

                when (childViewType) {
                    ViewType.VerifyPayPassword -> {
                        //切换到验证支付密码
                        switchFamilyCardGiveDialog(childViewType, selectCardBeanList, transparentData)
                    }

                    ViewType.SHARE -> {
                        // 去分享
                        transparentData?.let { data ->
                            FamilyCardShareDialog(data, block = { isCloseAll, dialog ->
                                if (isCloseAll) {
                                    editorFamilyCardDialog?.dismiss()
                                    passwordFamilyCardDialog?.dismiss()
                                    dialog.dismiss()
                                }
                            }).show(supportFragmentManager, "FamilyCardShareDialog")
                        }

                        Handler().postDelayed({
                            editorFamilyCardDialog?.dismiss()
                            passwordFamilyCardDialog?.dismiss()
                        }, 1200)
                    }

                    else -> {}
                }
            },
            viewType = viewType,
            sourceType = SourceType.CARD_RECORD,
            allCardList = selectList,
            transparentValue = transparentValue
        )
        giveDialog.show(supportFragmentManager, viewType.type)
        //处理弹窗关闭按钮
        giveDialog.setCloseBlock { currentViewType, isCloseAll ->
            if ((currentViewType == ViewType.WriteCard
                        || currentViewType == ViewType.VerifyPayPassword
                        ) && isCloseAll
            ) {
                editorFamilyCardDialog?.dismiss()
                passwordFamilyCardDialog?.dismiss()
            }
        }
        //保存弹窗对象，方便返回按钮处理
        when (viewType) {
            ViewType.WriteCard -> {
                editorFamilyCardDialog = giveDialog
            }

            ViewType.VerifyPayPassword -> {
                passwordFamilyCardDialog = giveDialog
            }

            else -> {}
        }
    }


    /**
     * 复制到剪切板
     */
    @SuppressLint("UseGetLayoutInflater")
    private fun copyClipboard(codeNumber: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText(
            "Label", codeNumber
        )
        //复制到剪切板成功提示
        cm.setPrimaryClip(mClipData)
        toast("链接已复制")
    }


    /**
     * 获取请求卡赠送记录列表
     */
    private fun requestRecordList() {
        moneyCardViewModel.queryFamilyCardRecordList(certificateCode).observe(this) {
            // 处理赠送记录数据
            val list = it.response?.data
            if (it.response != null) {
                if ((list?.size ?: 0) > 0) {
                    list?.let { beans -> mAdapter.setData(beans) }
                    onFailed(FailedView.FAILED_NORMAL)
                } else {
                    onFailed(FailedView.V2_NO_DATA)
                }
            } else if (it.errorResponse != null) {
                onFailed(FailedView.V2_NET_FAIL)
            }

        }
    }

    /**
     * 取消赠送
     */
    private fun requestCancelFamilyCard(inviteId: String) {
        moneyCardViewModel.cancelFamilyCardRecordList(FamilyCardRecordRequest(inviteId)).observe(this) {
            if (it.response != null) {
                EventBus.getDefault().post(FamilyCardSelectUpdateEvent())
                requestRefresh()
            } else if (it.errorResponse != null) {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * 刪除赠送记录
     */
    private fun requestDelFamilyCardRecord(inviteId: String) {
        moneyCardViewModel.delFamilyCardRecordList(FamilyCardRecordRequest(inviteId)).observe(this) {
            if (it.response != null) {
                requestRefresh()
            } else if (it.errorResponse != null) {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * 获取储值卡详情
     */
    private fun getCardDetail(recordBean: QueryFamilyCardRecordListResponse.RecordBean) {
        moneyCardViewModel.queryCardDetail(certificateCode).observe(this) {
            it.response?.let { response ->
                response.data?.let { entity ->
                    val cardList = mutableListOf<StoredValueCardEntity>()
                    cardList.add(entity)
                    val transparentValue = TransparentData(
                        phoneAreaCode = recordBean.phoneAreaCode,
                        phone = recordBean.phone,
                        dailyLimitAmount = "${recordBean.dailyLimitAmount.toInt()}",
                        isEchoShow = true
                    )
                    switchFamilyCardGiveDialog(
                        viewType = ViewType.WriteCard,
                        selectList = cardList,
                        transparentValue = transparentValue
                    )
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
        }
    }


    /**
     * 刷新数据请求
     */
    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {
            // 请求记录列表
            requestRecordList()
        }
    }

    private fun initFailed() {
        binding.libUserActivityFamilyCardRecordFail.setRefreshShow(true)
        binding.libUserActivityFamilyCardRecordFail.setViewBackGround(Color.parseColor("#FFFFFF"))
        val drawable =
            ResourcesCompat.getDrawable(resources, R.drawable.lib_user_fragment_card_packages_card_fail_ico, null)
        binding.libUserActivityFamilyCardRecordFail.setFailedDataIco(drawable)
        binding.libUserActivityFamilyCardRecordFail.setFailedDataTips("这张卡还没有赠送记录")
        binding.libUserActivityFamilyCardRecordFail.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            binding.libUserActivityFamilyCardRecordFail.setFailedType(FailedView.FAILED_NET)
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            when (failType) {
                FailedView.V2_NET_FAIL -> {
                    //没有网络
                    binding.libUserActivityFamilyCardRecordFail.setFailedType(FailedView.V2_NET_FAIL)
                }

                FailedView.FAILED_NORMAL -> {
                    binding.libUserActivityFamilyCardRecordFail.setFailedType(FailedView.FAILED_NORMAL)
                }

                else -> {
                    binding.libUserActivityFamilyCardRecordFail.setFailedType(
                        FailedView.V2_NO_DATA
                    )
                }
            }
        }
    }
}