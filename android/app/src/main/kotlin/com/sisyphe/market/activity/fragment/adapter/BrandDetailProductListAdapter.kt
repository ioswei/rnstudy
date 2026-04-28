package com.sisyphe.market.activity.fragment.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterBrandDetailProductListBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class BrandDetailProductListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    private var onShoppingCartClick: (GoodsEntity) -> Unit = {}

    fun setOnShoppingCartClickListener(onShoppingCartClick: (GoodsEntity) -> Unit) {
        this.onShoppingCartClick = onShoppingCartClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketAdapterBrandDetailProductListBinding.inflate(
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
        if (holder is Holder) {
            val bean = arrayList[position]
            //处理文创和图书封面
            holder.binding.libMarketAdapterBrandDetailProductListCoverLayout.apply {
                (layoutParams as LayoutParams).apply {
                    if (bean.spuType == 3) {
                        width = 103.roundPx()
                        height = 103.roundPx()
                    } else {
                        width = 103.roundPx()
                        height = 148.roundPx()
                    }
                }
            }
            holder.binding.libMarketAdapterBrandDetailProductListCover.apply {
                (layoutParams as FrameLayout.LayoutParams).apply {
                    if (bean.spuType == 3) {
                        width = 88.roundPx()
                        height = 88.roundPx()
                    } else {
                        width = 88.roundPx()
                        height = 133.roundPx()
                    }
                }
            }

            holder.binding.libMarketAdapterBrandDetailProductListTag.apply {
                visibility = if (position < 3) {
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
                    }
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            if (bean.spuType == 3) {
                holder.binding.libMarketAdapterBrandDetailProductListCover.setImageResource(com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two)
            } else {
                holder.binding.libMarketAdapterBrandDetailProductListCover.setImageResource(com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner)
            }

            holder.binding.libMarketAdapterBrandDetailProductListCover.loadSrcImage(
                url = bean.appImgUrl,
                errorResource = if (bean.spuType == 3) {
                    com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
                },
                placeResource = if (bean.spuType == 3) {
                    com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
                }
            )

            holder.binding.libMarketAdapterBrandDetailProductContentLarge.apply {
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

                update(goodsEntity = bean) { serviceType, goodsEntity ->
                    if (serviceType == 1) {
                        onShoppingCartClick.invoke(goodsEntity)
                    }
                }
            }

            //处理简介内容
            val introduce = bean.contentBrief
            if (true == introduce?.isNotEmpty()) {

                val content = String.format("内容简介：%s", introduce)
                val spannableStringBuilder = SpannableStringBuilder(content).apply {
                    setSpan(
                        ForegroundColorSpan(Color.BLACK),
                        0,
                        5,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                    setSpan(StyleSpan(Typeface.BOLD), 0, 5, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#7A7A7A")),
                        6,
                        content.length,
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                }

                holder.binding.libMarketAdapterBrandDetailProductListIntroduce.text =
                    spannableStringBuilder

                holder.binding.libMarketAdapterBrandDetailProductListIntroduceContainer.visibility =
                    View.VISIBLE
            } else {
                holder.binding.libMarketAdapterBrandDetailProductListIntroduceContainer.visibility =
                    View.GONE
            }
            //跳转
            holder.binding.libMarketAdapterBrandDetailProductListCoverLayout.setRepeatClickListener {
                jumpProductDetail(bean)
            }
            holder.binding.root.setRepeatClickListener {
                jumpProductDetail(bean)
            }

            if (bean.spuType == 1) {
                holder.binding.libMarketAdapterBrandDetailProductListCoverLayout.setOnLongClickListener {
                    //跳转找相似
                    JumpSimilarityUtil.jumpPage2Animation(
                        context = context,
                        animationView = holder.binding.libMarketAdapterBrandDetailProductListCoverLayout,
                        sharedElement = holder.binding.libMarketAdapterBrandDetailProductListCoverLayout,
                        spuCode = bean.spuCode,
                        appShowName = bean.spuName,
                        imageUrl = bean.appImgUrl
                    )
                    true
                }
            }
        }
    }

    private fun jumpProductDetail(bean: GoodsEntity) {
        jumpGoodsDetails(
            spuCode = bean.spuCode,
            isGift = 1 == bean.openSearch
        )
    }

    private fun dealNormalCover(holder: Holder, bean: GoodsEntity) {
        holder.binding.libMarketAdapterBrandDetailProductListCover.apply {
            if (bean.spuType == 3) {
                setImageResource(com.sisyphe.framework.R.mipmap.lib_framework_ic_book_default_two)
            } else {
                setImageResource(com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner)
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

    inner class Holder(val binding: LibMarketAdapterBrandDetailProductListBinding) :
        RecyclerView.ViewHolder(binding.root)
}