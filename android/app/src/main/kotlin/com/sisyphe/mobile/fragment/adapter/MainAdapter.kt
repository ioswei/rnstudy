package com.sisyphe.mobile.fragment.adapter

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelStoreOwner
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.gaea.pojo.response.BannerInfo
import com.sisyphe.gaea.pojo.response.CategoryModuleEntity
import com.sisyphe.gaea.pojo.response.HeavyInfo
import com.sisyphe.gaea.pojo.response.InsertBannerEntity
import com.sisyphe.gaea.pojo.response.KingKongInfo
import com.sisyphe.gaea.pojo.response.NewArrivalBookModuleEntity
import com.sisyphe.gaea.pojo.response.RecommendCategoryModuleEntity
import com.sisyphe.gaea.pojo.response.ShortModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialLargeModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.components.HeavyViewModel
import com.sisyphe.mobile.fragment.view.forCompose.BannerViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.BestSellingBookViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.CategoryBookViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.HeavyViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.InsertBannerAdvViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.KingKongViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.NewArrivalViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.NoMoreDataCardViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.ShortBookViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.SuperPopularityLargeViewForCompose
import com.sisyphe.mobile.fragment.view.forCompose.SuperPopularityShortViewForCompose
import com.sisyphe.mobile.viewModel.IndexViewModel
import kotlinx.serialization.Serializable
import javax.inject.Inject

class MainAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    val arrayList = arrayListOf<MainAdapterEntity>()

    private lateinit var indexViewModel: IndexViewModel

    private lateinit var heavyViewModel: HeavyViewModel

    private lateinit var viewModelStoreOwner: ViewModelStoreOwner

    internal fun setIndexViewModel(indexViewModel: IndexViewModel) {
        this.indexViewModel = indexViewModel
    }

    internal fun setHeavyViewModel(heavyViewModel: HeavyViewModel) {
        this.heavyViewModel = heavyViewModel
    }

    internal fun setViewModelStoreOwner(viewModelStoreOwner: ViewModelStoreOwner) {
        this.viewModelStoreOwner = viewModelStoreOwner
    }

    companion object {
        const val ITEM_BANNER = 1
        const val ITEM_KING_KONG = 2
        const val ITEM_HEAVY = 3
        const val ITEM_SUPER_POPULARITY_LARGE = 4
        const val ITEM_SUPER_POPULARITY_SHORT = 5
        const val ITEM_INSERT_BANNER_ADV = 6
        const val ITEM_NEW_ARRIVAL_BOOK = 7
        const val ITEM_CATEGORY_BOOK = 8
        const val ITEM_BEST_SELLING_BOOKS = 9
        const val ITEM_SHORT_BOOKS = 10
        const val ITEM_FOOTER = 11
        const val ITEM_EMPTY = 12
    }

    override fun getItemViewType(position: Int): Int {
        return if (position in 0 until arrayList.size) {
            when (arrayList[position].mainAdapterItemType) {
                MainAdapterItemType.KING_KONG_AREA -> ITEM_KING_KONG
                MainAdapterItemType.BANNER_AREA -> ITEM_BANNER
                MainAdapterItemType.HEAVY_AREA -> ITEM_HEAVY
                MainAdapterItemType.SUPER_POPULARITY_LARGE_AREA -> ITEM_SUPER_POPULARITY_LARGE
                MainAdapterItemType.SUPER_POPULARITY_SHORT_AREA -> ITEM_SUPER_POPULARITY_SHORT
                MainAdapterItemType.INSERT_BANNER_ADV_AREA -> ITEM_INSERT_BANNER_ADV
                MainAdapterItemType.NEW_ARRIVAL_BOOK_AREA -> ITEM_NEW_ARRIVAL_BOOK
                MainAdapterItemType.CATEGORY_BOOK_AREA -> ITEM_CATEGORY_BOOK
                MainAdapterItemType.BEST_SELLING_BOOKS_AREA -> ITEM_BEST_SELLING_BOOKS
                MainAdapterItemType.SHORT_AREA -> ITEM_SHORT_BOOKS
                MainAdapterItemType.FOOTER_AREA -> ITEM_FOOTER
                MainAdapterItemType.NONE -> ITEM_EMPTY
            }
        } else {
            ITEM_EMPTY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return when (viewType) {
            ITEM_BANNER -> BannerHolder(BannerViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_KING_KONG -> KingKongHolder(KingKongViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_HEAVY -> HeavyHolder(HeavyViewForCompose(
                context = parent.context,
                viewModelStoreOwner = viewModelStoreOwner,
                heavyViewModel = heavyViewModel
            ).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_SUPER_POPULARITY_LARGE -> SuperPopularityLargeHolder(SuperPopularityLargeViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_SUPER_POPULARITY_SHORT -> SuperPopularityShortHolder(SuperPopularityShortViewForCompose(parent.context, guideIndexViewModel = indexViewModel).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_INSERT_BANNER_ADV -> InsertBannerAdvHolder(InsertBannerAdvViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_NEW_ARRIVAL_BOOK -> NewArrivalBookHolder(NewArrivalViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_CATEGORY_BOOK -> CategoryBookHolder(CategoryBookViewForCompose(context = parent.context, indexViewModel = indexViewModel).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_BEST_SELLING_BOOKS -> BestSellingBooksHolder(BestSellingBookViewForCompose(parent.context, indexViewModel = indexViewModel).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_SHORT_BOOKS -> ShortBookHolder(ShortBookViewForCompose(context = parent.context, indexViewModel = indexViewModel, guideIndexViewModel = indexViewModel).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
            })

            ITEM_FOOTER -> FooterHolder(NoMoreDataCardViewForCompose(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                setBackgroundColor(Color.parseColor("#F5F5F5"))
            })

            ITEM_EMPTY -> EmptyHolder(View(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                setBackgroundColor(Color.parseColor("#F5F5F5"))
            })

            else -> EmptyHolder(View(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
                setBackgroundColor(Color.parseColor("#F5F5F5"))
            })
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is BannerHolder -> {
                val bannerInfo = bean.bannerInfo
                bannerInfo?.bannerList?.let {
                    holder.view.insert(it)
                }
                holder.view.apply {
                    val mLayoutParams = layoutParams as RecyclerView.LayoutParams
                    layoutParams = mLayoutParams
                }
            }

            is KingKongHolder -> {
                holder.view.apply {
                    bean.kingKongInfo?.let {
                        insert(it)
                    }
                }
            }

            is HeavyHolder -> {
                val heavyInfo = bean.heavyInfo
                heavyInfo?.heavyList?.let {
                    holder.view.apply {
                        this.insert(it)
                        setOnHighlightStateChangeListener { id ->
                            it.map { it.highlight = false }
                            it.find { it.goods[0].releaseCalendarId == id }?.highlight = true
                        }

                        setOnWantedStateChangeListener { id, wanted, wantedNumber ->
                            it.find { it.goods[0].releaseCalendarId == id }?.goods?.get(0)?.apply {
                                this.wanted = wanted
                                this.wantedNum = wantedNumber
                            }
                        }
                    }
                }
            }

            is SuperPopularityLargeHolder -> {
                bean.specialLargeEntity?.let {
                    holder.view.apply {
                        insert(indexViewModel, it)
                        setOnRefresh { index, cardType, title, _ ->
                            if (cardType == bean.specialLargeEntity.cardType) {
                                bean.specialLargeEntity.index = index
                                bean.specialLargeEntity.title = title
                            }
                        }
                    }
                }
            }

            is SuperPopularityShortHolder -> {
                bean.specialShortEntity?.let {
                    holder.view.apply {
                        insert(it)
                        setOnRefresh {
                            bean.specialShortEntity.index = it
                        }
                    }
                }
            }

            is InsertBannerAdvHolder -> {
                bean.insertBannerEntity?.let {
                    holder.view.apply {
                        insert(indexViewModel, it)
                    }
                }
            }

            is NewArrivalBookHolder -> {
                bean.newArrivalBookModuleEntity?.let {
                    holder.view.apply {
                        insert(indexViewModel, it)
                        setOnRefresh { index, cardType ->
                            if (cardType == bean.newArrivalBookModuleEntity.cardType) {
                                bean.newArrivalBookModuleEntity.index = index
                            }
                        }
                    }
                }
            }

            is CategoryBookHolder -> {
                bean.categoryModuleEntity?.apply {
                    holder.view.insert(
                        categoryModuleEntity = this,
                    ) { title, categoryLabelList, categoryFirstPageList ->
                        title?.let {
                            this.title = it
                        }
                        categoryLabelList?.let {
                            this.categoryLabelList = it
                        }
                        categoryFirstPageList?.let {
                            this.categoryFirstPageList = it
                        }
                    }
                }
            }

            is ShortBookHolder -> {
                bean.shortEntity?.apply {
                    holder.view.insert(shortModuleEntity = this)
                }
            }

            is BestSellingBooksHolder -> {
                bean.recommendCategoryModuleEntity?.apply {
                    holder.view.insert(this) { title, categoryLabelList, categoryFirstPageList ->
                        title?.let {
                            this.recommendTitle = it
                        }
                        categoryLabelList?.let {
                            this.recommendLabelList = it
                        }
                        categoryFirstPageList?.let {
                            this.recommendFirstPageList = it
                        }
                    }
                }
            }

            is FooterHolder -> {}

            is EmptyHolder -> {}
        }
    }

    inner class BannerHolder(val view: BannerViewForCompose) : ViewHolder(view)

    inner class KingKongHolder(val view: KingKongViewForCompose) : ViewHolder(view)

    inner class HeavyHolder(val view: HeavyViewForCompose) : ViewHolder(view)

    inner class SuperPopularityLargeHolder(val view: SuperPopularityLargeViewForCompose) : ViewHolder(view)

    inner class SuperPopularityShortHolder(val view: SuperPopularityShortViewForCompose) : ViewHolder(view)

    inner class InsertBannerAdvHolder(val view: InsertBannerAdvViewForCompose) : ViewHolder(view)

    inner class NewArrivalBookHolder(val view: NewArrivalViewForCompose) : ViewHolder(view)

    inner class CategoryBookHolder(val view: CategoryBookViewForCompose) : ViewHolder(view)

    inner class ShortBookHolder(val view: ShortBookViewForCompose) : ViewHolder(view)

    inner class BestSellingBooksHolder(val view: BestSellingBookViewForCompose) : ViewHolder(view)

    inner class FooterHolder(val view: NoMoreDataCardViewForCompose) : ViewHolder(view)

    inner class EmptyHolder(view: View) : ViewHolder(view)

    fun insert(arrayList: List<MainAdapterEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: List<MainAdapterEntity>) {
        this.arrayList.apply {
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }
}

@Serializable
data class MainAdapterEntity(

    val mainAdapterItemType: MainAdapterItemType = MainAdapterItemType.NONE,

    /**
     * Banner 数据
     */
    val bannerInfo: BannerInfo? = null,

    /**
     * 金刚区数据
     */
    val kingKongInfo: KingKongInfo? = null,

    /**
     * 重磅数据
     */
    val heavyInfo: HeavyInfo? = null,

    /**
     * 大图商品列表
     */
    val specialLargeEntity: SpecialLargeModuleEntity? = null,

    /**
     * 小图商品列表
     */
    val specialShortEntity: SpecialShortModuleEntity? = null,

    /**
     * 插图广告
     */
    val insertBannerEntity: InsertBannerEntity? = null,

    /**
     * 新书
     */
    val newArrivalBookModuleEntity: NewArrivalBookModuleEntity? = null,

    /**
     * 分类图书
     */
    val categoryModuleEntity: CategoryModuleEntity? = null,

    /**
     * 推荐分类
     */
    val recommendCategoryModuleEntity: RecommendCategoryModuleEntity? = null,

    /**
     * 通用小图商品
     */
    val shortEntity: ShortModuleEntity? = null

)

enum class MainAdapterItemType {

    /**
     * Banner
     */
    BANNER_AREA,

    /**
     * 金刚区
     */
    KING_KONG_AREA,

    /**
     * 重磅
     */
    HEAVY_AREA,

    /**
     * 大图商品列表
     */
    SUPER_POPULARITY_LARGE_AREA,

    /**
     * 小图商品列表
     */
    SUPER_POPULARITY_SHORT_AREA,

    /**
     * 插图广告
     */
    INSERT_BANNER_ADV_AREA,

    /**
     * 精选新书
     */
    NEW_ARRIVAL_BOOK_AREA,

    /**
     * 分类图书
     */
    CATEGORY_BOOK_AREA,

    /**
     * 畅销推荐
     */
    BEST_SELLING_BOOKS_AREA,

    /**
     * 通用小图商品列表
     */
    SHORT_AREA,

    /**
     * 页脚
     */
    FOOTER_AREA,

    /**
     * 默认空布局
     */
    NONE,
}