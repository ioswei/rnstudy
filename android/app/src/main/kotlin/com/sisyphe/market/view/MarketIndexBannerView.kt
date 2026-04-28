package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.viewpager.widget.ViewPager
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemBannerBgBinding
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemBannerBinding
import com.sisyphe.market.event.MarketThemeColorEvent
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import kotlin.math.absoluteValue

/**
 * 商城首页-Banner控件
 */
@AndroidEntryPoint
class MarketIndexBannerView(context: Context) : ConstraintLayout(context), ViewModelAccessor by ViewModelInjector(context) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    var mBannerBeans = mutableListOf<BannerInfo>()

    var binding: LibMarketIndexAdapterItemBannerBinding? = null
    var includeBinding: LibMarketIndexAdapterItemBannerBgBinding? = null

    //记录Banner上一次移动的偏移量，用于感知当前banner滑动的方向
    private var previousPositionOffset = 0.0f

    //banner滑动方向，右侧向左<-
    private val BANNER_SCROLL_TO_LEFT = -1

    //banner滑动方向，左侧向右->
    private val BANNER_SCROLL_TO_RIGHT = 1

    //banner滑动方向，迅速重置
    private val BANNER_SCROLL_FAST_REST = 0

    //banner滑动方向，已回正，但存在偏移需要校正
    private val BANNER_SCROLL_NORMAL_CHECK = 2

    //banner滑动方向，无效动作
    private val BANNER_SCROLL_INVALID = -2

    //banner滑动方向，快速滑动触屏动作
    private val BANNER_SCROLL_DOWN = 3

    //banner状态滚动监听，0：回位，1：滚动，当前手指触摸，2：手指抬起，滚动停止
    private val BANNER_SCROLL_STATE = 1

    private var pageScrollStateChanged = 0

    init {
        binding =
            LibMarketIndexAdapterItemBannerBinding.inflate(LayoutInflater.from(context), this, true)
        includeBinding = binding?.root?.let { LibMarketIndexAdapterItemBannerBgBinding.bind(it) }
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        val bannerView = binding?.libMarketIndexAdapterItemBanner
        //设置banner页面切换动画
        bannerView?.setPageTransformer(Transformer.Default)
        bannerView?.setOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                val scrollOrientation = dealBannerScrollOrientation(
                    positionOffset = positionOffset,
                    positionOffsetPixels = positionOffsetPixels
                )
                dealBannerSwitchLogic(
                    position = position,
                    positionOffsetPixels = positionOffsetPixels,
                    scrollOrientation = scrollOrientation
                )
                dealSwitchUIAnima(
                    position = position,
                    positionOffset = positionOffset,
                    scrollOrientation = scrollOrientation
                )

                if (mBannerBeans.size <= position) {
                    return
                }
            }

            override fun onPageSelected(position: Int) {
                if (mBannerBeans.size <= position) {
                    return
                }
                updateBannerIncludeView(position)
//                if (position != 0) {
                val bannerType = mBannerBeans[position].type
                val themeColor = mBannerBeans[position].topWordIconStyle
                EventBus.getDefault().post(bannerType?.let { MarketThemeColorEvent(it, themeColor) })
//                }
                /*
                 *1.7.1 UI调整，不再区分展台，一直展示
                if(bannerType==1){
                    //通屏式
                    binding?.libMarketIndexAdapterItemBanner?.setPointsIsVisible(false)
                }else{
                    //展台式
                    binding?.libMarketIndexAdapterItemBanner?.setPointsIsVisible(true)
                }
                 */
            }

            override fun onPageScrollStateChanged(state: Int) {
                pageScrollStateChanged = state
            }
        })
        bannerView?.viewPager?.currentItem = 0

        binding?.libMarketIndexAdapterItemBannerItemArrowLeft?.setRepeatClickListener {
            if (bannerView?.bannerCurrentItem == null) {
                return@setRepeatClickListener
            }
            val position = bannerView.bannerCurrentItem - 1
            try {
                if (position < 0) {
                    bannerView.setBannerCurrentItem(mBannerBeans.size - 1, false)
                } else {
                    bannerView.setBannerCurrentItem(position, true)
                }
            } catch (e: Exception) {
                //由于xbanner分母未判空，无法修改这里进行崩溃拦截
                e.printStackTrace()
            }
        }
        binding?.libMarketIndexAdapterItemBannerItemArrowRight?.setRepeatClickListener {
            if (bannerView?.bannerCurrentItem == null) {
                return@setRepeatClickListener
            }
            val position = bannerView.bannerCurrentItem + 1
            if (position < mBannerBeans.size) {
                bannerView.setBannerCurrentItem(position, true)
            } else {
                bannerView.setBannerCurrentItem(0, false)
            }

        }
    }


    /**
     * 处理UI切换特效
     */
    private fun dealSwitchUIAnima(
        position: Int,
        positionOffset: Float,
        scrollOrientation: Int
    ) {
        if (mBannerBeans[position].isSkin == true) {
            return
        }
        val bannerBgImageView =
            includeBinding?.libMarketIndexAdapterItemBannerBgCoverImageView

        if (positionOffset in 0f..0.5f) {
            val alphaVal = 1.0f - positionOffset * 2.0f
            trojan.debug("positionOffset<0.5f alphaVal:$alphaVal")
            if (alphaVal > 0.3f) {
                bannerBgImageView?.alpha = alphaVal
            }
        } else if (positionOffset > 0.5f && positionOffset <= 1.0f) {
            val alphaVal = (0.5f - positionOffset).absoluteValue * 2.0f
            trojan.debug("positionOffset > 0.5f alphaVal:$alphaVal")
            if (alphaVal > 0.3f) {
                bannerBgImageView?.alpha = alphaVal
            }
        }
        if (scrollOrientation == BANNER_SCROLL_TO_LEFT) {
            includeBinding?.libMarketIndexAdapterItemBannerBgTitleLayout1?.alpha = positionOffset
        } else if (scrollOrientation == BANNER_SCROLL_TO_RIGHT) {
            includeBinding?.libMarketIndexAdapterItemBannerBgTitleLayout1?.alpha = 1 - positionOffset
        }


        //更新数据
        if (positionOffset > 0.45 && positionOffset < 0.55f) {
            //根据滑动方向处理逻辑
            if (scrollOrientation == BANNER_SCROLL_TO_LEFT) {
                //右侧向左滑动
                val updatePosition = if (position < mBannerBeans.size - 1) {
                    position + 1
                } else {
                    0
                }
                updateBannerIncludeView(updatePosition)
            } else if (scrollOrientation == BANNER_SCROLL_TO_RIGHT) {
                updateBannerIncludeView(position)
            }
        }

    }

    /**
     * 更新设置背景展台数据
     */
    private fun updateBannerIncludeView(position: Int) {
        val bannerInfo = mBannerBeans[position]
        val title = bannerInfo.title
        val desc = bannerInfo.subtitle
        val type = bannerInfo.type
        val bannerBgUrl = bannerInfo.colorImg
        val isSkin = bannerInfo.isSkin
        val skinUrl = bannerInfo.skinUrl

        val bannerBgShowCaseView = includeBinding?.libMarketIndexAdapterItemBannerBgLayout
        val bannerBgBgImageView =
            includeBinding?.libMarketIndexAdapterItemBannerBgCoverImageView
        val bannerBgTitleTextView = includeBinding?.libMarketIndexAdapterItemBannerBgTitle
        val bannerBgDescTextView = includeBinding?.libMarketIndexAdapterItemBannerBgDesc

        //加载文字背景布局
        bannerBgTitleTextView?.text = title
        bannerBgDescTextView?.text = desc

        val imageUrl = if (isSkin == true) {
            skinUrl
        } else if (type == 0) {
            bannerBgUrl
        } else {
            null
        }
        if (imageUrl != null) {
            bannerBgShowCaseView?.visibility = View.VISIBLE

            bannerBgBgImageView?.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                errorResource = R.drawable.lib_framework_banner_pld_rectangle,
            )
        }
    }

    /**
     * 处理banner滑动方向
     */
    private fun dealBannerScrollOrientation(
        positionOffset: Float,
        positionOffsetPixels: Int
    ): Int {
        //判断滑动方向
        val filterVal = if (previousPositionOffset > 0f && positionOffset == 0f) {
            //断层式滑动，从正常滑动值突然边位0
            0f
        } else {
            (previousPositionOffset - positionOffset).absoluteValue
        }
        val scrollOrientation =
            if (filterVal == 0f) {
                BANNER_SCROLL_NORMAL_CHECK
            } else if (filterVal > 0.5f) {
                //手落下滑动(上次滑动值与当前值超过0.5f，判断为快速滑动手势切换-即手指接触时)
                BANNER_SCROLL_DOWN
            } else if ((previousPositionOffset > positionOffset) && positionOffset != 0f) {//(previousPositionOffset == 0f && positionOffset > 0.9f)||
                //左侧向右->
                BANNER_SCROLL_TO_RIGHT
            } else if (previousPositionOffset < positionOffset) {
                //右侧向左<-
                BANNER_SCROLL_TO_LEFT
            } else if (positionOffset == 0f && previousPositionOffset == 0f && positionOffsetPixels == 0) {
                BANNER_SCROLL_FAST_REST
            } else {
                //忽略
                BANNER_SCROLL_INVALID
            }

        trojan.debug(
            "scrollOrientation:$scrollOrientation " +
                    "positionOffset:$positionOffset " +
                    "previousPositionOffset:$previousPositionOffset " +
                    "positionOffsetPixels:$positionOffsetPixels"
        )
        //记录上次滑动值，赋值
        previousPositionOffset = positionOffset
        return scrollOrientation
    }

    /**
     * 处理banner切换逻辑
     */
    @Suppress("UnusedEquals")
    private fun dealBannerSwitchLogic(
        position: Int,
        positionOffsetPixels: Int,
        scrollOrientation: Int
    ) {
        //根据滑动方向处理逻辑
        if (scrollOrientation == BANNER_SCROLL_TO_LEFT) {
            //右侧向左滑动
            val rightPosition = if (position < mBannerBeans.size - 1) {
                position + 1
            } else {
                0
            }
            val rightBannerType = mBannerBeans[rightPosition].type
            val currentBannerType = mBannerBeans[position].type
            if (rightBannerType == 1) {
                includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX =
                    -positionOffsetPixels.toFloat()
                includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.tag = "-1"
                trojan.debug("------->右侧向左滑动 平移值:${-positionOffsetPixels.toFloat()} 当前位置：左侧")
            } else if (currentBannerType == 1 && rightBannerType == 0) {
                if (includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.tag == "-1") {
                    includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX =
                        screenWidth.toFloat()
                    includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.tag = "1"

                    trojan.debug("------->右侧向左滑动 平移值:${screenWidth.toFloat()} 当前位置：右侧")
                } else {
                    includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX =
                        screenWidth.toFloat() - positionOffsetPixels.toFloat()
                    includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.tag == "0"

                    trojan.debug("------->右侧向左滑动 平移值:${screenWidth.toFloat() - positionOffsetPixels.toFloat()} 当前位置：正位")
                }
            }
            trojan.debug("------->右侧向左滑动 rightPosition:${rightPosition} lastBannerType:$rightBannerType currentBannerType:$currentBannerType")
        } else if (scrollOrientation == BANNER_SCROLL_TO_RIGHT) {
            //左侧向右滑动
            val leftPosition = if (position == 0) {
                mBannerBeans.size - 1
            } else {
                position - 1
            }
            val rightPosition = if (position < mBannerBeans.size - 1) {
                position + 1
            } else {
                0
            }
            val leftBannerType = mBannerBeans[leftPosition].type//划出item
            val rightBannerType = mBannerBeans[rightPosition].type//右侧已经隐藏
            val currentBannerType = mBannerBeans[position].type//当前正中显示
            if (rightBannerType == 1) {
                includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX = -positionOffsetPixels.toFloat()

                trojan.debug("------->左侧向右滑动 平移值:${-positionOffsetPixels.toFloat()} ")
            } else if (rightBannerType == 0 && currentBannerType == 1) {
                //左侧焦点图向右出现，正中显示为正常banner
                includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX =
                    screenWidth - positionOffsetPixels.toFloat()

                trojan.debug("------->左侧向右滑动 平移值:${screenWidth.toFloat() - positionOffsetPixels.toFloat()}")
            }

            trojan.debug("<-----左侧向右滑动 currentBannerType:$currentBannerType leftBannerType:$leftBannerType rightBannerType:${rightBannerType} rightBannerType:$rightBannerType")
        } else if (scrollOrientation == BANNER_SCROLL_DOWN) {
            //校正平移坐标
            val verificationThresholdVal = (includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.x ?: 0f).absoluteValue
            //校正值（±160）
            trojan.debug("校正值（verificationThresholdVal）:$verificationThresholdVal")
            if (verificationThresholdVal < 160f && verificationThresholdVal > 0) {
                includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX = 0f
            }
        } else if (scrollOrientation == BANNER_SCROLL_FAST_REST) {
            includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX = 0f
        } else if (scrollOrientation == BANNER_SCROLL_NORMAL_CHECK && pageScrollStateChanged != BANNER_SCROLL_STATE) {
            // 此处会导致正常banner与焦点图切换闪烁
            includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.translationX = 0f
        }

        val leftVal = includeBinding?.libMarketIndexAdapterItemBannerBgLayout?.x
        trojan.debug("滑动值leftVal:$leftVal")
    }

    fun updateBanner(dataBean: MarketHomeConvertEntity) {
        //将数据全局化
        val bannerEntitys = dataBean.banners ?: mutableListOf()
        mBannerBeans = convertInternalData(bannerEntitys)
        val bannerView = binding?.libMarketIndexAdapterItemBanner
        //加载banner图片
        bannerView?.let { loadBannerData2View(bannerView = bannerView, mBannerBeans) }
    }

    private fun loadBannerData2View(bannerView: XBanner, bannerInfos: List<BannerInfo>) {
        bannerView.setBannerData(R.layout.lib_market_index_adapter_item_banner_item, bannerInfos)
        //加载广告图片
        bannerView.loadImage { _, _, view, position ->
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val bannerInfo = bannerInfos[position]
            val title = bannerInfo.title
            val desc = bannerInfo.subtitle
            val type = bannerInfo.type
            val imageUrl = bannerInfo.xBannerUrl
            val backgroundUrl = bannerInfo.colorImg

            val bannerShowCaseLayoutView =
                view.findViewById<View>(R.id.lib_market_index_adapter_item_banner_item_showcase_layout)
            val bannerShowCaseView =
                view.findViewById<View>(R.id.lib_market_index_adapter_item_banner_item_showcase)
            val bannerBgImageView =
                view.findViewById<ImageView>(R.id.lib_market_index_adapter_item_banner_item_bg_cover_image_view)
            val bannerCoverImageView =
                view.findViewById<ImageView>(R.id.lib_market_index_adapter_item_banner_item_showcase_cover_image_view)
            val bannerTitleTextView =
                view.findViewById<TextView>(R.id.lib_market_index_adapter_item_banner_item_title)
            val bannerDescTextView =
                view.findViewById<TextView>(R.id.lib_market_index_adapter_item_banner_item_desc)
            val bannerClickView =
                view.findViewById<View>(R.id.lib_market_index_adapter_item_banner_item_cover_item_click)

            //控制文字加载
            //加载文字item布局
            bannerTitleTextView?.text = title
            bannerDescTextView?.text = desc

            //加载文字 + 展台与焦点图控制
            if (type == 0) {
                bannerShowCaseLayoutView.visibility = View.VISIBLE
                bannerShowCaseView.visibility = View.INVISIBLE
                bannerBgImageView.visibility = View.INVISIBLE

                bannerCoverImageView.loadSrcImage(
                    url = imageUrl,
                    placeResource = R.drawable.lib_market_index_banner_book_pld,
                    errorResource = R.drawable.lib_market_index_banner_book_pld,
                    radius = 4
                )

                bannerBgImageView.loadSrcImage(
                    url = backgroundUrl ?: "",
                    placeResource = R.drawable.lib_market_index_item_banner_gradient_bg,
                    errorResource = R.drawable.lib_market_index_item_banner_gradient_bg,
                )
            } else {
                //隐藏展台（1、隐藏BG展台布局；2、隐藏item展台布局，3、显示item背景）
                bannerShowCaseLayoutView.visibility = View.GONE
                bannerBgImageView.visibility = View.VISIBLE

                bannerBgImageView.loadSrcImage(
                    url = imageUrl,
                    placeResource = R.drawable.lib_market_index_banner_pld,
                    errorResource = R.drawable.lib_market_index_banner_pld,
                )
            }

            //右侧向左滑动
            val lastPosition = if (position < bannerInfos.size - 1) {
                position + 1
            } else {
                0
            }
            val lastBannerType = mBannerBeans[lastPosition].type
            view.tag = lastBannerType
            jumpPage(bannerClickView, bannerInfo, position)
        }

    }

    //跳转对应页面
    private fun jumpPage(itemView: View, bannerInfo: BannerInfo, position: Int) {
        itemView.setRepeatClickListener {
            // 精选Banner，banner里面包含：常规banner、活动、重磅等，对应各自的跳转（不仅限于URL跳转），点击进入对应的页面- 0 ：链接、1： 页面
            //跳转类型 1应用内商品详情 2应用内书单详情 3应用内商品组 4应用内分类 5外部链接 6角落好书 7精品畅销 8主题标签页 9作者页 10营销工具（跳转位置拼接）
            jumpNewAction(
                linkType = bannerInfo.linkType,
                skipValue = bannerInfo.skipValue,
                subSkipValue = bannerInfo.subSkipValue,
                subSkipType = bannerInfo.subSkipType,
                skipName = bannerInfo.skipName,
                sourceName = "商城页"
            )
        }
    }

    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(dataBeans: MutableList<MarketHomeCommonEntity>): MutableList<BannerInfo> {
        val bannerInfos = ArrayList<BannerInfo>()
        dataBeans.forEach { dataBean ->
            bannerInfos.add(
                BannerInfo(
                    colorImg = dataBean?.colorImg,
                    focusImg = dataBean?.focusImg,
                    skipName = dataBean?.skipName,
                    skipType = dataBean?.skipType,
                    linkType = dataBean?.linkType ?: "",
                    skipValue = dataBean?.skipValue,
                    subSkipType = dataBean?.subSkipType,
                    subSkipValue = dataBean?.subSkipValue,
                    subtitle = dataBean?.subtitle,
                    title = dataBean?.title,
                    type = dataBean?.type,
                    topWordIconStyle = dataBean?.topWordIconStyle ?: 0,
                    skinUrl = dataBean?.skinUrl,
                    isSkin = dataBean?.isSkin
                )
            )
        }
        return bannerInfos
    }

    data class BannerInfo(
        /**
         * 背景颜色图片
         */
        val colorImg: String? = "",
        /**
         * 焦点图
         */
        val focusImg: String? = "",
        /**
         * 跳转页面名称
         */
        val skipName: String? = "",
        /**
         * 跳转类型 1应用内商品详情 2应用内书单详情 3应用内商品组 4应用内分类 5外部链接 6角落好书 7精品畅销
         */
        val skipType: Int? = 0,
        /**
         * 175新增跳转类型
         */
        val linkType: String = "",
        /**
         * 跳转值 skip_type=5时为url，其他为id
         */
        val skipValue: String? = "",
        /**
         * 跳转子类型（如类型1 是文创，还是商品）
         */
        val subSkipType: String? = "",
        /**
         * 跳转值子参数 如主题标签页的分类编码
         */
        val subSkipValue: String? = "",
        /**
         * 副标题
         */
        val subtitle: String? = "",
        /**
         * 标题
         */
        val title: String? = "",
        /**
         * 类型(0展台式 1通屏式)
         */
        val type: Int? = 0,
        /**
         * 顶部文字图标样式：0黑色，1白色
         */
        val topWordIconStyle: Int = 0,
        /**
         * 皮肤url
         */
        var skinUrl: String? = "",
        /**
         * 当前是否使用皮肤
         */
        var isSkin: Boolean? = false
    ) :
        SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return focusImg ?: ""
        }
    }
}