package com.sisyphe.gauge.selector

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.click
import com.sisyphe.framework.databinding.LibFrameworkGaugeBinding
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.framework.view.showActivityInsufficient
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods.GiftInfo
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods.GiftInfo.GiftProductEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.SkuActivityTypeEnum
import com.sisyphe.gaea.pojo.request.GaugeSelectorRequest
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 新版规格选择器
 */
class GaugeSelectorDialog : BaseDialogFragment() {
    private lateinit var mBinding: LibFrameworkGaugeBinding
    private var onAddShoppingCartListener: OnAddShoppingCartListenerCallback? = null
    private var onSwitchPropertiesListener: OnSwitchPropertiesListener? = null
    private var usageChannel: String? = null
    private var skuCode: String? = null
    private var spuCode: String? = null
    private var onCancelListener: OnCancelListener? = null
    private val gaugeSelectorViewModel: GaugeSelectorNewViewModel by viewModels()
    private val marketViewModel: MarketViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        mBinding = LibFrameworkGaugeBinding.inflate(layoutInflater, container, false)
        mBinding.libFrameworkGaugeParents.setOnClickListener {
            dismiss()
        }
        mBinding.libFrameworkGaugeCompose.setContent {
            gaugeSelectorViewModel.setModel(marketViewModel, shoppingCartViewModel)
            GaugeGestureCompose(
                addShoppingCartListener = { isAddSuccess, count ->
                    onAddShoppingCartListener?.onAddShoppingCartListener(isAddSuccess, count)
                },
                onSwitchPropertiesListener = { skuEntity, count, productGroupEntity ->
                    onSwitchPropertiesListener?.setOnSwitchPropertiesListener(
                        skuEntity, count, productGroupEntity
                    )
                },
                isCloseModalProgress = { isCanShowBottomSheet: Boolean ->
                    if (isCanShowBottomSheet) {
                        closeModalProgress()
                    } else {
                        openModalProgress()
                    }
                }
            ) {
                if (!it) {
                    dismiss()
                }
            }
        }
        return mBinding.root
    }

    /**
     * 滑动手势
     */
    @Composable
    fun GaugeGestureCompose(
        gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel(),
        addShoppingCartListener: (Boolean, Int) -> Unit,
        onSwitchPropertiesListener: (SkuEntity, Int, ProductGroupResponse.ProductGroupEntity?) -> Unit,
        isCloseModalProgress: (Boolean) -> Unit,
        onVisible: (Boolean) -> Unit
    ) {

        gaugeSelectorViewModel.gaugeSelectorTag.observeAsState()
        gaugeSelectorViewModel.cartExecuteCommandTag.observeAsState()

        val isLoadSuccess = remember {
            gaugeSelectorViewModel.isCanShowBottomSheet
        }

        val needAddCardCommand = remember {
            gaugeSelectorViewModel.needAddCardCommand
        }

        val addCardResponse = remember {
            gaugeSelectorViewModel.addCardResponse
        }

        val isChangeGauge = remember {
            gaugeSelectorViewModel.isChangeGauge
        }

        val isCloseGauge = remember {
            gaugeSelectorViewModel.isCloseGauge
        }

        val isShowUnderActivity = remember {
            gaugeSelectorViewModel.isShowUnderActivity
        }


        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.fillMaxSize()) {

            AnimatedVisibility(
                visible = isLoadSuccess.value,
                enter = slideInVertically { fullHeight -> fullHeight },
            ) {
                GaugeSelectorContent()
            }
        }


        //请求规格选择器数据
        LaunchedEffect(Unit) {
            isCloseModalProgress.invoke(false)
            usageChannel?.let {
                gaugeSelectorViewModel.usageChannel = it
            }
            spuCode?.let {
                gaugeSelectorViewModel.nowChooseSpu = it
            }
            gaugeSelectorViewModel.getGaugeSelectDataForCompose(
                GaugeSelectorRequest(
                    usageChannel = usageChannel,
                    skuCode = skuCode,
                    spuCode = spuCode
                )
            )
        }


        /**
         * 底部弹出框弹出，消失监听
         */
        LaunchedEffect(isLoadSuccess.value) {

            if (isLoadSuccess.value) {
                isCloseModalProgress.invoke(true)
            }

            snapshotFlow { isLoadSuccess.value }.distinctUntilChanged().collectLatest {
                if (it) {
                    gaugeSelectorViewModel.isExpanded.value
                }
            }


        }


        /**
         * 是否加入购物车回调
         */
        LaunchedEffect(needAddCardCommand.value) {
            if (needAddCardCommand.value) {
                needAddCardCommand.value = false
                var goodsList: ArrayList<ComboDetail>? = null
                var skuActivityTypeEnum = SkuActivityTypeEnum.NORMAL_GOODS


                //如果是组合商品
                val isCombo = gaugeSelectorViewModel.isCombo
                if (isCombo.value) {
                    skuActivityTypeEnum = SkuActivityTypeEnum.COMBO_GOODS
                    goodsList = arrayListOf()
                    val comboInfoList = gaugeSelectorViewModel.comboInfoList
                    val chooseComboInfo =
                        comboInfoList[gaugeSelectorViewModel.comboChoosePosition.intValue]
                    chooseComboInfo.comboGroupList.forEach {
                        val item = ComboDetail(
                            comboName = chooseComboInfo.comboName,
                            optionalNum = it.optionalNum,
                            spuCode = it.comboGroupDetails[0].spuCode,
                            comboGroupName = it.comboGroupName,
                            comboCode = chooseComboInfo.comboCode,
                            skuCode = it.comboGroupDetails[0].skuCode,
                            comboGroupCode = it.comboGroupCode,
                        )
                        goodsList.add(item)
                    }
                }

                //选择活动列表
                val activityList = gaugeSelectorViewModel.activityList
                val selectActivity = activityList.findLast {
                    it.activityJoinStatus.value == "SELECTED"
                }

                val selectedGoodsSkuIdsLocal: ArrayList<GiftProductEntity> = arrayListOf()
                selectActivity?.recGiftProductList?.forEach {
                    val giftProductEntity = GiftProductEntity()
                    giftProductEntity.quantity = it.quantity
                    giftProductEntity.skuCode = it.skuCode
                    selectedGoodsSkuIdsLocal.add(giftProductEntity)
                }

                //赠品数据
                val giftInfo = GiftInfo(
                    activityCode = selectActivity?.activityCode ?: "",
                    giftProductInfoList = selectedGoodsSkuIdsLocal
                )

                gaugeSelectorViewModel.cartExecuteCommandForCompose(
                    CartExecuteCommandRequest(
                        goodsList = mutableListOf(
                            CartExecuteCommandGoods(
                                skuCode = gaugeSelectorViewModel.nowChooseSku.value,
                                spuCode = gaugeSelectorViewModel.nowChooseSpu,
                                quantity = gaugeSelectorViewModel.quantity.intValue,
                                activityCode = gaugeSelectorViewModel.activityCode.value,
                                comboDetail = goodsList,
                                skuActivityTypeEnum = skuActivityTypeEnum,
                                giftInfo = giftInfo
                            )
                        )
                    )
                )
            }
        }

        /**
         * 加入状态回掉
         */
        LaunchedEffect(addCardResponse.value) {
            if (addCardResponse.value) {
                addCardResponse.value = false
                addShoppingCartListener.invoke(
                    gaugeSelectorViewModel.addCardIsSuccess,
                    gaugeSelectorViewModel.quantity.intValue
                )
                onVisible.invoke(false)
            }
        }


        /**
         * 点击切换规格回调
         */
        LaunchedEffect(isChangeGauge.value) {
            if (isChangeGauge.value) {
                isChangeGauge.value = false
                onSwitchPropertiesListener.invoke(
                    gaugeSelectorViewModel.changeGaugeSkuEntity,
                    gaugeSelectorViewModel.quantity.intValue,
                    gaugeSelectorViewModel.comboEntity
                )
                onVisible.invoke(false)
            }
        }

        /**
         * 关闭规格监听
         */
        LaunchedEffect(isCloseGauge.value) {
            if (isCloseGauge.value) {
                gaugeSelectorViewModel.notifyGaugeSwitchEvent()
                onVisible.invoke(false)
            }
        }

        //显示活动不足弹窗
        LaunchedEffect(isShowUnderActivity.value) {
            if (isShowUnderActivity.value) {
                if (gaugeSelectorViewModel.joinActivityInfoCheckList.size > 0) {
                    val hintList = mutableListOf<String>()
                    gaugeSelectorViewModel.joinActivityInfoCheckList.forEach { dataBean ->
                        hintList.add("“${dataBean.visibleName}”，还可参与${dataBean.userCanJoinAmount}次")
                    }
                    showActivityInsufficient(
                        hintList = hintList,
                        mFragmentManager = childFragmentManager,
                    ) {
                        if (it) {
                            gaugeSelectorViewModel.toBuyNow()
                        }
                    }
                }
                isShowUnderActivity.value = false
            }
        }
    }


    /**
     * usageChannel 用户渠道 ,可用值:BUY_NOW,CART,PRODUCT_DETAIL , 购物车切换规格CART_CHANGE_SPEC,  商品兑换EXCHANGE
     * skuCode sku编码
     * spuCode	spu编码
     * onSwitchPropertiesListener 规格切换事件
     * onAddShoppingCartListener 加入购物车回调
     */
    fun open(
        fragmentManager: FragmentManager,
        usageChannel: String? = null,
        skuCode: String? = null,
        spuCode: String? = null,
        onCancelListener: OnCancelListener? = null,
        onSwitchPropertiesListener: OnSwitchPropertiesListener? = null,
        onAddShoppingCartListener: OnAddShoppingCartListenerCallback? = null
    ) {
        this.skuCode = skuCode
        this.spuCode = spuCode
        this.usageChannel = usageChannel
        this.onAddShoppingCartListener = onAddShoppingCartListener
        this.onSwitchPropertiesListener = onSwitchPropertiesListener
        this.onCancelListener = onCancelListener
        show(fragmentManager, GaugeSelectorDialog::class.simpleName)
    }


    override fun onPause() {
        super.onPause()
        gaugeSelectorViewModel.notifyGaugeSwitchEvent()
        onCancelListener?.isCancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {

            //活动赠品
            is GiftsListEvent -> {
                gaugeSelectorViewModel.unDateActivityDataList(any)
            }

            //满赠每满赠赠品选择回调
            is SpecGiftsListEvent -> {
                gaugeSelectorViewModel.updateRecGiftProductList(any)
            }

        }
    }


    interface OnAddShoppingCartListenerCallback {
        fun onAddShoppingCartListener(isSuccess: Boolean, count: Int)
    }


    interface OnSwitchPropertiesListener {
        fun setOnSwitchPropertiesListener(
            skuEntity: SkuEntity,
            currentCount: Int,
            comboEntity: ProductGroupResponse.ProductGroupEntity?
        )
    }


    interface OnCancelListener {
        fun isCancel()
    }


}




