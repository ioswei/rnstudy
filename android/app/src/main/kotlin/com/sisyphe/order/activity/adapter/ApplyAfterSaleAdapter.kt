package com.sisyphe.order.activity.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.view.OrderDetailGoodsView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

class ApplyAfterSaleAdapter(
    private val orderNo: String,
    private val arrayList: MutableList<OrderProductEntity> = mutableListOf(),
    private val onClickButton: ((productEntity: OrderProductEntity) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_adapter_apply_after_sale, parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val productEntity = arrayList[position]
        if (holder is Holder) {
            holder.orderView.setShowStyle()
            when (position) {
                0 -> {
                    // 已发货
                    if (productEntity.deliverAvailableAfterSaleAmount == 0) {
                        when (productEntity.afterState) {
                            1 -> {
                                // 售后中
                                holder.orderView.setGoodsData(productEntity, productEntity.deliverAmount, OrderDetailGoodsView.OrderType.AFTER_SALE)
                            }
                            else -> {
                                // 已退款
                                holder.orderView.setGoodsData(productEntity, productEntity.deliverAmount, OrderDetailGoodsView.OrderType.REFUND)
                            }
                        }
                    } else {
                        holder.orderView.setGoodsData(productEntity, productEntity.deliverAmount, OrderDetailGoodsView.OrderType.DELIVER) {
                            ARouter.getInstance().build(Router.ActivityScope.applyAfterSale)
                                .withString(CommonConstant.BundleKey.ORDERNO, orderNo)
                                .withParcelable(
                                    CommonConstant.BundleKey.PARCELABLE_OBJECT,
                                    productEntity
                                )
                                .navigation()
                        }
                    }
                }
                1 -> {
                    // 待发货
                    holder.orderView.setGoodsData(productEntity, productEntity.dynamicUnDeliverAmount, OrderDetailGoodsView.OrderType.UN_DELIVER) {
                        onClickButton?.invoke(productEntity)
                    }
                }
            }
        }
    }

    fun insertData(arrayList: MutableList<OrderProductEntity>?) {
        if (null != arrayList) {
            if (arrayList.size == 1) {
                this.arrayList.also {
                    it.clear()
                    it.add(arrayList[0].apply { deliveryStatus = 1 })
                }.addAll(arrayList)
            } else {
                this.arrayList.also { it.clear() }.addAll(arrayList)
            }
            notifyDataSetChanged()
        }
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val orderView: OrderDetailGoodsView = itemView.findViewById(R.id.lib_order_adapter_apply_after_sale_goods)
    }
}