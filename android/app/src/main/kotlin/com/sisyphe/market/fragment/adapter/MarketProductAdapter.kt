package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketFragmentMainPickProductItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

/**
 * 商城商品列表
 */
class MarketProductAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "商城页"

    private val mProductBeans: MutableList<GoodsEntity> = mutableListOf()

    /**
     * 在哪个界面使用
     * 1 商城首页底部-推荐好物
     */
    var from: Int = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(
            LibMarketFragmentMainPickProductItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )

    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mProductBeans.size <= 0) {
            return
        }
        if (holder is MyViewHolder) {
            val tvProductName = holder.binding.libMarketFragmentMainPickProductName
            val ivProductCover = holder.binding.libMarketFragmentMainPickProductCover
            val tvProductLabelModel = holder.binding.libMarketFragmentMainPickProductLabelModel
            val tvProductLabel = holder.binding.libMarketFragmentMainPickProductLabel
            val tvProductPrice = holder.binding.libMarketFragmentMainPickProductPrice

            val productInfo = mProductBeans[position]

            // 活动标签
            ProductActivityUtil.setProductActivities(
                holder.binding.libMarketProductActivity,
                productInfo.goodsActivityDTOS
            )

            val productName = productInfo.appShowName
            tvProductName.text = productName
            val imageUrl = productInfo.appImgUrl
            val spuType = productInfo.spuType //0书1非书

            val spuCode = productInfo.spuCode
            val isSelection = productInfo.isSelection ?: false
            val salePrice = productInfo.salePrice //普通

            val advName = productInfo.operatorAdvertise //运营广告

            val minSalePrice = productInfo.minSalePrice
            val maxSalePrice = productInfo.maxSalePrice

            val preSale = productInfo.spuAdvanceSale //预售态0非预售1部分预售2全部预售
            val tag = if (ivProductCover.tag == null) null else (ivProductCover.tag as String)
            if (tag != imageUrl) {
                ivProductCover.tag = imageUrl
                //设置图片
                ivProductCover.setImageUrl(
                    url = imageUrl,
                    localDrawableRes = null,
                    spuType = spuType
                )
            }
            ivProductCover.setShowPresale(preSale != 0)

            // 商城首页-筛选分类-显示商品标签
            if (advName == null || "" == advName) {
                tvProductLabelModel.visibility = View.GONE
            } else {
                tvProductLabelModel.visibility = View.VISIBLE
                tvProductLabel.text = advName
            }
            if (isSelection) {
                if (productInfo.salePrices == null || productInfo.salePrices?.size == 0) {
                    tvProductPrice.text = "0.00"
                } else {
                    tvProductPrice.text = productInfo.salePrices?.get(0) ?: "0.00"
                }
            } else {
                val price = if (spuType == 1) {
                    salePrice
                } else {
                    if (minSalePrice == 0.0 && maxSalePrice == 0.0) {
                        0.0
                    } else if (0.0 < minSalePrice && minSalePrice == maxSalePrice) {
                        minSalePrice
                    } else if (0.0 < minSalePrice && 0.0 < maxSalePrice) {
                        maxSalePrice
                    } else {
                        minSalePrice
                    }
                }
                tvProductPrice.text = String.format(Locale.CHINA, "%.2f", price)
            }
            holder.itemView.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = spuCode,
                    sourceFrom = sourceName,
                    isGift = 1 == productInfo.openSearch
                )
            }
        }

    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    fun setDatas(arrayList: MutableList<GoodsEntity>?) {
        mProductBeans.clear()
        if (null != arrayList) {
            mProductBeans.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    class MyViewHolder(val binding: LibMarketFragmentMainPickProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}