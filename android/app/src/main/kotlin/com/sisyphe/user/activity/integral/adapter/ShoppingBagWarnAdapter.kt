package com.sisyphe.user.activity.integral.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagWarnListResponse
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.databinding.LibUserShoppingBagWarnItemBinding
import javax.inject.Inject

/**
 *  购物袋警告列表
 */
class ShoppingBagWarnAdapter @Inject constructor() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mListData =
        arrayListOf<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>()
    private var context: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val itemBinding = LibUserShoppingBagWarnItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ShoppingBagViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val shoppingBagListInfo = mListData[position]
        if (holder is ShoppingBagViewHolder) {
            //封面
            if (context != null) {
                shoppingBagListInfo.productImgList.let {
                    if (it.size > 0) {
                        Glide.with(context!!)
                            .load(it[0])
                            .apply(RequestOptions().centerCrop())
                            .transform(RoundedCorners(4.roundPx()))
                            .into(holder.binding.libUserShoppingBagWarnItemCheckCover)
                    }
                }
            }

            //标题
            holder.binding.libUserShoppingBagWarnItemTitle.text = shoppingBagListInfo.productName

            //辅助信息
            holder.binding.libUserShoppingBagWarnItemContent.text = shoppingBagListInfo.tooltipMsg

            //积分显示
            holder.binding.libUserShoppingBagWarnItemIntegral.text =
                String.format("%s积分", shoppingBagListInfo.stateInfoDTO?.needValue)

            val maxNum = shoppingBagListInfo.stateInfoDTO?.userLeftAmount ?: 0
            var nowChooseMaxCount = shoppingBagListInfo.number

            if (nowChooseMaxCount > maxNum) {
                nowChooseMaxCount = maxNum
                shoppingBagListInfo.number = maxNum
            }

            //如果超过了最大数量，则显示最大数量
            holder.binding.libUserShoppingBagItemStepView.setMax(maxNum)

            //计量器数量
            holder.binding.libUserShoppingBagItemStepView.setOnCounterListener(
                onSub = {
                },
                onAdd = {

                },
                onActiveEdit = { count ->
                    shoppingBagListInfo.number = count
                }
            )
            holder.binding.libUserShoppingBagItemStepView.text(nowChooseMaxCount)


            if (position == mListData.size - 1) {
                holder.binding.libUserShoppingBagWarnItemLine.visibility = View.GONE
            }

        }
    }


    override fun getItemCount(): Int {
        return mListData.size
    }

    fun setContext(context: Context) {
        this.context = context
    }

    fun clearData() {
        this.mListData.clear()
        notifyDataSetChanged()
    }

    fun removeSingleData(position: Int) {
        this.mListData.removeAt(position)
        notifyDataSetChanged()
    }

    fun insertData(
        arrayList: MutableList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>,
        clearOld: Boolean = false
    ) {
        this.mListData.apply {
            if (clearOld) {
                clear()
            }
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun getShoppingBagCount(): ArrayList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo> {
        return mListData
    }

    fun clear() {

    }

    //购物袋holder
    inner class ShoppingBagViewHolder(var binding: LibUserShoppingBagWarnItemBinding) :
        RecyclerView.ViewHolder(binding.root)


}