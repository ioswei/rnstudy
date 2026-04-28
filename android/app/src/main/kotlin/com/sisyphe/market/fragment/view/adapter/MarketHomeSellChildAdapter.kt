package com.sisyphe.market.fragment.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.pojo.market.entity.ProductInfo
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeSellItemChildBinding
import com.sisyphe.toolkit.roundPx
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale
import javax.inject.Inject

/**
 * 商城首页-营销（促销）活动楼层-商品适配器
 */
class MarketHomeSellChildAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<ProductInfo>()
    private var floorName: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketHomeSellItemChildBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        if (holder is ViewHolder) {
            val item = mItems[position]

            holder.binding.libMarketHomeSellItemChildProductCoverCl.apply {
                if (item.spuType == 3) {
                    setCornerRadius(4.roundPx())
                } else {
                    setCornerRadius(0.roundPx())
                }
            }

            holder.binding.libMarketHomeSellItemChildProductCover.apply {
                val mLayoutParams = layoutParams
                if (item.spuType == 3) {
                    mLayoutParams.width = 112f.roundPx()
                    mLayoutParams.height = 112f.roundPx()
                } else {
                    mLayoutParams.width = 76f.roundPx()
                    mLayoutParams.height = 112f.roundPx()
                }
                layoutParams = mLayoutParams
                loadSrcImage(
                    url = item.appImgUrl,
                    placeResource = R.mipmap.lib_framework_pld_book_corner,
                    errorResource = R.mipmap.lib_framework_pld_book_corner
                )
            }

            holder.binding.libMarketHomeSellItemChildSalePrice.text = String.format(Locale.CHINA, "%.2f", item.discountPrice)
            holder.binding.libMarketHomeSellItemChildSaleCrossPrice.apply {
                text = String.format(Locale.CHINA, "%.2f", item.standardPrice)
            }
            holder.binding.root.setRepeatClickListener {
                //埋点处理
                trackLambda("OnlineStorePagePromoteAreaFloorGoodsCardClick") {
                    buildJsonObject {
                        put("FloorName", floorName)
                        put("GoodsSpuCode", item.spuCode)
                        put("GoodsSpuName", item.appShowName)
                        put("DisplaySortNo", position + 1)
                    }
                }
                jumpGoodsDetails(
                    spuCode = item.spuCode,
                    sourceFrom = "商城"
                )
            }
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<ProductInfo>, floorName: String) {
        this.floorName = floorName
        mItems.clear()
        if (items != null) {
            mItems.addAll(items)
            notifyDataSetChanged()
        }
    }

    inner class ViewHolder(val binding: LibMarketHomeSellItemChildBinding) :
        RecyclerView.ViewHolder(binding.root)
}