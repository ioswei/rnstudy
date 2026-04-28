package com.sisyphe.market.activity

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.market.event.ChangeBannerSelectedEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityShowPicBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundDp
import com.sisyphe.toolkit.roundPx
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.showPic, name = "显示图片")
class ShowPicActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SHOW_PIC_LIST)
    @JvmField
    var data: Bundle? = null

    @Autowired(name = CommonConstant.BundleKey.MEDIA_INDEX)
    @JvmField
    var position: Int = 0

    @Autowired(name = CommonConstant.BundleKey.PIC_DISPLAY_MODE)
    @JvmField
    var picDisplayMode: Int = 0 // 0显示常规图片 1显示正方形图片

    @Autowired(name = CommonConstant.BundleKey.PIC_INDICATOR_SHOW)
    @JvmField
    var picIndicatorShow: Int = 0 // 0不展示 1展示

    /**
     * 是否图书
     */
    @Autowired(name = CommonConstant.BundleKey.IS_BOOK)
    @JvmField
    var isBook: Boolean = false

    /**
     * 是否为普通商品详情点击过来的
     */
    @Autowired(name = CommonConstant.BundleKey.IS_COMMOM_GOOD_DETAIL)
    @JvmField
    var isCommonDetail: Boolean = false

    /**
     * 从哪里来
     */
    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String = ""

    /**
     * 商品列表
     */
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_LIST)
    @JvmField
    var productList: ArrayList<GoodsEntity>? = arrayListOf()

    /**
     * 当前商品
     */
    var currentProduct: GoodsEntity? = null

    private val picList: MutableList<BannerMediaEntity> = mutableListOf()

    private lateinit var binding: LibMarketActivityShowPicBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityShowPicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.black)
        ARouter.getInstance().inject(this)

        binding.libMarketTvBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val mLayoutParams = binding.libMarketTvIndicator.layoutParams as LayoutParams
        if (isCommonDetail) {
            binding.libMarketTvIndicator.apply {
                layoutParams = mLayoutParams.apply {
                    startToStart = LayoutParams.PARENT_ID
                    endToEnd = LayoutParams.PARENT_ID
                    topToTop = R.id.lib_market_tv_back
                    bottomToBottom = R.id.lib_market_tv_back
                }
                background = null
            }

            val viewPagerLayoutPramas = binding.libMarketVpContent.layoutParams as LayoutParams
            binding.libMarketVpContent.apply {
                layoutParams = viewPagerLayoutPramas.apply {
                    topToBottom = R.id.lib_market_tv_back
                    startToStart = LayoutParams.PARENT_ID
                    endToEnd = LayoutParams.PARENT_ID
                    bottomToBottom = LayoutParams.PARENT_ID
                    topMargin = 16f.roundPx()
                }
            }
        } else {
            mLayoutParams.topMargin = (screenWidth - 60f.roundDp())
            binding.libMarketTvIndicator.apply {
                layoutParams = mLayoutParams
                setBackgroundResource(R.drawable.lib_market_ic_banner_indicator)
            }
        }

        if (comeFromInfo == Router.ActivityScope.bookExtractActivity) {
            binding.libMarketTvName.apply {
                visibility = if (true == productList?.isNotEmpty() && productList?.size == picList.size) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
                setRepeatClickListener {
                    jumpGoodsDetails(
                        spuCode = currentProduct?.spuCode ?: "",
                        isGift = 1 == currentProduct?.openSearch
                    )
                }
            }
        }

        initVpContentData()
    }

    /**
     * 初始化vp界面数据
     */
    private fun initVpContentData() {
        picList.addAll(data?.getSerializable("picList") as MutableList<BannerMediaEntity>)
        val isDetail = data?.getBoolean("isDetail") ?: false
        val appImgUrl = data?.getString("appImgUrl")

        val fragmentList: MutableList<Fragment> = mutableListOf()
        val picEntity = picList.firstOrNull { 2 == it.mediaType }
        picList.forEach {
            if (1 == it.mediaType) {
                fragmentList.add(
                    ARouter.getInstance()
                        .build(Router.FragmentScope.showPicVideoFragment)
                        .withSerializable(CommonConstant.BundleKey.MEDIA_URL, it)
                        .withString(
                            CommonConstant.BundleKey.KEY_FRAME,
                            if (isDetail) {
                                if (appImgUrl?.isNotEmpty() == true) {
                                    appImgUrl
                                } else {
                                    picEntity?.mediaUrl
                                }
                            } else {
                                picEntity?.mediaUrl
                            }
                        )
                        .withBoolean(CommonConstant.BundleKey.MEDID_ENABLE_CLICKE, false)
                        .navigation() as Fragment
                )
            } else if (2 == it.mediaType) {
                fragmentList.add(
                    ARouter.getInstance()
                        .build(Router.FragmentScope.showPicImageFragment)
                        .withBoolean(CommonConstant.BundleKey.IS_BOOK, isBook)
                        .withSerializable(CommonConstant.BundleKey.MEDIA_URL, it)
                        .withInt(CommonConstant.BundleKey.PIC_DISPLAY_MODE, picDisplayMode)
                        .navigation() as Fragment
                )
            }
        }
        setVpContentData(fragmentList)

        binding.libMarketVpContent.currentItem = position
    }

    /**
     * 设置vp界面数据
     */
    private fun setVpContentData(fragmentList: MutableList<Fragment>) {
        if (picList.size > 0) {
            setIndicatorShow(picList[0].mediaType)
        }
        with(binding.libMarketVpContent) {

            binding.libMarketTvIndicator.text = String.format("%d / %d", 1, fragmentList.size)
            adapter = com.sisyphe.market.activity.adapter.ProductDetailBannerAdapter(supportFragmentManager, fragmentList)
            addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrollStateChanged(state: Int) {
                }

                override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
                }

                override fun onPageSelected(position: Int) {
                    binding.libMarketTvIndicator.text = String.format("%d / %d", position + 1, fragmentList.size)
                    EventBus.getDefault().post(ChangeBannerSelectedEvent(position))
                    setIndicatorShow(picList[position].mediaType)

                    productList?.let {
                        if (it.isNotEmpty()) {
                            /* 处理动态书单列表大图 */
                            if (it.size < picList.size) {
                                if (position < (picList.size - it.size)) {
                                    binding.libMarketTvName.visibility = View.GONE
                                } else {
                                    currentProduct = it[position - (picList.size - it.size)]
                                    binding.libMarketTvName.apply {
                                        visibility = if (currentProduct?.spuCode.isNullOrEmpty()) View.GONE else View.VISIBLE
                                        text = currentProduct?.appShowName
                                    }
                                }
                            } else if (it.size == picList.size) {
                                currentProduct = it[position]
                                binding.libMarketTvName.apply {
                                    visibility = if (currentProduct?.spuCode.isNullOrEmpty()) View.GONE else View.VISIBLE
                                    text = currentProduct?.appShowName
                                }
                            }
                        }
                    }
                }
            })
            offscreenPageLimit = fragmentList.size

        }
    }

    /**
     * 设置角标指示器是否显示
     */
    private fun setIndicatorShow(mediaType: Int) {
        if (picIndicatorShow == 0) {
            binding.libMarketTvIndicator.visibility = View.GONE
        } else {
            // 如果是图片就显示角标，否则不显示
            if (mediaType == 2) {
                binding.libMarketTvIndicator.visibility = View.VISIBLE
            } else {
                binding.libMarketTvIndicator.visibility = View.GONE
            }
        }
    }

    override fun onBackPressed() {
        if (this.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) { // 横屏
            requestedOrientation = if (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        } else { // 竖屏
            super.onBackPressed()
        }
    }
}