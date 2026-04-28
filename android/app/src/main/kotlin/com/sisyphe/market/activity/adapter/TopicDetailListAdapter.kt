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
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.topic.ListItemType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketTopicDetailListBinding
import com.sisyphe.mobile.databinding.LibMarketTopicDetailListEmptyBinding
import com.sisyphe.mobile.databinding.LibMarketTopicDetailListFilterBinding
import com.sisyphe.mobile.databinding.LibMarketTopicDetailListHeaderBinding
import com.sisyphe.toolkit.calculateAxis
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class TopicDetailListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    var sourceName: String = "主题商品列表页"

    private val arrayList = arrayListOf<GoodsEntity>()

    private val recommendationDrawable by lazy {
        ResourcesCompat.getDrawable(context.resources, R.drawable.lib_market_ic_adapter_topic_detail_list_recommendation, null)?.apply {
            setBounds(0, 0, intrinsicWidth, intrinsicHeight)
        }
    }

    private var headerDrawableRes: Int = 0

    private var productList: ArrayList<String?> = arrayListOf()

    private var subTitle: String = ""

    private var sortType = SortType.DEFAULT

    /**
     * 初始化完成后，获取排序按钮到顶部的距离，用于计算滚动偏移量
     */
    var listenAxisCallback: (IntArray) -> Unit = {}

    /**
     * 点击Adapter内部排序按钮时触发，用于同步外部按钮状态
     */
    var listenSortType: (SortType) -> Unit = {}

    /**
     * Adapter item 点击
     */
    var itemClickListener: (GoodsEntity) -> Unit = {}

    /**
     * 用于控制只计算一次排序按钮的位置
     */
    private var calculatorHeight = false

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
        R.layout.lib_market_topic_detail_list_empty
        return when (viewType) {
            ITEM_HEADER -> HeaderHolder(LibMarketTopicDetailListHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            ITEM_FILTER_BUTTON -> FilterHolder(LibMarketTopicDetailListFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            ITEM_EMPTY -> EmptyHolder(LibMarketTopicDetailListEmptyBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            else -> Holder(LibMarketTopicDetailListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val topicDetailEntity = arrayList[position]
        when (holder) {
            is HeaderHolder -> {
                holder.binding.root.setBackgroundResource(headerDrawableRes)

                val bookCoverList = arrayListOf<String?>()
                productList.forEach {
                    bookCoverList.add(it)
                }
                holder.binding.libMarketTopicDetailListHeaderBookStack.apply {
                    render(bookList = bookCoverList, bookStackType = BookStackView.BookStackType.PYRAMID)
                }
            }

            is FilterHolder -> {
                with(holder.binding.libMarketTopicDetailListFilterRadioGroup) {
                    if (!calculatorHeight) {
                        calculatorHeight = true
                        launch {
                            val axis = calculateAxis(this@with)
                            listenAxisCallback.invoke(axis)
                        }
                    }

                    when (sortType) {
                        SortType.DEFAULT -> {
                            this.check(R.id.lib_market_topic_detail_list_filter_default)
                        }

                        SortType.SALE -> {
                            this.check(R.id.lib_market_topic_detail_list_filter_sale)
                        }
                    }

                    setOnCheckedChangeListener(null)
                    setOnCheckedChangeListener { _, checkedId ->
                        when (checkedId) {
                            R.id.lib_market_topic_detail_list_filter_default -> {
                                listenSortType.invoke(SortType.DEFAULT.also { sortType = it })
                            }

                            R.id.lib_market_topic_detail_list_filter_sale -> {
                                listenSortType.invoke(SortType.SALE.also { sortType = it })
                            }
                        }
                    }
                }
            }

            is Holder -> {
                holder.binding.libMarketTopicDetailListGoods.apply {
                    // 主题找书商品列表 1、运营标签处理（标签已处理）2、特色标签处理（特色标签已处理）
                    setIsShowOperateTag(true)
                    setIsShowSpecialTag(true)
                    setIsShowPresale(false)
                    setData(topicDetailEntity)
                    sourceName = this@TopicDetailListAdapter.sourceName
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
                val adaptedRecommend = topicDetailEntity.adaptedRecommend
                if (null != adaptedRecommend) {
                    renderRecommend(adaptedRecommend, holder.binding.libMarketTopicDetailListRecommendation)
                    holder.binding.libMarketTopicDetailListRecommendationContainer.visibility = View.VISIBLE
                } else {
                    holder.binding.libMarketTopicDetailListRecommendationContainer.visibility = View.GONE
                }
                holder.binding.root.setOnClickListener {
                    jumpGoodsDetails(
                        spuCode = topicDetailEntity.spuCode,
                        sourceFrom = sourceName,
                        isGift = 1 == topicDetailEntity.openSearch
                    )
                }
            }

            is EmptyHolder -> {
//                holder.binding.root.layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, screenHeight - 170.roundPx())
            }
        }
    }

    private fun renderRecommend(adaptedRecommend: GoodsEntity.AdaptedRecommend, textView: TextView) {
        val recommendTitle = when (adaptedRecommend.contentType) {
            1 -> "品管推荐"
            2 -> "编辑推荐"
            3 -> "内容简介"
            4 -> "作者简介"
            else -> ""
        }
        val ss = SpannableString("# $recommendTitle：${adaptedRecommend.contentDesc}")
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

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is FilterHolder) {
            holder.binding.libMarketTopicDetailListFilterRadioGroup.setOnCheckedChangeListener(null)
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<GoodsEntity>, clearOld: Boolean = false) {
        this.arrayList.apply {
            if (clearOld) {
                removeIf { ListItemType.ITEM_FILTER_BUTTON == it.listItemType || ListItemType.ITEM_NORMAL == it.listItemType || ListItemType.ITEM_EMPTY == it.listItemType }

                add(GoodsEntity(listItemType = ListItemType.ITEM_FILTER_BUTTON))
                addAll(arrayList)
            } else {
                removeIf { ListItemType.ITEM_EMPTY == it.listItemType }

                addAll(arrayList)
            }
        }

        notifyDataSetChanged()
    }

    fun showEmptyView() {
        this.arrayList.apply {
            removeIf { ListItemType.ITEM_FILTER_BUTTON == it.listItemType || ListItemType.ITEM_NORMAL == it.listItemType || ListItemType.ITEM_EMPTY == it.listItemType }
            add(GoodsEntity(listItemType = ListItemType.ITEM_EMPTY))
        }

        notifyDataSetChanged()
    }

    fun setHeaderImage(@DrawableRes drawableRes: Int) {
        this.headerDrawableRes = drawableRes
        notifyItemChanged(0)
    }

    fun setHeaderProductList(productList: MutableList<String?>) {
        this.arrayList.apply {
            clear()
            add(0, GoodsEntity(listItemType = ListItemType.ITEM_HEADER))
        }
        this.productList.apply {
            clear()
            addAll(productList)
        }
//        notifyItemChanged(0)
        notifyDataSetChanged()
    }

    fun updateSortType(sortType: SortType) {
        this.sortType = sortType
//        notifyItemChanged(1)
        notifyDataSetChanged()
    }

    fun setDescription(subTitle: String?) {
        this.subTitle = subTitle ?: ""
//        notifyItemChanged(1)
        notifyDataSetChanged()
    }

    inner class HeaderHolder(val binding: LibMarketTopicDetailListHeaderBinding) : RecyclerView.ViewHolder(binding.root)

    inner class FilterHolder(val binding: LibMarketTopicDetailListFilterBinding) : RecyclerView.ViewHolder(binding.root)

    inner class Holder(val binding: LibMarketTopicDetailListBinding) : RecyclerView.ViewHolder(binding.root)

    inner class EmptyHolder(val binding: LibMarketTopicDetailListEmptyBinding) : RecyclerView.ViewHolder(binding.root)

    enum class SortType {
        DEFAULT,
        SALE
    }
}