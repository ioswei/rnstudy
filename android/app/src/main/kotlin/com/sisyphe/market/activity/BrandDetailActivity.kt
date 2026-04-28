package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.style.AbsoluteSizeSpan
import android.util.TypedValue
import android.view.View
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.image.blurSrcImage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.framework.view.ShareImageView
import com.sisyphe.framework.widget.BrandDetailFilterPopupWindow
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.activity.adapter.BookDetailHorizontalIndicatorViewAdapter
import com.sisyphe.market.activity.fragment.adapter.BrandDetailProductListAdapter
import com.sisyphe.market.util.ColorUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityBrandDetailBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.getBrandDetail
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlin.math.abs

/**
 * 榜单详情页（基类）
 *
 * 筛选器 PopupWindow @see [com.sisyphe.framework.widget.BrandDetailFilterPopupWindow]
 */
@AndroidEntryPoint
abstract class BrandDetailActivity : AppCompatActivity() {

    protected lateinit var binding: LibMarketActivityBrandDetailBinding

    private val offset = 112.roundPx()

    protected val marketViewModel: MarketViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    /**
     * 分享标题
     */
    private var shareTitle = ""

    /**
     * 分享副标题
     */
    private var shareSubTitle = ""


    @Inject
    lateinit var bookDetailHorizontalIndicatorViewAdapter: BookDetailHorizontalIndicatorViewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityBrandDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libMarketActivityBrandDetailNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.libMarketActivityBrandDetailShare.setOnClickListener {
            ShareNaviBarDialog(shareDataConverter(), true, this) {

            }.apply {
                isPosterShow = false
            }.open()
        }

        binding.libMarketActivityBrandDetailActionBar.apply {
            layoutParams =
                ConstraintLayout.LayoutParams(0, statusBarHeight() + 44.roundPx()).apply {
                    leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                    rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                }
        }

        binding.libMarketActivityBrandDetailOverlayContainer.apply {
            layoutParams =
                ConstraintLayout.LayoutParams(0, statusBarHeight() + 156.roundPx()).apply {
                    leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                    rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                }
        }

        binding.libMarketActivityBrandDetailAppBarLayout.addOnOffsetChangedListener { _, verticalOffset ->
            val percent = BigDecimal(abs(verticalOffset)).divide(
                BigDecimal(offset), 2, RoundingMode.HALF_EVEN
            ).toDouble()
            binding.libMarketActivityBrandDetailActionBar.setBackgroundColor(
                alphaColor(
                    Color.WHITE, percent
                )
            )
            binding.libMarketActivityBrandDetailActionTitle.setTextColor(
                alphaColor(
                    Color.WHITE, percent
                )
            )
            when (percent) {
                in 0.0..0.5 -> {
                    binding.libMarketActivityBrandDetailNavBack.setColorFilter(Color.WHITE)
                    binding.libMarketActivityBrandDetailShareImage.setColor(ShareImageView.ParamsType.COLOR_WHITE)
                    binding.libMarketActivityBrandDetailActionTitle.setTextColor(
                        alphaColor(
                            Color.WHITE, percent
                        )
                    )
                    statusBarDarkModeFullScreen()
                }

                in 0.5..1.0 -> {
                    binding.libMarketActivityBrandDetailNavBack.setColorFilter(Color.BLACK)
                    binding.libMarketActivityBrandDetailShareImage.setColor(ShareImageView.ParamsType.COLOR_BLACK)
                    binding.libMarketActivityBrandDetailActionTitle.setTextColor(
                        alphaColor(
                            Color.BLACK, percent
                        )
                    )
                    statusBarLightModeFullScreen()
                }
            }
        }

        binding.libMarketActivityBrandDetailFilterIndicator.initAngle(0F)

        binding.libMarketActivityBrandDetailFilter.text = when (getFilterType()) {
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
        binding.libMarketActivityBrandDetailFilter.setRepeatClickListener {
            BrandDetailFilterPopupWindow().setOnItemSelectListener {
                getFilterChangeListener().onFilterChange(it)
                binding.libMarketActivityBrandDetailFilter.text = String.format("%s", it.copyWriting)
            }.setFilterType(getFilterType()).setOnPopupWindowStatusListener {
                binding.libMarketActivityBrandDetailFilterIndicator.playAnimate()
            }.openWindow(binding.root, binding.libMarketActivityBrandDetailFilter)
        }

        initIndicator()

        initRecyclerView()
    }

    private fun shareDataConverter(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(this, R.mipmap.lib_share_ic_market_brand_detail_share_cover)
        val shareUrl = when (getRankType()) {
            BookDetailBrandResponse.BookDetailBrandEntity.RankType.YEAR -> {
                getBrandDetail(rankType = "annual", code = getShareCode())
            }

            BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL, BookDetailBrandResponse.BookDetailBrandEntity.RankType.WEEK -> {
                getBrandDetail(rankType = "trend", code = getShareCode())
            }

            BookDetailBrandResponse.BookDetailBrandEntity.RankType.SUBJECT -> {
                getBrandDetail(rankType = "theme", code = getShareCode())
            }

            BookDetailBrandResponse.BookDetailBrandEntity.RankType.CATEGORY -> {
                getBrandDetail(rankType = "classify", code = getShareCode())
            }

            BookDetailBrandResponse.BookDetailBrandEntity.RankType.NEW -> {
                getBrandDetail(rankType = "new", code = getShareCode())
            }

            BookDetailBrandResponse.BookDetailBrandEntity.RankType.CULTURAL -> {
                ""
            }
        }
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
            code = getShareCode(),
            childCode = getShareChildCode(),
            rankType = getRankType(),
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.BrandDetail,
            brandDetailObject = brandDetailObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.MARKET_EXAMPLE_LIST,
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {

    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    protected fun renderOverlayImage(url: String = "") {
        lifecycleScope.launch(Dispatchers.IO) {
            val drawableRes = ColorUtils.getCategoryThemeCoverImageColor(url)

            withContext(Dispatchers.Main) {
                initHeader(overlay = drawableRes, url = url)
            }
        }
    }

    private fun initHeader(@DrawableRes overlay: Int, url: String) {
        binding.libMarketActivityBrandDetailOverlay.blurSrcImage(
            url = url,
            placeResource = R.mipmap.lib_market_pld_banner,
            errorResource = R.mipmap.lib_market_pld_banner,
            blurRadius = 25,
            scale = 1
        )

        with(binding.libMarketActivityBrandDetailOverlayMasker) {
            setBackgroundResource(overlay)
            alpha = .7f
        }
    }

    protected fun setFilterViewVisibility(visibility: Int) {
        with(binding.libMarketActivityBrandDetailRecyclerView) {
            layoutParams = if (View.VISIBLE == visibility) {
                (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    setPadding(0, (-4).roundPx(), 0, 0)
                }
            } else {
                (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    setPadding(0, 4.roundPx(), 0, 0)
                }
            }
        }
        binding.libMarketActivityBrandDetailFilterContainer.visibility = visibility
    }

    private fun initIndicator() {
        with(binding.libMarketActivityBrandDetailIndicator) {
            val centerLayoutManger = CenterLayoutManager(this@BrandDetailActivity, LinearLayoutManager.HORIZONTAL, false)
            layoutManager = centerLayoutManger
            adapter = bookDetailHorizontalIndicatorViewAdapter
        }
    }

    protected fun scrollToTargetIndicator(position: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            delay(500)
            withContext(Dispatchers.Main) {
                (binding.libMarketActivityBrandDetailIndicator.layoutManager as CenterLayoutManager?)?.smoothScrollToPosition(
                    binding.libMarketActivityBrandDetailIndicator,
                    RecyclerView.State(),
                    position
                )
            }
        }
    }

    private fun initRecyclerView() {
        with(binding.libMarketActivityBrandDetailRecyclerView) {
            layoutManager = LinearLayoutManager(this@BrandDetailActivity)
            adapter = getProductAdapter().apply {
                setOnShoppingCartClickListener {
                    LoginJumpUtils.isLoginJump(this@BrandDetailActivity) {

                        GaugeSelectorDialog().open(
                            supportFragmentManager,
                            spuCode = it.spuCode,
                            usageChannel = "CART",
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if(isSuccess){
                                        EventBus.getDefault().post(AddShoppingCartEvent())
                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                                        context.toast("已加入购物车")
                                    }else{
                                        context.toast("加入购物车失败")
                                    }
                                }
                            }
                        )

//                        getIProductDetailDialogGlue().glue(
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
                    }
                }
            }
        }
    }

    protected abstract fun getProductAdapter(): BrandDetailProductListAdapter

    protected abstract fun getRankType(): BookDetailBrandResponse.BookDetailBrandEntity.RankType

    protected abstract fun getShareCode(): String

    protected abstract fun getShareChildCode(): String

    protected abstract fun getFilterChangeListener(): FilterChangeListener

    protected abstract fun getFilterType(): BrandDetailFilterType

    protected abstract fun getIProductDetailDialogGlue(): IProductDetailDialogGlue

    /**
     * 处理头部信息
     */
    protected fun dealHeader(yearRank: String = "", name: String, desc: String, count: Int) {
        if (name.length <= 5) {
            with(binding.libMarketActivityBrandDetailTitle) {
                text = String.format("%s TOP %d", name, count)
                setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22f)
                layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    topToTop = ConstraintLayout.LayoutParams.UNSET
                    bottomToTop = R.id.lib_market_activity_brand_detail_explain
                    setMargins(0, 0, 0, 15.roundPx())
                }
            }

            with(binding.libMarketActivityBrandDetailExplain) {
                layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                    setMargins(0, 0, 0, 40.roundPx())
                }
            }
        } else {
            with(binding.libMarketActivityBrandDetailTitle) {
                text = buildSpannedString {
                    append(name, AbsoluteSizeSpan(22, true), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append("\n")
                    append(String.format("TOP %d", count), AbsoluteSizeSpan(18, true), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
                layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                }
            }

            with(binding.libMarketActivityBrandDetailExplain) {
                layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    topToBottom = R.id.lib_market_activity_brand_detail_title
                    bottomToBottom = ConstraintLayout.LayoutParams.UNSET
                    setMargins(0, 15.roundPx(), 0, 0)
                }
            }
        }

        binding.libMarketActivityBrandDetailActionTitle.text = String.format("%s TOP %d", name, count)

        binding.libMarketActivityBrandDetailExplain.text = String.format("%s", desc)

        shareTitle = String.format("%s TOP %d", name, count)

        shareSubTitle = when (getRankType()) {
            BookDetailBrandResponse.BookDetailBrandEntity.RankType.YEAR -> {
                String.format("一起看看西西弗读者在%s年最青睐的图书吧", yearRank)
            }

            else -> {
                String.format("%s", "精彩每日更新，西西弗书友的心选好书")
            }
        }
    }

    /**
     * 用于筛选器数值变化时通知子类
     */
    interface FilterChangeListener {
        fun onFilterChange(filterType: BrandDetailFilterType)
    }
}