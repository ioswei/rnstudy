package com.sisyphe.order.activity.shopping.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActivityCombinePreviewFooterBinding
import com.sisyphe.mobile.databinding.LibOrderActivityCombinePreviewHeaderBinding
import com.sisyphe.mobile.databinding.LibOrderActivityCombinePreviewItemBinding
import com.sisyphe.mobile.databinding.LibOrderActivityProductPreviewItemBinding
import com.troy.Trojan

class ProductPreviewAdapter(val mContext: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mProductBeans: MutableList<ProductBean> = mutableListOf()

    private var confirmFrom: Int = 0

    override fun getItemViewType(position: Int): Int {
        return mProductBeans[position].previewType
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> ProductViewHolder(LibOrderActivityProductPreviewItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            1 -> CombineHeaderViewHolder(LibOrderActivityCombinePreviewHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            3 -> CombineFooterViewHolder(LibOrderActivityCombinePreviewFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            else -> CombineViewHolder(LibOrderActivityCombinePreviewItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun getItemCount(): Int {
        return mProductBeans.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val productBean = mProductBeans[position]
        when (holder) {
            is ProductViewHolder -> {
                renderProduct(holder, productBean)
            }

            is CombineHeaderViewHolder -> {
                holder.binding.libOrderActivityCombinePreviewTitle.text = productBean.skuName
                holder.binding.libOrderActivityCombinePreviewCount.text = String.format("x%d", productBean.quantity)
            }

            is CombineFooterViewHolder -> {
                holder.binding.libOrderActivityCombinePreviewPrice.text = productBean.price ?: "0.0"
            }

            is CombineViewHolder -> {
                renderCombination(holder, productBean, position)
            }
        }
    }

    private fun renderProduct(mHolder: ProductViewHolder, productBean: ProductBean) {
        val titleName = productBean.appShowName.ifEmpty {
            productBean.spuName.ifEmpty { productBean.skuName }
        }
        //名称spuName
        var authorName = productBean.authorAdapter.appendAuthorName()
        var coverImageUrl = productBean.imgUrl//封面
        val count = productBean.quantity.coerceAtMost(productBean.stockAmount)//数量
        var price = productBean.showPrice//sku价格
        var property = productBean.skuProperty//所选参数
        val type = productBean.spuType////0书，1非书
        val isAdvanceSale = productBean.isAdvanceSale//是否预售
        var pressName = ""
        if (productBean.pressInfo != null) {
            pressName = productBean.pressInfo?.pressName ?: ""
        }

        when (confirmFrom) {
            2 -> {// 满赠商品
                if (productBean.giftTypeEnum == "COUPON" ||
                    productBean.giftTypeEnum == "GIVE_AWAY" ||
                    productBean.giftTypeEnum == "QUALIFICATION_CODE"
                ) {// 激励商品
                    mHolder.binding.libOrderActivityProductPreviewCoverImage.setImageUrl(
                        url = null,
                        localDrawableRes = R.drawable.lib_framework_pld_order_excitation_coupon,
                        spuType = 0
                    )
                    mHolder.binding.libOrderActivityProductPreviewCoverImage.setShowPresale(false)
                    mHolder.binding.libOrderActivityProductPreviewCount.text = String.format("x%s", productBean.quantity.toString())
                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPrice.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPriceSymbol.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewTitle.apply {
                        text = productBean.comboName
                        maxLines = if (mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility == View.VISIBLE || type == 3) 1 else 2
                    }
                } else {
                    val sku = productBean.skus?.get(0) ?: SkuEntity()
                    coverImageUrl = sku.imgUrl
                    property = sku.primaryProperty

                    mHolder.binding.libOrderActivityProductPreviewCoverImage.apply {
                        setImageUrl(
                            url = coverImageUrl,
                            localDrawableRes = null,
                            spuType = type ?: 1
                        )
                        setShowStyleTwo(type ?: 1)
                    }
                    mHolder.binding.libOrderActivityProductPreviewCoverImage.setShowPresale(false)
                    mHolder.binding.libOrderActivityProductPreviewCount.text = String.format("x%s", productBean.quantity.toString())

                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPrice.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPriceSymbol.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility = View.GONE
                    if ((productBean.goodsAggList?.size ?: 0) > 0) {
                        //所选参数
                        property = productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }?.let {
                            if (it.isNotEmpty()) {
                                it[0].aggregateName ?: ""
                            } else {
                                ""
                            }
                        }
                    }
                    mHolder.binding.libOrderActivityProductPreviewSelectCategory.apply {
                        visibility = if (!property.isNullOrEmpty()) View.VISIBLE else View.GONE
                        text = property
                    }
                    mHolder.binding.libOrderActivityProductPreviewTitle.apply {
                        text = titleName
                        maxLines = if (mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility == View.VISIBLE || type == 3) 1 else 2
                    }
                }
            }

            else -> {
                mHolder.binding.libOrderActivityProductPreviewPrice.visibility = View.VISIBLE
                mHolder.binding.libOrderActivityProductPreviewPriceSymbol.visibility = View.VISIBLE
                // 作者信息
                if (authorName.isEmpty()) {
                    authorName = productBean.authorAdapter.appendAuthorName()
                }
                if (type == 1) {//1书，3非书
                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.VISIBLE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.VISIBLE
                } else if (type == 3) {
                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.GONE
                }
                // 1正常商品 2换购商品 3满赠商品
                when (productBean.goodsType) {
                    2 -> {
                        price = productBean.redeemPrice
                        mHolder.binding.libOrderRedeemPrice.visibility = View.VISIBLE
                    }

                    else -> {
                        mHolder.binding.libOrderRedeemPrice.visibility = View.GONE
                    }
                }

                mHolder.binding.libOrderActivityProductPreviewCoverImage.apply {
                    setImageUrl(
                        url = coverImageUrl,
                        localDrawableRes = null,
                        spuType = type ?: 1
                    )
                    setShowStyleTwo(type ?: 1)
                }
                mHolder.binding.libOrderActivityProductPreviewCoverImage.setShowPresale(isAdvanceSale)
                mHolder.binding.libOrderActivityProductPreviewAuthor.text = authorName
                mHolder.binding.libOrderActivityProductPreviewPress.text = pressName
                mHolder.binding.libOrderActivityProductPreviewPrice.text = price
                if ((productBean.goodsAggList?.size ?: 0) > 0) {
                    //所选参数
                    property = productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }?.let {
                        if (it.isNotEmpty()) {
                            it[0].aggregateName ?: ""
                        } else {
                            ""
                        }
                    }
                }
                mHolder.binding.libOrderActivityProductPreviewSelectCategory.apply {
                    visibility = if (!property.isNullOrEmpty()) View.VISIBLE else View.GONE
                    text = property
                }
                mHolder.binding.libOrderActivityProductPreviewTitle.apply {
                    text = titleName
                    maxLines = if (mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility == View.VISIBLE || type == 3) 1 else 2
                }
                mHolder.binding.libOrderActivityProductPreviewCount.text = String.format("x%s", count.toString())
            }
        }
    }

    private fun renderCombination(mHolder: CombineViewHolder, productBean: ProductBean, position: Int) {
        val titleName = productBean.appShowName.ifEmpty {
            productBean.spuName.ifEmpty { productBean.skuName }
        }//名称spuName
        var authorName = productBean.authorStr
        var coverImageUrl = productBean.imgUrl//封面
        val count = productBean.optionalNum//数量
        var property = productBean.skuProperty//所选参数
        val type = productBean.spuType////0书，1非书
        val isAdvanceSale = productBean.isAdvanceSale//是否预售
        var pressName = ""
        if (productBean.pressInfo != null) {
            pressName = productBean.pressInfo?.pressName ?: ""
        }

        trojan.debug("position: $position")
        trojan.debug("image: ${productBean.imgUrl}")
        trojan.debug("skuProperty: ${productBean.skuProperty}")
        trojan.debug("name: ${productBean.spuName} - ${productBean.skuName}")
        trojan.debug("---------------------")

        when (confirmFrom) {
            2 -> {
                // 满赠商品
                val sku = productBean.skus?.get(0) ?: SkuEntity()
                coverImageUrl = sku.imgUrl
                property = sku.primaryProperty

                mHolder.binding.libOrderActivityProductPreviewTitle.text = titleName

                mHolder.binding.libOrderActivityProductPreviewCoverImage.apply {
                    setImageUrl(url = coverImageUrl, localDrawableRes = null, spuType = type ?: 1)
                    setShowStyleTwo(type ?: 1)
                }
                mHolder.binding.libOrderActivityProductPreviewCoverImage.setShowPresale(false)
                mHolder.binding.libOrderActivityProductPreviewCount.text = String.format("x%s", productBean.quantity.toString())

                mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.GONE
                mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.GONE
                mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility = View.GONE
                if ((productBean.goodsAggList?.size ?: 0) > 0) {
                    //所选参数
                    property = productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }?.let {
                        if (it.isNotEmpty()) {
                            it[0].aggregateName ?: ""
                        } else {
                            ""
                        }
                    }
                }
                mHolder.binding.libOrderActivityProductPreviewSelectCategory.apply {
                    visibility = if (!property.isNullOrEmpty()) View.VISIBLE else View.GONE
                    text = property
                }
            }

            else -> {
                // 作者信息
                if (authorName.isEmpty()) {
                    authorName = productBean.authorAdapter.appendAuthorName()
                }
                if (type == 1) {//1书，3非书
                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.VISIBLE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.VISIBLE
                } else if (type == 3) {
                    mHolder.binding.libOrderActivityProductPreviewAuthor.visibility = View.GONE
                    mHolder.binding.libOrderActivityProductPreviewPress.visibility = View.GONE
                }

                mHolder.binding.libOrderActivityProductPreviewCoverImage.apply {
                    setImageUrl(url = coverImageUrl, localDrawableRes = null, spuType = type ?: 1)
                    setShowStyleTwo(type ?: 1)
                }
                mHolder.binding.libOrderActivityProductPreviewCoverImage.setShowPresale(isAdvanceSale)
                mHolder.binding.libOrderActivityProductPreviewTitle.maxLines = if (!property.isNullOrEmpty() && type == 3) 1 else 2
                mHolder.binding.libOrderActivityProductPreviewAuthor.text = authorName
                mHolder.binding.libOrderActivityProductPreviewPress.text = pressName
                if ((productBean.goodsAggList?.size ?: 0) > 0) {
                    //所选参数
                    property = productBean.goodsAggList?.filter { goodsAggEntity -> goodsAggEntity.skuCode == productBean.skuId }?.let {
                        if (it.isNotEmpty()) {
                            it[0].aggregateName ?: ""
                        } else {
                            ""
                        }
                    }
                }
                mHolder.binding.libOrderActivityProductPreviewSelectCategory.apply {
                    visibility = if (!property.isNullOrEmpty()) View.VISIBLE else View.GONE
                    text = property
                }
                mHolder.binding.libOrderActivityProductPreviewTitle.apply {
                    text = titleName
                    maxLines = if (mHolder.binding.libOrderActivityProductPreviewSelectCategory.visibility == View.VISIBLE || type == 3) 1 else 2
                }
                mHolder.binding.libOrderActivityProductPreviewCount.text = String.format("x%s", count.toString())
            }
        }
    }

    inner class ProductViewHolder(val binding: LibOrderActivityProductPreviewItemBinding) : RecyclerView.ViewHolder(binding.root)
    inner class CombineHeaderViewHolder(val binding: LibOrderActivityCombinePreviewHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    inner class CombineViewHolder(val binding: LibOrderActivityCombinePreviewItemBinding) : RecyclerView.ViewHolder(binding.root)
    inner class CombineFooterViewHolder(val binding: LibOrderActivityCombinePreviewFooterBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 外部设置购物车数据
     * */
    @SuppressLint("NotifyDataSetChanged")
    fun setData(productBeans: MutableList<ProductBean>, confirmfrom: Int) {
        if (productBeans.size == 0) {
            return
        }
        mProductBeans = productBeans
        confirmFrom = confirmfrom
        notifyDataSetChanged()
    }

}

