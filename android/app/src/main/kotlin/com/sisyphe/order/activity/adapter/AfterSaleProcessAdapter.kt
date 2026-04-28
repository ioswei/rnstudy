package com.sisyphe.order.activity.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.gaea.entity.OrderStateEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterAfterSaleProcessBinding
import com.sisyphe.toolkit.roundPx

class AfterSaleProcessAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items: MutableList<OrderStateEntity?> = mutableListOf()
    var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibOrderAdapterAfterSaleProcessBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item: OrderStateEntity? = items[position]
            mContext?.let { setItemParams(it, itemCount, holder.binding.root) }

            holder.binding.libOrderAdapterLineLeft.visibility = View.VISIBLE
            holder.binding.libOrderAdapterGuideLeft.visibility = View.VISIBLE
            holder.binding.libOrderAdapterLineRight.visibility = View.VISIBLE
            holder.binding.libOrderAdapterGuideRight.visibility = View.VISIBLE
            when (position) {
                0 -> {
                    holder.binding.libOrderAdapterLineLeft.visibility = View.GONE
                    holder.binding.libOrderAdapterGuideLeft.visibility = View.GONE
                }
                (itemCount - 1) -> {
                    holder.binding.libOrderAdapterLineRight.visibility = View.GONE
                    holder.binding.libOrderAdapterGuideRight.visibility = View.GONE
                }
            }

            when (item?.node) {
                "AFTER_SALE_APPLY" -> {
                    /*提交申请*/
                    holder.binding.libOrderAdapterTvTitle.text = "提交申请"
                }
                "CUSTOMER_SERVICE_AUDIT" -> {
                    /*客服审核*/
                    holder.binding.libOrderAdapterTvTitle.text = "客服审核"
                }
                "GOODS_SENT_BACK" -> {
                    /*寄回商品*/
                    holder.binding.libOrderAdapterTvTitle.text = "寄回商品"
                }
                "CONFIRM_RETURN_GOODS" -> {
                    /*确认寄回*/
                    holder.binding.libOrderAdapterTvTitle.text = "确认寄回"
                }
                "AFTER_SALE_SUCCESS" -> {
                    /*售后成功*/
                    holder.binding.libOrderAdapterTvTitle.text = "售后成功"
                }
                "AFTER_SALE_FAILED" -> {
                    /*售后失败*/
                    holder.binding.libOrderAdapterTvTitle.text = "售后失败"
                }
                "AFTER_SALE_CANCEL" -> {
                    /*售后取消*/
                    holder.binding.libOrderAdapterTvTitle.text = "售后取消"
                }
                "SALE_EXCHANGE_DELIVER" -> {
                    /*换货寄出*/
                    holder.binding.libOrderAdapterTvTitle.text = "换货寄出"
                }
            }

            holder.binding.libOrderAdapterTvTitle.setTextColor(Color.parseColor("#7A7A7A"))
            when (item?.state) {
                "0" -> {
                    /*未开始*/
                    holder.binding.libOrderAdapterIvProcess.setImageResource(R.drawable.lib_order_ic_after_sale_future)
                }
                "1" -> {
                    /*已完成*/
                    holder.binding.libOrderAdapterIvProcess.setImageResource(R.drawable.lib_order_ic_after_sale_success)
                }
                "2" -> {
                    /*当前节点*/
                    holder.binding.libOrderAdapterIvProcess.setImageResource(R.drawable.lib_order_ic_after_sale_start)
                    holder.binding.libOrderAdapterTvTitle.setTextColor(Color.parseColor("#048726"))
                }
                "3" -> {
                    /*异常节点*/
                    if (item.node == "AFTER_SALE_CANCEL") {
                        /* 售后取消 */
                        holder.binding.libOrderAdapterIvProcess.setImageResource(R.drawable.lib_order_ic_after_sale_success)
                    } else {
                        /* 其它异常 */
                        holder.binding.libOrderAdapterIvProcess.setImageResource(R.drawable.lib_order_ic_after_sale_failure)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData(data: MutableList<OrderStateEntity?>?) {
        items.clear()
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    /**
     * 设置item的属性（宽度）实现横向平铺或滑动
     */
    private fun setItemParams(mContext: Context, itemSize: Int, itemView: View?) {
        if (itemSize <= 6) {
            /*处理居中*/
            val lp = itemView?.layoutParams
            lp?.width = (screenWidth - 32f.roundPx()) / itemSize
            itemView?.layoutParams = lp
        } else {
            /*0.7表示显示程度*/
            val lp = LinearLayout.LayoutParams(((mContext.resources.displayMetrics.widthPixels) / 5.7f).toInt(), ViewGroup.LayoutParams.MATCH_PARENT)
            itemView?.layoutParams = lp
        }
    }

    inner class MyViewHolder(binding: LibOrderAdapterAfterSaleProcessBinding) : RecyclerView.ViewHolder(binding.root) {
        val binding = binding
    }
}