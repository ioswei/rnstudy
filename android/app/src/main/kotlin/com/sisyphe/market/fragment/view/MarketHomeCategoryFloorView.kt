package com.sisyphe.market.fragment.view

import android.content.Context
import android.graphics.Color
import android.text.InputFilter
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.children
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.image.loadSrcSupportGif

import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.framework.view.StickyNavLayouts
import com.sisyphe.gaea.pojo.market.entity.FilterType
import com.sisyphe.gaea.pojo.market.entity.FloorBanner
import com.sisyphe.gaea.pojo.market.entity.FloorStyleContent
import com.sisyphe.gaea.pojo.market.entity.FloorStyleContentCategory
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorInfoRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorTabPageRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryFloorTabShowRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.CategoryDetailFilterBarView
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryFloorBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeCategoryAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlin.math.abs


/**
 * 商城首页-分类楼层控件
 */
@AndroidEntryPoint
class MarketHomeCategoryFloorView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    //当前点击事件
    private var currentClickPosition = -1
    private var binding =
        LibMarketHomeCategoryFloorBinding.inflate(LayoutInflater.from(context), this, true)

    private val mAdapter = MarketHomeCategoryAdapter(clickBlock = {
        currentClickPosition = it
        //isAllowGuide = true
    }, longClickBlock = { context, animationView, sharedElementView, spuCode, spuName, imageUrl ->
        //隐藏引导
        //binding.libFrameworkGuideSimilarityGuide.visibility = View.GONE
        //跳转找相似
        JumpSimilarityUtil.jumpPage2Animation(
            context = context,
            animationView = animationView,
            sharedElement = sharedElementView,
            spuCode = spuCode,
            appShowName = spuName,
            imageUrl = imageUrl
        )
    })
    private var floorId: String = "0"
    private var mFloorEntity: MarketHomeCategoryFloorEntity? = null
    private var mTitleData = mutableListOf<FloorStyleContentCategory>()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        binding.libMarketHomeCategoryFloorContent.apply {
            layoutManager = GridLayoutManager(
                context, 2, RecyclerView.HORIZONTAL, false
            ).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (mAdapter.getItemViewType(position) == HomeFloorBean.ITEM_BIG_PRODUCT || mAdapter.getItemViewType(
                                position
                            ) == HomeFloorBean.ITEM_AD || mAdapter.getItemViewType(position) == HomeFloorBean.ITEM_STATIONERY_PRODUCT_LAST
                        ) {
                            2
                        } else {
                            1
                        }
                    }
                }
            }
            adapter = mAdapter
        }
        setTabScroll()
        setContentScroll()
        mAdapter.setJumpCategoryDetailBlock {
            jumpCategoryDetail(it)
        }
        binding.libMarketHomeCategoryFloorSticky.apply {
            setOnStartActivity(
                object : StickyNavLayouts.OnStartActivityListener {
                    override fun onStart() {
                        if (mFloorEntity?.selectFilter != FilterType.ALL && mFloorEntity?.hasNextPage == true) {
                            getFilterPage()
                        } else {
                            binding.libMarketHomeCategoryFloorTitle.performClick()
                        }
                    }
                }
            )
        }
        binding.libMarketHomeCategoryFloorTitle.setRepeatClickListener {
            jumpCategoryDetail()
        }
        binding.libMarketHomeCategoryFloorTitleDescribe.setRepeatClickListener {
            binding.libMarketHomeCategoryFloorTitle.performClick()
        }
        binding.libMarketHomeCategoryFloorBannerBig.setRepeatClickListener {
            mFloorEntity?.categoryFloorStyleConfig?.banner2?.let {
                jumpPage(it)
            }
        }
        binding.libMarketHomeCategoryFloorBannerSmall.setRepeatClickListener {
            mFloorEntity?.categoryFloorStyleConfig?.banner1?.let {
                jumpPage(it)
            }
        }
    }


    /**
     * 设置内容数据
     */
    fun setData(bean: MarketHomeCategoryFloorEntity, floorId: String) {
        this.floorId = floorId
        mFloorEntity = bean
        mFloorEntity?.let { mAdapter.setFloorEntity(it) }
        setShowStyle(mFloorEntity?.type ?: "STYLE_ONE")
        if (mFloorEntity?.isLocalCover == true) {
            bindData()
            setFilterShow()
        } else {
            getData()
            getFilterShow()
        }
    }

    private fun getData() {
        mFloorEntity?.pageIndex = 1
        marketHomeViewmodel.marketHomeCategoryFloorInfo(
            MarketHomeCategoryFloorInfoRequest(floorId)
        ).observe(activity) {
            it.response?.let { response ->
                mFloorEntity?.categoryFloorStyleConfig = response.data?.categoryFloorStyleConfig
                mFloorEntity?.isLocalCover = true
                bindData()
            } ?: it.errorResponse?.let { errorResponse ->
                context.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 获取筛选条件数据
     */
    private fun getFilterShow() {
        marketHomeViewmodel.marketHomeCategoryFloorTabShow(
            MarketHomeCategoryFloorTabShowRequest(floorId)
        ).observe(activity) {
            it.response?.let { response ->
                response.data?.showTabs?.forEach { tabStr ->
                    when (tabStr) {
                        "SELL" -> {
                            mFloorEntity?.isShowSelling = true
                        }

                        "NEW_GOODS" -> {
                            mFloorEntity?.isShowNewBook = true
                        }

                        "DISCOUNT" -> {
                            mFloorEntity?.isShowPreferential = true
                        }
                    }
                }
                setFilterShow()
            }
        }
    }

    /**
     * 获取筛选分页数据
     */
    private fun getFilterPage(isFirst: Boolean = false) {
        mFloorEntity?.let { mFloorEntity ->
            if (isFirst) {
                mFloorEntity.hasNextPage = true
                mFloorEntity.pageIndex = 1
            } else {
                mFloorEntity.pageIndex += 1
            }
            marketHomeViewmodel.marketHomeCategoryFloorTabPage(
                MarketHomeCategoryFloorTabPageRequest(
                    id = floorId, cursorStart = if (mFloorEntity.pageIndex == 1) {
                        1
                    } else {
                        mFloorEntity.pageIndex * 10 - 10 + 2
                    }, cursorEnd = if (mFloorEntity.pageIndex == 1) {
                        11
                    } else {
                        mFloorEntity.pageIndex * 10 + 1
                    }, type = when (mFloorEntity.selectFilter) {
                        FilterType.SELLING -> "SELL"
                        FilterType.NEW_BOOK -> "NEW_GOODS"
                        FilterType.PREFERENTIAL -> "DISCOUNT"
                        else -> ""
                    }
                )
            ).observe(activity) {
                it.response?.let { response ->
                    if (mFloorEntity.pageIndex == 1) {
                        val mCategoryFloorContentList = mutableListOf<FloorStyleContent>()
                        mCategoryFloorContentList.add(
                            FloorStyleContent(
                                contentCategory = FloorStyleContentCategory(
                                    title = "${mFloorEntity.categoryFloorStyleConfig?.name}${
                                        when (mFloorEntity.selectFilter) {
                                            FilterType.SELLING -> "畅销"
                                            FilterType.NEW_BOOK -> "新品"
                                            FilterType.PREFERENTIAL -> "优惠"
                                            else -> ""
                                        }
                                    }",
                                    isFilter = true,
                                    color = mFloorEntity.categoryFloorStyleConfig?.titleColor
                                        ?: "#046626"
                                ).apply {
                                    response.data?.records?.let { it1 -> productInfoList.addAll(it1) }
                                },
                                type = "CATEGORY_TYPE",
                            )
                        )
                        mFloorEntity.categoryFloorStyleConfig?.categoryFloorContentList?.apply {
                            clear()
                            addAll(mCategoryFloorContentList)
                        }
                    } else {
                        mFloorEntity.categoryFloorStyleConfig?.categoryFloorContentList?.first()
                            ?.apply {
                                response.data?.records?.let { it1 ->
                                    contentCategory?.productInfoList?.addAll(
                                        it1
                                    )
                                }
                            }
                    }
                    mFloorEntity.hasNextPage = response.data?.hasNextPage ?: true
                    formatData()
                }
            }
        }
    }

    private fun bindData() {
        if (mFloorEntity?.categoryFloorStyleConfig == null) {
            visibility = GONE
        } else {
            visibility = VISIBLE
            setViewStyle()
            formatData()
        }
    }

    /**
     * 设置布局样式
     */
    private fun setViewStyle() {
        binding.libMarketHomeCategoryFloorColorBg.visibility = View.GONE
        binding.libMarketHomeCategoryFloorImageBg.visibility = View.GONE
        when (mFloorEntity?.categoryFloorStyleConfig?.bgStyle) {
            // 背景图片
            "BG_IMG" -> {
                binding.libMarketHomeCategoryFloorImageBg.apply {
                    visibility = View.VISIBLE
                    this.loadSrcImage(url = mFloorEntity?.categoryFloorStyleConfig?.bgStyleImg ?: "")
                }
            }
            // 背景颜色
            "CUSTOM_COLOR" -> {
                binding.libMarketHomeCategoryFloorColorBg.apply {
                    visibility = View.VISIBLE
                    try {
                        setBackgroundColor(
                            Color.parseColor(
                                mFloorEntity?.categoryFloorStyleConfig?.bgStyleColor ?: "#FFFFFF"
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        binding.libMarketHomeCategoryFloorTitle.apply {
            text = mFloorEntity?.categoryFloorStyleConfig?.name ?: ""
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTitleMore.apply {
            try {
                setColorFilter(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTitleDescribe.apply {
            text = mFloorEntity?.categoryFloorStyleConfig?.subName
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTypeAll.apply {
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTypeSelling.apply {
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTypeNewBook.apply {
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.libMarketHomeCategoryFloorTypePreferential.apply {
            try {
                setTextColor(
                    Color.parseColor(
                        mFloorEntity?.categoryFloorStyleConfig?.titleColor ?: "#000000"
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.root.apply {
            when (mFloorEntity?.categoryFloorStyleConfig?.padding) {
                // 无边距
                "NO_PADDING" -> {
                    setPadding(0, 0, 0, 0)
                }
                // 上边距
                "PADDING_TOP" -> {
                    setPadding(0, 6f.roundPx(), 0, 0)
                }
                // 下边距
                "PADDING_BOTTOM" -> {
                    setPadding(0, 0, 0, 6f.roundPx())
                }
                // 上+下边距
                "PADDING_TOP_BOTTOM" -> {
                    setPadding(0, 6f.roundPx(), 0, 6f.roundPx())
                }
            }
        }
    }

    /**
     * 格式化列表数据
     */
    private fun formatData() {
        mTitleData.clear()
        val homeFloorBeanList = mutableListOf<HomeFloorBean>()
        mFloorEntity?.categoryFloorStyleConfig?.let { mData ->
            mData.categoryFloorContentList.forEach { floorStyleContent ->
                when (floorStyleContent.type) {
                    // 分类
                    "CATEGORY_TYPE" -> {
                        floorStyleContent.contentCategory?.categoryDescColor =
                            mData.categoryDescColor
                        floorStyleContent.contentCategory?.productInfoList?.forEachIndexed { index, floorProductInfo ->
                            val homeFloorBean =
                                HomeFloorBean(categoryEntity = floorStyleContent.contentCategory?.apply {
                                    tag = "${mTitleData.size}"
                                } ?: run {
                                    FloorStyleContentCategory(
                                        title = "${mTitleData.size}",
                                        color = "#00FFFFFF",
                                        tag = "${mTitleData.size}"
                                    )
                                }, data = floorProductInfo.apply {
                                    priceColor = mData.priceColor
                                }, type = if (mFloorEntity?.type == "STYLE_FOUR") {
                                    if (index % 2 == 0 && floorStyleContent.contentCategory?.productInfoList?.size == (index + 1)) {
                                        HomeFloorBean.ITEM_STATIONERY_PRODUCT_LAST
                                    } else {
                                        HomeFloorBean.ITEM_STATIONERY_PRODUCT
                                    }
                                } else {
                                    if (index == 0) HomeFloorBean.ITEM_BIG_PRODUCT else HomeFloorBean.ITEM_NORMAL_PRODUCT
                                }
                                )
                            homeFloorBeanList.add(homeFloorBean)
                        }
                        floorStyleContent.contentCategory?.let { mTitleData.add(it) }
                    }
                    // 广告
                    "ADVERT_TYPE" -> {
                        val homeFloorBean = floorStyleContent.contentAdvert?.let {
                            HomeFloorBean(
                                categoryEntity = FloorStyleContentCategory(
                                    title = it.title.ifEmpty { "${mTitleData.size}" },
                                    color = if (it.title.isNotEmpty()) it.color else "#00FFFFFF",
                                    floorStyleContentAdvert = it,
                                    tag = "${mTitleData.size}"
                                ), data = it, type = HomeFloorBean.ITEM_AD
                            )
                        }
                        homeFloorBean?.let { homeFloorBeanList.add(it) }
                        homeFloorBean?.categoryEntity?.let { mTitleData.add(it) }
                    }
                }
            }
        }
        initTitleView()
        bindBannerData()
        mAdapter.setData(homeFloorBeanList, mFloorEntity?.categoryFloorStyleConfig?.name ?: "")
        if (mFloorEntity?.pageIndex == 1) {
            binding.libMarketHomeCategoryFloorContent.scrollToPosition(0)
        } else {
            binding.libMarketHomeCategoryFloorContent.smoothScrollBy(40f.roundPx(), 0)
        }
    }

    /**
     * 绑定banner数据
     */
    private fun bindBannerData() {
        val mDrawable = ResourcesCompat.getDrawable(
            context.resources, R.drawable.lib_framework_banner_pld_rectangle, null
        )
        binding.libMarketHomeCategoryFloorBannerBig.apply {
            mDrawable?.let {
                loadSrcSupportGif(
                    mFloorEntity?.categoryFloorStyleConfig?.banner2?.bannerImg ?: "", it, it
                )
            }
        }
        binding.libMarketHomeCategoryFloorBannerSmall.apply {
            mDrawable?.let {
                loadSrcSupportGif(
                    mFloorEntity?.categoryFloorStyleConfig?.banner1?.bannerImg ?: "", it, it
                )
            }
        }
    }

    /**
     * 初始化标题内容
     */
    private fun initTitleView() {
        if (binding.libMarketHomeCategoryFloorCategory.visibility == View.VISIBLE) {
            binding.libMarketHomeCategoryFloorCategory.removeAllViews()
            mTitleData.forEachIndexed { index, floorStyleContentCategory ->
                val titleContentCl = LinearLayout(context).apply {
                    layoutParams =
                        LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    // 控制第一个分类标题位置
                    x = if (index == 0) 16f.roundPx().toFloat() else screenWidth.toFloat()
                    tag = floorStyleContentCategory.tag
                    setPadding(0, 0, 12f.roundPx(), 0)
                    setRepeatClickListener {
                        mTitleData.find { it.tag == tag }?.let { category ->
                            // 如果是广告分类就跳广告，否则跳分类详情
                            category.floorStyleContentAdvert?.let { adBean ->
                                jumpNewAction(
                                    linkType = adBean.linkType,
                                    skipValue = adBean.skipValue,
                                    subSkipValue = adBean.subSkipValue,
                                    subSkipType = "${adBean.subSkipType}",
                                    skipName = adBean.skipName,
                                    sourceName = "商城页",
                                )
                            } ?: run {
                                jumpCategoryDetail(category)
                            }
                        }
                    }
                }
                val titleContentTv = TextView(context).apply {
                    layoutParams =
                        LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
                    text = floorStyleContentCategory.title
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    maxLines = 1
                    // 广告分类需要限制字数
                    if (floorStyleContentCategory.floorStyleContentAdvert != null) {
                        filters = arrayOf<InputFilter>(InputFilter.LengthFilter(12))
                    }
                    setPadding(0, 0, 0, 0)
                    gravity = Gravity.CENTER_VERTICAL
                    try {
                        setTextColor(Color.parseColor(floorStyleContentCategory.color))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                val titleContentMore = ImageView(context).apply {
                    visibility = if (floorStyleContentCategory.color == "#00FFFFFF") {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                    layoutParams =
                        LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
                    setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources, R.drawable.lib_market_ic_green_more, null
                        )
                    )
                    try {
                        setColorFilter(Color.parseColor(floorStyleContentCategory.color))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                titleContentCl.addView(titleContentTv)
                titleContentCl.addView(titleContentMore)
                binding.libMarketHomeCategoryFloorCategory.addView(titleContentCl)
            }
        }
    }

    /**
     * 跳转分类详情
     */
    private fun jumpCategoryDetail(floorStyleContentCategory: FloorStyleContentCategory? = null) {
        val router = ARouter.getInstance().build(Router.ActivityScope.marketHomeCategoryDetail)
        if (floorStyleContentCategory?.isFilter == true) {
            router.withString(
                CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER,
                when (mFloorEntity?.selectFilter) {
                    FilterType.SELLING -> CategoryDetailFilterBarView.CategoryDetailFilter.BestSell.type
                    FilterType.NEW_BOOK -> CategoryDetailFilterBarView.CategoryDetailFilter.NewGoods.type
                    FilterType.PREFERENTIAL -> CategoryDetailFilterBarView.CategoryDetailFilter.OnSale.type
                    else -> CategoryDetailFilterBarView.CategoryDetailFilter.Normal.type
                }
            )
        }
        if (mFloorEntity?.type == "STYLE_THREE") {
            router.withBoolean(CommonConstant.BundleKey.CATEGORY_SHOW, false)
        }
        router.withString(CommonConstant.BundleKey.FLOOR_ID, floorId)
        router.withString(
            CommonConstant.BundleKey.FLOOR_NAME, mFloorEntity?.categoryFloorStyleConfig?.name
        )
        floorStyleContentCategory?.let {
            router.withString(CommonConstant.BundleKey.CATEGORY_CODE, it.contentCategoryId)
        }
        router.navigation()
    }

    /**
     * 设置展示样式
     */
    private fun setShowStyle(style: String) {
        binding.libMarketHomeCategoryFloorTitle.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTitleMore.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTitleDescribe.visibility = View.GONE
        binding.libMarketHomeCategoryFloorBannerSmall.visibility = View.GONE
        binding.libMarketHomeCategoryFloorBannerBig.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTypeAll.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTypeSelling.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTypeNewBook.visibility = View.GONE
        binding.libMarketHomeCategoryFloorTypePreferential.visibility = View.GONE
        binding.libMarketHomeCategoryFloorCategory.visibility = View.GONE
        binding.libMarketHomeCategoryFloorDivide.visibility = View.INVISIBLE
        when (style) {
            "STYLE_ONE" -> showStyleOne()
            "STYLE_TWO" -> showStyleTwo()
            "STYLE_THREE" -> showStyleThree()
            "STYLE_FOUR" -> showStyleFour()
        }
    }

    /**
     * 显示样式一
     */
    private fun showStyleOne() {
        binding.libMarketHomeCategoryFloorTitle.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleMore.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorCategory.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorDivide.visibility = View.VISIBLE
    }

    /**
     * 显示样式二
     */
    private fun showStyleTwo() {
        binding.libMarketHomeCategoryFloorTitle.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleMore.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleDescribe.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorBannerSmall.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorBannerBig.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTypeAll.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTypeSelling.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTypeNewBook.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTypePreferential.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorCategory.visibility = View.VISIBLE
        setSelectFilterType(mFloorEntity?.selectFilter ?: FilterType.ALL)
    }

    /**
     * 显示样式三
     */
    private fun showStyleThree() {
        binding.libMarketHomeCategoryFloorTitle.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleMore.visibility = View.VISIBLE
    }

    /**
     * 显示样式四
     */
    private fun showStyleFour() {
        binding.libMarketHomeCategoryFloorTitle.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleMore.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorTitleDescribe.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorCategory.visibility = View.VISIBLE
        binding.libMarketHomeCategoryFloorDivide.visibility = View.VISIBLE
    }

    /**
     * 设置筛选条件展示
     */
    private fun setFilterShow() {
        if (mFloorEntity?.type == "STYLE_TWO") {
            binding.libMarketHomeCategoryFloorTypeAll.apply {
                visibility = View.VISIBLE
                setRepeatClickListener {
                    setSelectFilterType(FilterType.ALL)
                    getData()
                }
            }
            binding.libMarketHomeCategoryFloorTypeSelling.apply {
                visibility = if (mFloorEntity?.isShowSelling == true) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    setSelectFilterType(FilterType.SELLING)
                    getFilterPage(true)
                }
            }
            binding.libMarketHomeCategoryFloorTypeNewBook.apply {
                visibility = if (mFloorEntity?.isShowNewBook == true) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    setSelectFilterType(FilterType.NEW_BOOK)
                    getFilterPage(true)
                }
            }
            binding.libMarketHomeCategoryFloorTypePreferential.apply {
                visibility =
                    if (mFloorEntity?.isShowPreferential == true) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    setSelectFilterType(FilterType.PREFERENTIAL)
                    getFilterPage(true)
                }
            }
        }
    }

    /**
     * 设置选中排序
     */
    private fun setSelectFilterType(type: FilterType) {
        mFloorEntity?.selectFilter = type
        binding.libMarketHomeCategoryFloorTypeAll.apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            alpha = 0.7f
        }
        binding.libMarketHomeCategoryFloorTypeSelling.apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            alpha = 0.7f
        }
        binding.libMarketHomeCategoryFloorTypeNewBook.apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            alpha = 0.7f
        }
        binding.libMarketHomeCategoryFloorTypePreferential.apply {
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            alpha = 0.7f
        }
        when (type) {
            FilterType.ALL -> binding.libMarketHomeCategoryFloorTypeAll.apply {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                alpha = 1f
            }

            FilterType.SELLING -> binding.libMarketHomeCategoryFloorTypeSelling.apply {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                alpha = 1f
            }

            FilterType.NEW_BOOK -> binding.libMarketHomeCategoryFloorTypeNewBook.apply {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                alpha = 1f
            }

            FilterType.PREFERENTIAL -> binding.libMarketHomeCategoryFloorTypePreferential.apply {
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15f)
                alpha = 1f
            }
        }
    }

    /**
     * 标题跟随列表滑动
     *
     * 处理逻辑：获取当前可见列表内容，循环判断当前显示的内容是否都是当前显示标题下的。
     * 如果是就校准一下标题的位置。
     * 如果不是就对内容进行循环判断，拿到前面一个分类的标题的View(FT)和后面一个分类标题View(BT)，
     * 同时拿到前面一个分类内容的最后View(FC)和后面一个分类内容的第一个View(BC)。
     * 如果FT的右侧x坐标大于FC的右侧x坐标，并且FT已经处于最左边，此时FT需要继续向左边移动。直至移除屏幕为止。否则FT保持在最左边。
     * 如果BT
     */
    private fun setTabScroll() {
        binding.libMarketHomeCategoryFloorContent.apply {
            addOnScrollListener(object : OnScrollListener() {
                private var frontTitleView: View? = null
                private var behindTitleView: View? = null
                private var frontItemViewEndX = 0
                private var frontTitleViewEndX = 0
                private var behindItemViewX = 0
                private var behindTitleViewX = 0
                private val frontTitlePadding = 16f.roundPx()

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val firstVisiblePosition =
                        (recyclerView.layoutManager as GridLayoutManager).findFirstVisibleItemPosition()
                    val lastVisiblePosition =
                        (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                    if (mAdapter.getItemData(firstVisiblePosition)?.categoryEntity?.tag != mAdapter.getItemData(
                            lastVisiblePosition
                        )?.categoryEntity?.tag
                    ) {
                        for (i in firstVisiblePosition until lastVisiblePosition) {
                            if (mAdapter.getItemData(i)?.categoryEntity?.tag != mAdapter.getItemData(
                                    i + 1
                                )?.categoryEntity?.tag
                            ) {
                                // 前一个分类标题
                                frontTitleView =
                                    binding.libMarketHomeCategoryFloorCategory.children.find {
                                        (it.tag == (mAdapter.getItemData(i)?.categoryEntity?.tag
                                            ?: ""))
                                    }
                                // 后一个分类标题
                                behindTitleView =
                                    binding.libMarketHomeCategoryFloorCategory.children.find {
                                        (it.tag == (mAdapter.getItemData(i + 1)?.categoryEntity?.tag
                                            ?: ""))
                                    }
                                // 分类里面的前一个内容
                                val frontItemView =
                                    (recyclerView.layoutManager as GridLayoutManager).findViewByPosition(
                                        i
                                    )
                                // 分类里面的前后个内容
                                val behindItemView =
                                    (recyclerView.layoutManager as GridLayoutManager).findViewByPosition(
                                        i + 1
                                    )

                                frontItemViewEndX =
                                    frontItemView?.let { (it.x + it.width).toInt() } ?: 0
                                frontTitleViewEndX =
                                    frontTitleView?.let { (it.x + it.width).toInt() } ?: 0

                                behindItemViewX = behindItemView?.let { (it.x).toInt() } ?: 0
                                behindTitleViewX = behindTitleView?.let { (it.x).toInt() } ?: 0

                                frontTitleView?.let { view ->
                                    val moveX = if (frontTitleViewEndX > frontItemViewEndX) {
                                        if (frontTitleViewEndX > frontTitlePadding) {
                                            if (frontItemViewEndX - dx < frontTitlePadding) {
                                                trojan.debug("onScrolled: 111111111111111111")
                                                -(frontTitleView?.width ?: view.x.toInt())
                                            } else {
                                                trojan.debug("onScrolled: 222222222222222222")
                                                (view.x - (frontTitleViewEndX - frontItemViewEndX)).toInt()
                                            }
                                        } else {
                                            trojan.debug("onScrolled: 33333333333333333")
                                            view.x
                                        }
                                    } else {
                                        if (frontTitleViewEndX < (frontTitleView?.width
                                                ?: 0) + frontTitlePadding
                                        ) {
                                            if (frontItemViewEndX + abs(dx) > (frontTitleView?.width
                                                    ?: 0) + frontTitlePadding
                                            ) {
                                                trojan.debug("onScrolled: 44444444444444444")
                                                frontTitlePadding
                                            } else {
                                                trojan.debug("onScrolled: 5555555555555555")
                                                (view.x + (frontItemViewEndX - frontTitleViewEndX)).toInt()
                                            }
                                        } else {
                                            trojan.debug("onScrolled: 66666666666666666")
                                            view.x
                                        }
                                    }
                                    view.x = moveX.toFloat()
                                }
                                behindTitleView?.let { view ->
                                    val moveX = if (behindTitleViewX > behindItemViewX) {
                                        if (view.x > frontTitlePadding) {
                                            if (behindItemViewX - dx < frontTitlePadding) {
                                                trojan.debug("onScrolled: 777777777777777")
                                                frontTitlePadding
                                            } else {
                                                trojan.debug("onScrolled: 888888888888888")
                                                behindItemViewX
                                            }
                                        } else {
                                            trojan.debug("onScrolled: 9999999999999999")
                                            view.x
                                        }
                                    } else {
                                        if (view.x < binding.libMarketHomeCategoryFloorCategory.width) {
                                            // 处理边界问题，最后一次滑动进入加步长，如果超出范围，直接设置到范围值
                                            if ((behindItemViewX + abs(dx)) < binding.libMarketHomeCategoryFloorCategory.width) {
                                                trojan.debug("onScrolled: aaaaaaaaaaaaaaaaaa")
                                                behindItemViewX
                                            } else {
                                                trojan.debug("onScrolled: bbbbbbbbbbbbbbbbbb")
                                                binding.libMarketHomeCategoryFloorCategory.width
                                            }
                                        } else {
                                            trojan.debug("onScrolled: cccccccccccccccccc")
                                            view.x
                                        }
                                    }
                                    view.x = moveX.toFloat()
                                }
                            }
                        }
                        // 处理同时显示多个title，第一个划出屏幕时的位置处理
                        var firstCategoryPosition = 0
                        var lastCategoryPosition = 0
                        binding.libMarketHomeCategoryFloorCategory.children.forEachIndexed { index, view ->
                            if (view.tag == (mAdapter.getItemData(firstVisiblePosition)?.categoryEntity?.tag
                                    ?: "")
                            ) {
                                firstCategoryPosition = index
                            }
                            if (view.tag == (mAdapter.getItemData(lastVisiblePosition)?.categoryEntity?.tag
                                    ?: "")
                            ) {
                                lastCategoryPosition = index
                            }
                        }
                        binding.libMarketHomeCategoryFloorCategory.children.forEachIndexed { index, view ->
                            if (index < firstCategoryPosition && view.x != -view.width.toFloat()) {
                                trojan.debug("onScrolled: ddddddddddddddddddddd")
                                view.x = -view.width.toFloat()
                            }
                            if (index > lastCategoryPosition && view.x != binding.libMarketHomeCategoryFloorCategory.width.toFloat()) {
                                trojan.debug("onScrolled: eeeeeeeeeeeeeeeeeeee")
                                view.x = binding.libMarketHomeCategoryFloorCategory.width.toFloat()
                            }
                        }
                    } else {
                        // 处理非当前显示title的位置
                        var isFront = true
                        binding.libMarketHomeCategoryFloorCategory.children.forEach { view ->
                            if (view.tag == (mAdapter.getItemData(firstVisiblePosition)?.categoryEntity?.tag
                                    ?: "")
                            ) {
                                // 当前显示title
                                isFront = false
                                trojan.debug("onScrolled: ffffffffffffffffffffff")
                                view.x = frontTitlePadding.toFloat()
                            } else {
                                if (isFront) { // 当前显示title的前面的title
                                    trojan.debug("onScrolled: gggggggggggggggggggg")
                                    view.x = -view.width.toFloat() + frontTitlePadding.toFloat()
                                } else { // 当前显示title的后面的title
                                    trojan.debug("onScrolled: hhhhhhhhhhhhhhhhhhhh")
                                    view.x =
                                        binding.libMarketHomeCategoryFloorCategory.width.toFloat()
                                }
                            }
                        }
                    }
                }
            })
        }
    }

    /**
     * 惯性左滑到分类边界停止滑动
     *
     * 处理逻辑：监听滑动是否是惯性滑动，如果是就计算是否来到边界，就停止滚动。
     * 由于滚动步长有可能超出边界，所以会提前将当前步长做下一步步长来做计算，如果超出边界就直接停止滑动。
     * 在主动停止滑动之后校准位置（计算距离并滚动到指定位置）
     */
    private fun setContentScroll() {
        binding.libMarketHomeCategoryFloorContent.apply {
            addOnScrollListener(object : OnScrollListener() {

                private var totalDx = 0
                private var isFling = false
                private var scrollDx = 0
                private var isLeftScroll = true
                private var isFlingStop = false

                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    when (newState) {
                        // 惯性滚动
                        RecyclerView.SCROLL_STATE_SETTLING -> {
                            isFling = true
                            totalDx = 0
                            scrollDx = 0
                        }

                        RecyclerView.SCROLL_STATE_IDLE -> {
                            // 主动停止惯性滑动后校准位置
                            if (isFling && scrollDx != 0 && isLeftScroll) {
                                val firstVisiblePosition =
                                    (recyclerView.layoutManager as GridLayoutManager).findFirstVisibleItemPosition()
                                val lastVisiblePosition =
                                    (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                                if (mAdapter.getItemData(firstVisiblePosition)?.categoryEntity?.tag != mAdapter.getItemData(
                                        lastVisiblePosition
                                    )?.categoryEntity?.tag
                                ) {
                                    for (i in firstVisiblePosition until lastVisiblePosition) {
                                        if (mAdapter.getItemData(i)?.categoryEntity?.tag != mAdapter.getItemData(
                                                i + 1
                                            )?.categoryEntity?.tag
                                        ) {
                                            (recyclerView.findViewHolderForAdapterPosition(i + 1)?.itemView)?.apply {
                                                val location = IntArray(2)
                                                getLocationOnScreen(location)
                                                if (isFlingStop) {
                                                    recyclerView.smoothScrollBy(
                                                        location[0] - 10f.roundPx(), 0
                                                    )
                                                    isFlingStop = false
                                                }
                                            }
                                            break
                                        }
                                    }
                                }
                            }
                            isFling = false
                        }

                        else -> {
                            isFling = false
                        }
                    }
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    isLeftScroll = (dx > 0)
                    if (isFling) {
                        // 计算边界位置
                        val firstVisiblePosition =
                            (recyclerView.layoutManager as GridLayoutManager).findFirstVisibleItemPosition()
                        val lastVisiblePosition =
                            (recyclerView.layoutManager as GridLayoutManager).findLastVisibleItemPosition()
                        if (mAdapter.getItemData(firstVisiblePosition)?.categoryEntity?.tag != mAdapter.getItemData(
                                lastVisiblePosition
                            )?.categoryEntity?.tag && scrollDx == 0
                        ) {
                            for (i in firstVisiblePosition until lastVisiblePosition) {
                                if (mAdapter.getItemData(i)?.categoryEntity?.tag != mAdapter.getItemData(
                                        i + 1
                                    )?.categoryEntity?.tag
                                ) {
                                    scrollDx =
                                        (recyclerView.findViewHolderForAdapterPosition(i + 1)?.itemView?.x
                                            ?: 0).toInt()
                                    break
                                }
                            }
                        }
                        if (scrollDx != 0) {
                            totalDx -= dx
                            // 提前计算下一步的滑动是否会越过边界，使用当前步长
                            if ((totalDx - dx) < -scrollDx) {
                                isFlingStop = true
                                recyclerView.stopInertiaRolling()
                                postDelayed({
                                    totalDx = 0
                                }, 5)
                            }
                        }
                    }
                }
            })
        }
    }

    //停止惯性滚动
    fun RecyclerView.stopInertiaRolling() {
        try {
            //如果是Support的RecyclerView则需要使用"cancelTouch"
            val field = this.javaClass.getDeclaredMethod("cancelScroll")
            field.isAccessible = true
            field.invoke(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 分类实体
     */
    data class HomeFloorBean(
        val categoryEntity: FloorStyleContentCategory? = null,
        val data: Any = "",
        val type: Int = ITEM_NORMAL_PRODUCT,
    ) {

        companion object {
            const val ITEM_AD = 0
            const val ITEM_BIG_PRODUCT = 1
            const val ITEM_NORMAL_PRODUCT = 2
            const val ITEM_STATIONERY_PRODUCT = 3
            const val ITEM_STATIONERY_PRODUCT_LAST = 4
        }

    }

    private fun jumpPage(item: FloorBanner) {
        // 页面跳转
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = "${item.subSkipType}",
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }

}