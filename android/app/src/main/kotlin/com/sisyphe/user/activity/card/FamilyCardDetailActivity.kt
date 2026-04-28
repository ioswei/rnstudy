package com.sisyphe.user.activity.card

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.MoneyCardViewModel
import com.gaea.viewModel.UserViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.request.FamilyCardLimitRequest
import com.sisyphe.gaea.pojo.request.FamilyCardLogoffCheckRequest
import com.sisyphe.gaea.pojo.request.FamilyCardLogoffRequest
import com.sisyphe.gaea.pojo.request.QueryTradeRecordRequest
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.card.adapter.FamilyCardDetailAdapter
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.user.activity.card.dialog.CardDetailHintDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardLogoffCardDialog
import com.sisyphe.user.activity.card.dialog.showFamilyCardLogoffNotifyDialog
import com.sisyphe.user.activity.card.dialog.showFamilyCardTodayLimitDialog
import com.sisyphe.mobile.databinding.LibUserActivityFamilyCardDetailBinding
import com.sisyphe.user.event.CardPackagesUpdateEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.familyCardDetails, name = "储值卡详情")
@AndroidEntryPoint
class FamilyCardDetailActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.STORED_VALUE_CARD_ID)
    @JvmField
    var cardId: String = ""

    private var cardEntity: StoredValueCardEntity? = null

    private val userViewModel: UserViewModel by viewModels()

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    private var binding: LibUserActivityFamilyCardDetailBinding? = null
    private var mAdapter: FamilyCardDetailAdapter? = null


    private var setPasswordDialog: CardDetailEditDialog? = null
    private var lossDialog: CardDetailEditDialog? = null
    private var unLossDialog: CardDetailEditDialog? = null
    private var unBindDialog: CardDetailEditDialog? = null
    private var unbindHintDialog: CardDetailHintDialog? = null

    private var logoffCardDialog: FamilyCardLogoffCardDialog? = null


    private var skeleton: ViewSkeletonScreen? = null

    private var pageIndex = 1
    private var pageSize = 10
    private var isQueryAll = true
    private var recordValueCardId = ""

    private var getCardOk = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        binding = LibUserActivityFamilyCardDetailBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        ARouter.getInstance().inject(this)

        initView()
        initSkeleton()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        recordValueCardId = cardId
        loadData()
    }

    private fun initView() {
        binding?.libUserActivityFamilyCardDetailTitle?.apply {
            setTitleContent("亲情卡详情")
            setStateBarVisible(View.VISIBLE)
            setBgTransparency(0f)
            setClickBlock {
                finish()
            }
        }
        mAdapter = FamilyCardDetailAdapter(this@FamilyCardDetailActivity)
        mAdapter?.setBackBlock {
            setBackProcess(it)
        }
        binding?.libUserActivityFamilyCardDetailRecycler?.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(this@FamilyCardDetailActivity)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.top = 12f.roundPx()
                }
            })
        }
        binding?.libUserActivityFamilyCardDetailRefresh?.apply {
            setEnableRefresh(false)
            setOnLoadMoreListener {
                getCardRecords()
            }
        }
    }

    /**
     * 处理卡片设置回调
     */
    private fun setBackProcess(clickType: Int) {
        when (clickType) {
            FamilyCardDetailAdapter.CLICK_MODIFY_PASSWORD, FamilyCardDetailAdapter.CLICK_FORGET_PASSWORD -> {
                /*设置密码*/
                setPasswordDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_PASSWORD, cardId) {
                    setPasswordDialog?.dismiss()
                    getCardDetail()
                    EventBus.getDefault().post(CardPackagesUpdateEvent())
                }
                setPasswordDialog?.show(supportFragmentManager, "setPasswordDialog")
            }

            FamilyCardDetailAdapter.CLICK_RECORDS -> {
                /*查看记录(主卡视角)*/
                ARouter.getInstance()
                    .build(Router.ActivityScope.familyCardOperationLog)
                    .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardId)
                    .navigation()
            }

            FamilyCardDetailAdapter.CLICK_SUB_RECORDS -> {
                /*查看记录(副卡视角)*/
                ARouter.getInstance()
                    .build(Router.ActivityScope.cardOperationLog)
                    .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardId)
                    .navigation()
            }

            FamilyCardDetailAdapter.CLICK_LOSS -> {
                /*挂失*/
                if (cardEntity?.certificateType == "ELECTRONIC_CARD") {
                    /*电子卡*/
                    toast("该卡为电子卡，不支持挂失")
                } else {
                    lossDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_LOSS, cardId) {
                        lossDialog?.dismiss()
                        getCardDetail()
                        EventBus.getDefault().post(CardPackagesUpdateEvent())
                    }
                    lossDialog?.show(supportFragmentManager, "lossDialog")
                }
            }

            FamilyCardDetailAdapter.CLICK_UN_LOSS -> {
                /*解除挂失*/
                unLossDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_UN_LOSS, cardId) {
                    unLossDialog?.dismiss()
                    getCardDetail()
                    EventBus.getDefault().post(CardPackagesUpdateEvent())
                }
                unLossDialog?.show(supportFragmentManager, "unLossDialog")
            }

            FamilyCardDetailAdapter.CLICK_UNBIND -> {
                /*解除绑定*/
                if (cardEntity?.certificateType == "ELECTRONIC_CARD") {
                    /*电子卡*/
                    toast("该卡为电子卡，不支持解绑")
                } else {
                    when (cardEntity?.cardType) {
                        "PREPAID_CARD" -> {
                            /*阅读课*/
                            unbindHintDialog = CardDetailHintDialog { type ->
                                if (type > 0) {
                                    unbindHintDialog?.dismiss()
                                    unBindDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_UNBIND, cardId) {
                                        unBindDialog?.dismiss()
                                        EventBus.getDefault().post(CardPackagesUpdateEvent())
                                        finish()
                                    }
                                    unBindDialog?.show(supportFragmentManager, "unBindDialog")
                                }
                            }
                            unbindHintDialog?.show(supportFragmentManager, "unbindHintDialog")
                        }

                        else -> {
                            /*礼品卡*/
                            unBindDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_UNBIND, cardId) {
                                unBindDialog?.dismiss()
                                EventBus.getDefault().post(CardPackagesUpdateEvent())
                                finish()
                            }
                            unBindDialog?.show(supportFragmentManager, "unBindDialog")
                        }
                    }
                }
            }

            FamilyCardDetailAdapter.CLICK_LIMIT -> {
                /*每日限额*/
                showFamilyCardTodayLimitDialog(supportFragmentManager, block = { limitValue, isCheck ->
                    val checkStatus = if (isCheck) {
                        "false"
                    } else {
                        "true"
                    }
                    requestFamilyCardLimit(limitValue = limitValue, checkStatus = checkStatus)
                })
            }

            FamilyCardDetailAdapter.CLICK_LOGOFF -> {
                /*注销*/
                requestFamilyCardLogoffCheck(certificateCode = cardEntity?.primaryCertificateCode ?: "", block = {
                    normalFamilyCardLogoff()
                })
            }

        }
    }

    /**
     * 亲情卡正常注销
     */
    private fun normalFamilyCardLogoff() {
        showFamilyCardLogoffNotifyDialog(supportFragmentManager, block = {
            /*身份验证，设置密码*/
            logoffCardDialog = FamilyCardLogoffCardDialog(block = { phoneCode, phoneNum, verificationCode ->
                //请求注销亲情卡
                requestFamilyCardLogoff(
                    certificateCode = cardId,
                    phoneAreaCode = phoneCode,
                    phone = phoneNum,
                    verificationCode = verificationCode
                )

            })
            logoffCardDialog?.open(supportFragmentManager)
        })
    }


    private fun initSkeleton() {
        skeleton = binding?.libUserActivityCardDetailSkeleton?.let {
            SkeletonUtil.show(it, com.sisyphe.framework.R.layout.lib_skeleton_include_user_activity_card_details)
        }
    }

    private fun hideSkeleton() {
        if (skeleton != null) {
            skeleton?.hide()
            skeleton = null
            binding?.libUserActivityCardDetailSkeleton?.visibility = View.GONE
        }
    }

    private fun loadData() {
        getCardDetail()
        getCardRecords(true)
    }

    /**
     * 亲情卡注销
     */
    private fun requestFamilyCardLogoff(certificateCode: String, phoneAreaCode: String, phone: String, verificationCode: String) {
        moneyCardViewModel.familyCardLogoff(
            FamilyCardLogoffRequest(
                certificateCode = certificateCode,
                phoneAreaCode = phoneAreaCode,
                phone = phone,
                verificationCode = verificationCode
            )
        ).observeForever {
            if (it.response != null) {
                toast("亲情卡已注销")
                logoffCardDialog?.dismiss()
                finish()
            } else if (it.errorResponse != null) {
                if (it.errorResponse?.errorMessage == null || it.errorResponse?.errorMessage == "") {
                    toast("365 天内只能注销 3 次亲情卡，您的注销次数已用完")
                } else {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        }
    }

    /**
     * 亲情卡注销
     */
    private fun requestFamilyCardLogoffCheck(certificateCode: String, block: () -> Unit) {
        moneyCardViewModel.familyCardLogoffCheck(
            FamilyCardLogoffCheckRequest(
                certificateCode = certificateCode
            )
        ).observeForever {
            if (it.response != null) {
                block.invoke()
            } else if (it.errorResponse != null) {
                if (it.errorResponse?.errorMessage == null || it.errorResponse?.errorMessage == "") {
                    toast("365 天内只能注销 3 次亲情卡，您的注销次数已用完")
                } else {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        }
    }

    /**
     * 获取储值卡详情
     */
    private fun requestFamilyCardLimit(limitValue: String, checkStatus: String) {
        moneyCardViewModel.familyCardLimit(FamilyCardLimitRequest(certificateCode = cardId, cleanLimit = checkStatus, subAccountLimit = limitValue.toDouble())).observe(this) {
            getCardDetail()
        }
    }


    /**
     * 获取储值卡详情
     */
    private fun getCardDetail() {
        moneyCardViewModel.queryCardDetail(cardId).observe(this) {
            it.response?.let { response ->
                response.data?.let { entity ->
                    cardEntity = entity

                    mAdapter?.storedValueCard = entity
                    mAdapter?.notifyDataSetChanged()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            getCardOk = true

            hideSkeleton()
        }
    }

    /**
     * 获取交易记录
     */
    @SuppressLint("NotifyDataSetChanged")
    private fun getCardRecords(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        userViewModel.queryTradeRecordPageable(
            QueryTradeRecordRequest(
                certificateCode = recordValueCardId,
                isQueryAll = isQueryAll,
                pageNum = pageIndex,
                pageSize = pageSize
            )
        ).observe(this) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter?.storedValueCardRecords?.apply {
                        clear()
                        response.data?.records?.let { it1 -> addAll(it1) }
                    }
                } else {
                    mAdapter?.storedValueCardRecords?.apply {
                        response.data?.records?.let { it1 -> addAll(it1) }
                    }
                }
                if ((response.data?.pages ?: 1) <= pageIndex) {
                    mAdapter?.isNoMore = true
                    binding?.libUserActivityFamilyCardDetailRefresh?.setEnableLoadMore(false)
                } else {
                    mAdapter?.isNoMore = false
                    binding?.libUserActivityFamilyCardDetailRefresh?.setEnableLoadMore(true)
                }
                if (getCardOk) {
                    mAdapter?.notifyDataSetChanged()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            binding?.libUserActivityFamilyCardDetailRefresh?.finishLoadMore()
        }
    }
}