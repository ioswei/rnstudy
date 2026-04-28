package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog
import com.sisyphe.order.activity.event.RefreshOfflineOrderDetailEvent
import com.sisyphe.order.activity.view.adapter.OfflineOrderDetailPaymentAdapter
import com.sisyphe.order.activity.view.dialog.OfflineOrderDiscountDetailDialog
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailDailyAccountBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * 线下订单详情流水控件
 *
 * 优惠金额明细弹窗 @see [com.sisyphe.order.activity.view.dialog.OfflineOrderDiscountDetailDialog]
 *
 * 支付方式列表 @see [com.sisyphe.order.activity.view.adapter.OfflineOrderDetailPaymentAdapter]
 *
 * 父页面 @see [com.sisyphe.order.activity.OfflineOrderDetailActivity]
 */
@AndroidEntryPoint
class OfflineOrderDetailDailyAccountView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailDailyAccountBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var offlineOrderDetailPaymentAdapter: OfflineOrderDetailPaymentAdapter

    init {
        with(binding.libOrderLayoutOfflineOrderDetailDailyAccountPaymentList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailPaymentAdapter
        }
    }

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        /* 发票 */
        when (offlineOrderDetailEntity.appInvoiceStatus) {
            InvoiceEntity.InvoiceStatus.NOT_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "未申请开票")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    text = "申请开票"
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        val createTimestamp = try {
                            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).parse(offlineOrderDetailEntity.createTime)
                        } catch (e: Exception) {
                            Date()
                        }

                        if (createTimestamp > SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).parse("2022-05-01 00:00:00")) {
                            OrderDialogHelper.showSelectInvoice(fm, offlineOrderDetailEntity.orderCode, windowHeight = (screenHeight * .95f).roundToInt()) {
                                EventBus.getDefault().post(RefreshOfflineOrderDetailEvent())
                            }
                        } else {
                            SisypheFragmentDialog<Unit>(layoutRes = R.layout.lib_order_dialog_invoice_tips) { _, view, dialogFragment ->
                                view.findViewById<TextView>(R.id.lib_order_dialog_invoice_tips_sure_button).setOnClickListener {
                                    dialogFragment.dismiss()
                                }
                            }.show(fm, SisypheFragmentDialog::class.simpleName)
                        }
                    }
                }
            }
            InvoiceEntity.InvoiceStatus.APPLY_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "已申请开票")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    text = "修改发票"
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        OrderDialogHelper.showSelectInvoice(fm, offlineOrderDetailEntity.orderCode, isModify = true, windowHeight = (screenHeight * .95f).roundToInt())
                    }
                }
            }
            InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "开票中")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
            InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "已开票")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    text = "发票详情"
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.invoiceList)
                            .withString(CommonConstant.BundleKey.ORDERNO, offlineOrderDetailEntity.orderCode)
                            .navigation()
                    }
                }
            }
            InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "不可开票")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
            InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.apply {
                    text = String.format("%s", "可开票金额为0或使用储值卡支付，均不可开具发票")
                }
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
            InvoiceEntity.InvoiceStatus.CANCEL_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceStatus.text = String.format("%s", "取消开票")
                with(binding.libOrderLayoutOfflineOrderDetailDailyAccountInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
        }

        /* 卡类型 */
        if (offlineOrderDetailEntity.firstCategoryList.any { OrderProductType.VC == it }) {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCardTypeTitle.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCardType.visibility = View.VISIBLE
            if (offlineOrderDetailEntity.askCardList.isNotEmpty()) {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountCardType.text = offlineOrderDetailEntity.askCardList[0].askCardTypeName
                binding.libOrderLayoutOfflineOrderDetailDailyAccountCardTypeTitle.visibility = View.VISIBLE
                binding.libOrderLayoutOfflineOrderDetailDailyAccountCardType.visibility = View.VISIBLE
            } else {
                binding.libOrderLayoutOfflineOrderDetailDailyAccountCardTypeTitle.visibility = View.GONE
                binding.libOrderLayoutOfflineOrderDetailDailyAccountCardType.visibility = View.GONE
            }
        } else {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCardTypeTitle.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCardType.visibility = View.GONE
        }

        /* 订单编码 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountCheckOutOrderCode.setRepeatClickListener {
            OfflineOrderCodeDialog(
                orderCode = offlineOrderDetailEntity.orderCode,
                orderCodeExplain = offlineOrderDetailEntity.orderCodeShowMark
            ).open(fm)
        }

        /* 下单时间 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountOrderTime.text = String.format("%s", offlineOrderDetailEntity.createTime)

        /* 支付时间 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountPayTimeTitle.apply {
            visibility = if (offlineOrderDetailEntity.payTime.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding.libOrderLayoutOfflineOrderDetailDailyAccountPayTime.text = String.format("%s", offlineOrderDetailEntity.payTime)

        /* 应付金额 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountPayableAmount.text = String.format("%.2f", offlineOrderDetailEntity.totalAmount)

        /* 实付金额 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountActualAmount.text = String.format("%.2f", offlineOrderDetailEntity.tradeAmount)

        /* 抹零 */
        val eraseAmount = offlineOrderDetailEntity.smallChangeAmount
        if (0.0 == eraseAmount) {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmountTitle.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmountSymbol.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmount.visibility = View.GONE
        } else {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmount.text = String.format("%.2f", eraseAmount)

            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmountTitle.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmountSymbol.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountEraseAmount.visibility = View.VISIBLE
        }

        /* 优惠金额 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountDiscountAmountDetailButton.setRepeatClickListener {
            OfflineOrderDiscountDetailDialog(offlineOrderDetailEntity).open(fm)
        }

        val discountAmount = offlineOrderDetailEntity.preferentialAmount
        if (0.0 == discountAmount) {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountDiscountContainer.visibility = View.GONE
        } else {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountDiscountAmount.text = String.format("%.2f", discountAmount)
            binding.libOrderLayoutOfflineOrderDetailDailyAccountDiscountContainer.visibility = View.VISIBLE
        }

        val couponAmount = offlineOrderDetailEntity.preferentialCouponAmount
        if (0.0 == couponAmount) {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCouponContainer.visibility = View.GONE
        } else {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCouponAmount.text = String.format("%.2f", couponAmount)
            binding.libOrderLayoutOfflineOrderDetailDailyAccountCouponContainer.visibility = View.VISIBLE
        }

        /* 支付方式列表 */
        val paymentList = offlineOrderDetailEntity.payInfoList
        if (paymentList.isNotEmpty()) {
            offlineOrderDetailPaymentAdapter.insert(paymentList)

            binding.libOrderLayoutOfflineOrderDetailDailyAccountPaymentTitle.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountPaymentList.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailDailyAccountPaymentTitle.visibility = View.GONE
            binding.libOrderLayoutOfflineOrderDetailDailyAccountPaymentList.visibility = View.GONE
        }

        /* 积分 */
        binding.libOrderLayoutOfflineOrderDetailDailyAccountIntegralExplain.text = String.format("%s", offlineOrderDetailEntity.integralShowMark)
        binding.libOrderLayoutOfflineOrderDetailDailyAccountIntegralInfo.text = String.format("+ %.2f", offlineOrderDetailEntity.predictIntegral)
    }
}