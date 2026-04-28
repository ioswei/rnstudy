package com.sisyphe.market.fragment.adapter


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.click
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.pojo.topic.MySubscribeEntity
import com.sisyphe.gaea.pojo.topic.TopicRankingType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterMyThemeListFooterBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeSearchBookBrowsingHistoryListBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeSearchBookSubscriptionListNoDataBinding
import com.sisyphe.market.event.ThemeBookSearchMyThemeCloseMyThemeEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject
import kotlin.math.roundToInt

/***
 * 浏览历史适配器
 */
class ThemeSearchBookMyBrowsingHistoryListAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>(),
    CoroutineScope by MainScope() {

    private val arrayList = arrayListOf<MySubscribeEntity>()

    private val itemWidth = (screenWidth - 43.px()) / 2

    private val itemHeight = itemWidth - 6

    companion object {
        const val ITEM_NORMAL = 0
        const val ITEM_FOOTER = 1
        const val ITEM_NO_DATA = 2
    }


    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].itemType) {
            TopicRankingType.ITEM_NORMAL -> {
                ITEM_NORMAL
            }

            TopicRankingType.ITEM_FOOTER -> {
                ITEM_FOOTER
            }

            TopicRankingType.ITEM_NO_DATA -> {
                ITEM_NO_DATA
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_NORMAL -> {
                Holder(LibMarketAdapterThemeSearchBookBrowsingHistoryListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_FOOTER -> {
                FooterHolder(LibMarketAdapterMyThemeListFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_NO_DATA -> {
                NoDataHolder(LibMarketAdapterThemeSearchBookSubscriptionListNoDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                Holder(LibMarketAdapterThemeSearchBookBrowsingHistoryListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is Holder -> {
                holder.binding.root.layoutParams = ConstraintLayout.LayoutParams(itemWidth.roundToInt(), itemHeight.roundToInt()).apply {
                    if (0 == position % 2) {
                        setMargins(16.roundPx(), 0, 0, 0)
                    } else {
                        setMargins(0, 0, 16.roundPx(), 0)
                    }
                }

                val topicRankingEntity = arrayList[position]

                //显示主标题
                with(holder.binding.libMarketAdapterThemeSearchBookBrowsingHistoryListTitle) {
                    val title = topicRankingEntity.topicName
                    text = String.format("%s", title)
                }

                //显示副标题
                holder.binding.libMarketAdapterThemeSearchBookBrowsingHistoryListSubTitle.text = topicRankingEntity.topicPath

                //总多少书本
                val bookAmount = topicRankingEntity.goodsCount
                holder.binding.libMarketAdapterThemeSearchBookBrowsingHistoryListCount.text = String.format("共%s本", bookAmount)

                holder.binding.libMarketAdapterThemeSearchBookBrowsingHistoryListBookImage.apply {

                    var width = 62f
                    var height = 94f

                    if (topicRankingEntity.topicName.length > 11) {
                        width = 52f
                        height = 80f
                    }

                    render(
                        bookList = topicRankingEntity.topicImage.toMutableList(),
                        bookStackSize = BookStackView.BookStackSize.CUSTOM,
                        size = BookStackView.Size(width, height)
                    )
                    setSpacing(12u)


                }

                holder.binding.libMarketAdapterThemeSearchBookBrowsingHistoryListBackgroundView.setBackgroundResource(getBackgroundDrawable(position))
                holder.binding.root.setRepeatClickListener {
                    //1 如果有新增数据，则取消按钮显示
                    topicRankingEntity.updateCount = 0

                    //2 跳转到ThemeSearchBookThemeListActivity页面
                    ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_CODE, topicRankingEntity.topicCode)
                        .navigation()
                }
            }

            is NoDataHolder -> {
                holder.binding.libMarketAdapterThemeSearchBookSubscriptionListNoDataTitle.text = "你还没有浏览任何主题"

                //去逛逛
                holder.binding.libMarketAdapterThemeSearchBookSubscriptionListNoDataTitleHangAround.click {
                    //关闭图层
                    EventBus.getDefault().post(ThemeBookSearchMyThemeCloseMyThemeEvent())
                }
            }

            else -> {
            }
        }
    }

    private val backgroundDrawableList = listOf(
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_red,
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_yellow,
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_blue,
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_green,
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_purple,
        R.drawable.lib_market_ic_adapter_topic_ranking_list_item_bg_gray,
    )

    /**
     * 获取背景图片
     */
    private fun getBackgroundDrawable(position: Int): Int {
        return backgroundDrawableList[position % 6]
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<MySubscribeEntity>, clearOld: Boolean = false) {
        this.arrayList.apply {
            if (arrayList.size == 0) {
                removeIf { it.itemType == TopicRankingType.ITEM_FOOTER }
                arrayList.add(MySubscribeEntity(itemType = TopicRankingType.ITEM_NO_DATA))
            } else {
                if (clearOld) {
                    clear()
                }
                arrayList.add(MySubscribeEntity(itemType = TopicRankingType.ITEM_FOOTER))
            }
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is GridLayoutManager) {
            layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return try {
                        when (this@ThemeSearchBookMyBrowsingHistoryListAdapter.arrayList[position].itemType) {
                            TopicRankingType.ITEM_NORMAL -> {
                                1
                            }

                            TopicRankingType.ITEM_FOOTER -> {
                                2
                            }

                            TopicRankingType.ITEM_NO_DATA -> {
                                2
                            }
                        }
                    } catch (e: Exception) {
                        2
                    }
                }
            }
        }
    }

    inner class Holder(val binding: LibMarketAdapterThemeSearchBookBrowsingHistoryListBinding) : RecyclerView.ViewHolder(binding.root)
    inner class FooterHolder(val binding: LibMarketAdapterMyThemeListFooterBinding) : RecyclerView.ViewHolder(binding.root)
    inner class NoDataHolder(val binding: LibMarketAdapterThemeSearchBookSubscriptionListNoDataBinding) : RecyclerView.ViewHolder(binding.root)


}