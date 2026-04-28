package com.sisyphe.mirror.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.framework.view.SisypheBookCover
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import java.util.Locale

class StoreDynamicProductAdapter(
    private val mContext: Context,
    private var mProductBeans: MutableList<GoodsEntity>,
    private val storeCurrentCode: String?,
    private val cardPosition: Int?
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "镜像店动态页"

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val coverImageView: SisypheBookCover = itemView.findViewById(R.id.lib_mirror_dynamic_cover)
        val titleView: TextView = itemView.findViewById(R.id.lib_mirror_dynamic_title)
        val priceView: TextView = itemView.findViewById(R.id.lib_mirror_dynamic_rmb_price)
        val priceStartTagView: TextView = itemView.findViewById(R.id.lib_mirror_dynamic_rmb_price_start_tag)
        val flowlayout: FlowLayout = itemView.findViewById(R.id.lib_mirror_product_activity)
        val productLabel: TextView = itemView.findViewById(R.id.lib_mirror_product_label)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun notifyData(beans: MutableList<GoodsEntity>) {
        mProductBeans = beans
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LayoutInflater.from(mContext).inflate(R.layout.lib_mirror_adapter_dynamic_product, parent, false))
    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    @SuppressLint("UseCompatLoadingForDrawables", "ClickableViewAccessibility")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val mHolder: ViewHolder = holder as ViewHolder
        //下标越界直接跳出
        if (mProductBeans.size <= position) {
            return
        }
        //-商品名称取前端展示名称，若没有前端展示名称就取商品本身的名称
        //-图片取值：取商品的app封面图
        val productBean = mProductBeans[position]
        val coverImageUrl = productBean.appImgUrl
        val productName = productBean.appShowName
        val minSalePrice = productBean.minSalePrice
        val salePrice = productBean.salePrice

        val spuType = productBean.spuType
        val spuCode = productBean.spuCode

        val advName = productBean.operatorAdvertise //运营广告

        // 活动标签
        ProductActivityUtil.setProductActivities(
            mHolder.flowlayout,
            productBean.goodsActivityDTOS
        )

        holder.coverImageView.setImageUrl(
            url = coverImageUrl,
            localDrawableRes = null,
            spuType = spuType
        )

        mHolder.titleView.text = productName

        // 商城首页-筛选分类-显示商品标签
        if (advName == null || "" == advName) {
            mHolder.productLabel.visibility = View.GONE
        } else {
            mHolder.productLabel.visibility = View.VISIBLE
            mHolder.productLabel.text = advName
        }

        mHolder.priceStartTagView.visibility = View.GONE
        when (spuType) {
            1, 4 -> {
                mHolder.priceView.text = String.format(Locale.CHINA, "%.2f", salePrice)
            }

            3 -> {
                mHolder.priceView.text = String.format(Locale.CHINA, "%.2f", minSalePrice)
            }
        }

        mHolder.itemView.setRepeatClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                storeCode = storeCurrentCode ?: "",
                sourceFrom = sourceName,
                isGift = 1 == productBean.openSearch
            )
        }
    }
}