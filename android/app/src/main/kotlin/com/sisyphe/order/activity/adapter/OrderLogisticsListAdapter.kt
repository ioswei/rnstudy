package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.supertext.SuperTextView
import com.sisyphe.gaea.entity.AppOrderDeliveryDetailsEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.shopping.adapter.ConfirmOrderProductAdapter
import com.sisyphe.order.bean.OrderChangeType

class OrderLogisticsListAdapter(
    private val context: Context,
    private val isShowPress: Boolean = true,
    private val onBlock: ((Int, String) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<AppOrderDeliveryDetailsEntity>()

    private val packageInfoNoList = arrayListOf<String>()

    private val orderDetailV2DTOList = mutableListOf<OrderProductEntity>()

    private val params: HashMap<Int, ConfirmOrderProductAdapter> = HashMap()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LayoutInflater.from(parent.context).inflate(R.layout.lib_order_adapter_logistics_list, parent, false))
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val appOrderDeliveryDetails = arrayList[position]

            /**
             * 包裹是否改签
             */
            if (appOrderDeliveryDetails.isChange == OrderChangeType.YES.name) {
                holder.endorseTextView.visibility = View.VISIBLE
            } else {
                holder.endorseTextView.visibility = View.GONE
            }

            appOrderDeliveryDetails.detailsRunningWaterDTOS[0].let { lastOrderStatus ->
                holder.statusTextView.text = "待发货"
                holder.codeTextView.visibility = View.GONE
                when (lastOrderStatus.deliveryType) {
                    "CREATE_ORDER" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_make)
                    }

                    "TASK_CREATE_SUCCESS" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_package)
                    }

                    "INVALID_ING" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_make)
                    }

                    "INVALID_SUCCESS_SYSTEM" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_sure)
                    }

                    "INVALID_SUCCESS_USER" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_sure)
                    }

                    "INVALID_FAIL" -> {
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_cancel)
                    }

                    else -> {
                        // 有物流跟踪信息
                        holder.statusTextView.text = "已发货"
                        holder.codeTextView.visibility = View.VISIBLE
                        holder.codeTextView.text = String.format(
                            "%s：%s",
                            appOrderDeliveryDetails.orderLogisticsEntity?.logisticsCompanyName,
                            appOrderDeliveryDetails.packageInfoNo
                        )
                        holder.status.setLeftDrawable(R.mipmap.lib_order_ic_list_logistics_transport)
                    }
                }

                holder.status.text = lastOrderStatus.content
            }

            holder.countTextView.text = "共${appOrderDeliveryDetails.deliverTotalAmount}件"

            val mAdapter = getAdapterCache(position, appOrderDeliveryDetails)
            holder.productList.apply {
                if (layoutManager !is LinearLayoutManager) {
                    layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                }
                adapter = mAdapter
            }
            mAdapter?.notifyDataSetChanged()

            holder.countTextView.setRepeatClickListener {
                onBlock?.invoke(position, appOrderDeliveryDetails.packageInfoNo ?: "")
//                if(packageInfoNoList.size > position){
//                    onBlock?.invoke(position, packageInfoNoList[position])
//                }else{
//                    onBlock?.invoke(position, "")
//                }
//                try {
//                    onBlock?.invoke(position, packageInfoNoList[position])
//                } catch (ignore: Exception) {
//                }
            }
            holder.cover.setRepeatClickListener {
                onBlock?.invoke(position, appOrderDeliveryDetails.packageInfoNo ?: "")
//                if(packageInfoNoList.size > position){
//                    onBlock?.invoke(position, packageInfoNoList[position])
//                }else{
//                    onBlock?.invoke(position, "")
//                }
//                try {
//                    onBlock?.invoke(position, packageInfoNoList[position])
//                } catch (ignore: Exception) {
//                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setData(
        productBeans: List<AppOrderDeliveryDetailsEntity>,
        logisticsEntityList: List<LogisticsEntity>?,
        orderDetailV2DTOList: List<OrderProductEntity>?
    ) {
        this.arrayList.apply {
            clear()
            addAll(productBeans)
        }

//        logisticsEntityList?.pick {
//            this.packageInfoNoList.add(it.packageInfoNo ?: "")
//        }

        this.orderDetailV2DTOList.apply {
            clear()
            orderDetailV2DTOList?.let { addAll(it) }
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    private fun getAdapterCache(position: Int, item: AppOrderDeliveryDetailsEntity): ConfirmOrderProductAdapter? {
        return if (params[position] != null) {
            params[position]?.setData(item.orderDetailV2DTOList, false)
            params[position]
        } else {
            val data = mutableListOf<OrderProductEntity>()
            item.orderLogisticsDetailDTOS.forEach { orderLogisticsDetailDTO ->
                data.addAll(orderDetailV2DTOList.filter { orderLogisticsDetailDTO.businessDetailId == it.id })
            }
            val adapter = ConfirmOrderProductAdapter(isShowPress = isShowPress) {}
//            adapter.setData(item.orderDetailV2DTOList, false)
            adapter.setData(data, false)
            params[position] = adapter
            adapter
        }
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cover: View = itemView.findViewById(R.id.lib_order_logistics_list_cover)
        val statusTextView: TextView = itemView.findViewById(R.id.lib_order_logistics_status_text)
        val codeTextView: TextView = itemView.findViewById(R.id.lib_order_logistics_code_text)
        val status: SuperTextView = itemView.findViewById(R.id.lib_order_logistics_status)
        val productList: RecyclerView = itemView.findViewById(R.id.lib_order_logistics_products)
        val countTextView: TextView = itemView.findViewById(R.id.lib_order_logistics_count)
        val endorseTextView: SuperTextView = itemView.findViewById(R.id.lib_order_logistics_endorse)
    }
}