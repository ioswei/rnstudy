package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog
import com.sisyphe.order.activity.view.dialog.OfflineOrderDeleteConfirmDialog
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailActionButtonBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 线下订单详情底部交互按钮控件
 *
 * 父页面 @see [com.sisyphe.order.activity.OfflineOrderDetailActivity]
 *
 * 删除确认弹窗 @see [com.sisyphe.order.activity.view.dialog.OfflineOrderDeleteConfirmDialog]
 */
class OfflineOrderDetailActionButtonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibOrderLayoutOfflineOrderDetailActionButtonBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 按照 （订单编码、电子小票、去绑卡、售后记录、删除订单） 顺序设置是否显示
     */
    var buttonStatusList = arrayListOf(false, false, false, false, false)

    private var onSureClick: () -> Unit = {}

    private var cancelOrderBlock: (() -> Unit)? = null

    private var payOrderBlock: (() -> Unit)? = null

    fun setOnSureClick(onSureClick: () -> Unit) {
        this.onSureClick = onSureClick
    }

    init {
        initView()
    }

    private fun initView() {
        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonAfterSaleRecordButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCancelButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonNowPayButton.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailActionButtonScroll.apply {
            post {
                fullScroll(View.FOCUS_DOWN)
            }
        }
    }

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        initView()
        if (OrderType.PRE_SALE_SELF_PICKUP == offlineOrderDetailEntity.getOrderType()) {
            when (offlineOrderDetailEntity.orderStatus) {
                OrderStatus.WAIT_PAY -> { // 待付款
                    binding.libOrderLayoutOfflineOrderDetailActionButtonNowPayButton.visibility = View.VISIBLE
                    binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCancelButton.visibility = View.VISIBLE
                }

                OrderStatus.WAIT_PAY_BALANCE -> { // 待付尾款
                    binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCancelButton.visibility = View.VISIBLE
                    binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.VISIBLE
                }

                OrderStatus.WAIT_DELIVER -> { // 待收货
                    binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.VISIBLE
                }

                OrderStatus.TRADE_SUCCEED -> { // 订单完成
                    binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.VISIBLE
                    binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.VISIBLE
                    binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.VISIBLE
                }

                OrderStatus.TRADE_CANCELED -> { // 订单取消
                    binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.VISIBLE
                }

                else -> {}
            }
        } else {

            if (OrderStatus.TRADE_CANCELED == offlineOrderDetailEntity.orderStatus) {
                /* 已取消 */
                binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.VISIBLE
                buttonStatusList[0] = true
            } else {
                setActionButton(offlineOrderDetailEntity)

                binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.VISIBLE
                buttonStatusList[0] = true

                if (OrderStatus.TRADE_SUCCEED == offlineOrderDetailEntity.orderStatus) {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.VISIBLE
                    buttonStatusList[1] = true
                } else {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.GONE
                    buttonStatusList[1] = false
                }

                if (offlineOrderDetailEntity.firstCategoryList.any { OrderProductType.VC == it }) {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.visibility = View.VISIBLE
                    buttonStatusList[2] = true
                } else {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.visibility = View.GONE
                    buttonStatusList[2] = false
                }

                if (offlineOrderDetailEntity.hasAfterOrder) {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonAfterSaleRecordButton.visibility = View.VISIBLE
                    buttonStatusList[3] = true
                } else {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonAfterSaleRecordButton.visibility = View.GONE
                    buttonStatusList[3] = false
                }

                if (OrderStatus.TRADE_SUCCEED == offlineOrderDetailEntity.orderStatus) {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.VISIBLE
                    buttonStatusList[4] = true
                } else {
                    binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.GONE
                    buttonStatusList[4] = false
                }

                /*  当需要显示的按钮个数超过4个时则将最后两个收进更多，反之则平铺 */
                when (buttonStatusList.count { it }) {
                    5 -> {
                        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreButton.visibility = View.VISIBLE

                        binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.GONE
                        binding.libOrderLayoutOfflineOrderDetailActionButtonAfterSaleRecordButton.visibility = View.GONE
                    }

                    else -> {
                        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreButton.visibility = View.GONE
                    }
                }

                binding.root.setOnClickListener {
                    if (binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainer.isShown) {
                        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainer.visibility = View.GONE
                    }
                }

                binding.libOrderLayoutOfflineOrderDetailActionButtonMoreButton.setOnClickListener {
                    if (!binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainer.isShown) {
                        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainer.visibility = View.VISIBLE
                    } else {
                        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainer.visibility = View.GONE
                    }
                }
            }

        }

        binding.libOrderLayoutOfflineOrderDetailActionButtonNowPayButton.setRepeatClickListener { nowPay() }
        binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCancelButton.setRepeatClickListener { cancelOrder() }
        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainerDelete.setRepeatClickListener { deleteOrder(fm) }
        binding.libOrderLayoutOfflineOrderDetailActionButtonMoreContainerAfterSale.setRepeatClickListener { doAfterSale(offlineOrderDetailEntity.orderCode) }
        binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.setRepeatClickListener { deleteOrder(fm) }
        binding.libOrderLayoutOfflineOrderDetailActionButtonAfterSaleRecordButton.setRepeatClickListener { doAfterSale(offlineOrderDetailEntity.orderCode) }
        binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.setRepeatClickListener { doBindAskCard() }
        binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.setRepeatClickListener { previewTicket(offlineOrderDetailEntity) }
        binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.setRepeatClickListener {
            checkOutOrderCode(
                orderCode = offlineOrderDetailEntity.orderCode,
                orderCodeExplain = offlineOrderDetailEntity.orderCodeShowMark,
                fm = fm
            )
        }
    }

    private fun setActionButton(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        binding.libOrderLayoutOfflineOrderDetailActionButtonOrderCodeButton.visibility = View.VISIBLE

        if (OrderStatus.TRADE_SUCCEED == offlineOrderDetailEntity.orderStatus) {
            binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailActionButtonTicketButton.visibility = View.GONE
        }

        if (offlineOrderDetailEntity.firstCategoryList.any { OrderProductType.VC == it } && OrderStatus.TRADE_SUCCEED == offlineOrderDetailEntity.orderStatus) {
            binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailActionButtonBindButton.visibility = View.GONE
        }

        if (OrderStatus.TRADE_SUCCEED == offlineOrderDetailEntity.orderStatus) {
            binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailActionButtonDeleteButton.visibility = View.GONE
        }
    }

    /**
     * 立即支付
     */
    private fun nowPay() {
        payOrderBlock?.invoke()
    }

    /**
     * 取消订单
     */
    private fun cancelOrder() {
        cancelOrderBlock?.invoke()
    }

    /**
     * 删除订单
     */
    private fun deleteOrder(fm: FragmentManager) {
        OfflineOrderDeleteConfirmDialog().apply {
            setOnSureClick(onSureClick)
        }.open(fm)
    }

    /**
     * 前往售后
     */
    private fun doAfterSale(orderCode: String) {
        ARouter.getInstance().build(Router.ActivityScope.offlineAfterSaleOrderRecordList)
            .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
            .navigation()
    }

    /**
     * 绑定储值卡
     */
    private fun doBindAskCard() {
        userViewModel.getValueCardRecordInfo().observe(activity) { response ->
            val isRealNameAuth = Cache.userInfo?.realNameAuth ?: false
            response?.response?.let {
                if (it.data && isRealNameAuth) {
                    valueCardAuthorization()
                } else {
                    skipToHome()
                }
            } ?: response.errorResponse?.let {
                if (isRealNameAuth) {
                    valueCardAuthorization()
                } else {
                    skipToHome()
                }
            }
        }
    }

    private fun valueCardAuthorization() {
        userViewModel.getValueCardSwitch().observe(activity) {
            ARouter.getInstance().build(Router.ActivityScope.cardPackages)
                .withFlags(1)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true)
                .navigation()
        }
    }

    private fun skipToHome() {
        ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
            .navigation()
    }

    /**
     * 预览电子小票
     */
    private fun previewTicket(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        ARouter.getInstance().build(Router.ActivityScope.offlineDetailTicketPreviewActivity)
            .withParcelable(CommonConstant.BundleKey.DATA, offlineOrderDetailEntity)
            .navigation()
    }

    /**
     * 查看订单码
     */
    private fun checkOutOrderCode(orderCode: String, orderCodeExplain: String, fm: FragmentManager) {
        OfflineOrderCodeDialog(
            orderCode = orderCode,
            orderCodeExplain = orderCodeExplain
        ).open(fm)
    }

    /**
     * 取消订单
     */
    fun setCancelBlock(cancelOrderBlock: (() -> Unit)) {
        this.cancelOrderBlock = cancelOrderBlock
    }

    /**
     * 支付订单
     */
    fun setPayBlock(payOrderBlock: (() -> Unit)) {
        this.payOrderBlock = payOrderBlock
    }

}