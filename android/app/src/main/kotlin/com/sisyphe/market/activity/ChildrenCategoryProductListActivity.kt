package com.sisyphe.market.activity

import android.graphics.Color
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.response.PageEntity
import com.gaea.viewModel.ChildrenHallViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.BaseBindingActivity
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.gaea.entity.childrens.ThemeSubTag2ChildrenCategoryEntity
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeProductRequest
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeTagRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.MarketChildrenCategoryProductListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenThemeProductListBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Route(
    path = Router.ActivityScope.childrenCategoryProductListActivity,
    name = "少儿馆分类商品列表页"
)
@AndroidEntryPoint
class ChildrenCategoryProductListActivity :
    BaseBindingActivity<LibMarketActivityChildrenThemeProductListBinding>() {

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_IS_COLLAPSING)
    @JvmField
    var isCollapsing: Boolean = false

    //年龄CODE
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_AGE_CODE)
    @JvmField
    var ageTagCode: String? = ""

    //主题CODE
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_CODE)
    @JvmField
    var themeCode: String? = ""

    //主题子分类CODE
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_SUB_CODE)
    @JvmField
    var themeSubCode: String? = ""

    //主题子分类标签CODE
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_SUB_TAG_CODE)
    @JvmField
    var themeSubTagCode: String? = ""

    //主题分类无法确认的分类code，主要用于非分类列表进入，无法确定分类级数
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_CODE)
    @JvmField
    var commonCode: String? = ""

    //自定义标题
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_PRODUCT_LIST_CUSTOM_TITLE)
    @JvmField
    var customTitle: String? = ""

    //处理分类以为无法识别分类code分级的来源
    var requestUnGradeIndex = -1

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Inject
    lateinit var mAdapter: MarketChildrenCategoryProductListAdapter

    //当前选中的主题分类或者标签Code
    private var currentTopicTagCode = ""

    //分页下标
    private var pageIndex = 1

    //排序类型
    private var sortType = OrderField.TYPE_DEFAULT

    //升序降序（默认降序：DESC）
    private var directionType = OrderDirection.TYPE_DEF

    private fun setTitle(title: String? = "") {
        if (!customTitle.isNullOrEmpty()) {
            mViewBinding.libMarketActivityChildrenThemeProductListTitle.text = customTitle
        } else if (!title.isNullOrEmpty()) {
            mViewBinding.libMarketActivityChildrenThemeProductListTitle.text = title
        }
    }

    override fun onResume() {
        super.onResume()
        mViewBinding.libMarketActivityChildrenThemeProductListShoppingCart.refreshData()
    }

    override fun initView() {
        ARouter.getInstance().inject(this)
        ImmersionBar.with(this)
            .statusBarView(mViewBinding.libMarketActivityChildrenThemeProductListStatus)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()
        setTitle()

        mViewBinding.libMarketActivityChildrenThemeProductListBack.setRepeatClickListener {
            finish()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListTvCol.setOnClickListener {
            collapsing(!mViewBinding.libMarketActivityChildrenThemeProductListTvCol.isSelected)
        }
        mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.apply {
            val mLayoutManager = LinearLayoutManager(this@ChildrenCategoryProductListActivity)
            this.layoutManager = mLayoutManager
            this.adapter = mAdapter.apply {
                itemClickListener = { goodsEntity ->
//                    skuBottomSheetGlue.glue(
//                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                        spuCode = goodsEntity.spuCode,
//                        sourceName = "主题商品列表页",
//                        fm = supportFragmentManager
//                    ) {
//                        setProductViewModel(productViewModel)
//                        setShoppingCartViewModel(shoppingCartViewModel)
//                        setOnAddShoppingCartListener { aBoolean, count ->
//                            if (aBoolean) {
//                                toast("已加入购物车")
//                            } else {
//                                toast("加入购物车失败")
//                            }
//                        }
//                    }

                    GaugeSelectorDialog().open(
                        supportFragmentManager,
                        spuCode = goodsEntity.spuCode,
                        usageChannel = "CART",
                        onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                            override fun onAddShoppingCartListener(
                                isSuccess: Boolean,
                                count: Int
                            ) {
                                if (isSuccess) {
                                    toast("已加入购物车")
                                } else {
                                    toast("加入购物车失败")
                                }
                            }
                        }
                    )
                }
            }
            this.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    if (mViewBinding.libMarketActivityChildrenThemeProductListTvCol.isSelected) {
                        collapsing(false)
                    }
                }
            })
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortCount.setRepeatClickListener {
            sortType = OrderField.TYPE_COUNT
            directionType = OrderDirection.TYPE_DEF
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.setRepeatClickListener {
            sortType = OrderField.TYPE_PRICE

            directionType = when (directionType) {
                OrderDirection.TYPE_DEF -> {
                    OrderDirection.TYPE_ASC
                }

                OrderDirection.TYPE_ASC -> {
                    OrderDirection.TYPE_DESC
                }

                else -> {
                    OrderDirection.TYPE_ASC
                }
            }
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.setRepeatClickListener {
            sortType = OrderField.TYPE_DEFAULT
            directionType = OrderDirection.TYPE_DEF
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = true
        mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
            setOnRefreshListener { loadList(true) }
            setOnLoadMoreListener { loadList() }
        }
        mViewBinding.libMarketActivityChildrenThemeProductListHeader.hideSelector(false)
        mViewBinding.libMarketActivityChildrenThemeProductListHeader.topicClickBlock =
            { str, code ->
                val chooseStr = StringBuilder("")
                chooseStr.append(str)
                sortType = OrderField.TYPE_DEFAULT
                directionType = OrderDirection.TYPE_DEF
                currentTopicTagCode = code
                mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = false
                mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = false
                mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = true
                mViewBinding.libMarketActivityChildrenThemeProductListTvChoose.text =
                    chooseStr.toString()
                loadList(true)

                val arrs = chooseStr.toString().split("/")
                val pageTitle = if (arrs[arrs.size - 1] == "全部") {
                    arrs[arrs.size - 2]
                } else {
                    arrs[arrs.size - 1]
                }
                setTitle(pageTitle)
            }
        if (isCollapsing) collapsing(true)

    }

    /**
     * 价格升降排序
     */
    private fun dealSort2Price(direction: OrderDirection) {
        val drawable = when (direction) {
            OrderDirection.TYPE_DEF -> {
                //排序（默认）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_normal,
                    null
                )
            }

            OrderDirection.TYPE_ASC -> {
                //排序（升序）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_up,
                    null
                )
            }

            else -> {
                //排序（降序）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_down,
                    null
                )

            }
        }
        drawable?.setBounds(
            0,
            0,
            drawable.minimumWidth,
            drawable.minimumHeight
        )
        mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.setCompoundDrawables(
            null,
            null,
            drawable,
            null
        )
    }

    override fun loadData() {
        //加载默认分类数据
        if (commonCode.isNullOrEmpty()) {
            //确定的一级、二级和三级分类code
            syncRequest()
            //加载默认商品数据
            currentTopicTagCode = if (!themeSubTagCode.isNullOrEmpty()) {
                themeSubTagCode ?: ""
            } else if (!themeSubCode.isNullOrEmpty()) {
                themeSubCode ?: ""
            } else {
                themeCode ?: ""
            }
        } else {
            //循环查询分类信息，找到一级、二级分类code
            currentTopicTagCode = commonCode ?: ""
            requestThemeCategory()
        }
        loadList(isRefresh = false)
    }

    /**
     * 同步所有数据，解决分开请求频繁刷新导致页面跳动问题
     */
    private fun syncRequest() {
        /**
         * 请求少儿主题（获取一级分类）
         */
        val themeCategory = lifecycleScope.async {
            with(childrenHallViewModel.getChildrenCategoryThemeWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }

        /**
         * 请求子分类（二级分类）和子分类标签（三级分类）
         */
        val themeSubCategoryTag = lifecycleScope.async {
            with(
                childrenHallViewModel.getChildrenCategoryThemeTagWithoutSchedule(
                    ChildrenCategoryThemeTagRequest(
                        ageTagCode = ageTagCode ?: "",
                        childTopicCategoryCode = themeCode ?: ""
                    )
                )
            ) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }


        lifecycleScope.launch {
            val themeCategoryBeans = themeCategory.await()
            val themeSubCategoryTagBeans = themeSubCategoryTag.await() ?: mutableListOf()
            withContext(Dispatchers.Main) {
                //统一传View中去
                //显示标题
                var showTitle = ""
                //选中分级文案
                var chooseStr = ""
                //是否最后添加全部字段
                var isAddAllField = true
                //是否把二级分类全部置为选中
                var isSeletcedSubCategoryAll = false
                themeCategoryBeans?.forEach {
                    if (it.categoryCode == themeCode) {
                        isSeletcedSubCategoryAll = themeSubCode == themeCode
                        it.isSelect = true
                        chooseStr = it.categoryName

                        showTitle = it.categoryName
                    }
                }

                themeSubCategoryTagBeans.forEach { subThemeCategory ->
                    //是否把三级级分类标签全部置为选中
                    var isSeletcedSubCategoryTagAll = false
                    if (subThemeCategory.categoryCode == themeSubCode) {
                        subThemeCategory.isSelect = true
                        isSeletcedSubCategoryTagAll = themeSubCode == themeSubTagCode

                        showTitle = subThemeCategory.categoryName
                        if (subThemeCategory.categoryName.isNotEmpty()) {
                            chooseStr += "/${subThemeCategory.categoryName}"
                        }
                        subThemeCategory.tags.forEach { categoryTag ->
                            if (categoryTag.tagCode == themeSubTagCode) {
                                categoryTag.isSelect = true

                                showTitle = categoryTag.tagName
                                if (categoryTag.tagName.isNotEmpty()) {
                                    chooseStr += "/${categoryTag.tagName}"
                                    isAddAllField = false
                                }
                            }
                        }
                    }
                    //添加上级数据
                    subThemeCategory.tags.add(
                        0,
                        ThemeSubTag2ChildrenCategoryEntity(
                            tagCode = themeSubCode ?: "",
                            tagName = "全部",
                            isSelect = isSeletcedSubCategoryTagAll
                        )
                    )
                }
                //添加上级数据
                themeSubCategoryTagBeans.add(
                    0,
                    ThemeCategory2ChildrenCategoryEntity(
                        categoryCode = themeCode ?: "",
                        categoryName = "全部",
                        isSelect = isSeletcedSubCategoryAll
                    )
                )

                setTitle(showTitle)
                chooseStr = if (isAddAllField) {
                    "$chooseStr/全部"
                } else {
                    chooseStr
                }
                mViewBinding.libMarketActivityChildrenThemeProductListTvChoose.text = chooseStr
                mViewBinding.libMarketActivityChildrenThemeProductListHeader.insertData(
                    ageTagCode = ageTagCode ?: "",
                    themeCategoryBeans = themeCategoryBeans ?: mutableListOf(),
                    themeCategoryTagBeans = themeSubCategoryTagBeans
                )
            }
        }
    }

    /***
     * 获取主题分类(处理分类以为无法识别分类code分级的来源)
     */
    private fun requestThemeCategory() {
        childrenHallViewModel.getChildrenCategoryTheme().observe(this) {
            //是否请求下级数据
            var isAgainRequest = true
            val themeCategoryBeans = it.response?.data
            themeCategoryBeans?.forEachIndexed { index, themeCategoryBean ->
                val categoryCode = themeCategoryBean.categoryCode
                val categoryName = themeCategoryBean.categoryName
                if (categoryCode == commonCode) {
                    themeCategoryBean.isSelect = true
                    isAgainRequest = false

                    setTitle(categoryName)
                    mViewBinding.libMarketActivityChildrenThemeProductListTvChoose.text =
                        "$categoryName/全部"

                    requestThemeSubCategory(
                        themeCategoryBeans = themeCategoryBeans,
                        isOnlyRequestPosition = index
                    )
                }
            }
            if (isAgainRequest) {
                requestThemeSubCategory(
                    themeCategoryBeans = themeCategoryBeans ?: mutableListOf(),
                    isOnlyRequestPosition = -1
                )
            }
        }
    }

    /**
     * 查询子分类和标签(处理分类以为无法识别分类code分级的来源)
     * isOnlyRequestPosition处理单一指定code请求，不执行循环
     */
    private fun requestThemeSubCategory(
        themeCategoryBeans: MutableList<ThemeCategory2ChildrenCategoryEntity>,
        isOnlyRequestPosition: Int
    ) {
        if (isOnlyRequestPosition < 0) {
            ++requestUnGradeIndex
        } else {
            requestUnGradeIndex = isOnlyRequestPosition
        }
        if (requestUnGradeIndex < 0 || requestUnGradeIndex >= themeCategoryBeans.size) {
            return
        }

        //显示标题
        var showTitle = ""
        val thememCategoryBean = themeCategoryBeans[requestUnGradeIndex]
        val themeCategoryCode = thememCategoryBean.categoryCode
        val themeCategoryName = thememCategoryBean.categoryName
        childrenHallViewModel.getChildrenCategoryThemeTag(
            ChildrenCategoryThemeTagRequest(
                ageTagCode = ageTagCode ?: "",
                childTopicCategoryCode = themeCategoryCode
            )
        ).observe(this) {
            val themeSubCategoryBeans = it.response?.data ?: mutableListOf()
            //添加上级数据
            if (isOnlyRequestPosition >= 0) {
                themeSubCategoryBeans.forEach { themeSubCategoryBean ->
                    themeSubCategoryBean.tags.add(
                        0,
                        ThemeSubTag2ChildrenCategoryEntity(
                            tagCode = themeSubCategoryBean.categoryCode,
                            tagName = "全部"
                        )
                    )
                }
                themeSubCategoryBeans.add(
                    0,
                    ThemeCategory2ChildrenCategoryEntity(
                        categoryCode = themeCode ?: themeCategoryCode,
                        categoryName = "全部",
                        isSelect = true
                    )
                )
                mViewBinding.libMarketActivityChildrenThemeProductListHeader.insertData(
                    ageTagCode = ageTagCode ?: "",
                    themeCategoryBeans = themeCategoryBeans,
                    themeCategoryTagBeans = themeSubCategoryBeans
                )
                return@observe
            } else {
                themeSubCategoryBeans.add(
                    0,
                    ThemeCategory2ChildrenCategoryEntity(
                        categoryCode = themeCode ?: themeCategoryCode,
                        categoryName = "全部"
                    )
                )
            }
            //是否循环请求
            var isAgainRequest = true
            themeSubCategoryBeans.forEach { themeSubCategoryBean ->
                val subCategoryCode = themeSubCategoryBean.categoryCode
                val subCategoryName = themeSubCategoryBean.categoryName
                if (subCategoryCode == commonCode) {
                    thememCategoryBean.isSelect = true
                    themeSubCategoryBean.isSelect = true

                    //组装模拟数据
                    themeSubCategoryBean.tags.add(
                        0,
                        ThemeSubTag2ChildrenCategoryEntity(
                            tagCode = subCategoryCode,
                            tagName = "全部",
                            isSelect = true
                        )
                    )

                    isAgainRequest = false

                    showTitle = subCategoryName
                    mViewBinding.libMarketActivityChildrenThemeProductListTvChoose.text =
                        "${themeCategoryName}/${subCategoryName}/全部"
                } else {
                    //添加上级数据
                    themeSubCategoryBean.tags.add(
                        0,
                        ThemeSubTag2ChildrenCategoryEntity(
                            tagCode = subCategoryCode,
                            tagName = "全部"
                        )
                    )
                    themeSubCategoryBean.tags.forEach { tagBean ->
                        val tagCode = tagBean.tagCode
                        val tagName = tagBean.tagName
                        if (tagCode == commonCode) {
                            thememCategoryBean.isSelect = true
                            themeSubCategoryBean.isSelect = true
                            tagBean.isSelect = true

                            isAgainRequest = false

                            showTitle = tagName
                            mViewBinding.libMarketActivityChildrenThemeProductListTvChoose.text =
                                "${themeCategoryName}/${subCategoryName}/${tagName}"
                        }
                    }
                }
            }
            setTitle(showTitle)

            if (requestUnGradeIndex < themeCategoryBeans.size && isAgainRequest) {
                requestThemeSubCategory(
                    themeCategoryBeans = themeCategoryBeans,
                    isOnlyRequestPosition = -1
                )
            } else {
                mViewBinding.libMarketActivityChildrenThemeProductListHeader.insertData(
                    ageTagCode = ageTagCode ?: "",
                    themeCategoryBeans = themeCategoryBeans,
                    themeCategoryTagBeans = themeSubCategoryBeans
                )
            }
        }
    }

    /**
     * 获取商品列表
     */
    private fun loadList(isRefresh: Boolean = false) {
        if (isRefresh) {
            pageIndex = 1
        }

        //获取分类信息
        childrenHallViewModel.getChildrenCategoryThemeProduct(
            ChildrenCategoryThemeProductRequest(
                ageTagCode = ageTagCode ?: "",
                childTopicTagCode = currentTopicTagCode,
                orderDirection = directionType.sortPriceType,
                orderField = mutableListOf(sortType.sortype),
                pageNum = pageIndex
            )
        ).observe(this) {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
                finishLoadMore()
                finishRefresh()
            }
            it.cacheResponse?.data?.let { data ->
                //执行商品列表数据加载
                getDataSuccess(data)
            } ?: it.errorResponse?.let {
                onFailed(FailedView.V2_NO_DATA)
            }
        }
    }

    private fun getDataSuccess(data: PageEntity<GoodsEntity>) {
        mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
            if (!data.hasNextPage) {
                setEnableLoadMore(false)
            } else {
                setEnableLoadMore(true)
            }
        }
        if (pageIndex == 1) {
            mAdapter.insertData(data.records)
            onFailed(FailedView.FAILED_NORMAL)
            mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.post {
                mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.scrollToPosition(
                    0
                )
            }
        } else {
            mAdapter.addData(data.records)
        }
        if (data.hasNextPage) {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.setEnableLoadMore(true)
        } else {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.setEnableLoadMore(
                false
            )
        }
        pageIndex++
    }

    private fun collapsing(isOpen: Boolean) {
        mViewBinding.libMarketActivityChildrenThemeProductListTvCol.isSelected = isOpen
        if (isOpen) {
            mViewBinding.libMarketActivityChildrenThemeProductListTvCol.text = "收起"
            mViewBinding.libMarketActivityChildrenThemeProductListHeader.showSelector()
        } else {
            mViewBinding.libMarketActivityChildrenThemeProductListTvCol.text = "展开"
            mViewBinding.libMarketActivityChildrenThemeProductListHeader.hideSelector(true)
        }
    }

    private fun onFailed(failType: Int) {
        mViewBinding.libMarketActivityChildrenThemeProductListFail.setViewBackGround(
            Color.parseColor(
                "#FFFFFF"
            )
        )
        if (this.networkAvailable()) {
            /*有网络*/
            if (mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.adapter?.itemCount == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_FAILED_FAIL
                        )
                    }

                    FailedView.V2_DEFAULT_LOADING -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_DEFAULT_LOADING
                        )
                    }

                    else -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_NO_DATA
                        )
                    }
                }
            } else {
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.adapter?.itemCount == 0) {
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setRefreshShow(true)
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setOnRefreshClickListener(
                    object :
                        FailedView.OnRefreshClickListener {
                        override fun onRefresh() {
                            //这里刷新界面数据
                            loadData()
                        }
                    })
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }

    enum class OrderDirection(val sortPriceType: String, val description: String) {
        TYPE_ASC("ASC", "升序"),
        TYPE_DESC("DESC", "降序"),
        TYPE_DEF("DESC", "默认")
    }

    enum class OrderField(val sortype: String, val description: String) {
        TYPE_DEFAULT("PUBLISH_TIME", "默认"),
        TYPE_PRICE("PRICE", "价格"),
        TYPE_COUNT("SOLD_VOLUME", "销量")
    }
}