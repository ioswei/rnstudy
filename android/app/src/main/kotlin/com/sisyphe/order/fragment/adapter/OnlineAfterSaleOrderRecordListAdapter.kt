package com.sisyphe.order.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterNewAfterSaleOrderItemLayoutBinding
import com.sisyphe.order.view.AfterSaleOrderListGiftView
import com.sisyphe.order.view.AfterSaleOrderListView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.onFilterShakeClick
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

/**
 * 线上售后订单记录列表
 */
class OnlineAfterSaleOrderRecordListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList = mutableListOf<OrderEntity>()

    private var afterStatus: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibOrderAdapterNewAfterSaleOrderItemLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val orderEntity = arrayList[position]
        val productList = orderEntity.detailList
        if (holder is Holder) {
            holder.binding.libOrderNewAfterSaleOrderNum.text = String.format("售后单号：%s", orderEntity.afterSaleOrderCode)
            holder.binding.libOrderNewAfterSaleOrderType.text = orderEntity.afterSaleType.let { if (1 == it) "退款" else if (2 == it) "退货" else if (3 == it) "换货" else "" }
            holder.binding.libOrderNewAfterSaleBottomTypeTv.text = orderEntity.orderStatusMark ?: run {
                orderStatusConvertForList(orderEntity.orderStatus, orderEntity.afterSaleType)
            }
            holder.binding.libOrderNewAfterSaleBottomNoteTv.text = orderEntity.orderStatusShowMark ?: run {
                orderStatusNoteForList(orderEntity)
            }

            if (productList.isNotEmpty()) {
                /* 动态添加主商品 */
                holder.binding.libOrderAdapterNewAfterSaleItemLayoutView.apply {
                    removeAllViews()
                    productList.filter { 0 == it.gifts }.forEach { goodsEntity ->
                        addView(AfterSaleOrderListView(context).apply {
                            setData(goodsEntity, orderEntity)
                        })
                    }
                }

                /* 动态添加满赠商品 */
                holder.binding.libOrderAdapterNewAfterSaleItemLayoutChildView.apply {
                    val linearLayout = this.findViewById<LinearLayout>(R.id.lib_order_adapter_new_after_sale_item_layout_activity_view)
                    linearLayout.removeAllViews()
                    productList.filter { 1 == it.gifts }.let { gifts ->
                        visibility = if (gifts.isNotEmpty()) {
                            gifts.forEach { goodsEntity ->
                                linearLayout.addView(AfterSaleOrderListGiftView(context).apply {
                                    setData(goodsEntity, orderEntity)
                                })
                            }
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                }
            }

            //退款金额
            if (orderEntity.afterSaleType == 3) {
                holder.binding.libOrderNewAfterSaleRefundBottomLayout.visibility = View.GONE
            } else {
                holder.binding.libOrderNewAfterSaleRefundBottomLayout.visibility = View.VISIBLE
                when (orderEntity.orderStatus) {
                    1, 2, 7, 8 -> {
                        holder.binding.libOrderNewAfterSaleRefund.text = String.format(Locale.CHINA, "%.2f", orderEntity.applyFreightRefundAmount + orderEntity.applyProductRefundAmount)
                    }

                    3, 4, 5, 12 -> {
                        holder.binding.libOrderNewAfterSaleRefund.text = String.format(Locale.CHINA, "%.2f", orderEntity.actualProductRefundAmount + orderEntity.actualFreightRefundAmount)
                    }

                    6 -> {
                        holder.binding.libOrderNewAfterSaleRefund.text = String.format(Locale.CHINA, "%.2f", orderEntity.actualTotalRefundAmount)
                    }
                }
            }


            holder.itemView.onFilterShakeClick {
                ARouter.getInstance()
                    .build(Router.ActivityScope.onlineAfterSaleOrderDetail)
                    .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, orderEntity.afterSaleOrderCode)
                    .withString(CommonConstant.BundleKey.AFTER_SALE_ORDER_STATE, "${orderEntity.orderStatus}")
                    .navigation()
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun insertData(arrayList: MutableList<OrderEntity>?) {
        if (arrayList == null || arrayList.size < 1) {
            this.arrayList.clear()
        } else {
            this.arrayList = arrayList
        }
        notifyDataSetChanged()
    }

    fun insertDataMore(arrayList: MutableList<OrderEntity>?) {
        if (arrayList != null && arrayList.size > 0) {
            this.arrayList.addAll(arrayList)
            notifyDataSetChanged()
        }
    }

    fun setType(afterSaleStatus: Int) {
        afterStatus = afterSaleStatus
    }

    inner class Holder(val binding: LibOrderAdapterNewAfterSaleOrderItemLayoutBinding) : RecyclerView.ViewHolder(binding.root)
}