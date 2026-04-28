package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.event.RefreshOfflineOrderDetailEvent
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailInvoiceInfoBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 线下订单详情发票信息控件
 */
@AndroidEntryPoint
class OfflineOrderDetailInvoiceInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailInvoiceInfoBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        /* 发票 */
        when (offlineOrderDetailEntity.appInvoiceStatus) {
            InvoiceEntity.InvoiceStatus.NOT_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "未申请开票")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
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
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "已申请开票")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                    text = "修改发票"
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        OrderDialogHelper.showSelectInvoice(fm, offlineOrderDetailEntity.orderCode, isModify = true, windowHeight = (screenHeight * .95f).roundToInt())
                    }
                }
            }
            InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "开票中")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                    text = "发票详情"
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.invoiceList)
                            .withString(CommonConstant.BundleKey.ORDERNO, offlineOrderDetailEntity.orderCode)
                            .navigation()
                    }
                }
            }
            InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "已开票")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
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
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "不可开票")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
            InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.apply {
                    text = String.format("%s", "可开票金额为0或使用储值卡支付，均不可开具发票")
                }
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
            InvoiceEntity.InvoiceStatus.CANCEL_INVOICE -> {
                binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "取消开票")
                with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                    visibility = View.GONE
                }
            }
        }
        // 如果订单已取消，开票状态设置为取消开票
        if (offlineOrderDetailEntity.orderStatus == OrderStatus.TRADE_CANCELED ||
            offlineOrderDetailEntity.orderStatus == OrderStatus.REFUNDING) {
            binding.libOrderLayoutOfflineOrderDetailInvoiceStatus.text = String.format("%s", "取消开票")
            with(binding.libOrderLayoutOfflineOrderDetailInvoiceInvoicing) {
                visibility = View.GONE
            }
        }
    }
}