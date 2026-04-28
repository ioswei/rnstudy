package com.sisyphe.mirror

import android.os.Bundle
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
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.gaea.pojo.request.SearchBookRequest
import com.sisyphe.mirror.adapter.GoodsListAdapter
import com.sisyphe.mirror.event.SearchGoodsHistoryEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivitySearchGoodsResultBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorSearchGoodsResult, name = "镜像店-搜索商品结果")
class SearchGoodsResultActivity : AppCompatActivity() {

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val searchViewModel: SearchViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    lateinit var binding: LibMirrorActivitySearchGoodsResultBinding

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var keyWord: String

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Inject
    lateinit var mAdapter: GoodsListAdapter

    /**
     * 排序规则 0默认 1价格升序 2价格降序 3销量
     */
    private var sortType = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)
        binding = LibMirrorActivitySearchGoodsResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestMarkPointData()
        initView()
    }

    private fun initView() {
        binding.libMirrorActivitySearchGoodsResultTitle.apply {
            setBackState(true)
            setClickBlock { type, searchStr ->
                when (type) {
                    SearchTitleXView.CLICK_BACK -> {
                        onBackPressed()
                    }

                    SearchTitleXView.CLICK_SEARCH -> {
                        keyWord = searchStr
                        EventBus.getDefault().post(SearchGoodsHistoryEvent(keyWord))
                        getDada(true)
                    }

                    SearchTitleXView.INPUT_CONTENT -> {

                    }
                }
            }
            setHintStr("搜索店内商品")
            setContentStr(keyWord, false)
        }

        setSortView(0)

        binding.libMirrorActivitySearchGoodsResultDefault.setRepeatClickListener {
            setSortView(0)
        }

        binding.libMirrorActivitySearchGoodsResultPrice.setRepeatClickListener {
            setSortView(1)
        }

        binding.libMirrorActivitySearchGoodsResultSales.setRepeatClickListener {
            setSortView(2)
        }

        binding.libMirrorActivitySearchGoodsResultRefreshView.apply {
            setOnRefreshListener { getDada(true) }
            setOnLoadMoreListener { getDada() }
        }

        binding.libMirrorActivitySearchGoodsResultRecyclerView.apply {
            val stationCode = storeCurrentCode
            mAdapter.apply {
                storeCurrentCode = stationCode
                fragmentManager = supportFragmentManager
                productViewModel = this@SearchGoodsResultActivity.productViewModel
                shoppingCartViewModel = this@SearchGoodsResultActivity.shoppingCartViewModel
                setClickBlock { type, position, goodsEntity ->
                    when (type) {
                        GoodsListAdapter.CLICK_ITEM -> {

                        }

                        GoodsListAdapter.CLICK_CART -> {

                        }
                    }
                }
            }
            adapter = mAdapter
            layoutManager = LinearLayoutManager(this@SearchGoodsResultActivity, RecyclerView.VERTICAL, false)
        }

        initFailedView()
    }

    /**
     * @param type 0默认 1价格 2销量
     */
    private fun setSortView(type: Int) {
        binding.libMirrorActivitySearchGoodsResultDefault.isSelected = false
        binding.libMirrorActivitySearchGoodsResultPrice.apply {
            isSelected = false
            val orderIndicatorNormal = ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_order_indicator_normal, null)?.apply {
                setBounds(0, 0, minimumWidth, minimumHeight)
            }
            setCompoundDrawables(null, null, orderIndicatorNormal, null)
        }
        binding.libMirrorActivitySearchGoodsResultSales.isSelected = false
        when (type) {
            0 -> {
                sortType = 0
                binding.libMirrorActivitySearchGoodsResultDefault.isSelected = true
            }

            1 -> {
                binding.libMirrorActivitySearchGoodsResultPrice.apply {
                    if (tag == "asc") {
                        sortType = 2
                        tag = "desc"
                        val orderIndicatorDesc = ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_order_indicator_desc, null)?.apply {
                            setBounds(0, 0, minimumWidth, minimumHeight)
                        }
                        setCompoundDrawables(null, null, orderIndicatorDesc, null)
                    } else {
                        sortType = 1
                        tag = "asc"
                        val orderIndicatorAsc = ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_order_indicator_asc, null)?.apply {
                            setBounds(0, 0, minimumWidth, minimumHeight)
                        }
                        setCompoundDrawables(null, null, orderIndicatorAsc, null)
                    }
                    isSelected = true
                }
            }

            2 -> {
                sortType = 3
                binding.libMirrorActivitySearchGoodsResultSales.isSelected = true
            }
        }
        getDada(true)
    }

    private var pageIndex = 1

    private fun getDada(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
            binding.libMirrorActivitySearchGoodsResultRefreshView.setEnableLoadMore(true)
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
        }
        val params = SearchBookRequest(
            keywords = keyWord,
            pageNum = pageIndex,
            pageSize = 10,
            stationCode = storeCurrentCode,
            orderField = sortList,
            orderDirection = if (sortType == 2 || sortType == 3) SortDirection.DESC.desc else SortDirection.ASC.desc
        )

        searchViewModel.searchGood(params).observe(this) {
            if (it.response != null) {
                if (pageIndex == 1) {
                    mAdapter.insertData(it.response?.data?.records ?: arrayListOf())
                    binding.libMirrorActivitySearchGoodsResultRecyclerView.scrollToPosition(0)
                } else {
                    it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                }
                if (false == it.response?.data?.hasNextPage) {
                    binding.libMirrorActivitySearchGoodsResultRefreshView.setEnableLoadMore(false)
                }
                onFailed(FailedView.FAILED_NORMAL)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
            binding.libMirrorActivitySearchGoodsResultRefreshView.apply {
                finishRefresh()
                finishLoadMore()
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

    private fun initFailedView() {
        binding.libMirrorActivitySearchGoodsResultEmptyView.setRefreshShow(true)
        binding.libMirrorActivitySearchGoodsResultEmptyView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMirrorActivitySearchGoodsResultRefreshView.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libMirrorActivitySearchGoodsResultEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (binding.libMirrorActivitySearchGoodsResultRecyclerView.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMirrorActivitySearchGoodsResultEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMirrorActivitySearchGoodsResultEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMirrorActivitySearchGoodsResultEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}