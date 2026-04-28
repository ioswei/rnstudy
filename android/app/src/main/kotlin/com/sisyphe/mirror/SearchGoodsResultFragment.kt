package com.sisyphe.mirror

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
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
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.request.SearchBookAccurateRequest
import com.sisyphe.gaea.pojo.request.SearchBookRequest
import com.sisyphe.mirror.adapter.GoodsListAdapter
import com.sisyphe.mirror.event.SearchGoodsChangeStationEvent
import com.sisyphe.mirror.event.SearchGoodsCleanEvent
import com.sisyphe.mirror.event.SearchGoodsEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorFragmentSearchGoodsResultBinding
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.FragmentScope.mirrorSearchGoodsResultFragment, name = "镜像店-搜索商品结果")
class SearchGoodsResultFragment : Fragment() {

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val searchViewModel: com.gaea.viewModel.SearchViewModel by viewModels()

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private var binding: LibMirrorFragmentSearchGoodsResultBinding? = null

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var keyWord: String

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var stroeType: Int = -1

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String = ""

    @Inject
    lateinit var mAdapter: GoodsListAdapter

    // 排序规则 0默认 1价格升序 2价格降序 3销量
    private var sortType = 0

    private val searchStoreBookHistoryDao by lazy {
        context?.let {
            Room.databaseBuilder(
                it,
                SearchStoreBookHistoryDB::class.java,
                SearchStoreBookHistoryDB.databaseName
            )
                .fallbackToDestructiveMigration()
                .build()
                .dao()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
        binding = LibMirrorFragmentSearchGoodsResultBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        requestMarkPointData()
    }

    private fun initView() {

        setSortView(0)

        binding?.libMirrorFragmentSearchGoodsResultDefault?.setRepeatClickListener {
            setSortView(0)
        }

        binding?.libMirrorFragmentSearchGoodsResultPrice?.setRepeatClickListener {
            setSortView(1)
        }

        binding?.libMirrorFragmentSearchGoodsResultSales?.setRepeatClickListener {
            setSortView(2)
        }

        binding?.libMirrorFragmentSearchGoodsResultRefreshView?.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener { getData() }
        }

        binding?.libMirrorFragmentSearchGoodsResultRecyclerView?.apply {
            val stationCode = storeCurrentCode
            mAdapter.apply {
                storeCurrentCode = stationCode
                fragmentManager = childFragmentManager
                productViewModel = this@SearchGoodsResultFragment.productViewModel
                shoppingCartViewModel = this@SearchGoodsResultFragment.shoppingCartViewModel
                mirrorViewModel = this@SearchGoodsResultFragment.mirrorViewModel
                setStoreType(stroeType)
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
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        }

        initFailedView()
        onFailed(FailedView.FAILED_NORMAL)

    }

    /**
     * @param type 0默认 1价格 2销量
     */
    private fun setSortView(type: Int) {
        binding?.libMirrorFragmentSearchGoodsResultDefault?.isSelected = false
        binding?.libMirrorFragmentSearchGoodsResultPrice?.apply {
            isSelected = false
            val orderIndicatorNormal = ResourcesCompat.getDrawable(resources, R.drawable.lib_mirror_ic_order_indicator_normal, null)?.apply {
                setBounds(0, 0, minimumWidth, minimumHeight)
            }
            setCompoundDrawables(null, null, orderIndicatorNormal, null)
        }
        binding?.libMirrorFragmentSearchGoodsResultSales?.isSelected = false
        when (type) {
            0 -> {
                sortType = 0
                binding?.libMirrorFragmentSearchGoodsResultDefault?.isSelected = true
            }

            1 -> {
                binding?.libMirrorFragmentSearchGoodsResultPrice?.apply {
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
                binding?.libMirrorFragmentSearchGoodsResultSales?.isSelected = true
            }
        }
        getData(true)
    }


    // 精准搜索完成否
    private var accurateSearch = false

    // 普通搜索完成否
    private var normalSearch = false
    private var accurateList = mutableListOf<GoodsEntity>()
    private var normalList = mutableListOf<GoodsEntity>()

    private fun getAccurateData(keyWord: String) {
        accurateSearch = false
        accurateList.clear()
        val params = SearchBookAccurateRequest(
            keywords = keyWord,
            pageNum = 1,
            pageSize = 50,
            stationCode = storeCurrentCode
        )
        searchViewModel.searchAccurateGood(params).observe(viewLifecycleOwner) {
            val response = it.response
            accurateSearch = true
            if (null != response) {
                val dataList = response.data.records
                if (dataList.isNotEmpty()) {
                    accurateList.addAll(dataList)
                }
                getDataSuccess()
            }
        }
    }

    private var goodsListObserver: Observer<RemoteWrapResponse<MarketProductResponse>>? = null
    private var goodsListLiveData: MutableLiveData<RemoteWrapResponse<MarketProductResponse>>? = null

    private var pageIndex = 1

    private fun getData(isFirstPage: Boolean = false) {
        if (keyWord.isEmpty()) {
            return
        }
        if (context?.let { LoginJumpUtils.isLoginJump(context = it, false) } == false
            && comeFromInfo == "StoreSelectBookDialog") {
            saveHistory(keyWord)
        }
        normalSearch = false
        normalList.clear()
        if (isFirstPage) {
            pageIndex = 1
            binding?.libMirrorFragmentSearchGoodsResultRefreshView?.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }

        // 只有在默认状态且第一页的时候，获取精准搜索
        if (sortType == 0) {
            if (pageIndex == 1) {
                getAccurateData(keyWord)
            }
        } else {
            accurateSearch = true
            accurateList.clear()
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
        if (keyWord.isNotEmpty()) {
            val params = SearchBookRequest(
                keywords = keyWord,
                pageNum = pageIndex,
                pageSize = 10,
                stationCode = storeCurrentCode,
                orderField = sortList,
                orderDirection = if (sortType == 0 || sortType == 2 || sortType == 3) SortDirection.DESC.desc else SortDirection.ASC.desc,
            )
            if (comeFromInfo == "StoreSelectBookDialog") {
                params.isUploadSearch = true
            }

            goodsListObserver?.let { goodsListLiveData?.removeObserver(it) }

            goodsListLiveData = searchViewModel.searchGood(params)
            goodsListObserver = getGoodListObserve()

            goodsListObserver?.let { goodsListLiveData?.observe(viewLifecycleOwner, it) }
        }
    }

    private fun getGoodListObserve(): Observer<RemoteWrapResponse<MarketProductResponse>> {
        return Observer { wrapResponse ->
            val response = wrapResponse.response
            if (null != response) {
                val dataList = response.data.records
                normalSearch = true
                dataList.let { normalList.addAll(it) }
                getDataSuccess()
                if (dataList.isNotEmpty()) {
                    onFailed(FailedView.FAILED_NORMAL)
                } else {
                    onFailed(FailedView.V2_NO_DATA)
                }

                if (response.data.hasNextPage) {
                    binding?.libMirrorFragmentSearchGoodsResultRefreshView?.setEnableLoadMore(true)
                } else {
                    binding?.libMirrorFragmentSearchGoodsResultRefreshView?.setEnableLoadMore(false)
                }
            }

            binding?.libMirrorFragmentSearchGoodsResultRefreshView?.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    /**
     * 获取数据成功
     */
    private fun getDataSuccess() {
        if (accurateSearch && normalSearch) {
            if (pageIndex == 1) {
                mAdapter.insertData(accurateList)
                binding?.libMirrorFragmentSearchGoodsResultRecyclerView?.scrollToPosition(0)
            }
            accurateList.forEach {
                for (i: Int in 0 until normalList.count()) {
                    if (it.spuCode == normalList[i].spuCode) {
                        normalList.removeAt(i)
                        break
                    }
                }
            }
            mAdapter.addData(normalList)
        }
    }

    private var isLock = false

    @Synchronized
    private fun saveHistory(keyword: String) {
        synchronized(this) {
            if (!isLock) {
                isLock = true
                lifecycleScope.launch(Dispatchers.IO) {
                    searchStoreBookHistoryDao?.insertIfNoExist(SearchStoreBookHistoryEntity(keyword = keyword))
                    withContext(Dispatchers.Main) {
                        isLock = false
                    }
                }
            }
        }
    }

    //请求区位、道具坐标信息
    private fun requestMarkPointData() {
        storeCurrentCode?.let { stationCode ->
            inDoorViewModel.getIndoorZoneProp(stationCode).observe(viewLifecycleOwner) { indoorResponse ->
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is SearchGoodsChangeStationEvent -> {
                storeCurrentCode = event.storeInfoEntity.stationCode
                mAdapter.storeCurrentCode = storeCurrentCode
                mAdapter.setStoreType(
                    when (event.storeInfoEntity.mirrorType) {
                        StoreInfoEntity.MirrorType.DEFAULT -> {
                            MirrorEnum.StoreTypeEnum.MIRROR.type
                        }

                        StoreInfoEntity.MirrorType.TRAVEL -> {
                            MirrorEnum.StoreTypeEnum.TRAVEL.type
                        }

                        StoreInfoEntity.MirrorType.WINWILL -> {
                            MirrorEnum.StoreTypeEnum.WINWILL.type
                        }
                    }
                )
                getData(true)
            }

            is SearchGoodsEvent -> {
                keyWord = event.keyWord
                getData(true)
            }

            is SearchGoodsCleanEvent -> {
                mAdapter.insertData(mutableListOf())
                binding?.libMirrorFragmentSearchGoodsResultRecyclerView?.scrollToPosition(0)
            }
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun initFailedView() {
        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setRefreshShow(true)
        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libMirrorFragmentSearchGoodsResultRefreshView?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            if (binding?.libMirrorFragmentSearchGoodsResultRecyclerView?.adapter?.itemCount == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_DEFAULT_LOADING -> {
                        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.V2_DEFAULT_LOADING)
                    }

                    FailedView.FAILED_NORMAL -> {
                        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
                    }

                    else -> {
                        binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.V2_NO_DATA)
                    }
                }
            } else {
                binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (binding?.libMirrorFragmentSearchGoodsResultRecyclerView?.adapter?.itemCount == 0) {
                binding?.libMirrorFragmentSearchGoodsResultEmptyView?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}