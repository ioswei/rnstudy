package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.user.bean.UserIntegralOrderBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralSuccessfullyDetailItemBinding

/**
 * 积分兑换成功详情
 */
class PersonalIntegralSuccessfullyDetailAdapter() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var context: Context? = null

    private var arrayList: MutableList<Any> = mutableListOf()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserAdapterPersonalIntegralSuccessfullyDetailItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val orderBean = arrayList[position] as UserIntegralOrderBean
            val orderCode = orderBean.orderCode
            val orderCreateTime = orderBean.createTime
            val integralNum = orderBean.consumeIntegralAmount
            val orderDetailBeans = orderBean.userIntegralOrderDetailDTOList
            val orderDetailBean = if (orderDetailBeans?.size ?: 0 > 0) {
                orderDetailBeans?.get(0)
            } else {
                null
            }
            val name = orderDetailBean?.appShowName
            val imageUrl = orderDetailBean?.skuImageUrl
            val count = orderDetailBean?.amount

            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemCover.setImageUrl(
                url = imageUrl,
                localDrawableRes = R.mipmap.lib_framework_pld_book_corner,
                spuType = 1
            )
            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemProductName.text = name
            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemProductIntegral.text = "$integralNum 积分"
            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemProductCount.text = "x$count"

            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemOrderId.text = orderCode
            holder.binding.libUserPersonalIntegralSuccessfullyDetailItemTime.text = orderCreateTime
        }

    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun clear() {
        this.arrayList.clear()
    }

    fun addAllData(
        mList: MutableList<UserIntegralOrderBean>
    ) {
        clear()
        this.arrayList.addAll(mList)
        this.notifyDataSetChanged()
    }

    inner class ViewHolder(var binding: LibUserAdapterPersonalIntegralSuccessfullyDetailItemBinding) :
        RecyclerView.ViewHolder(binding.root)


}