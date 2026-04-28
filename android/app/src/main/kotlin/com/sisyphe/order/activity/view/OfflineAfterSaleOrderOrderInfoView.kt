package com.sisyphe.order.activity.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderRecordEntity
import com.sisyphe.order.activity.view.adapter.OfflineOrderDetailPaymentAdapter
import com.sisyphe.mobile.databinding.LibOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoBinding
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线下售后单详情订单信息控件
 */
@AndroidEntryPoint
class OfflineAfterSaleOrderOrderInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var offlineOrderDetailPaymentAdapter: OfflineOrderDetailPaymentAdapter

    init {
        with(binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoReturnTypeList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailPaymentAdapter
        }
    }

    fun setData(offlineAfterSaleOrderRecordEntity: OfflineAfterSaleOrderRecordEntity) {
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoAfterSaleCode.text = String.format("%s", offlineAfterSaleOrderRecordEntity.afterSaleOrderCode)

        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoAfterSaleCodeCopyIcon.setRepeatClickListener { copy(offlineAfterSaleOrderRecordEntity.afterSaleOrderCode) }
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoOriginOrderCodeCopyIcon.setRepeatClickListener { copy(offlineAfterSaleOrderRecordEntity.sourceOrderCode) }

        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoCreateTime.text = String.format("%s", offlineAfterSaleOrderRecordEntity.createTime)
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoType.text = String.format("%s", offlineAfterSaleOrderRecordEntity.afterSaleTypeMark)

        val returnTypeList = offlineAfterSaleOrderRecordEntity.returnPayInfoList
        if (returnTypeList.isNotEmpty()) {
            offlineOrderDetailPaymentAdapter.insert(returnTypeList)
            binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoReturnTypeTitle.visibility = View.VISIBLE
            binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoReturnTypeList.visibility = View.VISIBLE
        } else {
            binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoReturnTypeTitle.visibility = View.GONE
            binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoReturnTypeList.visibility = View.GONE
        }

        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoOriginOrderCode.text = String.format("%s", offlineAfterSaleOrderRecordEntity.sourceOrderCode)
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoCreateOrderTime.text = String.format("%s", offlineAfterSaleOrderRecordEntity.sourceCreateTime)
        binding.libOrderIbOrderLayoutOfflineAfterSaleOrderOrderInfoStation.text = String.format("%s", offlineAfterSaleOrderRecordEntity.sourceStationName)
    }

    private fun copy(content: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText("Label", content)
        cm.setPrimaryClip(mClipData)
        context.toast("复制成功")
    }

}