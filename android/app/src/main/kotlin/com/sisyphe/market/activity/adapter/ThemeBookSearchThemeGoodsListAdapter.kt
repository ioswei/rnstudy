package com.sisyphe.market.activity.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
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
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.topic.ListItemType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeBookAnimListFooterBinding
import com.sisyphe.mobile.databinding.LibMarketThemeBookThemeGoodsUpdateLocationBinding
import com.sisyphe.mobile.databinding.LibMarketTopicDetailListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject


class ThemeBookSearchThemeGoodsListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private var sourceName: String = "主题商品列表页"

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
        const val ITEM_NORMAL = 0
        const val ITEM_UPDATE_DONE = 1
        const val ITEM_FOOTER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].itemType) {
            GoodsEntity.ThemeBookSearchThemeType.ITEM_NORMAL -> {
                ThemeBookSearchThemeListAdapter.ITEM_NORMAL
            }

            GoodsEntity.ThemeBookSearchThemeType.ITEM_UPDATE_DONE -> {
                ThemeBookSearchThemeListAdapter.ITEM_UPDATE_DONE
            }

            GoodsEntity.ThemeBookSearchThemeType.ITEM_FOOTER -> {
                ThemeBookSearchThemeListAdapter.ITEM_FOOTER
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        R.layout.lib_market_topic_detail_list_empty
        return when (viewType) {
            ITEM_NORMAL -> NormalHolder(LibMarketTopicDetailListBinding.inflate(LayoutInflater.from(parent.context), parent, false))

            ITEM_UPDATE_DONE -> UpdateHolder(
                LibMarketThemeBookThemeGoodsUpdateLocationBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_FOOTER -> FooterHolder(LibMarketAdapterThemeBookAnimListFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            else -> {
                NormalHolder(LibMarketTopicDetailListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }


    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val topicDetailEntity = arrayList[position]
        when (holder) {
            is NormalHolder -> {
                holder.binding.libMarketTopicDetailListGoods.apply {
                    setIsShowOperateTag(true)
                    setIsShowSpecialTag(true)
                    setIsShowPresale(false)
                    setData(topicDetailEntity)
                    sourceName = this@ThemeBookSearchThemeGoodsListAdapter.sourceName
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
                                    sourceFrom = sourceName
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

                    if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, false)) {
                        Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, true)
                    }

                    jumpGoodsDetails(
                        spuCode = topicDetailEntity.spuCode,
                        sourceFrom = sourceName
                    )
                }
            }

            is UpdateHolder -> {

            }

            is FooterHolder -> {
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


    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<GoodsEntity>, clearOld: Boolean = false, hasData: Boolean = true) {
        this.arrayList.apply {
            if (clearOld) {
                removeIf { ListItemType.ITEM_EMPTY == it.listItemType }
                clear()
                addAll(arrayList)
            } else {
                removeIf { ListItemType.ITEM_EMPTY == it.listItemType }
                addAll(arrayList)
            }
        }
        if (!hasData) {
            this.arrayList.add(GoodsEntity(itemType = GoodsEntity.ThemeBookSearchThemeType.ITEM_FOOTER))
        }

        notifyDataSetChanged()
    }


    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                super.getItemOffsets(outRect, view, parent, state)
                val position = parent.getChildAdapterPosition(view)
                if (arrayList[position].itemType == GoodsEntity.ThemeBookSearchThemeType.ITEM_NORMAL) {
                    if (0 == position) {
                        outRect.top = 15.roundPx()
                    }
                    return
                }
            }
        })
    }

    inner class NormalHolder(val binding: LibMarketTopicDetailListBinding) : RecyclerView.ViewHolder(binding.root)

    inner class FooterHolder(val binding: LibMarketAdapterThemeBookAnimListFooterBinding) : RecyclerView.ViewHolder(binding.root)

    inner class UpdateHolder(val binding: LibMarketThemeBookThemeGoodsUpdateLocationBinding) : RecyclerView.ViewHolder(binding.root)


}