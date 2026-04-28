package com.sisyphe.mirror

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.RadioButton
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.CategoryScreenXDialog
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.widget.CustomCommonNavigator
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.mirror.adapter.AllCategorySecondLevelAdapter
import com.sisyphe.mirror.adapter.WinWillProductsAdapter
import com.sisyphe.mirror.adapter.WinWillProductsAdapter.Companion.CLICK_CART
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mirror.view.ProductsCategoryPopWindow
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillProductsBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import net.lucode.hackware.magicindicator.FragmentContainerHelper
import net.lucode.hackware.magicindicator.buildins.UIUtil
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.titles.CommonPagerTitleView
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorWinWillProducts, name = "镜像店-问闻书店-商品列表")
class WinWillProductsActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var mAdapter: WinWillProductsAdapter

    // 分类类型 1区位 2前台类目 3标签
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    @JvmField
    var categoryType: String? = "2"

    @Autowired(name = CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE)
    @JvmField
    var firstCategoryCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.MIRROR_TAG_CODE)
    @JvmField
    var mirrorTagCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME)
    @JvmField
    var firstCategoryCurrentName: String? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_NAME)
    @JvmField
    var categoryCurrentName: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE)
    @JvmField
    var storeAreaCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String? = null

    @Autowired(name = CommonConstant.BundleKey.SWITCH_SHOW)
    @JvmField
    var isSwitchShow: Boolean = true

    lateinit var mainBinding: LibMirrorActivityWinWillProductsBinding

    private val secondLevelAdapter by lazy { AllCategorySecondLevelAdapter() }
    private val categoryDialog by lazy { CategoryScreenXDialog(secondLevelAdapter) }
    private val indicatorHelper by lazy { FragmentContainerHelper() }

    // 请求列表排序规则 0默认 1价格降序 2价格升序 3销量
    private var sortType = 0
    private var categoryList: MutableList<GoodsClassifyEntity> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        mainBinding = LibMirrorActivityWinWillProductsBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        initView()
        setClickListener()

        initFailedView()

        initDada()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == REQUEST_CODE_CATEGORY) {
            //三级菜单无筛选
            val categoryEntity: GoodsClassifyEntity? =
                data?.getParcelableExtra(CommonConstant.BundleKey.PARCELABLE_OBJECT)
            categoryCurrentName =
                if (categoryEntity?.categoryCode == "-1" && categoryEntity.level == 1) {
                    ""
                } else {
                    categoryEntity?.categoryName
                }
            val categoryCode = if (categoryEntity?.categoryCode == "-1") {
                categoryEntity.parentCategoryCode
            } else {
                categoryEntity?.categoryCode
            }
            val firstCategoryCode =
                data?.getStringExtra(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE)
            if (firstCategoryCode != null && firstCategoryCode != "") {
                firstCategoryCurrentCode = firstCategoryCode
            }
            // 处理标题
            if (categoryType == "1") {
                categoryCurrentName =
                    data?.getStringExtra(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME)
            } else {
                firstCategoryCurrentName =
                    data?.getStringExtra(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME)
            }
            // 处理类型反选（因为分类界面根据传过去的分类来确定选中，只要将分类置空就相当于取消了选择）
            if (categoryCurrentCode == categoryCode && categoryType == "1") {
                // 店铺详情（分区）进入，默认没有分类，所以取消分类选择后，需要将分类置空
                categoryCurrentCode = ""
                categoryCurrentName = ""
            } else {
                categoryCurrentCode = categoryCode
            }
            setTitle()
            getGoodsList(true)
            EventBus.getDefault().post(categoryCurrentCode?.let { SynCategoryEvent(it) })
        }
    }

    private fun initView() {
        setTitle()
        mainBinding.libMirrorActivityWinWillProductsCategoryIndicatorLayout.visibility = View.GONE
        secondLevelAdapter.setClickBlock { goodsClassifyEntity, secondPosition, thirdPosition ->
            // 处理类型反选
            if (secondLevelAdapter.entities[secondPosition].childList.get(thirdPosition).categoryCode == categoryCurrentCode) {
                secondLevelAdapter.entities[secondPosition].childList.get(thirdPosition).isSelected =
                    false
                // 店铺详情（分类）进入，默认一级分类就是当前分类，所以取消分类选择后，需要将一级分类设置给当前分类
                categoryCurrentCode = firstCategoryCurrentCode
                categoryCurrentName = ""
            } else {
                categoryCurrentCode = goodsClassifyEntity.categoryCode
                categoryCurrentName = goodsClassifyEntity.categoryName
            }
            setTitle()
            categoryDialog.dismiss()
            getGoodsList(true)
        }

        mAdapter.setClickBlock { i, i2, goodsEntity ->
            if (i == CLICK_CART) {
                viewModel.getProductDetail(ProductDetailRequest(goodsEntity.spuCode))
                    .observeForever {
                        val response = it.response
                        if (null != response) {
                            when (response.data.spuStatus) {
                                //1下架2售罄
                                1 -> {
                                    toast("商品已下架")
                                }

                                2 -> {
                                    toast("商品已售罄")
                                }
                            }
                        } else {
                            toast("商品获取失败")
                        }
                    }
            }
        }
        mainBinding.libMirrorActivityWinWillProductsRecyclerView.apply {
            mAdapter.setStoreType(MirrorEnum.StoreTypeEnum.WINWILL.type)
            mAdapter.storeCurrentCode = storeCurrentCode
            mAdapter.fragmentManager = supportFragmentManager
            mAdapter.productViewModel = productViewModel
            mAdapter.shoppingCartViewModel = shoppingCartViewModel
            mAdapter.mirrorViewModel = mirrorViewModel
            adapter = mAdapter
            layoutManager =
                LinearLayoutManager(this@WinWillProductsActivity, RecyclerView.VERTICAL, false)
        }

        mainBinding.libMirrorActivityWinWillProductsRefreshView.apply {
            setOnRefreshListener { getGoodsList(true) }
            setOnLoadMoreListener { getGoodsList() }
        }

        // 1.4.2 视觉优化改动
//        if (comeFromInfo == Router.ActivityScope.winWillFeature) {
//            mainBinding.libMirrorActivityWinWillProductsScreenBar.setBackgroundColor(Color.BLACK)
//            mainBinding.libMirrorActivityWinWillProductsRecyclerView.setPadding(0, 16f.roundPx(), 0, 0)
//        }

    }

    private fun setClickListener() {
        mainBinding.libMirrorActivityWinWillProductsScreenBarDefault.setRepeatClickListener {
            setSortView(0, true)
        }

        mainBinding.libMirrorActivityWinWillProductsScreenBarPrice.setRepeatClickListener {
            setSortView(1, true)
        }

        mainBinding.libMirrorActivityWinWillProductsScreenBarSales.setRepeatClickListener {
            setSortView(2, true)
        }
        mainBinding.libMirrorActivityWinWillProductsCategoryLayout.setRepeatClickListener(View.OnClickListener {
            //展开
            moreCategory(it)
        })
    }

    private fun setTitle() {
        //WW表示“不二生活”，展示一级+当前选中级，其他的只展示当前选中级类目名称作为标题
        val titleName =
            if (!firstCategoryCurrentName.isNullOrEmpty() && firstCategoryCurrentCode == "WW") {
                if (categoryCurrentCode == firstCategoryCurrentCode) {
                    "$firstCategoryCurrentName"
                } else {
                    "$firstCategoryCurrentName·$categoryCurrentName"
                }
            } else if (!firstCategoryCurrentName.isNullOrEmpty() && !categoryCurrentName.isNullOrEmpty()) {
                categoryCurrentName
            } else if (!firstCategoryCurrentName.isNullOrEmpty() && categoryCurrentName.isNullOrEmpty()) {
                firstCategoryCurrentName
            } else {
                categoryCurrentName
            }
        mainBinding.libMirrorActivityWinWillProductsTitle.apply {
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    if (NormalTitleView.CLICK_LEFT == type) {
                        onBackPressed()
                    } else if (NormalTitleView.CLICK_RIGHT == type) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorWinWillCategory)
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
                            )
                            .withString(
                                CommonConstant.BundleKey.CATEGORY_CURRENT_CODE,
                                categoryCurrentCode
                            )
                            .withBoolean(CommonConstant.BundleKey.IS_CALLBACK, true)
                            .navigation(this@WinWillProductsActivity, REQUEST_CODE_CATEGORY)
                    }
                }
            }
        }
        mainBinding.libMirrorActivityWinWillProductsTitle.setTitleContent(
            contentStr = titleName ?: "全部商品",
            contentColor = Color.parseColor("#FFF8DD"),
            fontSize = 18f
        )
        if (comeFromInfo == Router.ActivityScope.winWillTenTheme ||
            comeFromInfo == Router.ActivityScope.winWillBookArt ||
            comeFromInfo == Router.ActivityScope.mirrorWinWillProducts
        ) {
            //标题栏带切换按钮，来源：十大主题、不二生活、全部分类（此处comeFromInfo == Router.ActivityScope.mirrorWinWillProducts）
            if (!isSwitchShow) {
                mainBinding.libMirrorActivityWinWillProductsTitle.setTitleRightStr(
                    ""
                )
            } else {
                mainBinding.libMirrorActivityWinWillProductsTitle.setTitleRightStr(
                    "切换",
                    Color.parseColor("#FFF8DD")
                )
            }
            //}else if(comeFromInfo == Router.ActivityScope.){
            //标题栏不带切换按钮，但标题栏下需要展示展开收起分类栏，来源：新书上架

        } else {
            //标题栏不带切换按钮，标题栏下也不具备展开收起分类栏，来源：热门主题
            mainBinding.libMirrorActivityWinWillProductsTitle.setTitleRightStr(null)
        }
        mainBinding.libMirrorActivityWinWillProductsTitle.setTitleLeft(R.drawable.lib_framework_ic_back_yellow_white)
        mainBinding.libMirrorActivityWinWillProductsTitle.setBgColor(Color.parseColor("#000000"))
    }

    private fun initDada() {
        getCategoryList()
    }

    private var pageIndex = 1

    private fun getGoodsList(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
            mainBinding.libMirrorActivityWinWillProductsRefreshView.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }
        if (comeFromInfo == Router.ActivityScope.winWillFeature) {
            val orderFieldList = arrayListOf<String>()
            when (sortType) {
                0 -> {
                    orderFieldList.add(SortEntity.SALE_AMOUNT_30_D.desc)
                    orderFieldList.add(SortEntity.SOLD_OUT.desc)
                }

                1, 2 -> {
                    orderFieldList.add(SortEntity.PRICE.desc)
                }

                3 -> {
                    orderFieldList.add(SortEntity.SOLD_VOLUME.desc)
                }
            }
            val params = MirrorProductRequest(
                refCode = storeAreaCurrentCode,
                orderDirection = if (sortType == 2) SortDirection.DESC.desc else SortDirection.ASC.desc,
                orderField = orderFieldList,
                pageNum = pageIndex,
                pageSize = 10,
                stationCode = storeCurrentCode ?: "",
            )
            viewModel.getCharacteristicZone(params).observe(this) {
                if (it.response != null) {
                    if (pageIndex == 1) {
                        it.response?.data?.records?.let { it1 ->
                            mAdapter.insertData(it1)
                            mainBinding.libMirrorActivityWinWillProductsRecyclerView.scrollToPosition(
                                0
                            )
                        }
                    } else {
                        it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                    }
                    if (it.response?.data?.hasNextPage == false) {
                        mainBinding.libMirrorActivityWinWillProductsRefreshView.setEnableLoadMore(
                            false
                        )
                    }
                    if (isFirstPage && (it.response?.data?.records?.size ?: 0) <= 0) {
                        // 无数据
                        onFailed(FailedView.V2_NO_DATA)
                    } else {
                        // 有数据
                        onFailed(FailedView.FAILED_NORMAL)
                    }
                } else {
                    onFailed(FailedView.V2_FAILED_FAIL)
                }
                mainBinding.libMirrorActivityWinWillProductsRefreshView.apply {
                    finishRefresh()
                    finishLoadMore()
                }
            }
        } else {
            val orderFieldList = arrayListOf<String>()
            when (sortType) {
                1, 2 -> {
                    orderFieldList.add(SortEntity.PRICE.desc)
                }

                3 -> {
                    orderFieldList.add(SortEntity.SOLD_VOLUME.desc)
                }
            }
            val params = MirrorProductRequest(
                currentZoneDetail = storeAreaCurrentCode,
                frontCategoryCode = categoryCurrentCode,
                tagCode = mirrorTagCode,
                orderField = orderFieldList,
                orderDirection = if (sortType == 2) SortDirection.DESC.desc else SortDirection.ASC.desc,
                pageNum = pageIndex,
                pageSize = 10,
                stationCode = storeCurrentCode ?: "",
                type = categoryType?.toInt() ?: 2
            )
            if (params.stationCode.isNotEmpty()) {
                viewModel.doStoreProducts(params).observe(this) {
                    if (it.response != null) {
                        if (pageIndex == 1) {
                            it.response?.data?.records?.let { it1 ->
                                mAdapter.insertData(it1)
                                mainBinding.libMirrorActivityWinWillProductsRecyclerView.scrollToPosition(
                                    0
                                )
                            }
                        } else {
                            it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                        }
                        if (it.response?.data?.hasNextPage == false) {
                            mainBinding.libMirrorActivityWinWillProductsRefreshView.setEnableLoadMore(
                                false
                            )
                        }
                        if (isFirstPage && (it.response?.data?.records?.size ?: 0) <= 0) {
                            // 无数据
                            onFailed(FailedView.V2_NO_DATA)
                        } else {
                            // 有数据
                            onFailed(FailedView.FAILED_NORMAL)
                        }
                    } else {
                        onFailed(FailedView.V2_FAILED_FAIL)
                    }
                    mainBinding.libMirrorActivityWinWillProductsRefreshView.apply {
                        finishRefresh()
                        finishLoadMore()
                    }
                }
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
                mainBinding.libMirrorActivityWinWillProductsRefreshView.apply {
                    finishRefresh()
                    finishLoadMore()
                }
            }
        }
    }

    /**
     * 获取商品分类信息
     */
    private fun getCategoryList() {
        if (comeFromInfo != Router.ActivityScope.mirrorWinWillCategory && categoryType == "2") {
            mirrorViewModel.queryMirrorCategoryList(
                MirrorCategoryListRequest(
                    stationCode = storeCurrentCode,
                    firstCategoryCode = firstCategoryCurrentCode
                )
            ).observe(this) {
                if (it.response != null) {
                    secondLevelAdapter.entities.apply {
                        clear()
                        it.response?.data?.let { it1 -> addAll(it1) }
                    }
                    secondLevelAdapter.notifyDataSetChanged()
                }
            }

            setSortView(0, true)
        } else if (comeFromInfo == Router.ActivityScope.winWillNewBook && categoryType == "1") {
            mirrorViewModel.queryMirrorCategoryList(
                MirrorCategoryListRequest(
                    stationCode = storeCurrentCode,
                    zoneCode = storeAreaCurrentCode
                )
            ).observe(this) {
                categoryList.clear()
                it.response?.data?.let { it1 -> categoryList.addAll(it1) }
                initIndicator()
                if (categoryList.size >= 1) {
                    categoryCurrentCode = categoryList[0].categoryCode
                }
                setSortView(0, categoryList.size <= 1)
            }
        } else {
            setSortView(0, true)
        }
    }

    private fun moreCategory(view: View) {
        mainBinding.libMirrorActivityWinWillProductsCategoryExpOpenArrow.setImageResource(R.drawable.lib_framework_more_close)
        mainBinding.libMirrorActivityWinWillProductsCategoryExpOpenText.text = "收起"
        mainBinding.libMirrorActivityWinWillProductsCategoryLayout.setBackgroundColor(
            Color.parseColor(
                "#DFA450"
            )
        )
        mainBinding.libMirrorActivityWinWillProductsIndicator.visibility = View.INVISIBLE
        switchCategoryShow(this, view)
    }

    private fun closePopWindowForGroup() {
        mainBinding.libMirrorActivityWinWillProductsCategoryExpOpenArrow.setImageResource(R.drawable.lib_framework_more_open)
        mainBinding.libMirrorActivityWinWillProductsCategoryExpOpenText.text = "展开"
        mainBinding.libMirrorActivityWinWillProductsCategoryLayout.setBackgroundResource(R.mipmap.lib_mirror_ic_category_gradient_bg)
        mainBinding.libMirrorActivityWinWillProductsIndicator.visibility = View.VISIBLE
    }

    @SuppressLint("InflateParams")
    private fun switchCategoryShow(context: Context, view: View) {
        val categoryPop: View = LayoutInflater.from(context)
            .inflate(R.layout.lib_mirror_products_category_selection_group_pop_window, null)
        val bookSelectionGroupPopWindow = ProductsCategoryPopWindow(this)
        bookSelectionGroupPopWindow.init(
            categoryPop,
            categoryList,
            object : ProductsCategoryPopWindow.OnItemClickListener {
                override fun onSelectItem(position: Int) {
                    indicatorHelper.handlePageSelected(position)
                }

                override fun onDismissPopWindow() {
                    closePopWindowForGroup()
                }
            })
        bookSelectionGroupPopWindow.show(view)
    }

    private fun switchIndicatorPosition(position: Int) {
        indicatorHelper.handlePageSelected(position)

        for (i in 0 until categoryList.size) {
            if (i == position) {
                categoryList[position].isSelected = true
                categoryCurrentCode = categoryList[position].categoryCode
                val statisticsCategoryId = if (position == 0) {
                    "全部"
                } else {
                    categoryCurrentCode
                }
                when (categoryType) {
                    "1" -> {
                        // 新书上架
                    }

                    "2" -> {
                        // 不二生活
                    }

                    "3" -> {
                        // 热门主题(请更改获取的stationCode)
                    }
                }
                getGoodsList(true)
            } else {
                categoryList[i].isSelected = false
            }
        }

    }

    private fun initIndicator() {
        categoryList.apply {
            mainBinding.libMirrorActivityWinWillProductsCategoryIndicatorLayout.visibility =
                View.VISIBLE
            mainBinding.libMirrorActivityWinWillProductsIndicator.apply {
                (layoutParams as LayoutParams).rightMargin = 70.roundPx()
            }
            when {
                this.size <= 0 -> {
                    mainBinding.libMirrorActivityWinWillProductsCategoryIndicatorLayout.visibility =
                        View.GONE
                }

                this.size <= 3 -> {
                    mainBinding.libMirrorActivityWinWillProductsCategoryLayout.visibility =
                        View.GONE
                    mainBinding.libMirrorActivityWinWillProductsIndicator.apply {
                        (layoutParams as LayoutParams).rightMargin = 0
                    }
                }
            }
            this.add(0, GoodsClassifyEntity(categoryName = "全部"))
            val commonNavigator = CustomCommonNavigator(this@WinWillProductsActivity)

            commonNavigator.leftPadding = UIUtil.dip2px(this@WinWillProductsActivity, 15.0)
            commonNavigator.itemPadding = UIUtil.dip2px(this@WinWillProductsActivity, 12.0)
            commonNavigator.rightPadding = UIUtil.dip2px(this@WinWillProductsActivity, 15.0)
            commonNavigator.adapter = object : CommonNavigatorAdapter() {
                override fun getCount(): Int {
                    return categoryList.size
                }

                override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                    val commonPagerTitleView = CommonPagerTitleView(context)
                    commonPagerTitleView.setContentView(R.layout.lib_mirror_item_products_indicator_view)
                    val titleText = commonPagerTitleView.findViewById(R.id.tv_title) as RadioButton
                    titleText.text = this@apply[index].categoryName
                    commonPagerTitleView.onPagerTitleChangeListener =
                        object : CommonPagerTitleView.OnPagerTitleChangeListener {
                            override fun onSelected(index: Int, totalCount: Int) {
                                titleText.isChecked = true
                                titleText.setTextColor(Color.parseColor("#DFA450"))
                            }

                            override fun onDeselected(index: Int, totalCount: Int) {
                                titleText.isChecked = false
                                titleText.setTextColor(Color.parseColor("#B2000000"))
                            }

                            override fun onLeave(
                                index: Int,
                                totalCount: Int,
                                leavePercent: Float,
                                leftToRight: Boolean
                            ) {
                            }

                            override fun onEnter(
                                index: Int,
                                totalCount: Int,
                                enterPercent: Float,
                                leftToRight: Boolean
                            ) {
                            }
                        }
                    titleText.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
                        if (isChecked) switchIndicatorPosition(index)
                    }
                    return commonPagerTitleView
                }

                override fun getIndicator(context: Context?): IPagerIndicator? {
                    return null
                }
            }
            mainBinding.libMirrorActivityWinWillProductsIndicator.navigator = commonNavigator
            indicatorHelper.attachMagicIndicator(mainBinding.libMirrorActivityWinWillProductsIndicator)
        }
    }

    /**
     * @param type 0默认 1价格 2销量
     */
    private fun setSortView(type: Int, refreshData: Boolean) {
        mainBinding.libMirrorActivityWinWillProductsScreenBarDefault.isSelected = false
        mainBinding.libMirrorActivityWinWillProductsScreenBarPrice.apply {
            isSelected = false
            val orderIndicatorNormal =
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_mirror_ic_order_indicator_normal,
                    null
                )?.apply {
                    setBounds(0, 0, minimumWidth, minimumHeight)
                }
            setCompoundDrawables(null, null, orderIndicatorNormal, null)
        }
        mainBinding.libMirrorActivityWinWillProductsScreenBarSales.isSelected = false
        when (type) {
            0 -> {
                mainBinding.libMirrorActivityWinWillProductsScreenBarDefault.isSelected = true
                sortType = 0
            }

            1 -> {
                mainBinding.libMirrorActivityWinWillProductsScreenBarPrice.apply {
                    if (tag == "asc") {
                        sortType = 2
                        tag = "desc"
                        val orderIndicatorDesc =
                            ResourcesCompat.getDrawable(
                                resources,
                                R.drawable.lib_mirror_ic_order_indicator_desc,
                                null
                            )?.apply {
                                setBounds(0, 0, minimumWidth, minimumHeight)
                            }
                        setCompoundDrawables(null, null, orderIndicatorDesc, null)
                    } else {
                        sortType = 1
                        tag = "asc"
                        val orderIndicatorAsc =
                            ResourcesCompat.getDrawable(
                                resources,
                                R.drawable.lib_mirror_ic_order_indicator_asc,
                                null
                            )?.apply {
                                setBounds(0, 0, minimumWidth, minimumHeight)
                            }
                        setCompoundDrawables(null, null, orderIndicatorAsc, null)
                    }
                    isSelected = true
                }
            }

            2 -> {
                sortType = 3
                mainBinding.libMirrorActivityWinWillProductsScreenBarSales.isSelected = true
            }
        }
        if (refreshData) getGoodsList(true)
    }

    private fun initFailedView() {
        mainBinding.libMirrorActivityWinWillProductsEmptyView.setRefreshShow(true)
        mainBinding.libMirrorActivityWinWillProductsEmptyView.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                mainBinding.libMirrorActivityWinWillProductsRefreshView.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libMirrorActivityWinWillProductsEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mainBinding.libMirrorActivityWinWillProductsRecyclerView.adapter?.itemCount == 0) {
                mainBinding.libMirrorActivityWinWillProductsEmptyView.setFailedType(failType)
            } else {
                mainBinding.libMirrorActivityWinWillProductsEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

    companion object {
        const val REQUEST_CODE_CATEGORY = 101
    }
}