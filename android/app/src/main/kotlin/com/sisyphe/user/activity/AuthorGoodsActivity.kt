package com.sisyphe.user.activity

import android.graphics.Rect
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AuthorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel

import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.ListFilterView
import com.sisyphe.gaea.entity.AuthorBean
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.pojo.author.request.AuthorGoodsRequest
import com.sisyphe.gaea.pojo.author.respons.AuthorGoodsResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.adapter.AuthorGoodsAdapter
import com.sisyphe.mobile.databinding.LibAccountActivityAuthorGoodsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.authorGoods, name = "作者图书列表页")
class AuthorGoodsActivity : AppCompatActivity() {

    lateinit var binding: LibAccountActivityAuthorGoodsBinding

    private val authorViewModel: AuthorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.AUTHOR_INFO)
    @JvmField
    var authorEntity: AuthorBean? = null

    private val mAdapter: AuthorGoodsAdapter by lazy { AuthorGoodsAdapter(this, supportFragmentManager, productViewModel, shoppingCartViewModel) }

    private var pageIndex = 1

    /**
     * 搜索筛选 0默认 1价格升序 2价格降序 3销量
     */
    private var filterType = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        binding = LibAccountActivityAuthorGoodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        binding.libAccountActivityAuthorGoodsTitle.apply {
            titleShoppingCartView(true)?.refreshData()
        }
    }

    private fun initView() {
        binding.libAccountActivityAuthorGoodsTitle.apply {
            setTitleContent(contentStr = "${authorEntity?.authorName}的作品", fontSize = 18f)
            titleShoppingCartView(true)
            setClickBlock {
                finish()
            }
        }
        val filterList = mutableListOf(
            ListFilterView.FilterEntity(name = "默认", isSelect = true),
            ListFilterView.FilterEntity(name = "价格", drawableStyle = 2),
            ListFilterView.FilterEntity(name = "销量")
        )
        binding.libAccountActivityAuthorGoodsFilter.apply {
            refresh(filterList)
            // index筛选器字段顺序，由传入的字段集合觉得；isAscend 是否为升序
            setBackBlock { index, isAscend ->
                filterType = when (index) {
                    1 -> {
                        if (isAscend == true) {
                            1
                        } else {
                            2
                        }
                    }

                    2 -> 3
                    else -> 0
                }
                getGoodsList(true)
            }
        }

        mAdapter.authorInfo = authorEntity
        binding.libAccountActivityAuthorGoodsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                    if (parent.adapter?.getItemViewType(itemPosition) != AuthorGoodsAdapter.ITEM_NO_MORE_DATA &&
                        (parent.adapter?.itemCount ?: 0) > (itemPosition + 1) &&
                        parent.adapter?.getItemViewType(itemPosition + 1) != AuthorGoodsAdapter.ITEM_NO_MORE_DATA
                    ) {
                        outRect.bottom = 16f.roundPx()
                    }
                }
            })
            adapter = mAdapter
        }

        binding.libAccountActivityAuthorGoodsRefreshView.apply {
            setEnableLoadMore(false)
            setOnRefreshListener {
                getGoodsList(true)

                binding.libAccountActivityAuthorGoodsTitle.apply {
                    titleShoppingCartView(true)?.refreshData()
                }
            }
            setOnLoadMoreListener { getGoodsList() }
        }

        initFailed()
    }

    private fun initData() {
        getGoodsList(true)
    }

    private var goodsListObserver: Observer<RemoteWrapResponse<AuthorGoodsResponse>>? = null
    private var goodsListLiveData: MutableLiveData<RemoteWrapResponse<AuthorGoodsResponse>>? = null

    /**
     * 获取商品列表
     */
    private fun getGoodsList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
            mAdapter.addData(mutableListOf())
            binding.libAccountActivityAuthorGoodsRefreshView.setEnableLoadMore(false)
            mAdapter.isNoMoreData = false
        } else {
            pageIndex += 1
        }
        val requestEntity = AuthorGoodsRequest(
            sort = "${filterType + 1}",
            pageNum = pageIndex,
            pageSize = 10,
            authorCode = authorEntity?.authorCode ?: "",
        )
        goodsListObserver?.let { goodsListLiveData?.removeObserver(it) }

        goodsListLiveData = authorViewModel.getAuthorGoods(requestEntity)
        goodsListObserver = getGoodListObserve()

        goodsListObserver?.let { goodsListLiveData?.observe(this, it) }
    }

    private fun getGoodListObserve(): Observer<RemoteWrapResponse<AuthorGoodsResponse>> {
        return Observer<RemoteWrapResponse<AuthorGoodsResponse>> {
            it.response?.let { response ->
                if (response.data.pages <= pageIndex) {
                    mAdapter.isNoMoreData = true
                }
                if (pageIndex == 1) {
                    mAdapter.setData(response.data.records)
                    binding.libAccountActivityAuthorGoodsRecyclerView.scrollToPosition(0)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding.libAccountActivityAuthorGoodsRefreshView.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                onFailed(FailedView.V2_FAILED_FAIL)
                toast(response.errorMessage)
            }
            binding.libAccountActivityAuthorGoodsRefreshView.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    private fun initFailed() {
        binding.libAccountActivityAuthorGoodsEmptyView.setRefreshShow(true)
        binding.libAccountActivityAuthorGoodsEmptyView.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libAccountActivityAuthorGoodsEmptyView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libAccountActivityAuthorGoodsRefreshView.autoRefresh()
                binding.libAccountActivityAuthorGoodsTitle.apply {
                    titleShoppingCartView(true)?.refreshData()
                }
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libAccountActivityAuthorGoodsEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libAccountActivityAuthorGoodsEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libAccountActivityAuthorGoodsEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mAdapter.itemCount == 0) {
                binding.libAccountActivityAuthorGoodsEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}