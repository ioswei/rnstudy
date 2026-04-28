package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.GoodsShowUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsAndAdvertEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterCulturalMuseumRecommendAdvertBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterCulturalMuseumRecommendGoodsBinding
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx
import com.stx.xhb.androidx.entity.BaseBannerInfo
import com.stx.xhb.androidx.transformers.Transformer

/**
 * 文创馆-更多推荐
 */
class CulturalMuseumRecommendAdapter(val clickBlock: (ClickType, Any) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<Any>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            GoodsViewHolder(
                LibMarketAdapterCulturalMuseumRecommendGoodsBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        } else {
            AdvertViewHolder(
                LibMarketAdapterCulturalMuseumRecommendAdvertBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is GoodsViewHolder -> {
                bindGoodsViewHolder(items[position] as GoodsEntity, holder)
            }

            is AdvertViewHolder -> {
                bindAdvertViewHolder(items[position] as GoodsAndAdvertEntity.AdvertEntity, holder)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is GoodsEntity) {
            0
        } else {
            1
        }
    }

    private inner class GoodsViewHolder(val binding: LibMarketAdapterCulturalMuseumRecommendGoodsBinding) :
        RecyclerView.ViewHolder(binding.root)

    private inner class AdvertViewHolder(val binding: LibMarketAdapterCulturalMuseumRecommendAdvertBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * 绑定商品信息
     */
    private fun bindGoodsViewHolder(item: GoodsEntity, holder: GoodsViewHolder) {
        /* 封面 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsCover.apply {
            this.loadSrcImage(
                url = item.appImgUrl,
                placeResource = R.mipmap.lib_framework_new_book_pld_2,
                errorResource = R.mipmap.lib_framework_new_book_pld_2,
            )
        }
        /* 标签 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsLabel.apply {
            visibility = if (item.label.isEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
            text = when (item.label) {
                "POPULARITY" -> "人气"
                "NEW" -> "新品"
                else -> ""
            }
        }
        /* 预售 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsPresale.apply {
            visibility = if (item.spuAdvanceSale > 0 && 0 != item.spuPublishStatus) {
                View.VISIBLE
            } else {
                View.GONE
            }
            val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
            mLayoutParams.setMargins(if (item.timeTag.isEmpty()) 0 else 2f.roundPx(), 0, 0, 0)
            layoutParams = mLayoutParams
        }
        /* 上新时间 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsDate.apply {
            visibility = View.GONE
        }
        /* 标题 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsTitle.apply {
            var leadingMarginSize = 0f
            /* 上新时间宽度 */
            holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsDate.apply {
                if (visibility == View.VISIBLE) {
                    leadingMarginSize += 8f.roundPx() + computeTextLen(text.toString())
                }
            }
            /* 预售宽度 */
            holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsPresale.apply {
                if (visibility == View.VISIBLE) {
                    leadingMarginSize += 8f.roundPx() + computeTextLen(text.toString())
                    /* 预售和上新时间的间距 */
                    if (item.timeTag.isNotEmpty()) {
                        leadingMarginSize += 2f.roundPx()
                    }
                }
            }
            /* 标题和标签的间距 */
            if (leadingMarginSize > 0) {
                leadingMarginSize += 4f.roundPx()
            }

            text = buildSpannedString {
                append("", LeadingMarginSpan.Standard(leadingMarginSize.toInt(), 0), Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                append(
                    if (item.appShowName.isNullOrEmpty()) {
                        item.spuName
                    } else {
                        item.appShowName
                    }
                )
            }
        }
        /* 活动标签 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsActivity.apply {
            if (0 != item.spuPublishStatus) {
                ProductActivityUtil.setProductActivities(
                    this,
                    item.goodsActivityDTOS
                )
            } else {
                visibility = View.GONE
            }
        }
        /* 价格 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsMoneyNumber.apply {
            text = GoodsShowUtils.getPriceText(item)
        }
        /* 购物车 */
        holder.binding.libMarketAdapterCulturalMuseumRecommendGoodsCart.apply {
            setRepeatClickListener {
                clickBlock.invoke(ClickType.CLICK_CART, item)
            }
        }

        holder.binding.root.setRepeatClickListener {
            clickBlock.invoke(ClickType.CLICK_GOODS, item)
        }

    }

    /**
     * 绑定广告信息
     */
    private fun bindAdvertViewHolder(
        item: GoodsAndAdvertEntity.AdvertEntity,
        holder: AdvertViewHolder
    ) {
        holder.binding.libMarketAdapterCulturalMuseumRecommendAdvertBanner.apply {
            setPageTransformer(Transformer.Default)
            val bannerData = mutableListOf<BaseBannerInfo>()
            item.imgs.forEachIndexed { index, s ->
                bannerData.add(object : BaseBannerInfo {
                    override fun getXBannerUrl(): Any {
                        return s.imgUrl
                    }

                    override fun getXBannerTitle(): String {
                        return "$index"
                    }

                })
            }
            setAutoPlayAble(bannerData.size > 1)
            setBannerData(bannerData)
            loadImage { _, model, view, _ ->
                (view as ImageView).apply {
                    this.loadSrcImage(
                        url = (model as BaseBannerInfo).xBannerUrl.toString(),
                        placeResource = R.mipmap.lib_framework_new_book_pld,
                        errorResource = R.mipmap.lib_framework_new_book_pld,
                    )
                }
            }
            setOnItemClickListener { banner, model, view, position ->
                clickBlock.invoke(ClickType.CLICK_ADVERT, item.imgs[position])
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<Any>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(data: MutableList<Any>?) {
        items.apply {
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    enum class ClickType(val describe: String) {
        CLICK_GOODS("点击商品"),
        CLICK_CART("点击加购"),
        CLICK_ADVERT("点击广告"),
    }
}