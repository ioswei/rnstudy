package com.sisyphe.search.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibSearchComprehensiveAdViewBinding
import com.sisyphe.framework.databinding.LibSearchComprehensiveBestAuthorItemBinding
import com.sisyphe.framework.databinding.LibSearchComprehensiveGoodsItemBinding
import com.sisyphe.framework.databinding.LibSearchComprehensiveMaybeThemeBinding
import com.sisyphe.framework.databinding.LibSearchComprehensiveTopResultBinding
import com.sisyphe.framework.databinding.LibSearchResultIndictorViewBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.framework.widget.supertext.SuperTextView
import com.sisyphe.gaea.entity.AdvertisementEntity
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.entity.SearchTopEntity
import com.sisyphe.gaea.pojo.response.BestMatchResponse
import com.sisyphe.gaea.pojo.response.NewSearchResultResponse.DataBean.DataBeanResult
import com.sisyphe.search.entity.ComprehensiveFittingData
import com.sisyphe.search.enum.ComprehensiveEnum
import com.sisyphe.search.view.SearchResultTopIndicatorView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject

class SearchComprehensiveAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private var arrayList = mutableListOf<ComprehensiveFittingData>()

    private val params: HashMap<Int, SearchThemeAdapter> = HashMap()

    private var indicatorViewPosition = 0

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    private var searchStr: String = ""

    private var hasBest: Boolean = false

    private var sourceName: String = "搜索结果页"

    /**
     * 搜索来源
     */
    var sourceFrom: String = ""

    var fragmentManager: FragmentManager? = null

    var productViewModel: ProductViewModel? = null

    var shoppingCartViewModel: ShoppingCartViewModel? = null

    var filterBlock: (() -> Unit)? = null

    var onClickOnlyLookhasStock: ((Boolean) -> Unit)? = null

    var chooseTypeBlock: ((type: Int) -> Unit)? = null

    var executeShoppingAnim: ((view: View, url: String, data: DataBeanResult) -> Unit)? = null

    var arrivalReminder: ((data: DataBeanResult) -> Unit)? = null

    private var mAbTestValue = ""

    init {
        ARouter.getInstance().inject(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ComprehensiveEnum.BEST_MATCH_TITLE.type -> {
                MyViwHolder(SuperTextView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT,
                        8f.roundPx()
                    ).apply {
                        setMargins(16f.roundPx(), 0, 16f.roundPx(), 0)
                    }
                    setPadding(12f.roundPx(), 0, 0, 0)
                    setBackgroundColor_(Color.WHITE)
                    setBackgroundPressedColor(Color.WHITE)
                    setTextColor_(Color.parseColor("#666666"))
                    setTopLeftRadius(8.px())
                    setTopRightRadius(8.px())
                    textSize = 14f
                })
            }


            ComprehensiveEnum.BEST_MATCH_AUTHOR.type -> {
                BestMatchAuthor(
                    LibSearchComprehensiveBestAuthorItemBinding.inflate(
                        LayoutInflater.from(
                            parent.context
                        ), parent, false
                    )
                )
            }

            ComprehensiveEnum.BEST_MATCH_PUBLISHER.type -> {
                BestMatchPublisher(
                    LibSearchComprehensiveBestAuthorItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ComprehensiveEnum.BEST_MAYBE_FOOTER.type -> {
                MyViwHolder(SuperTextView(parent.context).apply {
                    layoutParams = RecyclerView.LayoutParams(
                        RecyclerView.LayoutParams.MATCH_PARENT,
                        8f.roundPx()
                    ).apply {
                        setMargins(16f.roundPx(), 0, 16f.roundPx(), 6f.roundPx())
                    }
                    setBackgroundColor_(Color.parseColor("#FFFFFF"))
                    setBackgroundPressedColor(Color.parseColor("#FFFFFF"))
                    setBottomLeftRadius(8.px())
                    setBottomRightRadius(8.px())
                })
            }


            ComprehensiveEnum.MATCH_GOODS.type -> {
                MatchGoods(
                    LibSearchComprehensiveGoodsItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ComprehensiveEnum.MATCH_ADVERTISEMENT.type -> {
                BestMatchAd(
                    LibSearchComprehensiveAdViewBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ComprehensiveEnum.MATCH_TOP_RESULT.type -> {
                BestMatchTopResult(
                    LibSearchComprehensiveTopResultBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            ComprehensiveEnum.MATCH_TOP_RESULT_INDICTOR.type -> {
                BestMatchTopIndicator(
                    LibSearchResultIndictorViewBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }


            else -> {
                MyViwHolder(TextView(parent.context))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MaybeTheme -> {
                val item = arrayList[position].data as MutableList<BestMatchResponse.TagBean>
                holder.binding.libSearchAdapterMaybeList.apply {
                    isNestedScrollingEnabled = false
                    if (layoutManager !is LinearLayoutManager) {
                        val manager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                        manager.initialPrefetchItemCount = 3
                        layoutManager = manager
                    }
                    adapter = getAdapterCache(position, item)
                }
            }

            is BestMatchAuthor -> {
                val authorEntity = arrayList[position].data as AuthorBean
                renderBestAuthor(holder, authorEntity)
            }

            is BestMatchPublisher -> {
                val pressEntity = arrayList[position].data as PressEntity
                renderBestPublisher(holder, pressEntity)
            }

            is MatchGoods -> {
                val goodsEntity = arrayList[position].data as DataBeanResult
                holder.binding.libSearchAdapterComprehensiveGoodsListData.setData(
                    goodsEntity,
                    { view, url ->
                        //购物车
                        executeShoppingAnim?.invoke(view, url, goodsEntity)
                    },
                    {
                        //到货提醒
                        arrivalReminder?.invoke(goodsEntity)
                    },
                    {
                        //进入商品详情
                        Poseidon.putString(
                            CommonConstant.EXTRA_SEARCH_SPU_CODE,
                            goodsEntity.spuCode
                        )
                        jumpGoodsDetails(
                            spuCode = goodsEntity.spuCode,
                            sourceFrom = sourceName
                        )
                    })
            }

            is BestMatchAd -> {
                showAd(holder, arrayList[position].data as AdvertisementEntity)
            }

            is BestMatchTopResult -> {
                val data = arrayList[position].data as SearchTopEntity
                showTopResult(holder, data, position)
            }

            is BestMatchTopIndicator -> {
                holder.binding.libSearchFragmentSearchResultTopIndicator.setIndicatorClickListener(
                    object : SearchResultTopIndicatorView.IndicatorViewClickListener {
                        override fun onClickChooseType(type: Int) {
                            chooseTypeBlock?.invoke(type)
                        }

                        override fun onClickFilter() {
                            filterBlock?.invoke()
                        }

                        override fun onClickOnlyLookHasStock(isChooseAvailable: Boolean) {
                            onClickOnlyLookhasStock?.invoke(isChooseAvailable)
                        }
                    })
            }

        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return arrayList[position].enum.type
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setNewData(data: MutableList<ComprehensiveFittingData>, keyWord: String, hasBest: Boolean) {
        searchStr = keyWord
        this.hasBest = hasBest
        arrayList.clear()
        arrayList.addAll(data)
        notifyDataSetChanged()
    }


    fun insertData(goodsData: ArrayList<DataBeanResult>) {
        val startSize = arrayList.size
        goodsData.forEach {
            arrayList.add(ComprehensiveFittingData(ComprehensiveEnum.MATCH_GOODS, it))
        }
        notifyItemRangeInserted(startSize, goodsData.size)
    }

    /**
     * 设置abtest方案，主要用于埋点
     */
    fun setAbTestValue(abTestValue: String?) {
        mAbTestValue = abTestValue ?: ""
    }

    fun getArrayList(): MutableList<ComprehensiveFittingData> {
        return arrayList
    }

    fun getIndicatorViewPosition(): Int {
        return indicatorViewPosition
    }

    fun setIndicatorViewPosition(indicatorViewPosition: Int) {
        this.indicatorViewPosition = indicatorViewPosition
    }


    /**
     * 最佳匹配-作者
     */
    private fun renderBestAuthor(holder: BestMatchAuthor, bean: AuthorBean) {
        holder.binding.libSearchAdapterBestAuthorCutName.text =
            if (bean.authorName.isNotEmpty()) bean.authorName.substring(0, 1) else ""
        holder.binding.libSearchAdapterBestAuthorTitle.text = bean.authorName
        // 1作者 2译者 3编者 4插画作家 5责任编辑 6编著 7校注 8注释
        holder.binding.libSearchAdapterBestAuthorDes.text = when (bean.authorType) {
            1 -> {
                String.format("作者,%s", bean.masterpiece)
            }

            2 -> {
                String.format("译者,%s", bean.masterpiece)
            }

            3 -> {
                String.format("编者,%s", bean.masterpiece)
            }

            4 -> {
                String.format("插画作家,%s", bean.masterpiece)
            }

            5 -> {
                String.format("责任编辑,%s", bean.masterpiece)
            }

            6 -> {
                String.format("编著,%s", bean.masterpiece)
            }

            7 -> {
                String.format("校注,%s", bean.masterpiece)
            }

            8 -> {
                String.format("注释,%s", bean.masterpiece)
            }

            else -> {
                String.format("未知,%s", bean.masterpiece)
            }
        }
        holder.binding.root.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.authorDetail)
                .withString(CommonConstant.BundleKey.AUTHOR_CODE, bean.authorCode)
                .navigation()

        }
    }

    /**
     * 最佳匹配-出版社
     */
    private fun renderBestPublisher(holder: BestMatchPublisher, bean: PressEntity) {
        holder.binding.libSearchAdapterBestAuthorCutName.text =
            if (bean.pressSearchName.isNotEmpty()) bean.pressSearchName.substring(0, 1) else ""
        holder.binding.libSearchAdapterBestAuthorTitle.text = bean.pressSearchName
        holder.binding.libSearchAdapterBestAuthorDes.text = bean.pressSearchType
        holder.binding.root.setRepeatClickListener {
            // 跳转到新增页面-出版社详情页
            ARouter.getInstance().build(Router.ActivityScope.pressProductActivity)
                .withString(CommonConstant.BundleKey.SEARCH_PRESS_NAME, bean.pressName)
                .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_NAME, bean.pressSearchName)
                .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_TYPE, bean.pressSearchType)
                .navigation()
        }
    }


    /**
     * 显示搜索页广告
     */
    private fun showAd(holder: BestMatchAd, advertisementEntity: AdvertisementEntity) {
        holder.binding.libFrameworkAdapterAdRoundedImageView.loadSrcImage(url = advertisementEntity.advertisementImgUrl)
        holder.binding.libFrameworkAdapterAdRoundedImageView.setOnClickListener {
            jumpNewAction(
                linkType = advertisementEntity.linkType,
                skipValue = advertisementEntity.skipValue,
                subSkipValue = advertisementEntity.subSkipValue,
                subSkipType = advertisementEntity.subSkipType.toString(),
                skipName = advertisementEntity.skipName,
                sourceName = "搜索页广告"
            )
        }
    }

    /**
     * 显示顶部广告
     */
    private fun showTopResult(
        holder: BestMatchTopResult,
        searchTopEntity: SearchTopEntity,
        position: Int
    ) {
        holder.binding.libFrameworkSearchComprehensiveTopResultTopView.setData(
            searchTopEntity,
            searchStr,
            position,
            hasBest
        )
    }

    private fun getAdapterCache(
        position: Int,
        beans: MutableList<BestMatchResponse.TagBean>
    ): SearchThemeAdapter? {
        return if (params[position] != null) {
            params[position]?.notifyData(beans)
            params[position]
        } else {
            context.let {
                val adapter = SearchThemeAdapter(it, beans)
                params[position] = adapter
                adapter
            }
        }
    }


    inner class MyViwHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    inner class MaybeTheme(val binding: LibSearchComprehensiveMaybeThemeBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class MatchGoods(val binding: LibSearchComprehensiveGoodsItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BestMatchAuthor(val binding: LibSearchComprehensiveBestAuthorItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BestMatchPublisher(val binding: LibSearchComprehensiveBestAuthorItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BestMatchAd(val binding: LibSearchComprehensiveAdViewBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BestMatchTopResult(val binding: LibSearchComprehensiveTopResultBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BestMatchTopIndicator(val binding: LibSearchResultIndictorViewBinding) :
        RecyclerView.ViewHolder(binding.root)


}