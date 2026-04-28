package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.widget.BrandDetailFilterPopupWindow
import com.sisyphe.gaea.pojo.request.*
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.activity.adapter.CulturalMuseumBrandDetailProductListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumBrandBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlin.math.abs

/**
 * 文创榜单详情页
 *
 * 父页面 @see [com.sisyphe.market.activity.BrandDetailActivity]
 */
@Route(path = Router.ActivityScope.culturalMuseumBrandDetailActivity, name = "文创榜单详情")
@AndroidEntryPoint
class CulturalMuseumBrandDetailActivity : AppCompatActivity() {

    lateinit var binding: LibMarketActivityCulturalMuseumBrandBinding

    private val marketViewModel: MarketViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var mAdapter: CulturalMuseumBrandDetailProductListAdapter

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private var pageNum = 1

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER)
    lateinit var filterType: BrandDetailFilterType

    private val offset = 112.roundPx()

    private var shareUrl = ""
    private var shareTitle = ""
    private val shareSubTitle = "精彩每日更新，西西弗书友的心选好物"
    private val shareImage = R.mipmap.lib_share_ic_market_brand_detail_share_cover

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        ARouter.getInstance().inject(this)

        binding = LibMarketActivityCulturalMuseumBrandBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //让出状态栏高度
        binding.libMarketActivityCulturalMuseumBrandTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        binding.libMarketActivityCulturalMuseumBrandTitleBarBack.setRepeatClickListener {
            //返回
            finish()
        }
        binding.libMarketActivityCulturalMuseumBrandTitleBarShare.setRepeatClickListener {
            //分享
            ShareNaviBarDialog(shareDataConverter(), true, this) {}.apply {
                isPosterShow = false
            }.open()
        }

        dealScrollStatusBar()
        initRefreshView()
        dealFilter()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)

        requestTopText()
        requestShareConfig()
        requestProductList()
    }

    private fun dealScrollStatusBar() {
        binding.libMarketActivityCulturalMuseumBrandAppBar.addOnOffsetChangedListener { _, verticalOffset ->
            val percent = BigDecimal(abs(verticalOffset)).divide(
                BigDecimal(offset), 2, RoundingMode.HALF_EVEN
            ).toDouble()
            binding.libMarketActivityCulturalMuseumBrandStatusbarTitlebarBg.setBackgroundColor(
                alphaColor(
                    Color.WHITE, percent
                )
            )
            when (percent) {
                in 0.0..0.5 -> {
                    binding.libMarketActivityCulturalMuseumBrandTitleBarBack.setColorFilter(Color.WHITE)
                    binding.libMarketActivityCulturalMuseumBrandTitleBarShare.setColorFilter(Color.WHITE)
                    binding.libMarketActivityCulturalMuseumBrandTitleBarTitle.setTextColor(
                        alphaColor(
                            Color.WHITE, percent
                        )
                    )
                    statusBarDarkModeFullScreen()
                }

                in 0.5..1.0 -> {
                    binding.libMarketActivityCulturalMuseumBrandTitleBarBack.setColorFilter(Color.BLACK)
                    binding.libMarketActivityCulturalMuseumBrandTitleBarShare.setColorFilter(Color.BLACK)
                    binding.libMarketActivityCulturalMuseumBrandTitleBarTitle.setTextColor(
                        alphaColor(
                            Color.BLACK, percent
                        )
                    )
                    statusBarLightModeFullScreen()
                }
            }
        }
    }

    private fun dealFilter() {
        binding.libMarketActivityCulturalMuseumBrandFilter.text = when (filterType) {
            BrandDetailFilterType.DAY -> {
                "近24小时"
            }

            BrandDetailFilterType.WEEK -> {
                "最近一周"
            }

            BrandDetailFilterType.MONTH -> {
                "最近一月"
            }
        }
        binding.libMarketActivityCulturalMuseumBrandFilter.setRepeatClickListener {
            BrandDetailFilterPopupWindow().setOnItemSelectListener {
                pageNum = 1
                this.filterType = it
                requestProductList()
                binding.libMarketActivityCulturalMuseumBrandFilter.text = String.format("%s", it.copyWriting)
            }.setFilterType(filterType).setOnPopupWindowStatusListener {
                binding.libMarketActivityCulturalMuseumBrandFilterIndicator.playAnimate()
            }.openWindow(binding.root, binding.libMarketActivityCulturalMuseumBrandFilter)
        }
    }

    private fun initRefreshView() {
        binding.libMarketActivityCulturalMuseumBrandRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CulturalMuseumBrandDetailActivity)
            adapter = mAdapter.apply {
                setOnShoppingCartClickListener {
                    LoginJumpUtils.isLoginJump(this@CulturalMuseumBrandDetailActivity) {
//                        skuBottomSheetGlue.glue(
//                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                            spuCode = it.spuCode,
//                            fm = supportFragmentManager,
//                            sourceName = "",
//                            builder = {
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { isSuccess, count ->
//                                    if (isSuccess) {
//                                        EventBus.getDefault().post(AddShoppingCartEvent())
//                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
//                                        context.toast("已加入购物车")
//                                    } else {
//                                        context.toast("加入购物车失败")
//                                    }
//                                }
//                            }
//                        )
                        GaugeSelectorDialog().open(
                            supportFragmentManager,
                            spuCode = it.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        EventBus.getDefault().post(AddShoppingCartEvent())
                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                                        context.toast("已加入购物车")
                                    } else {
                                        context.toast("加入购物车失败")
                                    }
                                }
                            }
                        )

                    }
                }
            }
        }
        with(binding.libMarketActivityCulturalMuseumBrandRefreshView) {
            setOnRefreshListener {
                pageNum = 1
                requestProductList()
            }
            setOnLoadMoreListener {
                requestProductList()
            }
        }
    }

    /**
     * 分享数据转换
     */
    private fun shareDataConverter(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(
            this,
            shareImage
        )
        //处理分享链接
        val linkObject = ShareObject.LinkObject(
            shareTitle,
            shareTitle,
            shareTitle,
            shareSubTitle,
            shareUrl,
            null,
            mCoverBitmap
        )

        val brandDetailObject = ShareObject.BrandDetailObject(
            title = shareTitle,
            description = shareSubTitle,
            code = "",
            childCode = "",
            rankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.CULTURAL,
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.BrandCultural,
            brandDetailObject = brandDetailObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.BRAND_CULTURAL,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

    /**
     * 请求顶部文案
     */
    private fun requestTopText() {
        marketViewModel.getCulturalMuseumBrandTopTextInfo().observe(this) { response ->
            response.response?.let {
                binding.libMarketActivityCulturalMuseumBrandTitleBarTitle.text = String.format("%sTOP %d", it.data.name, it.data.top)
                binding.libMarketActivityCulturalMuseumBrandTitle.text = String.format("%s\nTOP %d", it.data.name, it.data.top)
                binding.libMarketActivityCulturalMuseumBrandStatisticalDesc.text = String.format("%s", it.data.description)
                shareTitle = String.format("%s TOP %d", it.data.name, it.data.top)
            }
        }
    }

    /**
     * 文创排行榜分享配置请求
     */
    private fun requestShareConfig() {
        marketViewModel.getCulturalMuseumBrandShareConfig().observe(this) { response ->
            shareUrl = response.response?.data.urlDecode()
        }
    }

    /**
     * 请求热门关注榜单列表
     */
    private fun requestProductList() {
        marketViewModel.doCulturalMuseumBrandProductList(
            CulturalMuseumBrandProdcutListRequest(
                pageNum = pageNum,
                rankTimeType = filterType.name,
            )
        )
            .observe(this) { response ->
                binding.libMarketActivityCulturalMuseumBrandRefreshView.finishRefresh()
                binding.libMarketActivityCulturalMuseumBrandRefreshView.finishLoadMore()
                response?.response?.let {
                    val records = it.data.records
                    if (1 == pageNum) {
                        mAdapter.insert(records)
                    } else {
                        mAdapter.append(records)
                    }

                    if (it.data.hasNextPage) {
                        pageNum++
                        binding.libMarketActivityCulturalMuseumBrandRefreshView.setEnableLoadMore(
                            true
                        )
                    } else {
                        pageNum = 1
                        binding.libMarketActivityCulturalMuseumBrandRefreshView.setEnableLoadMore(
                            false
                        )
                    }
                }
            }
    }


}