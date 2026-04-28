package com.sisyphe.search

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.databinding.LibSearchFragmentSearchResultBinding
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.SearchResultRequest
import com.sisyphe.gaea.pojo.response.NewSearchResultResponse.DataBean
import com.sisyphe.gaea.pojo.response.SearchBestMatchResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.search.adapter.SearchComprehensiveAdapter
import com.sisyphe.search.entity.ComprehensiveFittingData
import com.sisyphe.search.enum.ComprehensiveEnum
import com.sisyphe.search.event.SearchCleanCacheEvent
import com.sisyphe.search.event.SearchEvent
import com.sisyphe.search.view.SearchResultFilterDialog
import com.sisyphe.search.view.SearchResultTopIndicatorView
import com.sisyphe.search.viewModel.SearchResultViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.dp
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@Route(path = Router.FragmentScope.searchResultFragment, name = "搜索结果页")
@AndroidEntryPoint
class SearchResultFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var mKeyWord: String

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    lateinit var mSourceFrom: String

    lateinit var mBinding: LibSearchFragmentSearchResultBinding

    @Inject
    lateinit var mSearchResultViewModel: SearchResultViewModel

    private val mSearchViewModel: SearchViewModel by viewModels()

    private val mProductViewModel: ProductViewModel by viewModels()

    private val mShoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var mAdapter: SearchComprehensiveAdapter

    /**
     * 关键词是否改变(可见性刷新)
     */
    private var mKeyChange = false

    /**
     * 是否有最佳匹配(用于埋点)
     */
    private var mHasBest = false

    /**
     * 重组后的数据源
     */
    private val mDataList = mutableListOf<ComprehensiveFittingData>()

    private var mHasGetPageData = false

    /**
     * 当前页码
     */
    private var mNowChooseIndex = 1

    /**
     * 搜索类型,可用值:1-综合,2-商品,3-文章,4-用户,5-文创,6文创图书
     */
    private var mSearchType = "6"

    /**
     * null 是默认排序， SortDirection.DESC.desc 价格倒序和销量,SortDirection.ASC.desc 价格正序
     */
    private var mOrderDirection: String? = null

    private var mOnlyHasStock: Boolean = true

    private var mBestMatchFofGoods: DataBean.DataBeanResult? = null

    private var mSortList = arrayListOf<String>()

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    private var mNowAddCardUrl: String = ""

    private var mNowAddCardView: View? = null

    private var mmRecyclerViewScrollY = 0

    private var mIndicationPosition = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        mBinding = LibSearchFragmentSearchResultBinding.inflate(inflater, container, false)
        initView()
        initAction()
        return mBinding.root
    }


    private fun initView() {
        getBestData()
        mBinding.libSearchFragmentComprehensiveRecyclerView.apply {

            adapter = mAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            addOnScrollListener(object : OnScrollListener() {

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    (recyclerView.layoutManager as LinearLayoutManager).apply {
                        mmRecyclerViewScrollY += dy
                        val offset = recyclerView.computeVerticalScrollOffset()
                        val lastVisibleItemPosition = findLastVisibleItemPosition()

                        if (mmRecyclerViewScrollY >= mIndicationPosition && offset > 10) {
                            mBinding.libSearchFragmentSearchResultTopIndicator.visibility =
                                View.VISIBLE
                        } else {
                            if (mDataList.size != 0) {
                                mBinding.libSearchFragmentSearchResultTopIndicator.visibility =
                                    View.GONE
                            } else {
                                mBinding.libSearchFragmentSearchResultTopIndicator.visibility =
                                    View.VISIBLE
                            }
                        }

                        //显示10条数据后显示置顶按钮
                        if (lastVisibleItemPosition - mAdapter.getIndicatorViewPosition() >= 10) {
                            mBinding.libSearchFragmentSearchResultTopView.visibility = View.VISIBLE
                        } else {
                            mBinding.libSearchFragmentSearchResultTopView.visibility = View.GONE
                        }
                    }
                }
            })
        }

        mAdapter.apply {
            sourceFrom = mSourceFrom
            fragmentManager = childFragmentManager
            productViewModel = mProductViewModel
            shoppingCartViewModel = mShoppingCartViewModel

            //筛选框点击
            filterBlock = {
                openFilterDialog()
            }

            //指示器顶部按钮点击
            chooseTypeBlock = { type ->
                requestIndicatorChoose(type)
            }

            //仅看有货
            onClickOnlyLookhasStock = { isChooseAvailable ->
                mOnlyHasStock = isChooseAvailable
                getBestData()
            }

            //加入购物车
            executeShoppingAnim = { view, url, dataBeanResult ->
                Glide.with(requireActivity()).load(url).preload()
                mNowAddCardUrl = url
                mNowAddCardView = view
                addShoppingCard(view, url, dataBeanResult)
            }

            //到货提醒
            arrivalReminder = { dataBeanResult ->
                if (LoginJumpUtils.isLoginJump(requireActivity(), true)) {
                    mShoppingCartViewModel.toastReplenishStock("", dataBeanResult.spuCode)
                        .observe(requireActivity()) { response ->
                            response.response?.let {
                                requireActivity().toast("已订阅到货提醒")
                            }
                        }
                }
            }
        }

        mBinding.libSearchFragmentComprehensiveRefreshView.apply {
            setEnableAutoLoadMore(false)
            setOnRefreshListener {
                mNowChooseIndex = 1
                getBestData()
            }
            setOnLoadMoreListener {
                mNowChooseIndex += 1
                it.finishLoadMore()
                getMatchData()
            }
        }
    }


    private fun getViewHeight() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(500)
            val position = mAdapter.getIndicatorViewPosition()
            val view = mBinding.libSearchFragmentComprehensiveRecyclerView.getChildAt(position)
            if (view != null) {
                mIndicationPosition = view.top
            }
        }
    }

    /**
     * 请求消息数量
     */
    private fun requestShoppingCardCount() {
        if (LoginJumpUtils.isLoginJump(requireActivity(), false)) {
            mShoppingCartViewModel.getShoppingCartNumber().observe(requireActivity()) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {}
                    is RemoteWrapResponse.Success -> {
                        val shoppingCartCount = response.response?.data ?: 0
                        mSearchResultViewModel.nowShoppingCardCount.intValue = shoppingCartCount
                    }
                }
            }
        }
    }


    /**
     * 加入购物车
     * 1：先走以前购物车逻辑
     * 2：逻辑走完成后执行动画
     * 3：购物车动画执行完成后购物车数量+1
     */
    private fun addShoppingCard(view: View, url: String, dataBeanResult: DataBean.DataBeanResult) {
        if (LoginJumpUtils.isLoginJump(requireActivity(), true)) {
            dataBeanResult.spuCode.let { spuCode ->
                childFragmentManager.let { fragmentManager ->
                    mProductViewModel.let { productViewModel ->

                        GaugeSelectorDialog().open(
                            fragmentManager,
                            spuCode = spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        Log.d("test", "onAddShoppingCartListener ")
                                        addShoppingCardAnim(view, url, count)
                                    }
                                }
                            }
                        )
//                        mShoppingCartViewModel.let { shoppingCartViewModel ->
//                            iSkuBottomSheetGlue?.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = spuCode,
//                                sourceName = "搜索结果页",
//                                fm = fragmentManager
//                            ) {
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        addShoppingCardAnim(view, url, count)
//                                    } else {
//                                        requireActivity().toast("加入购物车失败")
//                                    }
//                                }
//                            }
//                        }
                    }
                }
            }
        }
    }


    /**
     * 加入购物车动画
     */
    private fun addShoppingCardAnim(view: View, url: String, count: Int) {
        val startPosition = IntArray(2)
        view.getLocationInWindow(startPosition)
        val marginBottom = 120.dp()
        val endViewWidth =
            (mBinding.libSearchFragmentSearchResultShopingCart.right - mBinding.libSearchFragmentSearchResultShopingCart.left) / 2

        ARouter.getInstance().build(Router.ActivityScope.shoppingCardAnimActivity)
            .withInt(
                CommonConstant.BundleKey.SHOPPING_CARD_POSITION_X,
                startPosition[0] + view.width / 4
            )
            .withInt(CommonConstant.BundleKey.SHOPPING_CARD_POSITION_Y, startPosition[1])
            .withInt(
                CommonConstant.BundleKey.SHOPPING_CARD_TARGET_POSITION_X,
                mBinding.libSearchFragmentSearchResultShopingCart.left
            )
            .withInt(
                CommonConstant.BundleKey.SHOPPING_CARD_TARGET_POSITION_Y,
                mBinding.libSearchFragmentSearchResultShopingCart.top + marginBottom.roundPx() - endViewWidth
            )
            .withString(CommonConstant.BundleKey.SHOPPING_CARD_TARGET_IAMGE_URL, url)
            .navigation()

        //加入购物车
        viewLifecycleOwner.lifecycleScope.launch {
            delay(700)
            mSearchResultViewModel.nowShoppingAnimCount.intValue += 1
            mSearchResultViewModel.nowShoppingCardCount.intValue = count
        }
    }


    /**
     * 顶部指示器点击事件
     */
    private fun initAction() {
        mBinding.libSearchFragmentSearchResultTopIndicator.setIndicatorClickListener(object :
            SearchResultTopIndicatorView.IndicatorViewClickListener {
            override fun onClickChooseType(type: Int) {
                mSearchResultViewModel.mSearchChooseFilterType.intValue = type
                requestIndicatorChoose(type)
            }

            override fun onClickFilter() {
                openFilterDialog()
            }

            override fun onClickOnlyLookHasStock(isChooseAvailable: Boolean) {
                mOnlyHasStock = isChooseAvailable
                getBestData()
            }
        })

        mBinding.libSearchFragmentSearchResultTopView.setOnClickListener {
            mBinding.libSearchFragmentComprehensiveRecyclerView.scrollToPosition(0)
        }

        //打开购物车列表
        mBinding.libSearchFragmentSearchResultShopingCart.setOnClickListner {
            ARouter
                .getInstance()
                .build(Router.ActivityScope.shoppingCart)
                .navigation()
        }

        requestShoppingCardCount()

    }


    /**
     * 0默认 1价格正序 2价格倒序 3销量
     * 条件赛选后接口请求
     */
    private fun requestIndicatorChoose(type: Int) {
        mSortList.clear()
        mOrderDirection = when (type) {
            0 -> {
                null
            }

            2, 3 -> {
                SortDirection.DESC.desc
            }

            else -> {
                SortDirection.ASC.desc
            }
        }

        when (type) {
            0 -> {
                mSortList.clear()
            }

            1, 2 -> {
                mSortList.add(SortEntity.PRICE.desc)
            }

            3 -> {
                mSortList.add(SortEntity.SOLD_VOLUME.desc)
            }
        }
        getBestData()
    }


    /**
     * 搜索筛选框打开
     */
    private fun openFilterDialog() {
        SearchResultFilterDialog(
            { isChooseType, isChooseAvailable ->
                //重新请求数据
                mSearchResultViewModel.isChooseType.intValue = isChooseType
                mSearchResultViewModel.mIsChooseAvailable.value = isChooseAvailable
                mSearchType = when (isChooseType) {
                    0, 3 -> {
                        "6"
                    }

                    1 -> {
                        "2"
                    }

                    else -> {
                        "5"
                    }
                }
                mNowChooseIndex = 1
                mOnlyHasStock = isChooseAvailable
                getBestData()
            },
            isChooseType = mSearchResultViewModel.isChooseType.intValue,
            isChooseAvailable = mSearchResultViewModel.mIsChooseAvailable.value,
        ).show(childFragmentManager, "")
    }


    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEvent(event: Any) {
        when (event) {
            is SearchEvent -> {
                mBinding.libSearchFragmentSearchResultSkeleton.visibility = View.VISIBLE
                mKeyWord = event.keyWord
                getBestData()
            }

            //重置搜索逻辑
            is SearchCleanCacheEvent -> {
                cleanCache()
            }

            //购物车数量刷新
            is RefreshShoppingCartCountEvent -> {
                mSearchResultViewModel.nowShoppingCardCount.intValue = event.shoppingCartCount
            }

//            //多商品加入购物车成功
//            is MoreSpecificationAddSucceedEvent -> {
//                mNowAddCardView?.let {
//                    addShoppingCardAnim(it, mNowAddCardUrl, event.shoppingCardCount)
//                }
//            }

            // 是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
            is LoginResultEvent -> {
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    requestShoppingCardCount()
                }
            }
        }
    }

    private fun searchKeyWord(inputKeyword: String) {
        mSearchResultViewModel.setSearchKeyWord(inputKeyword)
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }


    /**
     * 获取最佳结果
     */
    private fun getBestData() {
        if (mKeyWord.isEmpty()) {
            return
        }
        searchKeyWord(mKeyWord)
        mBinding.libSearchFragmentComprehensiveRecyclerView.scrollToPosition(0)
        mHasBest = false
        mKeyChange = false
        mDataList.clear()
        mmRecyclerViewScrollY = 0
        mNowChooseIndex = 1
        val request = SearchResultRequest(
            searchKey = mKeyWord,
            searchPageDetailChannel = "1",
            orderDirection = mOrderDirection,
            orderField = mSortList,
            searchType = "6",
            onlyHasStock = mOnlyHasStock
        )
        mSearchViewModel.getBestMatch(request).observe(viewLifecycleOwner) {
            it.response?.data?.let { data ->
                bestDataSuccess(data)
            } ?: let {
                getMatchData()
                mBinding.libSearchFragmentComprehensiveRefreshView.finishRefresh()
            }
        }
    }

    private var neAuthorCode: String? = ""
    private var spuCodeNotIn: String? = ""

    private fun bestDataSuccess(data: SearchBestMatchResponse.DataBean) {
        neAuthorCode = ""
        spuCodeNotIn = ""
        mBestMatchFofGoods = null
        mDataList.add(ComprehensiveFittingData(ComprehensiveEnum.BEST_MATCH_TITLE))
        val bestSB = StringBuffer()
        data.author?.let {
            mDataList.add(ComprehensiveFittingData(ComprehensiveEnum.BEST_MATCH_AUTHOR, it))
            bestSB.append("作者")
            neAuthorCode = it.authorCode
        }
        data.press?.let {
            mDataList.add(ComprehensiveFittingData(ComprehensiveEnum.BEST_MATCH_PUBLISHER, it))
            if (bestSB.isNotEmpty()) bestSB.append("|")
            bestSB.append("出版社")
        }

        //最佳结果商品
        if (data.bestMatchFofGoods != null && data.intervention) {
            mBestMatchFofGoods = data.bestMatchFofGoods
        }


        val topResultDataList = mutableListOf<ComprehensiveFittingData>()
        data.featureModel?.let {
            topResultDataList.add(ComprehensiveFittingData(ComprehensiveEnum.MATCH_TOP_RESULT, it))
            if (bestSB.isNotEmpty()) bestSB.append("|")
            bestSB.append("顶部结果")
        }

        if (topResultDataList.size > 0) {
            mDataList.addAll(topResultDataList)
        }

        mDataList.add(ComprehensiveFittingData(ComprehensiveEnum.BEST_MAYBE_FOOTER))
        if (mDataList.size == 2) {
            // 没有最佳匹配,删除最佳匹配标题页脚
            mDataList.clear()
        }

        val adDataList = mutableListOf<ComprehensiveFittingData>()
        data.advertisementRespDTO?.let {
            adDataList.add(ComprehensiveFittingData(ComprehensiveEnum.MATCH_ADVERTISEMENT, it))
            if (bestSB.isNotEmpty()) bestSB.append("|")
            bestSB.append("搜索广告位")
        }

        if (adDataList.size > 0) {
            mDataList.addAll(0, adDataList)
        }

        mHasBest = mDataList.size > 0
        getMatchData()
    }

    /**
     * 获取普通匹配数据
     */
    private fun getMatchData() {
        val spuCodeList = arrayListOf<String>()
        spuCodeNotIn?.let { spuCodeList.add(it) }
        val request = SearchResultRequest(
            searchKey = mKeyWord,
            searchPageDetailChannel = "1",
            correctKey = "",
            searchType = mSearchType,
            spuCodeNotIn = spuCodeList,
            pageNum = mNowChooseIndex,
            orderDirection = mOrderDirection,
            orderField = mSortList,
            pageSize = 10,
            onlyHasStock = mOnlyHasStock
        )
        mSearchViewModel.getSearchGoodsByKey(request).observe(this.viewLifecycleOwner) {
            mBinding.libSearchFragmentSearchResultSkeleton.visibility = View.GONE
            mAdapter.setAbTestValue(it.response?.data?.trace)
            mBinding.libSearchFragmentComprehensiveRefreshView.finishRefresh()
            mHasGetPageData = true
            it.response?.data?.let { good ->

                val goodsPage = good.results

                //最佳匹配去重，此处原因为后端返回的最佳匹配数据可能会和搜出来数据重复
                mBestMatchFofGoods?.let { bestMatchFofGoods ->
                    goodsPage.removeIf {
                        it.spuCode == bestMatchFofGoods.spuCode
                    }
                }

                if (mNowChooseIndex == 1) {
                    val indicatorPosition = mDataList.size
                    mBestMatchFofGoods?.let {
                        goodsPage.add(0, it)
                    }

                    //暂无数据
                    if (indicatorPosition == 0 && goodsPage.size == 0) {
                        mBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.FAILED_DATA)
                        mAdapter.setNewData(mDataList, keyWord = mKeyWord, hasBest = mHasBest)
                        mBinding.libSearchFragmentSearchResultTopIndicator.visibility = View.VISIBLE
                        return@observe
                    } else {
                        mBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.FAILED_NORMAL)
                    }

                    //如果首页一条标准数据都没，则不显示指示器
                    if (goodsPage.size != 0) {
                        mAdapter.setIndicatorViewPosition(indicatorPosition)
                        mDataList.add(
                            ComprehensiveFittingData(
                                ComprehensiveEnum.MATCH_TOP_RESULT_INDICTOR,
                                null
                            )
                        )

                        goodsPage.forEach {
                            mDataList.add(
                                ComprehensiveFittingData(
                                    ComprehensiveEnum.MATCH_GOODS,
                                    it
                                )
                            )
                        }
                    }

                    // 这里只能根据itemCount来判断是否是第一页,因为pageNum即使为1也有可能不是第一页数据
                    mAdapter.setNewData(mDataList, keyWord = mKeyWord, hasBest = mHasBest)
                    getViewHeight()
                } else {
                    mAdapter.insertData(goodsPage)
                }

                if (good.hasNext) {
                    mBinding.libSearchFragmentComprehensiveRefreshView.setEnableLoadMore(true)
                } else {
                    mBinding.libSearchFragmentComprehensiveRefreshView.setEnableLoadMore(false)
                }

            } ?: it.response?.data?.restricted?.let { restricted ->
                if (!restricted) {
                    mBinding.libSearchFragmentComprehensiveEmptyView.setFailedDataTips("根据相关法律法规和政策，搜索结果不予显示")
                    mBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } ?: let {
                if (mAdapter.itemCount == 0) mBinding.libSearchFragmentComprehensiveEmptyView.setFailedType(
                    FailedView.V2_NO_DATA
                )
            }
        }
    }


    private fun cleanCache() {
        mSearchType = "6"
        mOrderDirection = null
        mOnlyHasStock = true
        mSortList.clear()
    }
}