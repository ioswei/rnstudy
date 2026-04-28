package com.sisyphe.market.fragment.view.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.FloorProductInfo
import com.sisyphe.gaea.pojo.market.entity.FloorStyleContentAdvert
import com.sisyphe.gaea.pojo.market.entity.FloorStyleContentCategory
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView.HomeFloorBean.Companion.ITEM_AD
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView.HomeFloorBean.Companion.ITEM_BIG_PRODUCT
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView.HomeFloorBean.Companion.ITEM_NORMAL_PRODUCT
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView.HomeFloorBean.Companion.ITEM_STATIONERY_PRODUCT
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView.HomeFloorBean.Companion.ITEM_STATIONERY_PRODUCT_LAST
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorAdBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsBigBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsNormalBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsStationeryBinding
import com.sisyphe.toolkit.roundPx
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * 商城首页-精选分类-商品分类-商品
 */
class MarketHomeCategoryAdapter(
    val clickBlock: (
        position: Int
    ) -> Unit,
    val longClickBlock: (
        context: Context,
        animationView: View,
        sharedElement: View,
        spuCode: String,
        spuName: String,
        imageUrl: String
    ) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<MarketHomeCategoryFloorView.HomeFloorBean>()
    private var floorName: String = ""
    private var mFloorEntity: MarketHomeCategoryFloorEntity? = null

    private var mContext: Context? = null

    /**
     * 跳转分类详情
     */
    private var jumpCategoryDetailBlock: ((category: FloorStyleContentCategory) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return when (viewType) {
            ITEM_BIG_PRODUCT -> {
                BigViewHolder(
                    LibMarketAdapterHomeCategoryFloorGoodsBigBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ITEM_AD -> {
                AdViewHolder(
                    LibMarketAdapterHomeCategoryFloorAdBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ITEM_STATIONERY_PRODUCT,
            ITEM_STATIONERY_PRODUCT_LAST -> {
                StationeryViewHolder(
                    LibMarketAdapterHomeCategoryFloorGoodsStationeryBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                NormalViewHolder(
                    LibMarketAdapterHomeCategoryFloorGoodsNormalBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is NormalViewHolder -> {
                holder.binding.root.apply {
                    val mLayoutParams = layoutParams as RecyclerView.LayoutParams
                    if (itemCount > position + 2 &&
                        getItemViewType(position + 2) != ITEM_NORMAL_PRODUCT &&
                        getItemViewType(position + 1) == ITEM_NORMAL_PRODUCT
                    ) {
                        var lastBigPosition = 0
                        items.forEachIndexed { index, _ ->
                            if (getItemViewType(index) == ITEM_BIG_PRODUCT && index < position) {
                                lastBigPosition = index
                            }
                        }
                        if ((position - lastBigPosition) % 2 == 1) {
                            mLayoutParams.setMargins(0, 0, 4f.roundPx(), 0)
                        } else {
                            mLayoutParams.setMargins(0, 0, 0, 0)
                        }
                    } else if (itemCount > position + 1 && getItemViewType(position + 1) != ITEM_NORMAL_PRODUCT) {
                        mLayoutParams.setMargins(0, 0, 4f.roundPx(), 0)
                    } else {
                        mLayoutParams.setMargins(0, 0, 0, 0)
                    }
                    layoutParams = mLayoutParams
                }
                val product = item.data as FloorProductInfo
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalCover.apply {
                    loadSrcImage(
                        url = product.appImgUrl,
                        placeResource = R.mipmap.lib_framework_pld_angle,
                        errorResource = R.mipmap.lib_framework_pld_angle,
                        isCache = true
                    )
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalPrice.apply {
                    text = String.format("%.2f", product.price)
                    try {
                        setTextColor(Color.parseColor(product.priceColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalPriceLabel.apply {
                    try {
                        setTextColor(Color.parseColor(product.priceColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalLabel.visibility =
                    View.GONE
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalLabelMarketing.visibility =
                    View.GONE
                if (product.marketingTag.isNotEmpty()) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalLabelMarketing.apply {
                        visibility = View.VISIBLE
                        text = product.marketingTag
                    }
                } else if (product.spuSubjectTag?.hasNew == true ||
                    product.spuSubjectTag?.hasPopularity == true
                ) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalLabel.apply {
                        visibility = View.VISIBLE
                        text = if (product.spuSubjectTag?.hasPopularity == true) {
                            "人气"
                        } else {
                            "New"
                        }
                        setBackgroundColor(Color.parseColor(if (product.spuSubjectTag?.hasPopularity == true) "#C50000" else "#058732"))
                    }
                }
                holder.itemView.setRepeatClickListener {
                    //埋点处理
                    trackLambda("OnlineStorePageCategoryAreaFloorGoodsCardClick") {
                        buildJsonObject {
                            put("FloorName", floorName)
                            put("Style", "2")
                            put("JumpType", "APP_INNER_GOOD_DETAIL")
                            put("JumpCode", product.spuCode)
                            put("JumpName", product.spuName)
                            put("DisplaySortNo", position + 1)
                        }
                    }
                    jumpGoodsDetails(spuCode = product.spuCode)
                }


                holder.itemView.setOnLongClickListener {
                    mContext?.let {
                        longClickBlock.invoke(
                            it,
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalCoverShadow,
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalCover,
                            product.spuCode,
                            product.spuName,
                            product.appImgUrl
                        )
                    }
                    true
                }
            }

            is StationeryViewHolder -> {
                holder.binding.root.apply {
                    setPadding(
                        if (position == 0 || (position == 1 && (getItemViewType(0) != ITEM_STATIONERY_PRODUCT_LAST))) 10f.roundPx() else 0,
                        0, 6f.roundPx(), 0
                    )
                    val mLayoutParams = layoutParams as RecyclerView.LayoutParams
                    if (itemCount > (position + 2) &&
                        items.getOrNull(position + 1)?.categoryEntity?.tag != items.getOrNull(
                            position + 2
                        )?.categoryEntity?.tag &&
                        items.getOrNull(position)?.categoryEntity?.tag != items.getOrNull(position + 2)?.categoryEntity?.tag
                    ) {
                        var lastBigPosition = 0
                        items.forEachIndexed { index, _ ->
                            if (itemCount > index + 1 &&
                                items.getOrNull(index)?.categoryEntity?.tag != items.getOrNull(index + 1)?.categoryEntity?.tag
                                && index < position
                            ) {
                                lastBigPosition = index
                            }
                        }
                        if ((position - lastBigPosition) % 2 == 0) {
                            mLayoutParams.setMargins(0, 0, 4f.roundPx(), 0)
                        } else {
                            mLayoutParams.setMargins(0, 0, 0, 0)
                        }
                    } else if (itemCount > (position + 1) &&
                        items.getOrNull(position)?.categoryEntity?.tag != items.getOrNull(position + 1)?.categoryEntity?.tag
                    ) {
                        mLayoutParams.setMargins(0, 0, 4f.roundPx(), 0)
                    } else {
                        mLayoutParams.setMargins(0, 0, 0, 0)
                    }
                    layoutParams = mLayoutParams
                }
                val product = item.data as FloorProductInfo
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsStationeryCover.apply {
                    loadSrcImage(
                        url = product.appImgUrl,
                        placeResource = R.mipmap.lib_framework_pld_angle,
                        errorResource = R.mipmap.lib_framework_pld_angle,
                        isCache = true
                    )
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsStationeryName.apply {
                    text = product.spuName
                    try {
                        setTextColor(Color.parseColor(product.priceColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsStationeryLabelMarketing.visibility =
                    View.GONE
                if (product.marketingTag.isNotEmpty()) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsStationeryLabelMarketing.apply {
                        visibility = View.VISIBLE
                        text = product.marketingTag
                    }
                } else if (product.spuSubjectTag?.hasNew == true ||
                    product.spuSubjectTag?.hasPopularity == true
                ) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsStationeryLabel.apply {
                        visibility = View.VISIBLE
                        text = if (product.spuSubjectTag?.hasPopularity == true) {
                            "人气"
                        } else {
                            "New"
                        }
                        setBackgroundColor(Color.parseColor(if (product.spuSubjectTag?.hasPopularity == true) "#C50000" else "#058732"))
                    }
                }
                holder.itemView.setRepeatClickListener {
                    //埋点处理
                    trackLambda("OnlineStorePageCategoryAreaFloorGoodsCardClick") {
                        buildJsonObject {
                            put("FloorName", floorName)
                            put("Style", "2")
                            put("JumpType", "1")
                            put("JumpCode", product.spuCode)
                            put("JumpName", product.title)
                            put("DisplaySortNo", position + 1)
                        }
                    }
                    jumpGoodsDetails(spuCode = product.spuCode)
                }
            }

            is BigViewHolder -> {
                val product = item.data as FloorProductInfo
                holder.binding.root.setPadding(
                    if (position == 0) 10f.roundPx() else 0,
                    0,
                    6f.roundPx(),
                    0
                )
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigCover.apply {
                    loadSrcImage(
                        url = product.appImgUrl,
                        placeResource = R.mipmap.lib_framework_pld_angle,
                        errorResource = R.mipmap.lib_framework_pld_angle,
                        isCache = true
                    )
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigPrice.apply {
                    text = String.format("%.2f", product.price)
                    try {
                        setTextColor(Color.parseColor(product.priceColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigPriceLabel.apply {
                    try {
                        setTextColor(Color.parseColor(product.priceColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsOne.visibility =
                    View.GONE
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsTwo.visibility =
                    View.GONE
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsThree.visibility =
                    View.GONE
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigDescribe.visibility =
                    View.INVISIBLE
                var describeColor: Int? = null
                try {
                    describeColor = Color.parseColor(item.categoryEntity?.categoryDescColor)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                if (item.categoryEntity?.isFilter == true) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsOne.apply {
                        visibility = View.VISIBLE
                        text = String.format("1.${product.spuName}")
                        describeColor?.let { setTextColor(it) }
                    }
                    if (items.size > (position + 1) && items[position + 1].data is FloorProductInfo) {
                        holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsTwo.apply {
                            visibility = View.VISIBLE
                            text =
                                String.format("2.${(items[position + 1].data as FloorProductInfo).spuName}")
                            describeColor?.let { setTextColor(it) }
                        }
                    }
                    if (items.size > (position + 2) && items[position + 2].data is FloorProductInfo) {
                        holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigGoodsThree.apply {
                            visibility = View.VISIBLE
                            text =
                                String.format("3.${(items[position + 2].data as FloorProductInfo).spuName}")
                            describeColor?.let { setTextColor(it) }
                        }
                    }
                } else {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigDescribe.apply {
                        visibility = View.VISIBLE
                        text = item.categoryEntity?.description ?: ""
                        describeColor?.let { setTextColor(it) }
                    }
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigDescribeCl.apply {
                    setRepeatClickListener {
                        item.categoryEntity?.let { categoryEntity ->
                            jumpCategoryDetailBlock?.invoke(categoryEntity)
                        }
                    }
                }

                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigLabelMarketing.visibility =
                    View.GONE
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigLabel.visibility = View.GONE
                if (product.marketingTag.isNotEmpty()) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigLabelMarketing.apply {
                        visibility = View.VISIBLE
                        text = product.marketingTag
                    }
                } else if (product.spuSubjectTag?.hasNew == true ||
                    product.spuSubjectTag?.hasPopularity == true
                ) {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigLabel.apply {
                        visibility = View.VISIBLE
                        text = if (product.spuSubjectTag?.hasPopularity == true) {
                            "人气"
                        } else {
                            "New"
                        }
                        setBackgroundColor(Color.parseColor(if (product.spuSubjectTag?.hasPopularity == true) "#C50000" else "#058732"))
                    }
                }
                holder.itemView.setRepeatClickListener {
                    //埋点处理
                    trackLambda("OnlineStorePageCategoryAreaFloorGoodsCardClick") {
                        buildJsonObject {
                            put("FloorName", floorName)
                            put("Style", "2")
                            put("JumpType", "APP_INNER_GOOD_DETAIL")
                            put("JumpCode", product.spuCode)
                            put("JumpName", product.spuName)
                            put("DisplaySortNo", position + 1)
                        }
                    }
                    jumpGoodsDetails(spuCode = product.spuCode)

                    clickBlock.invoke(position)
                }

                holder.itemView.setOnLongClickListener {
                    mContext?.let {
                        longClickBlock.invoke(
                            it,
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigCoverShadow,
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigCover,
                            product.spuCode,
                            product.spuName,
                            product.appImgUrl
                        )
                    }
                    true
                }
            }

            is AdViewHolder -> {
                if (position == 0) {
                    holder.binding.root.setPadding(10f.roundPx(), 0, 16f.roundPx(), 0)
                } else {
                    holder.binding.root.setPadding(0, 0, 16f.roundPx(), 0)
                }
                val adBean = item.data as FloorStyleContentAdvert
                holder.binding.libMarketAdapterHomeCategoryFloorAdTitle.apply {
                    text = item.categoryEntity?.title ?: ""
                }
                holder.binding.libMarketAdapterHomeCategoryFloorAdContent.apply {
                    this.loadSrcImage(
                        url = adBean.advertImg,
                        placeResource = R.drawable.lib_market_index_banner_pld,
                        errorResource = R.drawable.lib_market_index_banner_pld,
                    )
                }
                holder.binding.root.setRepeatClickListener {
                    if ("FIXED_TYPE" == adBean.linkType) {
                        trackLambda("OnlineStorePageCategoryAreaFloorGoodsCardClick") {
                            buildJsonObject {
                                put("FloorName", floorName)
                                put("Style", "2")
                                put("JumpType", adBean.skipValue)
                                put("JumpCode", adBean.skipValue)
                                put("JumpName", adBean.skipName)
                                put("DisplaySortNo", position + 1)
                            }
                        }
                    } else {
                        trackLambda("OnlineStorePageCategoryAreaFloorGoodsCardClick") {
                            buildJsonObject {
                                put("FloorName", floorName)
                                put("Style", 2)
                                put("JumpType", adBean.linkType)
                                put("JumpCode", adBean.skipValue)
                                put("JumpName", adBean.skipName)
                                put("DisplaySortNo", position + 1)
                            }
                        }
                    }
                    jumpNewAction(
                        linkType = adBean.linkType,
                        skipValue = adBean.skipValue,
                        subSkipValue = adBean.subSkipValue,
                        subSkipType = "${adBean.subSkipType}",
                        skipName = adBean.skipName,
                        sourceName = "商城页",
                    )
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return items[position].type
    }

    inner class AdViewHolder(val binding: LibMarketAdapterHomeCategoryFloorAdBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class NormalViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsNormalBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class StationeryViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsStationeryBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BigViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsBigBinding) :
        RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<MarketHomeCategoryFloorView.HomeFloorBean>, floorName: String) {
        this.floorName = floorName
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun getItemData(position: Int): MarketHomeCategoryFloorView.HomeFloorBean? {
        return items.getOrNull(position)
    }

    fun setJumpCategoryDetailBlock(jumpCategoryDetailBlock: ((category: FloorStyleContentCategory) -> Unit)) {
        this.jumpCategoryDetailBlock = jumpCategoryDetailBlock
    }

    fun setFloorEntity(data: MarketHomeCategoryFloorEntity) {
        this.mFloorEntity = data
    }
}