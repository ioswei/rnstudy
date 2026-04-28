package com.sisyphe.mirror

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MirrorDetailViewModel
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CategoryScreenXDialog
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mirror.adapter.AllCategorySecondLevelAdapter
import com.sisyphe.mirror.adapter.GoodsListAdapter
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityGoodsListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorGoodsList, name = "镜像店-商品列表")
class GoodsListActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val viewModel: MirrorDetailViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var mAdapter: GoodsListAdapter

    // 分类类型 1区位 2前台类目
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    @JvmField
    var categoryType: String? = "2"

    @Autowired(name = CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE)
    @JvmField
    var firstCategoryCurrentCode: String? = null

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

    @Autowired(name = CommonConstant.BundleKey.TOPIC_CODE)
    @JvmField
    var storeTopicCode: String? = null

    lateinit var binding: LibMirrorActivityGoodsListBinding

    private val secondLevelAdapter by lazy { AllCategorySecondLevelAdapter() }

    private val categoryDialog by lazy { CategoryScreenXDialog(secondLevelAdapter) }

    /**
     * 请求列表排序规则 0默认 1价格降序 2价格升序 3销量
     */
    private var sortType = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        binding = LibMirrorActivityGoodsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initDada()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == WinWillProductsActivity.REQUEST_CODE_CATEGORY) {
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
        initFailedView()

        secondLevelAdapter.setClickBlock { goodsClassifyEntity, secondPosition, thirdPosition ->
            // 处理类型反选
            if (secondLevelAdapter.entities[secondPosition].childList.get(thirdPosition).categoryCode == categoryCurrentCode) {
                secondLevelAdapter.entities[secondPosition].childList.get(thirdPosition).isSelected =
                    false
                // 店铺详情（分类）进入，默认一级分类就是当前分类，所以取消分类选择后，需要将一级分类设置给当前分类
                categoryCurrentCode = firstCategoryCurrentCode
                categoryCurrentName = ""
                binding.libMirrorActivityGoodsListScreen.isSelected = false
            } else {
                categoryCurrentCode = goodsClassifyEntity.categoryCode
                categoryCurrentName = goodsClassifyEntity.categoryName
                binding.libMirrorActivityGoodsListScreen.isSelected = true
            }
            setTitle()
            categoryDialog.dismiss()
            getGoodsList(true)
        }

        binding.libMirrorActivityGoodsListRecyclerView.apply {
            mAdapter.storeCurrentCode = storeCurrentCode
            mAdapter.fragmentManager = supportFragmentManager
            mAdapter.productViewModel = productViewModel
            mAdapter.shoppingCartViewModel = shoppingCartViewModel
            mAdapter.mirrorViewModel = mirrorViewModel
            adapter = mAdapter
            layoutManager =
                LinearLayoutManager(this@GoodsListActivity, RecyclerView.VERTICAL, false)
        }

        binding.libMirrorActivityGoodsListDefault.setRepeatClickListener {
            setSortView(0)
        }

        binding.libMirrorActivityGoodsListPrice.setRepeatClickListener {
            setSortView(1)
        }

        binding.libMirrorActivityGoodsListSales.setRepeatClickListener {
            setSortView(2)
        }

        binding.libMirrorActivityGoodsListScreen.setRepeatClickListener {
            /*区位*/
            ARouter.getInstance()
                .build(Router.ActivityScope.mirrorAllCategory)
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCurrentCode)
                .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, storeAreaCurrentCode)
                .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCurrentCode)
                .withBoolean(CommonConstant.BundleKey.IS_CALLBACK, true)
                .navigation(this, REQUEST_CODE_CATEGORY)
        }

        binding.libMirrorActivityGoodsListRefreshView.apply {
            setOnRefreshListener { getGoodsList(true) }
            setOnLoadMoreListener { getGoodsList() }
        }
    }

    private fun setTitle() {
        val titleName =
            if (!firstCategoryCurrentName.isNullOrEmpty() && !categoryCurrentName.isNullOrEmpty()) {
                "$firstCategoryCurrentName·$categoryCurrentName"
            } else if (!firstCategoryCurrentName.isNullOrEmpty() && categoryCurrentName.isNullOrEmpty()) {
                firstCategoryCurrentName
            } else {
                categoryCurrentName
            }
        binding.libMirrorActivityGoodsListTitle.apply {
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    if (NormalTitleView.CLICK_LEFT == type) {
                        onBackPressed()
                    } else if (NormalTitleView.CLICK_RIGHT == type) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorAllCategory)
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
                            )
                            .withString(
                                CommonConstant.BundleKey.CATEGORY_CURRENT_CODE,
                                categoryCurrentCode
                            )
                            .withBoolean(CommonConstant.BundleKey.IS_CALLBACK, true)
                            .navigation(this@GoodsListActivity, REQUEST_CODE_CATEGORY)
                    }
                }
            }
        }
        binding.libMirrorActivityGoodsListTitle.setTitleContent(
            contentStr = titleName ?: "全部商品",
            fontSize = 18f
        )
        if (categoryType == "1") {
            /*区位，显示筛选*/
            binding.libMirrorActivityGoodsListTitle.setTitleRightStr(
                null,
                ResourcesCompat.getColor(resources, android.R.color.black, null)
            )
            binding.libMirrorActivityGoodsListScreen.visibility = View.VISIBLE
        } else {
            /*类目，显示切换*/
            if (!isSwitchShow) {
                binding.libMirrorActivityGoodsListTitle.setTitleRightStr("")
            } else {
                binding.libMirrorActivityGoodsListTitle.setTitleRightStr(
                    "切换",
                    ResourcesCompat.getColor(resources, android.R.color.black, null)
                )
            }
            binding.libMirrorActivityGoodsListScreen.visibility = View.GONE
        }
    }

    private fun initDada() {
        requestMarkPointData()
        getCategoryList()
        setSortView(0)
    }

    private var pageIndex = 1

    private fun getGoodsList(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
            binding.libMirrorActivityGoodsListRefreshView.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }
        val sortList = arrayListOf<String>()
        when (sortType) {
            1, 2 -> {
                sortList.add(SortEntity.PRICE.desc)
            }

            3 -> {
                sortList.add(SortEntity.SOLD_VOLUME.desc)
            }

            else -> {
                sortList.add(SortEntity.DISPLAY_VALUE.desc)
                sortList.add(SortEntity.SOLD_OUT.desc)
            }
        }
        val params = MirrorProductRequest(
            currentZoneDetail = storeAreaCurrentCode,
            frontCategoryCode = categoryCurrentCode,
            orderField = sortList,
            orderDirection = if (sortType == 2) SortDirection.DESC.desc else SortDirection.ASC.desc,
            pageNum = pageIndex,
            pageSize = 10,
            stationCode = storeCurrentCode ?: "",
            type = if (storeAreaCurrentCode.isNullOrEmpty()) 2 else 1
        )

        if (comeFromInfo == Router.ActivityScope.travelStoreHome) {
            params.type = null
            params.orderField = sortList
            params.topicCode = storeTopicCode
            viewModel.postTravelProducts(params).observe(this) {
                if (it.response != null) {
                    if (pageIndex == 1) {
                        it.response?.data?.records?.let { it1 ->
                            mAdapter.insertData(it1)
                            binding.libMirrorActivityGoodsListRecyclerView.scrollToPosition(0)
                        }
                    } else {
                        it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                    }
                    if (false == it.response?.data?.hasNextPage) {
                        binding.libMirrorActivityGoodsListRefreshView.setEnableLoadMore(false)
                    }
                    onFailed(FailedView.FAILED_NORMAL)
                } else {
                    onFailed(FailedView.V2_FAILED_FAIL)
                }
                binding.libMirrorActivityGoodsListRefreshView.apply {
                    finishRefresh()
                    finishLoadMore()
                }
            }
        } else {
            if (params.stationCode.isNotEmpty()) {
                viewModel.postStoreProducts(params).observe(this) {
                    if (it.response != null) {
                        if (pageIndex == 1) {
                            it.response?.data?.records?.let { it1 ->
                                mAdapter.insertData(it1)
                                binding.libMirrorActivityGoodsListRecyclerView.scrollToPosition(0)
                            }
                        } else {
                            it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                        }
                        if (false == it.response?.data?.hasNextPage) {
                            binding.libMirrorActivityGoodsListRefreshView.setEnableLoadMore(false)
                        }
                        onFailed(FailedView.FAILED_NORMAL)
                    } else {
                        onFailed(FailedView.V2_FAILED_FAIL)
                    }
                    binding.libMirrorActivityGoodsListRefreshView.apply {
                        finishRefresh()
                        finishLoadMore()
                    }
                }
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
                binding.libMirrorActivityGoodsListRefreshView.apply {
                    finishRefresh()
                    finishLoadMore()
                }
                trojan.debug("request stationCode is empty!")
            }
        }
    }

    /**
     * 获取商品分类信息
     */
    private fun getCategoryList() {
        if (comeFromInfo != Router.ActivityScope.mirrorAllCategory && categoryType == "2") {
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
        }
    }

    //请求区位、道具坐标信息
    private fun requestMarkPointData() {
        storeCurrentCode?.let { stationCode ->
            inDoorViewModel.getIndoorZoneProp(stationCode).observe(this) { indoorResponse ->
                var isNoData = true
                if (indoorResponse.response != null) {
                    val indoorBeans = indoorResponse?.response?.data
                    if (indoorBeans != null && indoorBeans.size > 0) {
                        isNoData = false
                    }
                }

                // 设置有无地图数据
                mAdapter.setExistMap(!isNoData)
            }
        }
    }

    /**
     * @param type 0默认 1价格 2销量
     */
    private fun setSortView(type: Int) {
        binding.libMirrorActivityGoodsListDefault.isSelected = false
        binding.libMirrorActivityGoodsListPrice.apply {
            isSelected = false
            val orderIndicatorNormal = ResourcesCompat.getDrawable(
                resources,
                R.drawable.lib_mirror_ic_order_indicator_normal,
                null
            )?.apply {
                setBounds(0, 0, minimumWidth, minimumHeight)
            }
            setCompoundDrawables(null, null, orderIndicatorNormal, null)
        }
        binding.libMirrorActivityGoodsListSales.isSelected = false
        when (type) {
            0 -> {
                binding.libMirrorActivityGoodsListDefault.isSelected = true
                sortType = 0
            }

            1 -> {
                binding.libMirrorActivityGoodsListPrice.apply {
                    if (tag == "asc") {
                        sortType = 2
                        tag = "desc"
                        val orderIndicatorDesc = ResourcesCompat.getDrawable(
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
                        val orderIndicatorAsc = ResourcesCompat.getDrawable(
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
                binding.libMirrorActivityGoodsListSales.isSelected = true
            }
        }
        getGoodsList(true)
    }

    private fun initFailedView() {
        binding.libMirrorActivityGoodsListEmptyView.setRefreshShow(true)
        binding.libMirrorActivityGoodsListEmptyView.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMirrorActivityGoodsListRefreshView.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libMirrorActivityGoodsListEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (binding.libMirrorActivityGoodsListRecyclerView.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMirrorActivityGoodsListEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMirrorActivityGoodsListEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMirrorActivityGoodsListEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

    companion object {
        const val REQUEST_CODE_CATEGORY = 101
    }
}