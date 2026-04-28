package com.sisyphe.order.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderRecordEntity
import com.sisyphe.order.activity.view.OfflineAfterSaleOrderProductExhibitionView
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineAfterSaleOrderRecordListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下售后订单记录列表
 */
class OfflineAfterSaleOrderRecordListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList = arrayListOf<OfflineAfterSaleOrderRecordEntity>()

    private var afterStatus: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibOrderAdapterOfflineAfterSaleOrderRecordListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val orderEntity = arrayList[position]
        val productList = orderEntity.goodsList
        if (holder is Holder) {
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSaleCode.text = String.format("售后单号：%s", orderEntity.afterSaleOrderCode)
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSaleType.text = String.format("%s", orderEntity.afterSaleTypeMark)
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSaleProductExhibition.setData(orderEntity, OfflineAfterSaleOrderProductExhibitionView.Scene.AFTER_SALE_ORDER_LIST)
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSalePrice.text = String.format("%.2f", orderEntity.actualProductRefundAmount)
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSaleExplainStatus.text = String.format("%s", "已退款")
            holder.binding.libOrderAdapterOfflineAfterSaleOrderRecordListAfterSaleExplain.text = String.format("%s", orderEntity.orderStatusSuccessShowMark)

            holder.itemView.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.offlineAfterSaleOrderDetail)
                    .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, orderEntity.afterSaleOrderCode)
                    .navigation()
            }
        }
    }

    fun insert(arrayList: ArrayList<OfflineAfterSaleOrderRecordEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    fun append(arrayList: ArrayList<OfflineAfterSaleOrderRecordEntity>) {
        this.arrayList.addAll(arrayList)

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    fun setType(afterSaleStatus: Int) {
        afterStatus = afterSaleStatus
    }

    inner class Holder(val binding: LibOrderAdapterOfflineAfterSaleOrderRecordListBinding) : RecyclerView.ViewHolder(binding.root)
}