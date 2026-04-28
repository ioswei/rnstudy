package com.sisyphe.market.dialog.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.databinding.LibMarketAdapterItemNearbyStoreBinding

/**
 * 附近门店
 */
class NearbyStoreAdapter(
    context: Context,
    private val blockJump: (NearByShopResponse.NearByShopInfo, Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mDatas = arrayListOf<NearByShopResponse.NearByShopInfo>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketAdapterItemNearbyStoreBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }


    fun setData(datas: ArrayList<NearByShopResponse.NearByShopInfo>) {
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mDatas[position]
        if (holder is ViewHolder) {
            item.run {
                holder.binding.libMarketAdapterNearbyStoreTitle.text = item.showName
                holder.binding.libMarketAdapterNearbyStoreAddr.text = item.addressDetail
                holder.binding.libMarketAdapterNearbyStoreStock.apply {
                    text = if (stock) "有现货" else "暂无库存"
                    if (stock){
                        text = "有现货"
                        setBackgroundColor_(Color.parseColor("#E7F2EB"))
                        setBackgroundPressedColor(Color.parseColor("#E7F2EB"))
                        setTextColor_(Color.parseColor("#046626"))
                        setTextColor(Color.parseColor("#046626"))
                        setTextPressedColor_(Color.parseColor("#046626"))
                    }else{
                        text = "暂无库存"
                        setBackgroundColor_(Color.parseColor("#F0F0F0"))
                        setBackgroundPressedColor(Color.parseColor("#F0F0F0"))
                        setTextColor_(Color.parseColor("#C1C1C1"))
                        setTextColor(Color.parseColor("#C1C1C1"))
                        setTextPressedColor_(Color.parseColor("#C1C1C1"))
                    }
                }
                holder.binding.libMarketAdapterNearbyStoreDistance.text =
                    if (distance < 1) "${distance * 1000}m" else "${
                        String.format(
                            "%.1f",
                            distance
                        )
                    }km"
            }

            holder.binding.root.setRepeatClickListener {
                blockJump.invoke(item, 1)
            }

            holder.binding.libMarketAdapterNearbyStoreIndoorMap.apply {
                setRepeatClickListener {
                    blockJump.invoke(item, 2)
                }
                visibility = if (item.stock) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
    }

    override fun getItemCount() = mDatas.size

    inner class ViewHolder(val binding: LibMarketAdapterItemNearbyStoreBinding) :
        RecyclerView.ViewHolder(binding.root)
}