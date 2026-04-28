package com.sisyphe.market.fragment.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.market.entity.Config
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeKingBannerItemBinding
import javax.inject.Inject

/**
 * 文创馆金刚区Adapter
 */
class MarketHomeKingBannerAdapter @Inject constructor(val block: (Int, Config) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var arrayList: MutableList<Config> =
        mutableListOf()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketHomeKingBannerItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        if (holder is ViewHolder) {
            val itemBean = arrayList[position]
            val title = itemBean.name
            val imgUrl = itemBean.imgUrl

            holder.binding.libMarketHomeKingContainerItemName.text =
                title

            holder.binding.libMarketHomeKingContainerItemImage.loadSrcImage(
                url = imgUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld
            )

            holder.itemView.setRepeatClickListener {
                // 金刚区跳转对应页面
                block.invoke(position, itemBean)
            }
        }
    }


    fun setData(list: MutableList<Config>) {
        this.arrayList.clear()
        this.arrayList.addAll(list)
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: LibMarketHomeKingBannerItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}