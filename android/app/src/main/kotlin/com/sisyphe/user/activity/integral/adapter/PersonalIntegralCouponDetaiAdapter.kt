package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.user.bean.IntegralProductBaseInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralDetailItemCouponIntroduceBinding

/**
 * 积分兑换券包详情
 */
class PersonalIntegralCouponDetaiAdapter() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var arrayList: MutableList<Any> = mutableListOf()
    private var context: Context? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserAdapterPersonalIntegralDetailItemCouponIntroduceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val productBaseInfo = arrayList[position] as IntegralProductBaseInfoEntity
        if (holder is ViewHolder) {
            val imageUrl = productBaseInfo.imgUrl
            val description = productBaseInfo.description

            holder.binding.libUserPersonalIntegralCouponDetailItemCover.loadSrcImage(
                url = imageUrl ?: "",
                placeResource = R.drawable.lib_user_ic_coupon,
                errorResource = R.drawable.lib_user_ic_coupon,
            )
            if (imageUrl == null || imageUrl == "") {
                holder.binding.libUserPersonalIntegralCouponDetailItemCoverView.visibility = View.GONE
            } else {
                holder.binding.libUserPersonalIntegralCouponDetailItemCoverView.visibility = View.VISIBLE
            }

            holder.binding.libUserPersonalIntegralCouponDetailItemRuleContent.text = description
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
        mList: MutableList<IntegralProductBaseInfoEntity>
    ) {
        this.arrayList.addAll(mList)
        this.notifyDataSetChanged()
    }

    inner class ViewHolder(var binding: LibUserAdapterPersonalIntegralDetailItemCouponIntroduceBinding) :
        RecyclerView.ViewHolder(binding.root)

}