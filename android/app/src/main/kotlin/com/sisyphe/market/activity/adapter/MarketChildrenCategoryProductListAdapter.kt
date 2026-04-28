package com.sisyphe.market.activity.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.DynamicDrawableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.ImageSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.topic.ListItemType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterChildrenThemeProductListItemBinding
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject

/**
 * 少儿馆分类商品列表Adapter
 */
class MarketChildrenCategoryProductListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    var sourceName: String = "主题商品列表页"

    private val arrayList = arrayListOf<GoodsEntity>()

    private val recommendationDrawable by lazy {
        ResourcesCompat.getDrawable(context.resources, R.drawable.lib_market_ic_adapter_topic_detail_list_recommendation, null)?.apply {
            setBounds(0, 0, intrinsicWidth, intrinsicHeight)
        }
    }


    /**
     * Adapter item 点击
     */
    var itemClickListener: (GoodsEntity) -> Unit = {}

    companion object {
        private const val ITEM_HEADER = 0
        private const val ITEM_FILTER_BUTTON = 1
        private const val ITEM_NORMAL = 2
        private const val ITEM_EMPTY = 3
    }

    override fun getItemViewType(position: Int): Int {
        val topicDetailEntity = arrayList[position]
        return when (topicDetailEntity.listItemType) {
            ListItemType.ITEM_HEADER -> ITEM_HEADER
            ListItemType.ITEM_FILTER_BUTTON -> ITEM_FILTER_BUTTON
            ListItemType.ITEM_NORMAL -> ITEM_NORMAL
            ListItemType.ITEM_EMPTY -> ITEM_EMPTY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMarketAdapterChildrenThemeProductListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val topicDetailEntity = arrayList[position]
        when (holder) {
            is Holder -> {
                holder.binding.libMarketAdapterChildrenThemeProductListItemGoods.apply {
                    setShowChildStyle(true)
                    // 处理运营标签  1、运营标签处理（标签已处理）2、特色标签处理（特色标签已处理）
                    setIsShowOperateTag(true)
                    setIsShowSpecialTag(true)
                    setIsShowPresale(false)
                    setData(topicDetailEntity)
                    sourceName = this@MarketChildrenCategoryProductListAdapter.sourceName
                    setClickBlock { clickType, goodsEntity ->
                        when (clickType) {
                            GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                                if (LoginJumpUtils.isLoginJump(context, true)) {
                                    if (goodsEntity.ifExpired == true) {
                                        context.toast("商品已下架")
                                    } else {
                                        itemClickListener.invoke(goodsEntity)
                                    }
                                }
                            }

                            GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                                jumpGoodsDetails(
                                    spuCode = goodsEntity.spuCode,
                                    sourceFrom = sourceName,
                                    isGift = 1 == goodsEntity.openSearch
                                )
                            }
                        }
                        false
                    }
                }

                renderRecommend(holder = holder, goodsEntity = topicDetailEntity, textView = holder.binding.libMarketAdapterChildrenThemeProductListItemGoodsRecommendation, isOnyContentBrief = true)
                holder.binding.root.setOnClickListener {
                    jumpGoodsDetails(
                        spuCode = topicDetailEntity.spuCode,
                        sourceFrom = sourceName,
                        isGift = 1 == topicDetailEntity.openSearch
                    )
                }
            }
        }
    }

    private fun renderRecommend(holder: Holder, goodsEntity: GoodsEntity, textView: TextView, isOnyContentBrief: Boolean) {
        val adaptedRecommend = goodsEntity.adaptedRecommend
        val isShow = if (isOnyContentBrief) {
            !goodsEntity.contentBrief.isNullOrEmpty()
        } else adaptedRecommend != null

        if (isShow) {
            holder.binding.libMarketAdapterChildrenThemeProductListItemGoodsRecommendationContainer.visibility = View.VISIBLE
        } else {
            holder.binding.libMarketAdapterChildrenThemeProductListItemGoodsRecommendationContainer.visibility = View.GONE
            return
        }
        val titleVal = if (isOnyContentBrief) {
            "内容简介"
        } else {
            when (adaptedRecommend?.contentType) {
                1 -> "品管推荐"
                2 -> "编辑推荐"
                3 -> "内容简介"
                4 -> "作者简介"
                else -> ""
            }
        }
        val contentVal = if (isOnyContentBrief) {
            goodsEntity.contentBrief
        } else {
            adaptedRecommend?.contentDesc
        }
        val ss = SpannableString("# $titleVal：${contentVal}")
        if (ss.length * 12.roundPx() > screenWidth - 76.roundPx()) {
            /* 两行 */
            recommendationDrawable?.let {
                ss.setSpan(ImageSpan(it, DynamicDrawableSpan.ALIGN_BASELINE), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        } else {
            /* 一行 */
            recommendationDrawable?.let {
                ss.setSpan(ImageSpan(it, DynamicDrawableSpan.ALIGN_BOTTOM), 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        }

        ss.setSpan(ForegroundColorSpan(Color.BLACK), 1, 6, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
        ss.setSpan(StyleSpan(Typeface.BOLD), 1, 6, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)

        textView.text = ss
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun addData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMarketAdapterChildrenThemeProductListItemBinding) : RecyclerView.ViewHolder(binding.root)

    enum class SortType {
        DEFAULT,
        SALE
    }
}