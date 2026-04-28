package com.sisyphe.framework.dialog

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.sisyphe.gaea.entity.OptimalPriceCalculatorResponse
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX

/**
 * 优惠明细弹窗
 */
interface IDiscountDetailDialog {

    /**
     * 订单详情弹窗
     */
    fun openDialogInOrderDetail(activity: AppCompatActivity, dataBean: OrderDetailV2lResponseX.DataBean, type: SignType? = null)

    /**
     * 订单详情弹窗
     */
    fun openDialogInOrderDetail(fragment: Fragment, dataBean: OrderDetailV2lResponseX.DataBean)

    /**
     * 确认订单弹窗
     */
    fun openDialogInOrderConfirm(activity: AppCompatActivity, discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>, type: SignType? = null)

    /**
     * 确认订单弹窗
     */
    fun openDialogInOrderConfirm(fragment: Fragment, discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>)

    /**
     * 少儿馆优惠弹窗
     */
    fun openDialogInChild(activity: AppCompatActivity, discountGoodsDetailBean: OptimalPriceCalculatorResponse.DataEntity)

    /**
     * 少儿馆优惠弹窗
     */
    fun openDialogInChild(fragment: Fragment, discountGoodsDetailBean: OptimalPriceCalculatorResponse.DataEntity)

    enum class SignType(val type: Int, val describe: String) {
        SIGN_ORDER_CONFIRM_COMBO(0, "订单确认聚合优惠"),
        SIGN_ORDER_CONFIRM_ACTIVITY(1, "订单确认活动优惠"),
        SIGN_ORDER_CONFIRM_FREE_SHIPPING(2, "订单确认运费优惠"),
        SIGN_ORDER_DETAIL_ACTIVITY(3, "订单详情活动优惠"),
        SIGN_ORDER_DETAIL_FREE_SHIPPING(4, "订单详情运费优惠"),
    }
}