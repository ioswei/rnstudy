package com.sisyphe.market.activity

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.Spannable
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.view.View
import android.view.ViewTreeObserver
import android.webkit.JavascriptInterface
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.text.buildSpannedString
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.ProductViewModel
import com.pocket.doraemon.screenWidth

import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.MySimplePagerTitleView
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gaea.pojo.response.ProductDetailResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityProductDetailWithGiftsBinding
import com.sisyphe.market.event.PauseVideoEvent
import com.sisyphe.market.event.UpdateVideoStateEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getThemeColorTemplate
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.lucode.hackware.magicindicator.buildins.UIUtil
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.CommonNavigatorAdapter
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerIndicator
import net.lucode.hackware.magicindicator.buildins.commonnavigator.abs.IPagerTitleView
import net.lucode.hackware.magicindicator.buildins.commonnavigator.indicators.LinePagerIndicator
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.io.Serializable
import java.math.BigDecimal

@Route(path = Router.ActivityScope.productDetailWithGifts, name = "赠品详情")
@AndroidEntryPoint
class ProductDetailWithGiftsActivity : ProductDetailBaseActivity() {

    private val titleList by lazy { arrayOf("商品", "详情") }

    private lateinit var binding: LibMarketActivityProductDetailWithGiftsBinding

    @Autowired(name = CommonConstant.BundleKey.PRODUCT_WITH_SKU_CODE)
    @JvmField
    var skuCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SPU_CODE)
    @JvmField
    var spuCode: String? = null

    /**
     * 是否显示分享引导
     */
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_WITH_SHARE_NAVIGATOR)
    @JvmField
    var isShowShare: Boolean? = false

    private val productViewModel: ProductViewModel by viewModels()

    private var productDetailEntity: GoodsEntity? = null

    var isFirstScroll = false
    var isGunDongDo = true

    val bannerList = mutableListOf<BannerMediaEntity>()

    // 放大展示视频、图片相关
    var pageIndex = 0 // 0商品详情，1展示图片

    private var isShow: Boolean = false

    private var skeleton: ViewSkeletonScreen? = null
    private var skeleton2: ViewSkeletonScreen? = null

    private fun initView() {
        binding.libMarketActivityProductDetailWithGiftsNavBack.setOnClickListener { onBackPressed() }

        binding.libMarketActivityProductDetailWithGiftsNavBackHover.setOnClickListener { onBackPressed() }

        initWebView()

        initMagicIndicator()

        binding.libMarketActivityProductDetailWithGiftsActionBarHover.alpha = 0f

        binding.libMarketActivityProductDetailWithGiftsNestedScrollView.setOnScrollChangeListener(
            NestedScrollView.OnScrollChangeListener { _, _, scrollY, _, _ ->

                if (scrollY > screenWidth - 88f.px()) {
                    binding.libMarketActivityProductDetailWithGiftsActionBar.visibility = View.GONE
                    EventBus.getDefault().post(PauseVideoEvent())

                    binding.libMarketActivityProductDetailWithGiftsActionBarHover.alpha = 1f
                } else {
                    binding.libMarketActivityProductDetailWithGiftsActionBar.visibility =
                        View.VISIBLE

                    val offset = BigDecimalUtils.div(
                        scrollY.toString(),
                        88f.px().toString(),
                        BigDecimal.ROUND_HALF_DOWN
                    ).toDouble()
                    binding.libMarketActivityProductDetailWithGiftsActionBarHover.alpha =
                        offset.toFloat()
                }

                if (!isFirstScroll) {
                    val locationStart = IntArray(2)
                    binding.libMarketActivityProductDetailWithGiftsBannerContainer.getLocationOnScreen(
                        locationStart
                    )
                    val locationWebView = IntArray(2)
                    binding.libMarketActivityProductDetailWithGiftsProductDetailTitle.getLocationOnScreen(
                        locationWebView
                    )
                    val location = IntArray(2)
                    val scrollYY =
                        scrollY + binding.libMarketActivityProductDetailWithGiftsActionBarHover.height
                    if (0 < scrollYY && scrollYY < locationWebView[1] - locationStart[1] && binding.libMarketActivityProductDetailWithGiftsNestedScrollView.getChildAt(
                            0
                        ).height - binding.libMarketActivityProductDetailWithGiftsNestedScrollView.height > scrollY && isGunDongDo
                    ) {
                        binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageSelected(0)
                        binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageScrolled(
                            0,
                            0f,
                            0
                        )
                    } else if ((binding.libMarketActivityProductDetailWithGiftsNestedScrollView.getChildAt(
                            0
                        ).height - binding.libMarketActivityProductDetailWithGiftsNestedScrollView.height <= scrollY || scrollYY >= location[1] - locationStart[1]) && isGunDongDo
                    ) {
                        binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageSelected(1)
                        binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageScrolled(
                            1,
                            0f,
                            0
                        )
                    } else {
                        isGunDongDo = true
                    }
                } else {
                    isFirstScroll = false
                }
            })
        initFailed()
        binding.libMarketActivityProductDetailWithBookFaile.setFailedType(FailedView.FAILED_NORMAL)
    }

    /**
     * 初始化WebView
     */
    private fun initWebView() {
        with(binding.libMarketActivityProductDetailWithGiftsWebView) {
            viewTreeObserver.addOnGlobalLayoutListener(object :
                ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (height > 20f.roundPx()) {
                        skeleton2?.hide()
                        skeleton2 = null
                        binding.libMarketActivityProductDetailWithGiftsSkeleton.visibility =
                            View.GONE
                        binding.libMarketActivityProductDetailWithGiftsSkeletonTwo.visibility =
                            View.GONE
                        viewTreeObserver.removeOnGlobalLayoutListener(this)
                    }
                }
            })

            setJsInterface(JsIntegration())
        }
    }

    /**
     * web的js回调
     */
    inner class JsIntegration : JsBridge {

        /**
         * 显示图片
         */
        @JavascriptInterface
        fun bannerImagePreview(content: String?) {
            sendMessage(0, content)
        }

        /**
         * html高度
         */
        @JavascriptInterface
        fun h5ClientHeight(content: String?) {
            sendMessage(1, content)
        }

        private fun sendMessage(want: Int, content: String?) {
            lifecycleScope.launch {
                when (want) {
                    0 -> {
                        webBannerImagePreview(content)
                    }

                    1 -> {
                        webH5ClientHeight(content)
                    }
                }
            }
        }

    }

    /**
     * web点击-显示图片
     */
    private suspend fun webBannerImagePreview(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = content.urlDecode()
                val showPicList = mutableListOf<BannerMediaEntity>()
                val jsonMedia = JSONObject(jsonObject)
                val mediaEntity = BannerMediaEntity(
                    jsonMedia.getString("url"),
                    if (jsonMedia.getInt("type") == 1) 2 else 1
                )
                if (mediaEntity.mediaType == 1) { // 如果是视频就将设置进度是视频播放状态
                    mediaEntity.mediaVideoSeek = (jsonMedia.getDouble("currentTime") * 1000).toInt()
                    mediaEntity.mediaVideoState = 1
                }
                showPicList.add(mediaEntity)
                mMediaEntity = mediaEntity
                val data = Bundle()
                data.putSerializable("picList", showPicList as Serializable)
                withContext(Dispatchers.Main) {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.showPic)
                        .withBundle(CommonConstant.BundleKey.SHOW_PIC_LIST, data)
                        .withTransition(
                            R.anim.lib_framework_slid_left_in,
                            R.anim.lib_framework_slid_right_out
                        )
                        .navigation()
                }
            }
        }
    }

    /**
     * web点击-html高度
     */
    private suspend fun webH5ClientHeight(content: String?) {
        withContext(Dispatchers.IO) {
            val htmlHeight = content?.toInt() ?: 0
            withContext(Dispatchers.Main) {
                if (htmlHeight > 0) {
                    binding.libMarketActivityProductDetailWithGiftsProductDetailTitle.visibility =
                        View.VISIBLE
                } else {
                    binding.libMarketActivityProductDetailWithGiftsProductDetailTitle.visibility =
                        View.GONE
                }
            }
        }
    }

    var mMediaEntity: BannerMediaEntity? = null

    private fun initMagicIndicator() {
        with(binding.libMarketActivityProductDetailWithGiftsTabLayout) {
            setBackgroundColor(Color.WHITE)
            navigator = CommonNavigator(this@ProductDetailWithGiftsActivity).apply {
                isAdjustMode = false
                adapter = object : CommonNavigatorAdapter() {
                    override fun getCount(): Int {
                        return titleList.size
                    }

                    override fun getTitleView(context: Context, index: Int): IPagerTitleView {
                        val simplePagerTitleView = MySimplePagerTitleView(context)
                        simplePagerTitleView.text = titleList[index]
                        simplePagerTitleView.width = UIUtil.dip2px(context, 68.0)
                        simplePagerTitleView.normalColor = Color.parseColor("#666666")
                        simplePagerTitleView.selectedColor =
                            ContextCompat.getColor(context, android.R.color.black)
                        simplePagerTitleView.setOnClickListener {
                            var scrollHeight = 0
                            when (index) {
                                0 -> {
                                    scrollHeight = 0
                                }

                                1 -> {
                                    val locationStart = IntArray(2)
                                    val location = IntArray(2)
                                    binding.libMarketActivityProductDetailWithGiftsProductDetailTitle.getLocationOnScreen(
                                        location
                                    )
                                    binding.libMarketActivityProductDetailWithGiftsBannerContainer.getLocationOnScreen(
                                        locationStart
                                    )
                                    scrollHeight =
                                        location[1] - locationStart[1] - binding.libMarketActivityProductDetailWithGiftsActionBarHover.height
                                }

                                2 -> {
                                    val locationStart = IntArray(2)
                                    val location = IntArray(2)
                                    binding.libMarketActivityProductDetailWithGiftsBannerContainer.getLocationOnScreen(
                                        locationStart
                                    )
                                    scrollHeight =
                                        location[1] - locationStart[1] - binding.libMarketActivityProductDetailWithGiftsActionBarHover.height
                                }
                            }

                            isFirstScroll = true//点击会执行两次滚动，忽略第一次

                            isGunDongDo = false
                            binding.libMarketActivityProductDetailWithGiftsNestedScrollView.smoothScrollTo(
                                0,
                                scrollHeight,
                                0
                            )
                            binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageSelected(
                                index
                            )
                            binding.libMarketActivityProductDetailWithGiftsTabLayout.onPageScrolled(
                                index,
                                0f,
                                0
                            )


                        }
                        return simplePagerTitleView
                    }

                    override fun getIndicator(context: Context): IPagerIndicator {
                        val indicator = LinePagerIndicator(context)
                        indicator.mode = LinePagerIndicator.MODE_WRAP_CONTENT
                        indicator.lineHeight = UIUtil.dip2px(context, 2.0).toFloat()
                        indicator.roundRadius = UIUtil.dip2px(context, 2.0).toFloat()
                        indicator.setColors(
                            ContextCompat.getColor(
                                context,
                                R.color.lib_framework_theme_color
                            )
                        )
                        return indicator
                    }
                }
            }
        }
    }

    private fun loadData() {
        skuCode?.let { mSkuCode ->
            productViewModel.getGiftsDetail(mSkuCode).observe(this) {
                setData(it.response)
            }
        } ?: spuCode?.let {
            productViewModel.getProductDetail(
                ProductDetailRequest(spuCode = spuCode)
            ).observe(this) {
                setData(it.cacheResponse)
            }
        }
    }

    private fun setData(response: ProductDetailResponseX?) {
        if (null != response) {
            //之前判断为data==null，本次根据测试结果修正添加为isDeleted == 1
            if (response.data.isDeleted == 1) {
                onFailed(FailedView.V2_DELETE)
            } else {
                getProductDetailSuccess(response)
            }
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding.libMarketActivityProductDetailWithGiftsSkeleton.visibility = View.INVISIBLE
        skeleton?.hide()
        skeleton = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityProductDetailWithGiftsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        skeleton = SkeletonUtil.show(
            binding.libMarketActivityProductDetailWithGiftsSkeleton,
            R.layout.lib_skeleton_activity_product_detail_with_stationery
        )
        skeleton2 = SkeletonUtil.show(
            binding.libMarketActivityProductDetailWithGiftsSkeletonTwo,
            R.layout.lib_skeleton_activity_product_detail_with_stationery_two
        )

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        initView()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        loadData()
    }

    override fun onResume() {
        binding.libMarketActivityProductDetailWithGiftsWebView.onResume()
        super.onResume()
        isShow = true
    }

    override fun onPause() {
        binding.libMarketActivityProductDetailWithGiftsWebView.onPause()
        EventBus.getDefault().post(PauseVideoEvent())
        super.onPause()
        isShow = false
    }

    override fun onDestroy() {
        mVideoView.release()
        binding.libMarketActivityProductDetailWithGiftsWebView.destroy()
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is UpdateVideoStateEvent -> {
                if (mMediaEntity?.mediaUrl == event.mediaEntity.mediaUrl) {
                    mMediaEntity?.mediaVideoSeek = event.mediaEntity.mediaVideoSeek
                    mMediaEntity?.mediaVideoState = event.mediaEntity.mediaVideoState
                    val jsStr =
                        "javascript:nativeVideo(${false}, ${event.mediaEntity.mediaVideoSeek})"
                    binding.libMarketActivityProductDetailWithGiftsWebView.evaluateJavascript(jsStr) {

                    }
                }
            }
        }
    }


    private fun getProductDetailSuccess(response: ProductDetailResponseX) {
        val productDetailEntity = response.data
        this.productDetailEntity = productDetailEntity

        // banner视频播放控件使用的是同一个，刷新数据的时候mVideoView有父布局，会出现问题，所以banner不做刷新
        if (true == productDetailEntity.videos?.isNotEmpty() || true == productDetailEntity.bannerImage?.isNotEmpty()) {
            binding.libMarketActivityGiftsDetailImageContainer.visibility = View.GONE
            binding.libMarketActivityProductDetailWithGiftsBannerContainer.visibility = View.VISIBLE
            binding.libMarketActivityProductDetailWithGiftsBanner.apply {
                bindData(productDetailEntity, supportFragmentManager, this@ProductDetailWithGiftsActivity)
                setIsOpenSearch(true)
            }
        } else {
            binding.libMarketActivityGiftsDetailImageContainer.visibility = View.VISIBLE
            binding.libMarketActivityProductDetailWithGiftsBannerContainer.visibility = View.GONE
            binding.libMarketActivityGiftsDetailImage.apply {
                setCoverBackground(productDetailEntity.appImgUrl)

                setImageUrl(
                    url = productDetailEntity.appImgUrl,
                    spuType = productDetailEntity.spuType,
                    localDrawableRes = null,
                    isChildrenHall = true
                )

                setScaleType(ImageView.ScaleType.CENTER_CROP)
            }
        }

        binding.libMarketActivityProductDetailWithGiftsTitle.text = productDetailEntity.appShowName
        val contentBrief = productDetailEntity.contentBrief

        if (productDetailEntity.spuType == 1 || productDetailEntity.spuType == 4) {
            //图书或少儿展示出版社和作者（包含编者译者）
            val authorName = productDetailEntity.authorAdapter.appendAuthorName()
            val pressName = productDetailEntity.pressName.ifEmpty {
                productDetailEntity.pressInfo.pressName
            }
            binding.libMarketActivityProductDetailWithGiftsDescription.apply {
                text = buildSpannedString {
                    append(authorName)
                    if (authorName.isNotEmpty() && pressName.isNotEmpty()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            append(
                                " ",
                                ImageSpan(
                                    context,
                                    com.sisyphe.framework.R.drawable.lib_framework_ic_divide_gray_top_empty,
                                    DynamicDrawableSpan.ALIGN_CENTER
                                ),
                                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        } else {
                            append(
                                " ",
                                ImageSpan(
                                    context,
                                    com.sisyphe.framework.R.drawable.lib_framework_ic_divide_gray_bottom_empty,
                                    DynamicDrawableSpan.ALIGN_BOTTOM
                                ),
                                Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                            )
                        }
                    }
                    append(pressName)
                }
                visibility = if (authorName.isEmpty() && pressName.isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        } else if (!contentBrief.isNullOrEmpty()) {
            binding.libMarketActivityProductDetailWithGiftsDescription.visibility = View.VISIBLE
            binding.libMarketActivityProductDetailWithGiftsDescription.text = contentBrief
        } else {
            binding.libMarketActivityProductDetailWithGiftsDescription.visibility = View.GONE
        }

        val url = if (skuCode.isNullOrEmpty()) {
            val theSelectedSkuEntity = productDetailEntity.goodsAggList.ifEmpty { productDetailEntity.skus }
                .firstOrNull()
            theSelectedSkuEntity?.detailUrl ?: productDetailEntity.detailUrl
        } else {
            productDetailEntity.skuLongImgUrl
        }
        if (url.isNotEmpty()) {
            binding.libMarketActivityProductDetailWithGiftsWebView.loadUrl(url.urlDecode())
        }
        // 如果加载web一段时间之后骨架屏还没有隐藏则直接隐藏
        lifecycleScope.launch(Dispatchers.IO) {
            delay(3000)
            withContext(Dispatchers.Main) {
                skeleton2?.hide()
                skeleton2 = null
                binding.libMarketActivityProductDetailWithGiftsSkeleton.visibility = View.GONE
                binding.libMarketActivityProductDetailWithGiftsSkeletonTwo.visibility = View.GONE
            }
        }
        onFailed()
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            toast("网络不可用，请稍后再试")
        } else {
            loadData()
        }
        onFailed()
    }

    /**
     * 通过判断是否有数据来显示界面布局
     */
    private fun isHasDataView(isHas: Boolean) {
        if (isHas) {
            statusBarLightModeFullScreen()
            setStatusBarColor(android.R.color.transparent)
            binding.libMarketActivityProductDetailWithGiftsBanner.setBackgroundColor(Color.TRANSPARENT)
            binding.libMarketActivityProductDetailWithGiftsActionBar.setBackgroundColor(Color.TRANSPARENT)
            binding.libMarketActivityProductDetailWithGiftsActionBar.visibility = View.VISIBLE
            binding.libMarketActivityProductDetailWithGiftsActionBarHover.alpha = 0f
            binding.clMainLayout.isEnabled = true
        } else {
            statusBarLightModeFullScreen()
            setStatusBarColor(android.R.color.white)
            binding.libMarketActivityProductDetailWithGiftsBanner.setBackgroundColor(Color.WHITE)
            binding.libMarketActivityProductDetailWithGiftsActionBar.setBackgroundColor(Color.WHITE)
            binding.clMainLayout.isEnabled = false
        }
    }

    private fun setCoverBackground(coverImageUrl: String) {
        coverImageUrl.getThemeColorTemplate {
            GlobalScope.launch(Dispatchers.Main) {
                when (it) {
                    PaletteEnum.RED -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_red)
                    }

                    PaletteEnum.YELLOW -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_yellow)
                    }

                    PaletteEnum.BLUE -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_blue)
                    }

                    PaletteEnum.GREEN -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_green)
                    }

                    PaletteEnum.PURPLE -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_purple)
                    }

                    else -> {
                        binding.libMarketActivityGiftsDetailImageContainer.setBackgroundResource(R.drawable.lib_framework_product_gray)
                    }
                }
            }
        }
    }

    private fun initFailed() {
        binding.libMarketActivityProductDetailWithBookFaile.setFailedDataTips("当前商品不存在")
        binding.libMarketActivityProductDetailWithBookFaile.setRefreshShow(true)
        binding.libMarketActivityProductDetailWithBookFaile.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    private fun onFailed(failType: Int = FailedView.FAILED_NORMAL) {
        if (null == productDetailEntity) {
            if (this.networkAvailable()) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding.libMarketActivityProductDetailWithBookFaile.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_DELETE -> {
                        binding.libMarketActivityProductDetailWithBookFaile.setFailedType(FailedView.V2_DELETE)
                    }
                }
            } else {
                //没有网络
                binding.libMarketActivityProductDetailWithBookFaile.setFailedType(FailedView.V2_NET_FAIL)
            }
            isHasDataView(false)
        } else {
            binding.libMarketActivityProductDetailWithBookFaile.setFailedType(FailedView.FAILED_NORMAL)
            isHasDataView(true)
        }
    }
}