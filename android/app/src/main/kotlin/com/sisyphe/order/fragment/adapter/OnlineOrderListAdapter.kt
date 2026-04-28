package com.sisyphe.order.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderFragmentListItemBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线上订单列表
 */
class OnlineOrderListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var onConfirmOrderClickListener: (String) -> Unit = {}

    private var onExtendReceiptTimeOrderClickListener: (String) -> Unit = {}

    private var onDeleteOrderClickListener: (String) -> Unit = {}

    private var onPayClickListener: (String) -> Unit = {}

    fun setOnConfirmOrderClickListener(onConfirmOrderClickListener: (String) -> Unit) {
        this.onConfirmOrderClickListener = onConfirmOrderClickListener
    }

    fun setOnExtendReceiptTimeOrderClickListener(onExtendReceiptTimeOrderClickListener: (String) -> Unit) {
        this.onExtendReceiptTimeOrderClickListener = onExtendReceiptTimeOrderClickListener
    }

    fun setOnDeleteOrderClickListener(onDeleteOrderClickListener: (String) -> Unit) {
        this.onDeleteOrderClickListener = onDeleteOrderClickListener
    }

    fun setOnPayClickListener(onPayClickListener: (String) -> Unit) {
        this.onPayClickListener = onPayClickListener
    }

    private var windowHeight: Int = 0

    fun setWindowHeight(windowHeight: Int) {
        this.windowHeight = windowHeight
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return BookHolder(LibOrderFragmentListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    val arrayList: MutableList<OrderNewListResponseX.DataBean> = mutableListOf()

    @SuppressLint("NotifyDataSetChanged")
    fun insert(arrayList: MutableList<OrderNewListResponseX.DataBean>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun clearOldData() {
        this.arrayList.clear()
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun append(arrayList: MutableList<OrderNewListResponseX.DataBean>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val orderEntity = arrayList[position]
        if (holder is BookHolder) {
            var amountGoods = 0
            orderEntity.orderListInfoV2DTO?.forEach {
                amountGoods += it.amount
            }
            holder.binding.tvOrderGoodNum.text = String.format("%s", "共${amountGoods}件")
            holder.binding.tvOrderPrice.text = BigDecimalUtils.formatPrice(orderEntity.orderMainInfoDTO?.tradeAmount.toString())

            holder.binding.libOrderFragmentListItemGoodsRecycler.visibility = View.GONE
            holder.binding.libOrderFragmentListItemGoods.visibility = View.GONE

            if ((orderEntity.orderListInfoV2DTO?.size ?: 0) == 1) {
                holder.binding.libOrderFragmentListItemGoods.visibility = View.VISIBLE
                orderEntity.orderListInfoV2DTO?.forEach { child ->
                    child.isPresell = if (child.preSalesActivityId.isNotEmpty()) {
                        1
                    } else {
                        0
                    }
                }
                holder.binding.sdvView.apply {
                    setShowPresale(orderEntity.orderListInfoV2DTO?.get(0)?.isPresell != 0 && orderEntity.orderListInfoV2DTO?.get(0)?.gifts == 0)
                    setImageUrl(
                        orderEntity.orderListInfoV2DTO?.get(0)?.skuImageUrl,
                        R.mipmap.lib_framework_pld_product,
                        if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 1) {
                            1
                        } else {
                            orderEntity.orderListInfoV2DTO?.get(0)?.skuType ?: 1
                        }
                    )
                    setShowStyleTwo(orderEntity.orderListInfoV2DTO?.get(0)?.skuType ?: 1)
                }
                //显示标题和出版社
                holder.binding.llShowGoodmsgLayout.visibility = View.VISIBLE

                holder.binding.tvSkuAttribute.visibility = View.GONE

                if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 1 || orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 4) {//1图书 3文创 ,
                    val authorSb = orderEntity.orderListInfoV2DTO?.get(0)?.authorAdapter.appendAuthorName()
                    holder.binding.tvAuthorName.apply {
                        text = authorSb
                        visibility = if (authorSb.isEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                    holder.binding.tvPressName.text = orderEntity.orderListInfoV2DTO?.get(0)?.publisher

                    holder.binding.tvAuthorName.visibility = View.VISIBLE
                    holder.binding.tvPressName.visibility = View.VISIBLE
                } else if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 3) {
                    holder.binding.tvAuthorName.visibility = View.GONE
                    holder.binding.tvPressName.visibility = View.GONE
                }
                if (orderEntity.orderListInfoV2DTO?.get(0)?.skuAttribute != null) {
                    val skuAttributeS = orderEntity.orderListInfoV2DTO?.get(0)?.skuAttribute?.replace("|", "  ")
                    if ("" != skuAttributeS?.trimEnd()) {
                        holder.binding.tvSkuAttribute.visibility = View.VISIBLE
                        holder.binding.tvSkuAttribute.text = skuAttributeS?.trimEnd()
                    }
                }
                holder.binding.tvDisplayName.apply {
                    text = orderEntity.orderListInfoV2DTO?.get(0)?.appShowName
                    maxLines =
                        if (holder.binding.tvSkuAttribute.visibility == View.VISIBLE && (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 1 || orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 4)) {
                            1
                        } else {
                            2
                        }
                }
            } else if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 1) {
                val mAdapter = LibOrderGoodsCoverAdapter()
                mAdapter.setClickBlock {
                    holder.itemView.performClick()
                }
                holder.binding.libOrderFragmentListItemGoodsRecycler.apply {
                    visibility = View.VISIBLE
                    layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                    adapter = mAdapter
                    setOnClickListener {
                        holder.itemView.performClick()
                    }
                    setRepeatClickListener {
                        holder.itemView.performClick()
                    }
                }
                mAdapter.setData(orderEntity.orderListInfoV2DTO)
            }

            holder.binding.btRequestInvoice.visibility = View.GONE
            holder.binding.btOrderEditInvoice.visibility = View.GONE
            holder.binding.btOrderDelete.visibility = View.GONE
            holder.binding.btOrderExtendReceipt.visibility = View.GONE
            holder.binding.btOrderComfirmReceipt.visibility = View.GONE
            holder.binding.btOrderComfirmPay.visibility = View.GONE
            holder.binding.btOrderShowDetail.visibility = View.GONE
            holder.binding.libOrderTvNum.text = String.format("%s", "订单号：${orderEntity.orderMainInfoDTO?.orderCode}")
            when (orderEntity.orderMainInfoDTO?.orderStatus) {
                //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
                1 -> {
                    //只显示付款按钮
                    holder.binding.btOrderComfirmPay.visibility = View.VISIBLE
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "待付款"
                    }
                    holder.binding.btOrderComfirmPay.text = "立即支付"
                }

                2 -> {
                    //根据发票显示
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "待发货"
                    }
                    holder.binding.btOrderShowDetail.visibility = View.VISIBLE
                }

                3 -> {
                    //根据发票显示
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "部分发货"
                    }
                    holder.binding.btOrderShowDetail.visibility = View.VISIBLE
                }

                4 -> {//发票，延长，确认
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "待收货"
                    }
                    holder.binding.btOrderComfirmReceipt.visibility = View.VISIBLE
                    if (orderEntity.orderMainInfoDTO?.userCanExtendReceiptTime == 1) {
                        //用户能否延长收货时间 0不能 1能
                        holder.binding.btOrderExtendReceipt.visibility = View.VISIBLE
                    } else {
                        holder.binding.btOrderExtendReceipt.visibility = View.GONE
                    }
                }

                5 -> {//发票和删除订单
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "已完成"
                    }
                    holder.binding.btOrderDelete.visibility = View.VISIBLE
                }

                6 -> {//删除订单
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "已取消"
                    }
                    holder.binding.btOrderDelete.visibility = View.VISIBLE
                }

                7 -> {
                    holder.binding.tvOrderStatu.apply {
                        text = orderEntity.orderMainInfoDTO?.orderStatusMark ?: "退款中"
                    }
                }
            }
            holder.binding.btOrderDelete.setRepeatClickListener(ButtonClick(orderEntity))
            holder.binding.btOrderExtendReceipt.setRepeatClickListener(ButtonClick(orderEntity))
            holder.binding.btOrderComfirmReceipt.setRepeatClickListener(ButtonClick(orderEntity))
            holder.binding.btOrderComfirmPay.setRepeatClickListener {
                onPayClickListener(orderEntity.orderMainInfoDTO?.orderCode ?: "")
            }
            holder.binding.btOrderShowDetail.setRepeatClickListener(ButtonClick(orderEntity))
        }

        holder.itemView.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.onlineOrderDetailActivity)
                .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderMainInfoDTO?.orderCode)
                .navigation()
        }
    }

    inner class ButtonClick(private var itemData: OrderNewListResponseX.DataBean) : View.OnClickListener {
        override fun onClick(v: View?) {
            when (v?.id) {
                R.id.bt_order_show_detail -> {
                    ARouter.getInstance().build(Router.ActivityScope.onlineOrderDetailActivity)
                        .withString(CommonConstant.BundleKey.ORDERNO, itemData.orderMainInfoDTO?.orderCode).navigation()
                }

                R.id.bt_request_invoice -> {
                    //补开发票
                    itemData.orderMainInfoDTO?.orderCode?.let {
                        OrderDialogHelper.showSelectInvoice(
                            when (context) {
                                is FragmentActivity -> {
                                    context.supportFragmentManager
                                }

                                is Fragment -> {
                                    context.childFragmentManager
                                }

                                else -> {
                                    null
                                }
                            }, it, windowHeight = windowHeight
                        )
                    }
                }

                R.id.bt_order_edit_invoice -> {
                    //修改发票
                    itemData.orderMainInfoDTO?.orderCode?.let {
                        OrderDialogHelper.showSelectInvoice(
                            when (context) {
                                is FragmentActivity -> {
                                    context.supportFragmentManager
                                }

                                is Fragment -> {
                                    context.childFragmentManager
                                }

                                else -> {
                                    null
                                }
                            }, it, isModify = true, windowHeight = windowHeight
                        )
                    }
                }

                R.id.bt_order_delete -> {//删除订单
                    OrderDialogFragmentHelper.showQuitDialog(this@OnlineOrderListAdapter.context, "确认删除该订单？") {
                        onDeleteOrderClickListener(itemData.orderMainInfoDTO?.orderCode ?: "")
                    }
                }

                R.id.bt_order_extend_receipt -> {//延长收货
                    OrderDialogFragmentHelper.showQuitDialog(this@OnlineOrderListAdapter.context, "确认延长收货？") {
                        onExtendReceiptTimeOrderClickListener(itemData.orderMainInfoDTO?.orderCode ?: "")
                    }
                }

                R.id.bt_order_comfirm_receipt -> {//确认收货
                    OrderDialogFragmentHelper.showQuitDialog(this@OnlineOrderListAdapter.context, "确认收货？") {
                        onConfirmOrderClickListener(itemData.orderMainInfoDTO?.orderCode ?: "")
                    }
                }

                R.id.bt_order_comfirm_pay -> {
                    //确认支付
                    onPayClickListener(itemData.orderMainInfoDTO?.orderCode ?: "")
                }

                else -> {
                }
            }
        }
    }

    inner class BookHolder(val binding: LibOrderFragmentListItemBinding) : RecyclerView.ViewHolder(binding.root)
}