package com.sisyphe.market.activity

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.children
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.CulturalMuseumImportantProdcutListRequest
import com.sisyphe.gaea.pojo.request.CulturalMuseumImportantProdcutPvRequest
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.activity.adapter.CulturalMuseumImportantProductAdapter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumImportantBinding
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.stx.xhb.androidx.XBanner
import dagger.hilt.android.AndroidEntryPoint
import xyz.doikki.videoplayer.player.VideoView

/**
 * 文创重点推荐列表
 */
@Route(path = Router.ActivityScope.culturalMuseumImportantActivity, name = "文创重点推荐列表")
@AndroidEntryPoint
class CulturalMuseumImportantActivity : AppCompatActivity() {
    lateinit var binding: LibMarketActivityCulturalMuseumImportantBinding

    private val marketViewModel: MarketViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var mAdapter: CulturalMuseumImportantProductAdapter? = null

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    //分页页码下标
    private var pageNum = 1

    //当前请求跳转商品详情的实体,用于刷新列表
    private var jumpDetailGoodsEntity: GoodsEntity? = null

    private var _firstItemPosition = -1
    private var _lastItemPosition: Int = 0
    private var fistView: View? = null
    private var lastView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityCulturalMuseumImportantBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        binding.libMarketActivityCulturalMuseumImportantTitleBarBack.setRepeatClickListener { finish() }

        initRecyclerView()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)

        requestProductList()
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityCulturalMuseumImportantTitleCart.refreshData()
        if (jumpDetailGoodsEntity != null) {
            //需要请求PV
            marketViewModel.doCulturalMuseumImportantProductPv(
                CulturalMuseumImportantProdcutPvRequest(jumpDetailGoodsEntity?.spuCode ?: "")
            ).observe(this) {
                jumpDetailGoodsEntity = null

                it.response?.data?.let { pvBean -> mAdapter?.updatePv(pvBean) }
            }
        }
    }

    private fun initRecyclerView() {
        mAdapter =
            CulturalMuseumImportantProductAdapter(context = this, block = { _, item, buy ->
                //buy:0非购买(进入商品详情)，1加入购物车，2立即购买
                when (buy) {
                    0 -> {
                        jumpDetailGoodsEntity = item
                        jumpGoodsDetails(
                            spuCode = item.spuCode,
                            isGift = 1 == item.openSearch
                        )
                    }

                    1 -> {
                        LoginJumpUtils.isLoginJump(this) {
//                            skuBottomSheetGlue.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = item.spuCode,
//                                sourceName = "重点推荐",
//                                fm = supportFragmentManager
//                            ) {
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        toast("已加入购物车")
//                                        binding.libMarketActivityCulturalMuseumImportantTitleCart.refreshData()
//                                    } else {
//                                        toast("加入购物车失败")
//                                    }
//                                }
//                            }
                            GaugeSelectorDialog().open(
                                supportFragmentManager,
                                spuCode = item.spuCode,
                                usageChannel = "CART",
                                onAddShoppingCartListener = object :
                                    OnAddShoppingCartListenerCallback {
                                    override fun onAddShoppingCartListener(
                                        isSuccess: Boolean,
                                        count: Int
                                    ) {
                                        if (isSuccess) {
                                            toast("已加入购物车")
                                            binding.libMarketActivityCulturalMuseumImportantTitleCart.refreshData()
                                        } else {
                                            toast("加入购物车失败")
                                        }
                                    }
                                }
                            )


                        }
                    }

                    2 -> {
                        LoginJumpUtils.isLoginJump(this) {
//                            skuBottomSheetGlue.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
//                                spuCode = item.spuCode,
//                                sourceName = "重点推荐",
//                                fm = supportFragmentManager
//                            ) {
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        toast("已加入购物车")
//                                        binding.libMarketActivityCulturalMuseumImportantTitleCart.refreshData()
//                                    } else {
//                                        toast("加入购物车失败")
//                                    }
//                                }
//                            }

                            GaugeSelectorDialog().open(
                                supportFragmentManager,
                                spuCode = item.spuCode,
                                usageChannel = "BUY_NOW",
                            )
                        }
                    }
                }
            })
        binding.libMarketActivityCulturalMuseumImportantRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CulturalMuseumImportantActivity)
            adapter = mAdapter
            addOnChildAttachStateChangeListener(object :
                RecyclerView.OnChildAttachStateChangeListener {
                override fun onChildViewAttachedToWindow(view: View) {
                    // item依附到recyclerview中时
                }

                override fun onChildViewDetachedFromWindow(view: View) {
                    // item从recyclerview中分离时
                    val banner =
                        view.findViewById<XBanner>(R.id.lib_market_activity_cultural_museum_model_important_banner_item_banner)
                    if (banner?.getChildAt(banner.bannerCurrentItem) != null) {
                        val itemView = banner.getChildAt(banner.bannerCurrentItem) as View
                        itemView.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                            ?.release()
                    }
                }
            })
            addOnScrollListener(AutoPlayScrollListener())
        }
        with(binding.libMarketActivityCulturalMuseumImportantRefreshView) {
            setOnRefreshListener {
                pageNum = 1
                requestProductList()
            }
            setOnLoadMoreListener {
                requestProductList()
            }
        }
        dealVideoPlayLogic()
    }

    private fun dealVideoPlayLogic() {
        binding.libMarketActivityCulturalMuseumImportantRecyclerView.addOnScrollListener(object :
            OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager
                //判断是当前layoutManager是否为LinearLayoutManager
                // 只有LinearLayoutManager才有查找第一个和最后一个可见view位置的方法
                if (layoutManager is LinearLayoutManager) {
                    val linearManager = layoutManager
                    //获取最后一个可见view的位置
                    val lastItemPosition = linearManager.findLastVisibleItemPosition()
                    //获取第一个可见view的位置
                    val firstItemPosition = linearManager.findFirstVisibleItemPosition()
                    //获取可见view的总数
                    val visibleItemCount = linearManager.childCount
                    if (_firstItemPosition < firstItemPosition) {
                        _firstItemPosition = firstItemPosition
                        _lastItemPosition = lastItemPosition
                        fistView = recyclerView.getChildAt(0)
                        lastView = recyclerView.getChildAt(visibleItemCount - 1)
                    } else if (_lastItemPosition > lastItemPosition) {
                        _firstItemPosition = firstItemPosition
                        _lastItemPosition = lastItemPosition
                        fistView = recyclerView.getChildAt(0)
                        lastView = recyclerView.getChildAt(visibleItemCount - 1)
                    }
                }
            }
        })
    }

    /**
     * 重点推荐商品列表
     */
    private fun requestProductList() {
        marketViewModel.doCulturalMuseumImportantProductList(
            CulturalMuseumImportantProdcutListRequest(
                pageNum = pageNum,
            )
        )
            .observe(this) { response ->
                binding.libMarketActivityCulturalMuseumImportantRefreshView.finishRefresh()
                binding.libMarketActivityCulturalMuseumImportantRefreshView.finishLoadMore()
                response?.response?.let {
                    val records = it.data.records
                    if (1 == pageNum) {
                        mAdapter?.insert(records)
                    } else {
                        mAdapter?.append(records)
                    }

                    if (it.data.hasNextPage) {
                        pageNum++
                        binding.libMarketActivityCulturalMuseumImportantRefreshView.setEnableLoadMore(
                            true
                        )
                    } else {
                        pageNum = 1
                        binding.libMarketActivityCulturalMuseumImportantRefreshView.setEnableLoadMore(
                            false
                        )
                    }
                }
            }
    }

    override fun onDestroy() {
        binding.libMarketActivityCulturalMuseumImportantRecyclerView.children.forEach {
            val banner =
                it.findViewById<XBanner>(R.id.lib_market_activity_cultural_museum_model_important_banner_item_banner)
            if (banner?.getChildAt(banner.bannerCurrentItem) != null) {
                val itemView = banner.getChildAt(banner.bannerCurrentItem) as View
                itemView.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                    ?.release()
            }
        }
        super.onDestroy()
    }

    /**
     * 监听recycleView滑动状态，
     * 自动播放可见区域内的第一个视频
     */
    open class AutoPlayScrollListener : OnScrollListener() {
        private var firstVisibleItem = 0
        private var lastVisibleItem = 0
        private var visibleCount = 0

        /**
         * 被处理的视频状态标签
         */
        private enum class VideoTagEnum {
            /**
             * 自动播放视频
             */
            TAG_AUTO_PLAY_VIDEO,

            /**
             * 暂停视频
             */
            TAG_PAUSE_VIDEO
        }

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            when (newState) {
                /* 停止滚动 */
                RecyclerView.SCROLL_STATE_IDLE -> autoPlayVideo(
                    recyclerView,
                    VideoTagEnum.TAG_AUTO_PLAY_VIDEO
                )
                /* 开始滚动, 滑行中 */
                RecyclerView.SCROLL_STATE_DRAGGING, RecyclerView.SCROLL_STATE_SETTLING -> {
//                    autoPlayVideo(recyclerView, VideoTagEnum.TAG_PAUSE_VIDEO);//滑动时暂停视频 需要可以加上
                }
            }
        }

        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            val layoutManager = recyclerView.layoutManager
            if (layoutManager is LinearLayoutManager) {
                firstVisibleItem = layoutManager.findFirstVisibleItemPosition()
                lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                visibleCount = lastVisibleItem - firstVisibleItem + 1
            }
            /**
             * 第一次打开使用
             */
            if (dx == 0 && dy == 0) {
                autoPlayVideo(recyclerView, VideoTagEnum.TAG_AUTO_PLAY_VIDEO)
            }
        }

        /**
         * 循环遍历可见区域的播放器
         * 然后通过 getLocalVisibleRect(rect)方法计算出哪个播放器完全显示出来
         * @param recyclerView
         * @param handleVideoTag 视频需要进行状态
         */
        private fun autoPlayVideo(recyclerView: RecyclerView?, handleVideoTag: VideoTagEnum) {
            for (i in 0 until visibleCount) {
                val banner = recyclerView?.getChildAt(i)
                    ?.findViewById<XBanner>(R.id.lib_market_activity_cultural_museum_model_important_banner_item_banner)
                if (banner?.getChildAt(banner.bannerCurrentItem) != null) {
                    val itemView = banner.getChildAt(banner.bannerCurrentItem) as View
                    val homeGSYVideoPlayer =
                        itemView.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                    if (homeGSYVideoPlayer != null && homeGSYVideoPlayer.visibility == View.VISIBLE) {
                        val rect = Rect()
                        homeGSYVideoPlayer.getLocalVisibleRect(rect)
                        if (rect.top == 0 && rect.bottom == homeGSYVideoPlayer.height) {
                            handleVideo(handleVideoTag, homeGSYVideoPlayer)
                            // 跳出循环，只处理可见区域内的第一个播放器
                            break
                        }
                    }
                }
            }
        }

        /**
         * 视频状态处理
         *
         * @param handleVideoTag     视频需要进行状态
         * @param homeGSYVideoPlayer JZVideoPlayer播放器
         */
        private fun handleVideo(handleVideoTag: VideoTagEnum, homeGSYVideoPlayer: PlayerView) {
            when (handleVideoTag) {
                VideoTagEnum.TAG_AUTO_PLAY_VIDEO -> {
                    if (homeGSYVideoPlayer.getCurrentPlayState() != VideoView.STATE_PLAYING) {
                        // 进行播放
                        homeGSYVideoPlayer.play()
                    }
                }

                VideoTagEnum.TAG_PAUSE_VIDEO -> {
                    if (homeGSYVideoPlayer.getCurrentPlayState() != VideoView.STATE_PAUSED) {
                        // 模拟点击,暂停视频
                        homeGSYVideoPlayer.pause()
                    }
                }
            }
        }
    }

}