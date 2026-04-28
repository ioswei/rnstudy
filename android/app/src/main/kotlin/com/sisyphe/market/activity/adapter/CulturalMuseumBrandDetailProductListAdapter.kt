package com.sisyphe.market.activity.adapter

import android.content.Context
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterCulturalMuseumBrandDetailProductItemBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class CulturalMuseumBrandDetailProductListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    private var onShoppingCartClick: (GoodsEntity) -> Unit = {}

    fun setOnShoppingCartClickListener(onShoppingCartClick: (GoodsEntity) -> Unit) {
        this.onShoppingCartClick = onShoppingCartClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketAdapterCulturalMuseumBrandDetailProductItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val bean = arrayList[position]

            holder.binding.libMarketAdapterCulturalMuseumBrandDetailProductItemTag.apply {
                if (position < 10) {
                    val mLayoutParams = layoutParams as LayoutParams
                    if (position < 3) {
                        mLayoutParams.topMargin = 5.roundPx()
                        mLayoutParams.leftMargin = 10.roundPx()
                    } else {
                        mLayoutParams.topMargin = 10.roundPx()
                        mLayoutParams.leftMargin = 13.roundPx()
                    }
                    visibility = View.VISIBLE
                    when (position) {
                        0 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_one)
                        }

                        1 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_two)
                        }

                        2 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_three)
                        }

                        3 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_4)
                        }

                        4 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_5)
                        }

                        5 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_6)
                        }

                        6 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_7)
                        }

                        7 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_8)
                        }

                        8 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_9)
                        }

                        9 -> {
                            setImageResource(R.mipmap.lib_market_adapter_brand_detail_product_list_ic_tag_10)
                        }

                        else -> {
                            setImageResource(R.drawable.lib_market_adapter_brand_detail_product_list_ic_tag_other)
                        }
                    }
                } else {
                    visibility = View.GONE
                }
            }

            holder.binding.libMarketAdapterCulturalMuseumBrandDetailProductItemCover.loadSrcImage(
                url = bean.appImgUrl,
                errorResource = R.mipmap.lib_framework_new_book_pld_2,
                placeResource = R.mipmap.lib_framework_new_book_pld_2,
            )

            holder.binding.libMarketAdapterCulturalMuseumBrandDetailProductItemContentLarge.apply {
                isShowPresale(true)
                isShowExpired(false)
                isShowAddCart(true)
                isShowCulturePriceInterval(false)
                isShowChildStyle(false)
                isShowSearchStyle(false)
                isShowSimpleLineAuthorPress(false)
                isShowSpecialTag(true)

                setTitleSize(unit = TypedValue.COMPLEX_UNIT_DIP, size = 14f)
                setMaxLines2Title(2)
                setTopBottomMargin(5.roundPx(), 5.roundPx())

                update(goodsEntity = bean, block = { serviceType, goodsEntity ->
                    if (serviceType == 1) {
                        onShoppingCartClick.invoke(goodsEntity)
                    }
                })
            }

            holder.binding.libMarketAdapterCulturalMuseumBrandDetailProductItemCoverLayout.setRepeatClickListener {
                jumpGoodsDetails(spuCode = bean.spuCode, isGift = 1 == bean.openSearch)
            }

            holder.binding.root.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = bean.spuCode,
                    isGift = 1 == bean.openSearch
                )
            }
        }
    }

    fun insert(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: List<GoodsEntity>) {
        this.arrayList.addAll(arrayList)

        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: LibMarketAdapterCulturalMuseumBrandDetailProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}