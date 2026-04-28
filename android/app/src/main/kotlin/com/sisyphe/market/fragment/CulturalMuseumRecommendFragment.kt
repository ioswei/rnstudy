package com.sisyphe.market.fragment

import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ChildrenHallViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.GoodsAndAdvertEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.CommonRequest
import com.sisyphe.gaea.pojo.request.ListByCategoryRequest
import com.sisyphe.gaea.pojo.request.QueryDetailByGoodsGroupIdRequest
import com.sisyphe.gaea.pojo.response.MoreRecommendQueryTabResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.event.CulturalMuseumRecommendBackTopEvent
import com.sisyphe.market.fragment.adapter.CulturalMuseumRecommendAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentCulturalMuseumRecommendBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.FragmentScope.culturalMuseumRecommendFragment, name = "文创馆-更多推荐")
@AndroidEntryPoint
class CulturalMuseumRecommendFragment : BaseBindingFragment<LibMarketFragmentCulturalMuseumRecommendBinding>() {

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_INFO)
    @JvmField
    var categoryInfo: MoreRecommendQueryTabResponse.DataBean? = null

    private var mAdapter: CulturalMuseumRecommendAdapter? = null

    private var pageIndex = 1
    private var pageSize = 10

    private var isNeedScrollTop = false

    override fun initView() {
        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        mAdapter = CulturalMuseumRecommendAdapter { clickType, any ->
            when (clickType) {
                CulturalMuseumRecommendAdapter.ClickType.CLICK_GOODS -> {
                    val item = any as GoodsEntity
                    jumpGoodsDetails(
                        spuCode = item.spuCode,
                        sourceFrom = "文创馆首页",
                        isGift = 1 == item.openSearch
                    )
                }

                CulturalMuseumRecommendAdapter.ClickType.CLICK_CART -> {
                    val item = any as GoodsEntity
                    if (context?.let { LoginJumpUtils.isLoginJump(it, true) } == true) {
//                        skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                            spuCode = item.spuCode,
//                            sourceName = "文创馆首页",
//                            fm = childFragmentManager
//                        ) {
//                            setProductViewModel(productViewModel)
//                            setShoppingCartViewModel(shoppingCartViewModel)
//                            setOnAddShoppingCartListener { isSuccess, _ ->
//                                if (isSuccess) {
//                                    context?.toast("已加入购物车")
//                                } else {
//                                    context?.toast("加入购物车失败")
//                                }
//                            }
//                        }

                        GaugeSelectorDialog().open(
                            childFragmentManager,
                            spuCode = item.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        context?.toast("已加入购物车")
                                    } else {
                                        context?.toast("加入购物车失败")
                                    }
                                }
                            }
                        )
                    }
                }

                CulturalMuseumRecommendAdapter.ClickType.CLICK_ADVERT -> {
                    val item = any as GoodsAndAdvertEntity.AdvertImageEntity
                    jumpNewAction(
                        linkType = item.linkType,
                        skipValue = item.skipValue,
                        skipName = item.skipName,
                        subSkipType = item.subSkipType,
                        subSkipValue = item.subSkipValue,
                        sourceName = "文创馆首页"
                    )
                }
            }
        }
        mViewBinding.libMarketFragmentCulturalMuseumRecommendRecycler.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter = mAdapter
        }
        mViewBinding.libMarketFragmentCulturalMuseumRecommendRefresh.apply {
            setEnableRefresh(false)
            setOnLoadMoreListener {
                getData()
            }
        }
    }

    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible && isNeedScrollTop) {
            /* 回到第一条 */
            mViewBinding.libMarketFragmentCulturalMuseumRecommendRecycler.apply {
                if ((adapter?.itemCount ?: 0) > 0) {
                    scrollToPosition(0)
                }
            }
            isNeedScrollTop = false
        }
    }

    override fun loadDataLazy() {
        getData(true)
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        when (categoryInfo?.tabType) {
            "CHOICENESS" -> {
                /* 精选推荐 */
                val params = CommonRequest(
                    pageSize = pageSize,
                    pageNum = pageIndex
                )
                childrenHallViewModel.moreRecommendPageChoiceness(params).observe(this.viewLifecycleOwner) {
                    it.response?.let { response ->
                        val data = mutableListOf<Any>()
                        response.data?.records?.forEach { entity ->
                            entity.goodsInfo?.let { it1 -> data.add(it1) }
                            entity.advert?.let { it1 -> data.add(it1) }
                        }
                        setData(data, pageIndex, response.data?.hasNextPage == true)
                    } ?: it.errorResponse?.let { errorResponse ->
                        context?.toast(errorResponse.errorMessage)
                        mViewBinding.libMarketFragmentCulturalMuseumRecommendRefresh.apply {
                            finishLoadMore()
                        }
                    }
                }
            }

            "GOODS_GROUP" -> {
                /* 商品组 */
                val params = QueryDetailByGoodsGroupIdRequest(
                    pageSize = pageSize,
                    pageNum = pageIndex,
                    goodsGroupId = categoryInfo?.tabValue ?: ""
                )
                childrenHallViewModel.queryDetailByGoodsGroupId(params).observe(this.viewLifecycleOwner) {
                    it.response?.let { response ->
                        val data = mutableListOf<Any>()
                        response.data?.records?.let { records -> data.addAll(records) }
                        setData(data, pageIndex, response.data?.hasNextPage == true)
                    } ?: it.errorResponse?.let { errorResponse ->
                        context?.toast(errorResponse.errorMessage)
                        mViewBinding.libMarketFragmentCulturalMuseumRecommendRefresh.apply {
                            finishLoadMore()
                        }
                    }
                }
            }

            "CULTURAL_CLASSIFY" -> {
                /* 分类编码 */
                val params = ListByCategoryRequest(
                    pageSize = pageSize,
                    pageNum = pageIndex,
                    frontCategoryCode = mutableListOf(categoryInfo?.tabValue ?: "")
                )
                childrenHallViewModel.listByCategory(params).observe(this.viewLifecycleOwner) {
                    it.response?.let { response ->
                        val data = mutableListOf<Any>()
                        response.data?.records?.let { records -> data.addAll(records) }
                        setData(data, pageIndex, response.data?.hasNextPage == true)
                    } ?: it.errorResponse?.let { errorResponse ->
                        mViewBinding.libMarketFragmentCulturalMuseumRecommendRefresh.apply {
                            finishLoadMore()
                        }
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 设置数据
     */
    private fun setData(data: MutableList<Any>, pageIndex: Int, hasNextPage: Boolean) {
        if (pageIndex == 1) {
            mAdapter?.setData(data)
        } else {
            mAdapter?.updateData(data)
        }
        mViewBinding.libMarketFragmentCulturalMuseumRecommendRefresh.apply {
            setEnableLoadMore(hasNextPage)
            finishLoadMore()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        if (event is CulturalMuseumRecommendBackTopEvent) {
            isNeedScrollTop = event.isNeedScrollTop
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

}