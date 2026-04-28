package com.sisyphe.user.activity.card

import android.annotation.SuppressLint
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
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
import com.sisyphe.gaea.pojo.request.QueryTradeRecordRequest
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.card.adapter.CardDetailAdapter
import com.sisyphe.user.activity.card.dialog.FamilyCardGiveDialog
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.user.activity.card.dialog.CardDetailHintDialog
import com.sisyphe.user.activity.card.dialog.FamilyCardShareDialog
import com.sisyphe.mobile.databinding.LibUserActivityCardDetailBinding
import com.sisyphe.user.event.CardPackagesUpdateEvent
import com.sisyphe.user.event.FamilyCardGiftingEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.cardDetails, name = "储值卡详情")
@AndroidEntryPoint
class CardDetailActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.STORED_VALUE_CARD_ID)
    @JvmField
    var cardId: String = ""

    private var cardEntity: StoredValueCardEntity? = null

    private val userViewModel: UserViewModel by viewModels()

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    private var binding: LibUserActivityCardDetailBinding? = null
    private var mAdapter: CardDetailAdapter? = null
    private var setPasswordDialog: CardDetailEditDialog? = null
    private var lossDialog: CardDetailEditDialog? = null
    private var unLossDialog: CardDetailEditDialog? = null
    private var unBindDialog: CardDetailEditDialog? = null
    private var unLockDialog: CardDetailEditDialog? = null
    private var unbindHintDialog: CardDetailHintDialog? = null


    //编辑信息卡片（亲情卡弹窗）
    private var editorFamilyCardDialog: FamilyCardGiveDialog? = null

    //支付密码卡片（亲情卡弹窗）
    private var passwordFamilyCardDialog: FamilyCardGiveDialog? = null

    private var skeleton: ViewSkeletonScreen? = null

    private var pageIndex = 1
    private var pageSize = 10
    private var isQueryAll = true
    private var recordValueCardId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        binding = LibUserActivityCardDetailBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        initView()
        initSkeleton()
        familyCardEnable()
    }

    override fun onResume() {
        super.onResume()
        recordValueCardId = cardId
        loadData()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is FamilyCardGiftingEvent -> {
                loadData()
            }
        }
    }

    private fun initView() {
        binding?.libUserCardDetailTitle?.apply {
            setTitleContent("详情")
            setStateBarVisible(View.VISIBLE)
            setBgTransparency(0f)
            setClickBlock {
                finish()
            }
        }
        mAdapter = CardDetailAdapter(this@CardDetailActivity, mScreenBlock = { item, queryAll ->
            //筛选切换明细记录
            recordValueCardId = if (item.certificateCode == "") {
                cardId
            } else {
                item.certificateCode ?: ""
            }
            isQueryAll = queryAll
            getCardRecords(true)
        })
        mAdapter?.setBackBlock {
            setBackProcess(it)
        }
        binding?.libUserCardDetailRecycler?.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(this@CardDetailActivity)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.top = 12f.roundPx()
                }
            })
        }
        binding?.libUserCardDetailRefresh?.apply {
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
            CardDetailAdapter.CLICK_LOCK -> {
                /*解除锁定*/
                unLockDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_UN_LOCK, cardId) {
                    unLockDialog?.dismiss()
                    EventBus.getDefault().post(CardPackagesUpdateEvent())
                    getCardDetail()
                }
                unLockDialog?.show(supportFragmentManager, "unLockDialog")
            }

            CardDetailAdapter.CLICK_MODIFY_PASSWORD, CardDetailAdapter.CLICK_FORGET_PASSWORD -> {
                /*设置密码*/
                setPasswordDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_PASSWORD, cardId) {
                    setPasswordDialog?.dismiss()
                    getCardDetail()
                    EventBus.getDefault().post(CardPackagesUpdateEvent())
                }
                setPasswordDialog?.show(supportFragmentManager, "setPasswordDialog")
            }

            CardDetailAdapter.CLICK_LOSS -> {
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

            CardDetailAdapter.CLICK_UN_LOSS -> {
                /*解除挂失*/
                unLossDialog = CardDetailEditDialog(CardDetailEditDialog.ShowType.SHOW_UN_LOSS, cardId) {
                    unLossDialog?.dismiss()
                    getCardDetail()
                    EventBus.getDefault().post(CardPackagesUpdateEvent())
                }
                unLossDialog?.show(supportFragmentManager, "unLossDialog")
            }

            CardDetailAdapter.CLICK_UNBIND -> {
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

            CardDetailAdapter.CLICK_RECORDS -> {
                /*查看记录*/
                ARouter.getInstance()
                    .build(Router.ActivityScope.cardOperationLog)
                    .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, cardId)
                    .navigation()
            }

            CardDetailAdapter.CLICK_FAMILY -> {
                /*赠送亲情卡弹窗*/
                val cardList = mutableListOf<StoredValueCardEntity>()
                cardEntity?.let { cardList.add(it) }
                val count = cardEntity?.availableFamilyQuantity ?: 0
                if (count > 0) {
                    switchFamilyCardGiveDialog(
                        ViewType.WriteCard,
                        cardList,
                    )
                } else {
                    switchFamilyCardGiveDialog(
                        ViewType.SelectCard,
                        cardList,
                    )
                }
            }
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
            sourceType = SourceType.CARD_DETAIL,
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

    private fun setData() {
        if (mAdapter?.storedValueCard?.cardType == "PREPAID_CARD") {
            binding?.libUserCardDetailTitle?.setTitleContent("阅读卡详情")
        } else {
            binding?.libUserCardDetailTitle?.setTitleContent("礼品卡详情")
        }
    }

    private var getCardOk = false

    /**
     * 获取储值卡详情
     */
    /*
    @SuppressLint("NotifyDataSetChanged")
    private fun getCardDetail() {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = cardId
        userViewModel.getValueCardDetailByCertificateCode(params).observe(this) {
            it.response?.let { response ->
                response.data?.let { entity ->
                    cardEntity = entity
                    mAdapter?.storedValueCard = entity
                    mAdapter?.notifyDataSetChanged()
                }
                setData()
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            getCardOk = true

            hideSkeleton()
        }
    }
     */

    /**
     * 亲情卡开关
     */
    private fun familyCardEnable() {
        moneyCardViewModel.isFamilyCardEnable().observe(this) {
            // 设置亲情卡开关
            val isFamilyCardEnable = it.response?.data ?: false

            mAdapter?.setFamilyCardEnable(isFamilyCardEnable)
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
                    //筛选数据
                    val screenValueCards = mutableListOf<StoredValueCardEntity>()
                    val subValueCards = entity.subValueCardDetailDTOList
                    screenValueCards.add(StoredValueCardEntity(isCheck = true, isAll = true))
                    screenValueCards.add(entity)
                    screenValueCards.addAll(subValueCards)
                    mAdapter?.setScreenValueCard(screenValueCards)

                    mAdapter?.storedValueCard = entity
                    mAdapter?.notifyDataSetChanged()
                }
                setData()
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
                    binding?.libUserCardDetailRefresh?.setEnableLoadMore(false)
                } else {
                    mAdapter?.isNoMore = false
                    binding?.libUserCardDetailRefresh?.setEnableLoadMore(true)
                }
                if (getCardOk) {
                    mAdapter?.notifyDataSetChanged()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            binding?.libUserCardDetailRefresh?.finishLoadMore()
        }
    }
}