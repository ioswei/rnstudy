package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.ViewPager
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage

import com.sisyphe.gaea.pojo.market.entity.MarketHomeBannerEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeBannerBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-Banner控件
 */
@AndroidEntryPoint
class MarketHomeBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    private var mBannerBeans = mutableListOf<BannerInfo>()

    private var binding = LibMarketHomeBannerBinding.inflate(LayoutInflater.from(context), this, true)

    //是否已经开始自动轮播
    private var isStartAutoPlay = true

    private var isFirstLoad = true


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()

        //getData()
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (isVisible) {
            if (isStartAutoPlay) {
                binding.libMarketHomeBanner.startAutoPlay()
            } else {
                binding.libMarketHomeBanner.stopAutoPlay()
            }
        } else {
            binding.libMarketHomeBanner.stopAutoPlay()
        }
    }

    private fun initView() {
        val bannerView = binding.libMarketHomeBanner
        //设置banner页面切换动画
        bannerView.setPageTransformer(Transformer.Default)
        bannerView.viewPager?.currentItem = 0
    }

    /**
     * 设置Block监听
     */
    fun setBlock(block: (MarketHomeBannerEntity, String) -> Unit) {
        binding.libMarketHomeBanner.setOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {
            }

            override fun onPageSelected(position: Int) {
                val count = mBannerBeans.size
                val startColor = if (isFirstLoad && count > 0) {
                    isFirstLoad = false
                    mBannerBeans[0].banner.colorImg
                } else if (position == 0 && count > 1) {
                    mBannerBeans[count - 1].banner.colorImg
                } else if (position < mBannerBeans.size) {
                    mBannerBeans[position - 1].banner.colorImg
                } else if (count > 0) {
                    mBannerBeans[0].banner.colorImg
                } else {
                    "#FFFFFF"
                }
                block.invoke(mBannerBeans[position].banner, startColor)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }

    /**
     * 设置是否自动播放
     */
    fun setAutoPlay(isPlay: Boolean) {
        if (isStartAutoPlay && isPlay) {
            return
        }
        isStartAutoPlay = isPlay
        if (isStartAutoPlay) {
            binding.libMarketHomeBanner.startAutoPlay()
        } else {
            binding.libMarketHomeBanner.stopAutoPlay()
        }
    }

    /**
     * 更新数据
     */
    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }

    private val trojan by lazy { Trojan.Companion.getFactory(MarketHomeBannerView::class.java) }

    /**
     * 请求banner数据
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketHomeBanner().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    trojan.debug("cache")
                    isFirstLoad = true
                    val bannerEntity = response.cacheResponse?.data
                    if (bannerEntity != null) {
                        this.visibility = VISIBLE
                        mBannerBeans.clear()
                        mBannerBeans = convertInternalData(bannerEntity)

                        binding.libMarketHomeBanner.apply {
                            bindingView(this, mBannerBeans)
                            if (mBannerBeans.size > 1) {
                                setAutoPlayAble(true)
                                setAllowUserScrollable(true)
                                startAutoPlay()
                            } else {
                                setAutoPlayAble(false)
                                setAllowUserScrollable(false)
                                stopAutoPlay()
                            }
                        }
                    } else {
                        this.visibility = GONE
                    }
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    trojan.debug("error")
                    block?.invoke()
                }
            }
        }
    }

    /**
     * 绑定数据到View
     */
    private fun bindingView(bannerView: XBanner, bannerList: List<BannerInfo>) {
        bannerView.setBannerData(R.layout.lib_market_home_banner_item, bannerList)
        //加载广告图片
        bannerView.loadImage { _, _, view, position ->
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val bannerInfo = bannerList[position]
            val imageUrl = bannerInfo.xBannerUrl

            val imageView =
                view.findViewById<ImageView>(R.id.lib_market_home_banner_item_image_view)

            imageView.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                errorResource = R.drawable.lib_framework_banner_pld_rectangle
            )


            jumpPage(imageView, bannerInfo, position)
        }

    }

    //跳转对应页面
    private fun jumpPage(itemView: View, bannerInfo: BannerInfo, position: Int) {

        itemView.setRepeatClickListener {
            // 精选Banner，banner里面包含：常规banner、活动、重磅等，对应各自的跳转（不仅限于URL跳转），点击进入对应的页面- 0 ：链接、1： 页面
            //跳转类型 1应用内商品详情 2应用内书单详情 3应用内商品组 4应用内分类 5外部链接 6角落好书 7精品畅销 8主题标签页 9作者页 10营销工具（跳转位置拼接）
            if ("FIXED_TYPE" == bannerInfo.banner.linkType) {
                trackLambda("OnlineStorePageBannerCardClick") {
                    buildJsonObject {
                        put("JumpType", bannerInfo.banner.skipValue)
                        put("JumpCode", bannerInfo.banner.skipValue)
                        put("JumpName", bannerInfo.banner.skipName)
                        put("DisplaySortNo", "${position + 1}")
                    }
                }
            } else {
                trackLambda("OnlineStorePageBannerCardClick") {
                    buildJsonObject {
                        put("JumpType", bannerInfo.banner.linkType)
                        put("JumpCode", bannerInfo.banner.skipValue)
                        put("JumpName", bannerInfo.banner.skipName)
                        put("DisplaySortNo", position + 1)
                    }
                }
            }
            // Banner页面跳转
            jumpNewAction(
                linkType = bannerInfo.banner.linkType,
                skipValue = bannerInfo.banner.skipValue,
                subSkipValue = bannerInfo.banner.subSkipValue,
                subSkipType = bannerInfo.banner.subSkipType,
                skipName = bannerInfo.banner.skipName,
                sourceName = "商城页"
            )
        }
    }


    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(dataBeans: MutableList<MarketHomeBannerEntity>): MutableList<BannerInfo> {
        val bannerList = ArrayList<BannerInfo>()
        dataBeans.forEach { dataBean ->
            bannerList.add(
                BannerInfo(banner = dataBean)
            )
        }
        return bannerList
    }

    data class BannerInfo(val banner: MarketHomeBannerEntity) :
        SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return banner.focusImg
        }
    }
}