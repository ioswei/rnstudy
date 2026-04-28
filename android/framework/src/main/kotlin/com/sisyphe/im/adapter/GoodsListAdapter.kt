package com.sisyphe.im.adapter

import android.content.Context
import android.graphics.Paint
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImAdapterGoodsItemBinding
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.im.bean.GoodsBean
import com.sisyphe.toolkit.px
import java.util.Locale

/**
 *Created by chm
 *on 2020/11/17
 */
class GoodsListAdapter(val context: Context) : RecyclerView.Adapter<GoodsListAdapter.ViewHolder>() {
    private var shopCartData = mutableListOf<ProductBean>()
    private var collectionData = mutableListOf<GoodsEntity>()

    //默认是0 购物车  1收藏
    private var type = 0
    var mOnItemClick: OnItemClickListener? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LibImAdapterGoodsItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val coverUrl: String?
        var status = false
        val title: String
        var author = ""
        var press = ""
        var price: String
        var linePrice: String
        val spuType: Int
        if (type == 0) {
            //购物车
            val productBean = shopCartData[position]
            coverUrl = productBean.imgUrl
            status = productBean.isAdvanceSale
            spuType = productBean.spuType ?: 1
            title = if (TextUtils.isEmpty(productBean.appShowName)) {
                productBean.spuName
            } else {
                productBean.appShowName
            }
            when (productBean.spuType) {
                1, 4 -> {
                    //书
                    author = shopCartData[position].authorAdapter.appendAuthorName()
                    holder.binding.libImGoodsAuthorTv.apply {
                        text = author
                        visibility = if (author.isNotEmpty()) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                    if (shopCartData[position].pressInfo != null) {
                        press = productBean.pressInfo?.pressName ?: ""
                    }
                    holder.binding.libImGoodsPressTv.apply {
                        text = press
                        visibility = View.VISIBLE
                    }
                    holder.binding.libImGoodsDescribeInfoPreferential.visibility = View.GONE

                }

                3 -> {
                    /*文创*/
                    holder.binding.libImGoodsAuthorTv.visibility = View.GONE
                    holder.binding.libImGoodsPressTv.visibility = View.GONE
                    holder.binding.libImGoodsDescribeInfoPreferential.apply {
                        visibility = if (productBean.skuProperty?.isNotEmpty() == true) {
                            text = productBean.skuProperty
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                }

                else -> {
                    holder.binding.libImGoodsDescribeInfo.visibility = View.GONE
                }
            }

            price = productBean.showPrice ?: ""
            linePrice = productBean.redeemPrice

            // 商品类型 1正常商品 2换购商品 3满赠商品 5组合商品
            when (productBean.goodsType) {
                1 -> {
                    holder.binding.libImGoodsDescribeInfoTypeOne.visibility = View.GONE
                    holder.binding.libImGoodsDescribeInfoTypeTwo.visibility = View.GONE
                }

                2 -> {
                    holder.binding.libImGoodsDescribeInfoTypeOne.visibility = View.VISIBLE
                    holder.binding.libImGoodsDescribeInfoTypeTwo.apply {
                        visibility = View.VISIBLE
                        text = "换购商品"
                    }
                    price = productBean.redeemPrice
                    linePrice = productBean.showPrice ?: ""
                }

                3 -> {
                    holder.binding.libImGoodsDescribeInfoTypeOne.visibility = View.GONE
                    holder.binding.libImGoodsDescribeInfoTypeTwo.apply {
                        visibility = View.VISIBLE
                        text = "满赠商品"
                    }
                    price = productBean.redeemPrice
                    linePrice = productBean.showPrice ?: ""
                }
            }

            holder.binding.libImGoodsPriceTv.text = String.format("%s", "¥ $price")
            holder.binding.libImGoodsLinePriceTv.apply {
                text = String.format("¥ %s", linePrice)
                paint.apply {
                    flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
                    isAntiAlias = true//抗锯齿
                }
                visibility = if (productBean.goodsType == 5 || productBean.goodsType == 1) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }

            when {
                productBean.isExpire -> {
                    /*下架*/
                    holder.binding.libImGoodsDescribeInfoState.apply {
                        visibility = View.VISIBLE
                        text = "下架"
                    }
                }

                productBean.isSoldOut -> {
                    /*售罄*/
                    holder.binding.libImGoodsDescribeInfoState.apply {
                        visibility = View.VISIBLE
                        text = "缺货"
                    }
                }

                else -> {
                    holder.binding.libImGoodsDescribeInfoState.visibility = View.GONE
                }
            }
        } else {
            //收藏
            val collectionBean = collectionData[position]
            coverUrl = collectionBean.appImgUrl
            spuType = collectionBean.spuType
            if (collectionBean.spuAdvanceSale > 0) {
                status = true
            }
            title = if (TextUtils.isEmpty(collectionBean.appShowName)) {
                collectionBean.spuName
            } else {
                collectionBean.appShowName ?: ""
            }

            if (collectionBean.spuType == 1 || collectionBean.spuType == 4) {
                author = collectionBean.authorAdapter.appendAuthorName()
                holder.binding.libImGoodsAuthorTv.apply {
                    text = author
                    visibility = View.VISIBLE
                }
                press = collectionBean.pressName
                holder.binding.libImGoodsPressTv.apply {
                    text = press
                    visibility = View.VISIBLE
                }
                holder.binding.libImGoodsPriceTv.text = String.format(Locale.CHINA, "¥%.2f", collectionBean.salePrice)
                if (collectionBean.salePrice < collectionBean.standardPrice) {
                    holder.binding.libImGoodsLinePriceTv.apply {
                        text = String.format(Locale.CHINA, "¥%.2f", collectionBean.standardPrice)
                        paint.flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
                        paint.isAntiAlias = true//抗锯齿
                    }
                }
                if (collectionBean.salePrice == collectionBean.standardPrice) {
                    holder.binding.libImGoodsLinePriceTv.visibility = View.GONE
                } else {
                    holder.binding.libImGoodsLinePriceTv.visibility = View.VISIBLE
                }

            } else {
                holder.binding.libImGoodsAuthorTv.visibility = View.GONE
                holder.binding.libImGoodsPressTv.visibility = View.GONE

                if (collectionBean.minSalePrice == collectionBean.minStandardPrice) {
                    holder.binding.libImGoodsLinePriceTv.visibility = View.GONE
                } else {
                    holder.binding.libImGoodsLinePriceTv.apply {
                        visibility = View.GONE
                        text = String.format(Locale.CHINA, "¥%.2f", collectionBean.minStandardPrice)
                        paint.flags = Paint.STRIKE_THRU_TEXT_FLAG//划中线
                        paint.isAntiAlias = true//抗锯齿
                    }
                }

                if (collectionBean.minSalePrice >= collectionBean.maxSalePrice) {
                    holder.binding.libImGoodsPriceTv.text = String.format(Locale.CHINA, "¥%.2f", collectionBean.minSalePrice)
                } else {
                    holder.binding.libImGoodsPriceTv.text = String.format(Locale.CHINA, "¥%.2f-%.2f", collectionBean.minSalePrice, collectionBean.maxSalePrice)
                }
            }
            holder.binding.libImGoodsDescribeInfoPreferential.visibility = View.GONE
            holder.binding.libImGoodsDescribeInfoState.visibility = View.GONE
        }

        holder.binding.libImGoodsTitleTv.text = title
        holder.binding.libImGoodsCoverImg.setShowPresale(status)
        holder.binding.libImGoodsCoverImg.apply {
            setImageUrl(
                url = coverUrl,
                localDrawableRes = R.mipmap.lib_im_pld_book,
                spuType = spuType
            )
            setShowStyleTwo(spuType)
            if (spuType != 3) {
                setBookRatioRadius(radius = 1.5f, ratio = 0.px())
            } else {
                setBookRadius(4.px())
            }
        }

        holder.binding.libImGoodsSend.setOnClickListener {
            if (type == 0) {
                send(
                    productBean = shopCartData[position],
                    describe = "$author $press",
                    position = position
                )
            } else {
                send(goodsEntity = collectionData[position], position = position)
            }
        }

        holder.itemView.setRepeatClickListener {
            if (type == 0) {
                send(
                    productBean = shopCartData[position],
                    describe = "$author $press",
                    position = position
                )
            } else {
                send(goodsEntity = collectionData[position], position = position)
            }
        }

    }

    private fun send(
        productBean: ProductBean? = null,
        goodsEntity: GoodsEntity? = null,
        describe: String? = null,
        position: Int
    ) {
        val goodsBean = GoodsBean()
        if (type == 0) {
            goodsBean.imgUrl = productBean?.imgUrl
            goodsBean.spuName = productBean?.spuName ?: ""
            goodsBean.spuType = productBean?.spuType ?: -1
            goodsBean.spuCode = productBean?.spuCode ?: ""
            goodsBean.salePrice = productBean?.showPrice ?: ""
            if (goodsBean.spuType == 1 || goodsBean.spuType == 4) {
                goodsBean.describe = describe ?: ""//"$author $press"
            } else {
                goodsBean.describe = ""
            }
        } else {
            goodsBean.imgUrl = goodsEntity?.appImgUrl
            goodsBean.spuName = goodsEntity?.spuName ?: ""
            goodsBean.spuType = goodsEntity?.spuType ?: 1
            goodsBean.spuCode = goodsEntity?.spuCode ?: ""
            if (goodsBean.spuType == 1 || goodsBean.spuType == 4) {
                goodsBean.salePrice = "${goodsEntity?.salePrice}"
                goodsBean.describe = goodsEntity?.authorAdapter.appendAuthorName() + " " + goodsEntity?.pressName
            } else {
                if ((goodsEntity?.minSalePrice ?: 0.0) >= (goodsEntity?.maxSalePrice ?: 0.0)) {
                    goodsBean.salePrice = String.format(Locale.CHINA, "%.2f", goodsEntity?.minSalePrice ?: 0.0)
                } else {
                    goodsBean.salePrice = String.format(Locale.CHINA, "%.2f-%.2f", goodsEntity?.minSalePrice ?: 0.0, goodsEntity?.maxSalePrice ?: 0.0)
                }
                goodsBean.describe = ""
            }
        }
        mOnItemClick?.onItemClick(position, goodsBean)
    }

    override fun getItemCount(): Int {
        return if (type == 1) {
            collectionData.size
        } else {
            shopCartData.size
        }
    }


    /**
     * 设置购物车数据
     */
    fun setShopCartData(list: MutableList<ProductBean>) {
        collectionData.clear()
        type = 0
        if (list.size < 1) {
            return
        }
        shopCartData = list
        notifyDataSetChanged()
    }


    /**
     * 设置收藏数据
     */
    fun setCollectionData(list: MutableList<GoodsEntity>) {
        shopCartData.clear()
        type = 1
        collectionData = list
        notifyDataSetChanged()
    }

    /**
     * 添加更多收藏数据
     */
    fun setMoreCollectionData(list: MutableList<GoodsEntity>) {
        if (list.size < 1) {
            return
        }
        collectionData.addAll(list)
        notifyDataSetChanged()
    }


    class ViewHolder(val binding: LibImAdapterGoodsItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(position: Int, data: GoodsBean)
    }
}