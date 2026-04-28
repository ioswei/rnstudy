package com.sisyphe.mirror

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.ListFilterView
import com.sisyphe.gaea.entity.ClassifyEntity
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorProductsResponse
import com.sisyphe.mirror.adapter.GoodsListAdapter
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorActivityAreaGoodsListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.areaMirrorGoodsList, name = "镜像店-区域商品列表")
class AreaGoodsListActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    lateinit var binding: LibMirrorActivityAreaGoodsListBinding

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STORE_DETAILS_AREA_NAME)
    @JvmField
    var areaName: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE)
    @JvmField
    var storeAreaCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    private val categoryList = mutableListOf<ClassifyEntity>()

    @Inject
    lateinit var mAdapter: GoodsListAdapter

    private var pageIndex = 1

    // 搜索筛选 0默认 1价格升序 2价格降序 3销量
    private var filterType = 0

    // 当前选中分类
    private var categoryEntity: GoodsClassifyEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        binding = LibMirrorActivityAreaGoodsListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initData()
    }

    private fun initView() {
        binding.libMirrorActivityAreaGoodsListTitle.apply {
            areaName?.let { setTitleContent(contentStr = it, fontSize = 18f) }
            setClickBlock {
                finish()
            }
        }
        if (areaName == "重磅单品") {
            binding.libMirrorActivityAreaGoodsListClassify.visibility = View.GONE
        }
        val filterList = mutableListOf(
            ListFilterView.FilterEntity(name = "默认", isSelect = true),
            ListFilterView.FilterEntity(name = "价格", drawableStyle = 2),
            ListFilterView.FilterEntity(name = "销量")
        )
        binding.libMirrorActivityAreaGoodsListFilter.apply {
            refresh(filterList)
            // index筛选器字段顺序，由传入的字段集合觉得；isAscend 是否为升序
            setBackBlock { index, isAscend ->
                filterType = when (index) {
                    1 -> {
                        if (isAscend == true) {
                            2
                        } else {
                            1
                        }
                    }

                    2 -> 3
                    else -> 0
                }
                getGoodsList(true)
            }
        }
        mAdapter.fragmentManager = supportFragmentManager
        mAdapter.productViewModel = productViewModel
        mAdapter.shoppingCartViewModel = shoppingCartViewModel
        mAdapter.mirrorViewModel = mirrorViewModel
        mAdapter.storeCurrentCode = storeCurrentCode
        binding.libMirrorActivityAreaGoodsListRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }

        binding.libMirrorActivityAreaGoodsListRefreshView.apply {
            setEnableLoadMore(false)
            setOnRefreshListener { getGoodsList(true) }
            setOnLoadMoreListener { getGoodsList() }
        }

        initFailed()
    }

    private fun initData() {
        requestMarkPointData()
        getGoodsList(true)
        if (areaName != "重磅单品") {
            getCategoryList()
        }
    }

    private var goodsListObserver: Observer<RemoteWrapResponse<MirrorProductsResponse>>? = null
    private var goodsListLiveData: MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>>? = null

    /**
     * 获取商品列表
     */
    private fun getGoodsList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
            mAdapter.addData(mutableListOf())
            binding.libMirrorActivityAreaGoodsListRefreshView.setEnableLoadMore(false)
        } else {
            pageIndex += 1
        }
        val sortList = arrayListOf<String>()
        if (filterType == 1 || filterType == 2) {
            sortList.add(SortEntity.PRICE.desc)
        } else if (filterType == 3) {
            sortList.add(SortEntity.SOLD_VOLUME.desc)
        }
        val requestEntity = MirrorProductRequest(
            tagCode = "",
            orderField = sortList,
            orderDirection = if (filterType == 1) SortDirection.DESC.desc else SortDirection.ASC.desc,
            pageNum = pageIndex,
            pageSize = 10,
            stationCode = storeCurrentCode ?: "",
            type = 1,
        )
        if (areaName == "重磅单品") {
            requestEntity.currentZoneDetail = storeAreaCurrentCode
        } else {
            requestEntity.currentZoneDetail = storeAreaCurrentCode
            requestEntity.frontCategoryCode = categoryEntity?.categoryCode
        }
        goodsListObserver?.let { goodsListLiveData?.removeObserver(it) }

        if (requestEntity.stationCode.isNotEmpty()) {
            goodsListLiveData = viewModel.doStoreProducts(requestEntity)
        } else {
            trojan.debug("request stationCode is empty!")
        }
        goodsListObserver = getGoodListObserve()

        goodsListObserver?.let { goodsListLiveData?.observe(this, it) }
    }

    private fun getGoodListObserve(): Observer<RemoteWrapResponse<MirrorProductsResponse>> {
        return Observer<RemoteWrapResponse<MirrorProductsResponse>> {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.insertData(response.data.records)
                    binding.libMirrorActivityAreaGoodsListRecyclerView.scrollToPosition(0)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding.libMirrorActivityAreaGoodsListRefreshView.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                onFailed(FailedView.V2_FAILED_FAIL)
                toast(response.errorMessage)
            }
            binding.libMirrorActivityAreaGoodsListRefreshView.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    /**
     * 获取分类列表
     */
    private fun getCategoryList() {
        mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = storeCurrentCode, zoneCode = storeAreaCurrentCode)).observe(this) {
            it.response?.let { response ->
                setCategoryListData(response.data)
            } ?: it.errorResponse?.let { response ->
                setCategoryListData()
                toast(response.errorMessage)
            }
        }
    }

    private fun setCategoryListData(data: MutableList<GoodsClassifyEntity>? = null) {
        if (data.isNullOrEmpty()) {
            binding.libMirrorActivityAreaGoodsListClassify.visibility = View.GONE
        } else {
            binding.libMirrorActivityAreaGoodsListClassify.visibility = View.VISIBLE
            val classifyEntity = GoodsClassifyEntity(categoryName = "全部")
            classifyEntity.isClassifySelected = true
            categoryList.add(0, classifyEntity)
            categoryList.addAll(data)
            binding.libMirrorActivityAreaGoodsListClassify.refresh(categoryList) { _, entiry ->
                if (entiry is GoodsClassifyEntity) {
                    categoryEntity = entiry
                }
                getGoodsList(true)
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

    private fun initFailed() {
        binding.libMirrorActivityAreaGoodsListEmptyView.setRefreshShow(true)
        binding.libMirrorActivityAreaGoodsListEmptyView.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libMirrorActivityAreaGoodsListEmptyView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMirrorActivityAreaGoodsListRefreshView.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMirrorActivityAreaGoodsListEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMirrorActivityAreaGoodsListEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMirrorActivityAreaGoodsListEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }

        } else {
            if (mAdapter.itemCount == 0) {
                binding.libMirrorActivityAreaGoodsListEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}