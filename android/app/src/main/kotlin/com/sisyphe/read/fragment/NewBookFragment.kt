package com.sisyphe.read.fragment

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.NewBookViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.blur.BlurAlgorithm2FastBlur
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.request.NewBookHotProductRequest
import com.sisyphe.gaea.pojo.market.request.NewBookProductRequest
import com.sisyphe.gaea.pojo.market.response.MarketFrontCategoryResponse
import com.sisyphe.login.util.setRepeatClickListener

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.read.adapter.NewBookSlideOutAdapter
import com.sisyphe.read.adapter.NewBookWaterfallAdapter
import com.sisyphe.mobile.databinding.LibReadActivityFocusNewBookCategoryFrgmentBinding
import com.sisyphe.read.layoutmanager.NewBookEnlargeSpecialLayoutManager
import com.sisyphe.read.layoutmanager.NewBookEnlargeSpecialSnapHelper
import com.sisyphe.read.view.NewBookTabView
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import eightbitlab.com.blurview.RenderEffectBlur
import kotlin.properties.Delegates

@Route(path = Router.FragmentScope.newBookFragment, name = "新品(书)速递")
@AndroidEntryPoint
class NewBookFragment : Fragment() {
    private var binding: LibReadActivityFocusNewBookCategoryFrgmentBinding? = null

    @Autowired(name = CommonConstant.BundleKey.NEW_BOOK_POSITION)
    @JvmField
    var tabType: NewBookTabView.NewBookTab = NewBookTabView.NewBookTab.NEWBOOK_BOOK

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_INFO)
    @JvmField
    var packageCategoryBean: MarketFrontCategoryResponse.PackageCategoryBean? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCode: String? = null

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    /**
     * 用于懒加载
     */
    @Volatile
    private var onVisible = false

    //以下两个viewModel加入购物车场景使用
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    /**
     * 特有字段（人气新品、前台分类、分类商品）
     */
    private val newBookModel: NewBookViewModel by viewModels()

    private var pageNum: Int by Delegates.observable(1) { _, old, new ->
        if (old != new) {
            queryProductRequest.pageNum = new
        }
    }

    /**
     * 请求商品数据实体
     */
    private val queryProductRequest =
        NewBookProductRequest(
            categoryType = tabType.requestType,
            frontCategoryCode = categoryCode,
            pageNum = pageNum,
            pageSize = 10
        )

    open class RequestType {
        object Refresh : RequestType()
        object LoadMore : RequestType()
    }

    private val mSlideOutAdapter by lazy {
        //人气新品适配器
        NewBookSlideOutAdapter(pageTabPositionVal = tabType.position)
    }

    private val mWaterfallAdapter by lazy {
        //瀑布流适配器
        context?.let { mContext ->
            NewBookWaterfallAdapter(pageTabPositionVal = tabType.position, addCartBlock = { entity ->
                if (LoginJumpUtils.isLoginJump(mContext, true)) {
                    if (entity.ifExpired == true) {
                        mContext.toast("商品已下架")
                    } else {
//                        skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                            spuCode = entity.spuCode,
//                            sourceName = "新品速递",
//                            fm = childFragmentManager
//                        ) {
//                            setProductViewModel(productViewModel)
//                            setShoppingCartViewModel(shoppingCartViewModel)
//                            setOnAddShoppingCartListener { aBoolean, count ->
//                                if (aBoolean) {
//                                    mContext.toast("已加入购物车")
//                                } else {
//                                    mContext.toast("加入购物车失败")
//                                }
//                            }
//                        }

                        GaugeSelectorDialog().open(
                            childFragmentManager,
                            spuCode = entity.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        mContext.toast("已加入购物车")
                                    } else {
                                        mContext.toast("加入购物车失败")
                                    }
                                }
                            }
                        )
                    }
                }
            })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        if (binding == null) {
            binding = LibReadActivityFocusNewBookCategoryFrgmentBinding.inflate(
                inflater, container, false
            )
        }
        onVisible = true
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setFail()
        onFail()

        initSlideRecyclerView()
        initWaterfallRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        //用于懒加载
        if (onVisible) {
            onVisible = false

            context?.showLoading()
            binding?.libReadActivityFocusNewBookMasks?.visibility = View.VISIBLE
            refreshRequest(block = {
                context?.dismissLoading()
                binding?.libReadActivityFocusNewBookBottomFail?.postDelayed({
                    binding?.libReadActivityFocusNewBookMasks?.visibility = View.GONE
                }, 100)
            })
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun refreshRequest(block: (() -> Unit)? = null) {
        var responseCount = 0
        val limitResponseCount = 2
        requestHotBook(block = {
            ++responseCount
            if (limitResponseCount == responseCount) {
                block?.invoke()
            }
        })
        requestBook(RequestType.Refresh, block = {
            ++responseCount
            if (limitResponseCount == responseCount) {
                block?.invoke()
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun initSlideRecyclerView() {
        binding?.libReadActivityFocusNewBookContainerSlideOutAll?.apply {
            setRepeatClickListener {
                //跳转新品列表（人气新品）
                ARouter.getInstance()
                    .build(Router.ActivityScope.newBookProductList)
                    .withInt(CommonConstant.BundleKey.NEW_BOOK_POSITION, tabType.requestType)
                    .withString(
                        CommonConstant.BundleKey.CATEGORY_CODE,
                        categoryCode
                    )
                    .withParcelable(CommonConstant.BundleKey.CATEGORY_INFO, packageCategoryBean)
                    .navigation()
            }
        }

        val mEnlargeSpecialLayoutManager = NewBookEnlargeSpecialLayoutManager(context, RecyclerView.HORIZONTAL, tabType.position)
        val enlargeSpecialSnapHelper = NewBookEnlargeSpecialSnapHelper()

        mEnlargeSpecialLayoutManager.setSpace2Left(22.roundPx())
        mEnlargeSpecialLayoutManager.setItemSpace((-2).roundPx())
        mEnlargeSpecialLayoutManager.infinite = true
        mEnlargeSpecialLayoutManager.maxVisibleItemCount = 8
        mEnlargeSpecialLayoutManager.setIsScaleMode(false)

        binding?.libReadActivityFocusNewBookContainerSlideOutRecyclerView.apply {
            this?.itemAnimator = null
            this?.layoutManager = mEnlargeSpecialLayoutManager
            //去掉惯性
            enlargeSpecialSnapHelper.attachToRecyclerView(this, false)
            this?.adapter = mSlideOutAdapter
        }
        mEnlargeSpecialLayoutManager.setOnPageChangeListener(object :
            NewBookEnlargeSpecialLayoutManager.OnPageChangeListener {
            override fun onPageSelected(position: Int) {
                val productBean = mSlideOutAdapter.getItem(position)
                loadCoverImage(productBean)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScroll(delta: Int) {
            }

        })
        mEnlargeSpecialLayoutManager.requestLayout()
    }

    private fun loadCoverImage(productBean: GoodsEntity) {
        val coverImageDrawable =
            context?.let { mContext ->
                ContextCompat.getDrawable(
                    mContext,
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
                )
            }

        binding?.libReadActivityFocusNewBookCover?.loadSrcImage(
            url = productBean.appImgUrl,
            placeDrawable = binding?.libReadActivityFocusNewBookCover?.drawable,
            errorDrawable = coverImageDrawable,
        )

        // 加载高斯模糊背景
        val windowBackground = activity?.window?.decorView?.background
        binding?.libReadActivityFocusNewBookCoverLayout?.let { constraintLayout ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                binding?.libReadActivityFocusNewBookCoverBlur?.setupWith(constraintLayout, RenderEffectBlur())?.setFrameClearDrawable(windowBackground)?.setBlurRadius(8f)
            } else {
                try {
                    binding?.libReadActivityFocusNewBookCoverBlur?.setupWith(constraintLayout, BlurAlgorithm2FastBlur())?.setFrameClearDrawable(windowBackground)?.setBlurRadius(8f)
                } catch (ignore: Exception) {
                }
            }

        }
        binding?.libReadActivityFocusNewBookCoverBlur?.requestLayout()
    }

    private fun initWaterfallRecyclerView() {
        binding?.libReadActivityFocusNewBookContainerWaterfallRecyclerView.apply {
            this?.setHasFixedSize(true)
            val layoutManager =
                StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            layoutManager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_NONE
            (this?.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
            (this.itemAnimator as DefaultItemAnimator).supportsChangeAnimations = false
            this.layoutManager = layoutManager

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    //防止第一行到顶部有空白区域
                    layoutManager.invalidateSpanAssignments()
                }
            })
            this.adapter = mWaterfallAdapter
        }

        binding?.libReadActivityFocusNewBookContainerWaterfallRefresh?.setOnRefreshLoadMoreListener(
            object : OnRefreshLoadMoreListener {
                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    requestBook(RequestType.LoadMore)
                }

                override fun onRefresh(refreshLayout: RefreshLayout) {
                    // 不需要刷新
                }

            })
    }

    /**
     * 请求人气商品
     */
    private fun requestHotBook(block: (() -> Unit)? = null) {
        newBookModel.doNewBookHotProduct(
            NewBookHotProductRequest(
                categoryType = tabType.requestType,
                frontCategoryCode = categoryCode
            )
        ).observe(viewLifecycleOwner) {
            val productBeans = it.response?.data ?: arrayListOf()
            mSlideOutAdapter.setData(productBeans)

            if (mSlideOutAdapter.itemCount > 0) {
                loadCoverImage(productBeans[0])
                binding?.libReadActivityFocusNewBookContainerSlideOut?.visibility = View.VISIBLE


                binding?.libReadActivityFocusNewBookContainerSlideOutRecyclerView?.postDelayed({
                    //解决第一次加载缩放问题
                    mSlideOutAdapter.notifyItemRangeChanged(0, 1)
                }, 60)
            } else {
                binding?.libReadActivityFocusNewBookContainerSlideOut?.visibility = View.GONE
            }
            binding?.libReadActivityFocusNewBookContainerSlideOutRecyclerView?.apply {
                requestLayout()
            }
            if (null != it.errorResponse) {
                // 处理失败信息
                binding?.libReadActivityFocusNewBookContainerSlideOut?.visibility = View.GONE
            }
            block?.invoke()
        }
    }

    /**
     * 请求商品
     */
    private fun requestBook(requestType: RequestType, block: (() -> Unit)? = null) {
        newBookModel.doNewCategoryProduct(
            queryProductRequest.apply {
                this.categoryType = tabType.requestType
                this.frontCategoryCode = categoryCode
            }
        ).observe(viewLifecycleOwner) {
            val pageInfoEntity = it.response?.data
            val productBeans = pageInfoEntity?.records ?: arrayListOf()

            when (requestType) {
                RequestType.Refresh -> {
                    categoryCode?.let { code -> mWaterfallAdapter?.setCurrentCategoryCode(code) }
                    mWaterfallAdapter?.setData(productBeans)
                    if (productBeans.size == 0) {
                        binding?.libReadActivityFocusNewBookCategoryProductFail?.setFailedType(
                            FailedView.V2_NO_DATA
                        )
                    } else {
                        binding?.libReadActivityFocusNewBookCategoryProductFail?.setFailedType(
                            FailedView.FAILED_NORMAL
                        )
                    }
                }

                RequestType.LoadMore -> {
                    mWaterfallAdapter?.addData(productBeans)
                }
            }
            if (null != it.errorResponse) {
                // 处理失败信息
//                it.errorResponse?.errorMessage.let { msg -> context?.toast(msg) }
            }

            binding?.libReadActivityFocusNewBookContainerWaterfallRefresh?.finishLoadMore()

            if (true == pageInfoEntity?.hasNextPage) {
                pageNum++
                binding?.libReadActivityFocusNewBookContainerWaterfallRefresh?.setEnableLoadMore(
                    true
                )
            } else {
                binding?.libReadActivityFocusNewBookContainerWaterfallRefresh?.setEnableLoadMore(
                    false
                )
            }
            block?.invoke()
        }
    }

    /**
     * 设置缺省类型
     * 1没数据、2请求失败
     */
    private fun setFail(type: Int? = 0) {
        when (type) {
            RequestResultStatus.Fail.status -> {
                binding?.libReadActivityFocusNewBookBottomFail?.setFailedType(FailedView.V2_FAILED_FAIL)
            }

            else -> {
                binding?.libReadActivityFocusNewBookBottomFail?.setFailedType(FailedView.V2_NO_DATA)
            }
        }
    }

    private fun onFail() {
        binding?.libReadActivityFocusNewBookBottomFail?.setRefreshShow(true)

        binding?.libReadActivityFocusNewBookBottomFail?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                if (!context.networkAvailable()) {
                    context?.toast("请检查网络")
                } else {
                    refreshRequest()

                    binding?.libReadActivityFocusNewBookBottomFail?.setFailedType(FailedView.FAILED_NORMAL)
                }
            }
        })
        if (!context.networkAvailable()) {
            // 没有网络
            binding?.libReadActivityFocusNewBookBottomFail?.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            binding?.libReadActivityFocusNewBookBottomFail?.setFailedType(FailedView.FAILED_NORMAL)
        }
    }

    enum class RequestResultStatus(var status: Int, var alias: String) {
        //1没数据、2请求失败
        Empty(0, "没数据"),
        Fail(1, "请求失败")
    }
}