package com.sisyphe.order.activity.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.view.SisypheBookCover
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.R

class ApplyAfterSaleProductPreviewAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mProductBeans: MutableList<out Any> = mutableListOf()

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mIvCoverImage: SisypheBookCover? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_cover_image)//商品图片
        var mTvTtitle: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_title)//标题
        var mTvAutor: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_author)//作者（与参数选择互斥）
        var mTvPress: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_press)//出版社（与参数选择互斥）
        var mTvSelectCategory: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_select_category)//参数选择（与作者互斥）
        var mTvRedeem: TextView? =
            itemView.findViewById(R.id.lib_order_redeem_price)//单价（同划价一同显示，与失效互斥）
        var mTvPrice: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_price)//单价（同划价一同显示，与失效互斥）
        var mTvCount: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_count)//数量
        var mTvPriceSymbol: TextView? =
            itemView.findViewById(R.id.lib_order_activity_product_preview_price_symbol)//数量
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.lib_order_activity_product_preview_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val mHolder: ViewHolder = holder as ViewHolder
        val productBean = mProductBeans[position] as OrderProductEntity

        val titleName = productBean.appShowName
        val authorName = productBean.authorAdapter.appendAuthorName()
        val coverImageUrl = productBean.skuImageUrl
        val count = productBean.quantity
        val price = productBean.originalPrice.toFloat()
        val property = productBean.skuAttribute//所选参数
        val type = productBean.skuType////0书，1非书
        val isAdvanceSale = productBean.isPresell//是否预售
        val pressName = productBean.publisher

        mHolder.mTvPrice?.visibility = View.VISIBLE
        mHolder.mTvPriceSymbol?.visibility = View.VISIBLE

        if (type == 1) {//1书，3非书
            mHolder.mTvAutor?.visibility = View.VISIBLE
            mHolder.mTvPress?.visibility = View.VISIBLE
            mHolder.mTvSelectCategory?.visibility = View.GONE
        } else if (type == 3) {
            mHolder.mTvAutor?.visibility = View.GONE
            mHolder.mTvPress?.visibility = View.GONE
            mHolder.mTvSelectCategory?.visibility = View.VISIBLE
        }
        mHolder.mTvRedeem?.visibility = View.GONE

        mHolder.mIvCoverImage?.apply {
            setImageUrl(
                url = coverImageUrl,
                localDrawableRes = null,
                spuType = type
            )
            setShowStyleTwo(type)
            setShowPresale(isAdvanceSale == 1)
        }
        mHolder.mTvTtitle?.text = titleName
        mHolder.mTvAutor?.text = authorName
        mHolder.mTvPress?.text = pressName
        mHolder.mTvPrice?.text = String.format("%.2f", price)
        if (property.isNotEmpty()) {
            mHolder.mTvSelectCategory?.text = property
        } else {
            mHolder.mTvSelectCategory?.visibility = View.GONE
        }
        mHolder.mTvCount?.text = String.format("x%s", count.toString())


    }


    /**
     * 外部设置购物车数据
     * */
    fun setData(productBeans: MutableList<out Any>) {
        if (productBeans.size == 0) {
            return
        }
        mProductBeans = productBeans
        notifyItemRangeChanged(0, productBeans.size)
    }

}

