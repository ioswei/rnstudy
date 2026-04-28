package com.sisyphe.read.activities

import android.animation.Animator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.webkit.JavascriptInterface
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.FocusViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sina.weibo.sdk.common.UiError
import com.sina.weibo.sdk.share.WbShareCallback
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.FinishAllCommentsActivityEvent
import com.sisyphe.framework.event.FinishIntoCommentActivityEvent
import com.sisyphe.framework.event.LoginUserSuccessEvent
import com.sisyphe.framework.event.ShareCountEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.image.cropBitmap
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.share.Type
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.FailedView.OnRefreshClickListener
import com.sisyphe.framework.view.ShareImageView
import com.sisyphe.framework.view.ShoppingCartImageView
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.read.ArticleDetailInfo
import com.sisyphe.gaea.entity.read.ArticleInfo
import com.sisyphe.gaea.event.FavoritesEvent
import com.sisyphe.gaea.event.FavoritesType
import com.sisyphe.gaea.pojo.read.enum.ArticleCardsType
import com.sisyphe.gaea.pojo.request.article.ArticleCollectionRequest
import com.sisyphe.gaea.pojo.request.article.ArticleThumbsRequest
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnSwitchPropertiesListener
import com.sisyphe.mobile.R
import com.sisyphe.read.adapter.FocusCardDetailBookAdapter
import com.sisyphe.mobile.databinding.LibReadActivityFocusCardDetailNewBinding
import com.sisyphe.read.event.AddShoppingCartSuccessEvent
import com.sisyphe.read.event.JumpSelectSkuEvent
import com.sisyphe.read.event.SelectSkuEvent
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.entity.poster.ArticlePosterShareEntity
import com.sisyphe.share.utils.ShareUtils
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.dp
import com.sisyphe.toolkit.numberTipsChange
import com.sisyphe.toolkit.onFilterShakeClick
import com.sisyphe.toolkit.roundDp
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.versionName
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.export.external.interfaces.IX5WebChromeClient
import com.tencent.smtt.sdk.WebSettings
import com.tencent.smtt.sdk.WebView
import com.totoro.Totoro
import com.totoro.config.doToggle
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.moment.impl.MomentImageShareEntityImpl
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.sina.impl.SinaImageShareEntityImpl
import com.totoro.tracker.wechat.impl.WechatImageShareEntityImpl
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import javax.inject.Inject
import kotlin.math.abs

/**
 * 文章详情（原书单详情）
 */
@Route(path = Router.ActivityScope.bookListDetail, name = "文章详情")
@AndroidEntryPoint
class ArticleDetailActivity : AppCompatActivity(), WbShareCallback {

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val readViewModel: ReadViewModel by viewModels()

    private val focusViewModel: FocusViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue

    @Autowired(name = CommonConstant.Args.ARTICLE_ID)
    @JvmField
    var bookListId: String? = null

    @Autowired(name = CommonConstant.Args.BOOK_TITLE)
    @JvmField
    var bookTitle: String? = null

    @Autowired(name = CommonConstant.Args.BOOK_SUB_TITLE)
    @JvmField
    var bookSubTitle: String? = null

    @Autowired(name = CommonConstant.Args.BOOK_IMAGE)
    @JvmField
    var bookImageUrl: String? = null

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var skuBottomSheetGlue: IProductDetailDialogGlue? = null

    @Autowired(name = CommonConstant.BundleKey.PRODUCT_SOURCE_FROM)
    @JvmField
    var sourceName: String? = null

    /**
     * 是否收藏
     */
    private var isCollection = false

    /**
     * 是否点赞
     */
    private var isThumbs = false

    /**
     * 收藏数
     */
    private var collectionNum = 0

    /**
     * 评论数
     */
    private var commentNum = 0

    /**
     * 点赞数
     */
    private var thumbsNum = 0

    /**
     * 是否已埋点"到底了"
     */
    private var isTracked = false

    /**
     * 一键购买商品ID列表
     */
    private val productIds = arrayListOf<String>()

    /**
     * 用于吸顶，请勿删除，是否吸顶（false：未吸顶，true：已吸顶）
     */
    private var isCollapsingTop = false

    /**
     * 文章(书单)详情信息
     */
    private var mArticleDetailInfo: ArticleDetailInfo? = null

    @Inject
    lateinit var booksAdapter: FocusCardDetailBookAdapter

    private var isShow: Boolean = false

    lateinit var binding: LibReadActivityFocusCardDetailNewBinding

    private var skeleton: ViewSkeletonScreen? = null

    private var isFirstRequestArticle = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibReadActivityFocusCardDetailNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        skeleton = SkeletonUtil.show(
            binding.libReadClContentSkeleton,
            R.layout.lib_skeleton_activity_article_detail
        )

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                darkScrim = Color.TRANSPARENT,
                lightScrim = Color.TRANSPARENT,
                detectDarkMode = { true })
        )

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        initWebView()
        initFloatRecyclerView()
        bindListener()
        findViewOrDealParams()

        initFailTwo()
        onFail()

        bookListId?.let { focusViewModel.pvUvStatistics(it, 2) }
        bookListId?.let { requestArticleDetailInfo(it) }
    }

    private fun findViewOrDealParams() {
        binding.libReadFocusCardSwitchStatusBar.layoutParams.height = statusBarHeight()

        // 测量toolbar高度
        val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        binding.toolbar.measure(w, h)
        // 状态栏高度+toolbar高度 =  title内容的topMargin值
        val mTitleParams = binding.titleLayout.layoutParams as ConstraintLayout.LayoutParams
        mTitleParams.topMargin = statusBarHeight() + binding.toolbar.measuredHeight
        mTitleParams.height = ConstraintLayout.LayoutParams.WRAP_CONTENT
        binding.titleLayout.layoutParams = mTitleParams
    }

    /**
     * 处理显示视频
     */
    private fun dealShowVideo(isVideo: Boolean, coverImageUrl: String, videoUrl: String) {
        if (!isVideo) {
            return
        }
        //这里处理视频播放
        binding.titleLayout.visibility = View.GONE
        binding.libReadActivityFocusCardDetailTopPlayer.visibility = View.VISIBLE
        val mediaEntity = PlayerView.MediaEntity(videoUrl, 1, coverImageUrl = coverImageUrl)
        binding.libReadActivityFocusCardDetailTopPlayer.setVideoView(
            entity = mediaEntity, isMute = true,
            customController = null, isAutoPlay = true
        )
        binding.libReadActivityFocusCardDetailTopPlayer.playStateBlock = {

        }
    }

    private fun monitorScrollChangedListener(isVideo: Boolean) {
        binding.appBar.addOnOffsetChangedListener { appBarLayout, verticalOffset ->
            val translationHeight = appBarLayout.totalScrollRange.toFloat() / 4f

            val scrollVal = -verticalOffset / translationHeight
            val offset = 1.0f - scrollVal

            binding.titleLayout.alpha = offset

            binding.toolbarTitle.alpha = 1 - offset

            if (appBarLayout.totalScrollRange == abs(verticalOffset) && !isCollapsingTop) {
                isCollapsingTop = true

                floatCollapsing()
                binding.libReadActivityFocusCardDetailTopPlayer.pause()
            } else if (appBarLayout.totalScrollRange > abs(verticalOffset) && isCollapsingTop) {
                isCollapsingTop = false
            }

            if (isVideo) {
                updateTitleStatusColor(offset)
            }
        }
    }

    /**
     * 处理状态栏和标题栏颜色（此处目前只有视频封面时需要）
     */
    private fun updateTitleStatusColor(offset: Float) {
        if (offset > 1 || offset < 0) {
            if (offset <= 0) {
                binding.toolbar.setBackgroundColor(Color.parseColor("#FFFFFFFF"))
                binding.libReadFocusCardSwitchStatusBar.setBackgroundColor(Color.parseColor("#FFFFFFFF"))
                statusBarLightModeFullScreen()

                binding.libReadActivityFocusCardDetailNavBack.setTextColor(Color.parseColor("#000000"))
                binding.libReadActivityFocusCardDetailFakeNavBack.setTextColor(Color.parseColor("#000000"))

                binding.toolbarTitle.setTextColor(Color.parseColor("#000000"))
                binding.fakeToolbarTitle.setTextColor(Color.parseColor("#000000"))

                binding.libReadActivityFocusCardDetailShareButton.setColor(ShareImageView.ParamsType.COLOR_BLACK)
                binding.libReadActivityFocusCardDetailFakeShareButton.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )

                binding.libReadActivityFocusCardDetailShoppingCart.setColor(ShoppingCartImageView.ParamsType.COLOR_BLACK)
                binding.libReadActivityFocusCardDetailFakeShoppingCart.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
            }
            return
        }

        if (offset > 0.6) {
            statusBarDarkModeFullScreen()
        }
        try {
            val vibrantColor = ColorUtils.blendARGB(
                Color.parseColor("#FFFFFFFF"),
                Color.parseColor("#00000000"),
                offset
            )
            binding.toolbar.setBackgroundColor(vibrantColor)
            binding.libReadFocusCardSwitchStatusBar.setBackgroundColor(vibrantColor)

            val fontColor = ColorUtils.blendARGB(
                Color.parseColor("#000000"),
                Color.parseColor("#FFFFFFFF"),
                offset
            )
            binding.libReadActivityFocusCardDetailNavBack.setTextColor(fontColor)
            binding.toolbarTitle.setTextColor(fontColor)
            binding.libReadActivityFocusCardDetailShareButton.setColor(ShareImageView.ParamsType.CUSTOM)
            binding.libReadActivityFocusCardDetailShareButton.setColorFilter(fontColor)
            binding.libReadActivityFocusCardDetailShoppingCart.setColor(ShoppingCartImageView.ParamsType.CUSTOM)
            binding.libReadActivityFocusCardDetailShoppingCart.setColorFilter(fontColor)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun viewMeasureHeight(view: View?): Float {
        val w: Int = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        val h: Int = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        view?.measure(w, h)
        return view?.measuredHeight?.toFloat() ?: 0f
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        ShareUtils.weiboShareResult(this@ArticleDetailActivity, data, this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        ActivityCompat.finishAfterTransition(this)
    }

    override fun onResume() {
        super.onResume()
        bookListId?.let { requestArticleHotInfo(it) }

        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this) {
                val response = it.response
                if (null != response) {
                    setShoppingCarNum(response.data)
                }
            }
        }

        isShow = true
    }

    override fun onPause() {
        super.onPause()
        binding.libReadActivityFocusCardDetailTopPlayer.pause()
        isShow = false
    }

    override fun onDestroy() {
        binding.libReadActivityFocusCardDetailTopPlayer.release()
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is AddShoppingCartSuccessEvent -> {
                val count = event.number
                binding.libReadActivityFocusCardDetailShoppingCartNumber.visibility =
                    if (0 < count) View.VISIBLE else View.GONE
                binding.libReadActivityFocusCardDetailFakeShoppingCartNumber.visibility =
                    if (0 < count) View.VISIBLE else View.GONE

                binding.libReadActivityFocusCardDetailShoppingCartNumber.text =
                    String.format("%s", if (99 < count) "99+" else "$count")
                binding.libReadActivityFocusCardDetailFakeShoppingCartNumber.text =
                    String.format("%s", if (99 < count) "99+" else "$count")
            }

            is FinishIntoCommentActivityEvent -> {
                if (event.type == FinishIntoCommentActivityEvent.FINISH_ARTICLE) {
                    finish()
                }
            }

            is LoginUserSuccessEvent -> {
                // 是否登录并获取用户信息成功
                bookListId?.let { requestArticleDetailInfo(it) }
            }

            is AddShoppingCartEvent -> {
                binding.libReadActivityFocusCardDetailShoppingCartNumber.startAnimation(
                    numberTipsChange()
                )
                binding.libReadActivityFocusCardDetailFakeShoppingCartNumber.startAnimation(
                    numberTipsChange()
                )

                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
                if (token.isNotEmpty()) {
                    shoppingCartViewModel.getShoppingCartNumber().observe(this) {
                        val response = it.response
                        if (null != response) {
                            EventBus.getDefault()
                                .postSticky(AddShoppingCartSuccessEvent(response.data))
                        }
                    }
                }
            }

            is JumpSelectSkuEvent -> {
//                skuBottomSheetGlue?.glue(
//                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
//                    spuCode = event.spuCode,
//                    sourceName = "文章页",
//                    fm = supportFragmentManager
//                ) {
//                    setCount(event.count.toUInt())
//                    setSkuCode(event.skuCode ?: "")
//                    setProductViewModel(productViewModel)
//                    setShoppingCartViewModel(shoppingCartViewModel)
//                    setOnSwitchPropertiesListener { skuEntity, _, _ ->
//                        EventBus.getDefault().post(SelectSkuEvent(skuEntity, event.position))
//                    }
//                }

                GaugeSelectorDialog().open(
                    supportFragmentManager,
                    spuCode = event.spuCode,
                    skuCode = event.skuCode,
                    usageChannel = "CART_CHANGE_SPEC",
                    onSwitchPropertiesListener = object : OnSwitchPropertiesListener {
                        override fun setOnSwitchPropertiesListener(
                            skuEntity: SkuEntity,
                            currentCount: Int,
                            comboEntity: ProductGroupResponse.ProductGroupEntity?
                        ) {
                            EventBus.getDefault().post(SelectSkuEvent(skuEntity, event.position))
                        }
                    },
                )

            }

            is ShareCountEvent -> {
                toast(event.msg)
            }
        }
    }

    // 收缩
    private fun collapseAnima(startHeight: Int, endHeight: Int) {
        val collapseAnimation = ValueAnimator.ofInt(startHeight, endHeight)
        collapseAnimation.duration = 200

        collapseAnimation.addUpdateListener { animation ->
            val animatorVal = animation.animatedValue as Int
            val layoutParams =
                binding.libReadActivityFocusCardDetailFloat.layoutParams as AppBarLayout.LayoutParams
            // 动态改变高度
            layoutParams.width = AppBarLayout.LayoutParams.MATCH_PARENT
            layoutParams.height = animatorVal
            binding.libReadActivityFocusCardDetailFloat.layoutParams = layoutParams
        }

        collapseAnimation.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                val layoutParams =
                    binding.libReadActivityFocusCardDetailFloat.layoutParams as AppBarLayout.LayoutParams
                // 动态改变高度
                layoutParams.width = AppBarLayout.LayoutParams.MATCH_PARENT
                layoutParams.height = endHeight
                binding.libReadActivityFocusCardDetailFloat.layoutParams = layoutParams
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })
        collapseAnimation.start()
    }

    // 展开
    private fun expandAnima(startHeight: Int, endHeight: Int) {
        val expandAnimation = ValueAnimator.ofInt(startHeight, endHeight)
        expandAnimation.duration = 200

        expandAnimation.addUpdateListener { animation ->
            val animatorVal = animation.animatedValue as Int
            val layoutParams =
                binding.libReadActivityFocusCardDetailFloat.layoutParams as AppBarLayout.LayoutParams
            // 动态改变高度
            layoutParams.width = AppBarLayout.LayoutParams.MATCH_PARENT
            layoutParams.height = animatorVal
            binding.libReadActivityFocusCardDetailFloat.layoutParams = layoutParams
        }
        expandAnimation.start()
    }

    private var floatTitleBarHeight = 0

    private val totalHeight = (screenWidth * 0.45).toInt()

    // 收起悬浮部分
    private fun floatCollapsing() {
        // 当展开的时候就执行收起
        if (binding.libReadActivityFocusCardDetailFloatOnekey.visibility == View.VISIBLE) {
            // 解决测量问题
            if (viewMeasureHeight(binding.libReadActivityFocusCardDetailFloat) < screenWidth * 0.45) {
                floatTitleBarHeight =
                    viewMeasureHeight(binding.libReadActivityFocusCardDetailFloat).toInt()
            }

            // 收起
            binding.libReadActivityFocusCardDetailFloatOnekey.visibility = View.INVISIBLE

            binding.libReadActivityFocusCardDetailFloatExtActionName.visibility = View.VISIBLE

            binding.libReadActivityFocusCardDetailFloatExtArrow.text =
                resources.getString(R.string.lib_framework_icon_down_arrow)

            // 模拟点击click事件,解决触摸未ACTION_UP，导致吸顶下滑问题
            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    try {
                        val inst = Instrumentation()
                        inst.sendPointerSync(
                            MotionEvent.obtain(
                                SystemClock.uptimeMillis(),
                                SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, 0f, 0f, 0
                            )
                        )
                    } catch (ignore: Exception) {
                    }
                }
            }

            collapseAnima(totalHeight, floatTitleBarHeight)
        }
    }

    private fun bindListener() {
        binding.libReadActivityFocusCardDetailFloatExtAction.setOnClickListener {
            // 无论点击展开或者收起，在操作中均停止滚动
            if (viewMeasureHeight(binding.libReadActivityFocusCardDetailFloat) < screenWidth * 0.45) {
                floatTitleBarHeight =
                    viewMeasureHeight(binding.libReadActivityFocusCardDetailFloat).toInt()
            }
            if (binding.libReadActivityFocusCardDetailFloatRecyclerView.visibility != View.VISIBLE) {
                binding.libReadActivityFocusCardDetailFloatRecyclerView.visibility = View.VISIBLE
            }
            if (binding.libReadActivityFocusCardDetailFloatOnekey.visibility == View.VISIBLE) {
                // 收起
                binding.libReadActivityFocusCardDetailFloatOnekey.visibility = View.INVISIBLE
                binding.libReadActivityFocusCardDetailFloatExtActionName.visibility = View.VISIBLE
                binding.libReadActivityFocusCardDetailFloatExtArrow.text =
                    resources.getString(R.string.lib_framework_icon_down_arrow)
                collapseAnima(totalHeight, floatTitleBarHeight)
            } else {
                // 展开
                binding.libReadActivityFocusCardDetailFloatOnekey.visibility = View.VISIBLE
                binding.libReadActivityFocusCardDetailFloatExtActionName.visibility = View.GONE
                binding.libReadActivityFocusCardDetailFloatExtArrow.text =
                    resources.getString(R.string.lib_framework_icon_top_arrow)

                expandAnima(floatTitleBarHeight, totalHeight)
            }
        }

        binding.libReadActivityFocusCardDetailFloatOnekey.setRepeatClickListener {
            LoginJumpUtils.isLoginJump(this) {
                oneClickAddCartDialogGlue.open(
                    fm = supportFragmentManager,
                    productSpuCodeList = productIds,
                    comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.ARTICLE_PAGE
                )
            }
        }

        binding.libReadActivityFocusCardDetailNavBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.libReadActivityFocusCardDetailFakeNavBack.setOnClickListener {
            binding.libReadActivityFocusCardDetailNavBack.performClick()
        }

        binding.libReadIvDelBack.setOnClickListener {
            onBackPressed()
        }

        binding.libReadActivityFocusCardDetailShoppingCartView.onFilterShakeClick {
            ARouter.getInstance().build(Router.ActivityScope.shoppingCart).navigation()
        }
        binding.libReadActivityFocusCardDetailFakeShoppingCartView.onFilterShakeClick {
            binding.libReadActivityFocusCardDetailShoppingCartView.performClick()
        }

        binding.libReadActivityFocusCardDetailNewShare.setOnClickListener {
            newShare()
        }

        /* 分享按钮 */
        binding.libReadActivityFocusCardDetailShareButton.onFilterShakeClick(300) {
            ShareNaviBarDialog(shareDataConverter(), true, this) {
            }.open()
        }

        binding.libReadActivityFocusCardDetailFakeShareButton.onFilterShakeClick(300) {
            binding.libReadActivityFocusCardDetailShareButton.performClick()
        }

        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvBuy.onFilterShakeClick {
            LoginJumpUtils.isLoginJump(this) {
                oneClickAddCartDialogGlue.open(
                    fm = supportFragmentManager,
                    productSpuCodeList = productIds,
                    comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.ARTICLE_PAGE
                )
            }
        }

        // 点赞
        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadClLike.onFilterShakeClick {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                //1点赞 2取消点赞
                if (!isThumbs) {
                    bookListId?.let { it1 -> requestArticleThumbs(it1, 1) }
                } else {
                    bookListId?.let { it1 -> requestArticleThumbs(it1, 2) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        // 收藏
        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadClCollection.onFilterShakeClick {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isNotEmpty()) {
                //1收藏 2取消收藏
                if (!isCollection) {
                    bookListId?.let { it1 -> requestArticleCollection(it1, 1) }
                } else {
                    bookListId?.let { it1 -> requestArticleCollection(it1, 2) }
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }

        // 评论
        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvComment.onFilterShakeClick {
            EventBus.getDefault().post(FinishAllCommentsActivityEvent())
            ARouter.getInstance().build(Router.ActivityScope.allCommentsX)
                .withString(CommonConstant.BundleKey.CATEGORY_ID, bookListId)
                .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 1)
                .navigation()
        }
    }

    private fun newShare() {
        Totoro.openLink<LinkShareTracker>(context = this) {

            setLinkShareEntityWrapper(
                wechatWrapper = {
                    WechatImageShareEntityImpl.WechatUrlImageShareEntityImpl(
                        url = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg?.split(
                            ","
                        )?.get(0) ?: ""
                    )
                },
                momentWrapper = {
                    MomentImageShareEntityImpl.MomentUrlImageShareEntityImpl(
                        url = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg?.split(
                            ","
                        )?.get(0) ?: ""
                    )
                },
                sinaWrapper = {
                    SinaImageShareEntityImpl.SinaUrlImageShareEntityImpl(
                        title = mArticleDetailInfo?.articleBaseDTO?.title ?: "",
                        urlList = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg?.split(",")
                            ?: arrayListOf()
                    )
                }
            )

            doToggle {
                Totoro.openPoster(
                    context = this@ArticleDetailActivity,
                    posterType = Type.PosterType.ARTICLE
                ) {
                    setPosterEntity(
                        ArticlePosterShareEntity(
                            title = mArticleDetailInfo?.articleBaseDTO?.title ?: "",
                            description = mArticleDetailInfo?.articleBaseDTO?.description ?: "",
                            category = "家庭-美满",
                            posterImageUrl = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg
                                ?: "",
                            coverList = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.homeImg?.split(
                                ","
                            ) ?: arrayListOf()
                        )
                    )
                }
            }
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        var coverImage = ""

        val coverImages = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg?.split(",")

        val productImages: MutableList<String?> = mutableListOf()

        mArticleDetailInfo?.articleBaseDTO?.goodsDTOS?.forEach {
            val imageList = it.image.split(",")
            if (imageList.isNotEmpty()) {
                productImages.add(imageList[0])
            }
        }

        if ((coverImages?.size ?: 0) > 0) {
            coverImage = coverImages?.get(0) ?: ""
        }
        // 处理分享链接
        val title = mArticleDetailInfo?.articleBaseDTO?.title?.let {
            shareArticleTypeTitle(
                mArticleDetailInfo?.style ?: ArticleDetailInfo.ArticleStyle.book,
                it
            )
        }
        val linkObject = ShareObject.LinkObject(
            title,
            title,
            title,
            mArticleDetailInfo?.articleBaseDTO?.description,
            mArticleDetailInfo?.shareUrl,
            coverImage
        )

        // 分享海报
        val bookCount = productIds.size
        val posterType = when (mArticleDetailInfo?.style?.name) {
            ArticleCardsType.CARD_HEAVY.type -> {
                ShareEnum.PosterType.HEAVY
            }

            ArticleCardsType.CARD_BOOK.type -> {
                when (mArticleDetailInfo?.articleBaseDTO?.showImgTypeEnum) {
                    ArticleInfo.ShowImgTypeEnum.HOME -> {
                        if (0 < bookCount) {
                            ShareEnum.PosterType.MULTI_BOOKS
                        } else {
                            ShareEnum.PosterType.UNBOOKS
                        }
                    }

                    ArticleInfo.ShowImgTypeEnum.DETAIL -> {
                        if (0 < bookCount) {
                            ShareEnum.PosterType.BOOKS
                        } else {
                            ShareEnum.PosterType.UNBOOKS
                        }
                    }

                    else -> {
                        if (0 < bookCount) {
                            ShareEnum.PosterType.MULTI_BOOKS
                        } else {
                            ShareEnum.PosterType.UNBOOKS
                        }
                    }
                }
            }

            ArticleCardsType.CARD_ACTIVITY.type -> {
                ShareEnum.PosterType.ACTIVITY_BOOKS
            }

            else -> {
                if (0 < bookCount) {
                    ShareEnum.PosterType.BOOKS
                } else {
                    ShareEnum.PosterType.UNBOOKS
                }
            }
        }

        val categoryList = mArticleDetailInfo?.articleBaseDTO?.bookCategoryDTOS

        val categoryPathName = if (true == categoryList?.isNotEmpty()) {
            categoryList[0].bookCategoryPathName
        } else {
            ""
        }

        val normalObject = ShareObject.NormalObject(
            title = mArticleDetailInfo?.articleBaseDTO?.title,
            desc = mArticleDetailInfo?.articleBaseDTO?.description,
            authorPress = categoryPathName,
            coverUrl = coverImage,
            imageUrls = productImages,
            majorImageUrl = mArticleDetailInfo?.articleBaseDTO?.showImgDTO?.shareImg ?: "",
            posterType = posterType
        )

        val articleObject = ShareObject.ArticleObject(
            articleId = mArticleDetailInfo?.articleId,
            coverImageUrl = coverImage,
            title = mArticleDetailInfo?.articleBaseDTO?.title,
            desc = mArticleDetailInfo?.articleBaseDTO?.description
        )

        val personalLetterObject =
            ShareObject.PersonalLetterObject(
                type = ShareObject.MessageType.Article,
                articleObject = articleObject
            )

        return ShareObject(
            stype = ShareEnum.SourceType.BOOKLIST,
            qrUrl = mArticleDetailInfo?.shareUrl,
            null,
            normalObject = normalObject,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    /**
     * 取书单分享类型和标题
     *
     * 书单类型： 1话题 2主题（书单） 3重磅 4趣谈（专栏） 5榜单 6世相（专栏）
     */
    private fun shareArticleTypeTitle(type: ArticleDetailInfo.ArticleStyle, title: String): String {
        return when {
            ArticleCardsType.CARD_HEAVY.type == type.name -> {
                "西西弗重磅 | $title"
            }

            ArticleCardsType.CARD_BOOK.type == type.name -> {
                "西西弗书单 | $title"
            }

            else -> {
                "西西弗推荐 | $title"
            }
        }
    }

    /**
     * 将 WebView 放入 Web 容器
     */
    private fun wrapWebContainer() {
        SISWeb.withX5(this)
            .setWebView(DefaultSISX5WebView(binding.libReadActivityFocusCardDetailWebView))
            .setWebViewClient(binding.libReadActivityFocusCardDetailWebView.webViewClient as DefaultSISX5WebViewClient)
            .setWebChromeClient(binding.libReadActivityFocusCardDetailWebView.webChromeClient as MyWebChromeClient)
            .build().webViewHolder.webView as WebView
    }

    private fun setWebUrl(url: String) {
        val mWebViewHeight = binding.libReadActivityFocusCardDetailNestedScrollView.height
        val mLayoutParams = binding.libReadActivityFocusCardDetailClWeb.layoutParams
        mLayoutParams.width = FrameLayout.LayoutParams.MATCH_PARENT
        mLayoutParams.height = mWebViewHeight
        binding.libReadActivityFocusCardDetailClWeb.layoutParams = mLayoutParams

        binding.libReadActivityFocusCardDetailNestedScrollView.setOnScrollChangeListener { view, i, i2, i3, i4 ->
            val scv = binding.libReadActivityFocusCardDetailNestedScrollView
            if (scv.scrollY + scv.height - scv.paddingTop - scv.paddingBottom >= scv.getChildAt(0).height - 120f.roundPx() && !isTracked) {
                isTracked = true
            }
        }

        if (!TextUtils.isEmpty(url)) {
            binding.libReadActivityFocusCardDetailWebView.loadUrl(url)
        }
        // 如果加载web一段时间之后骨架屏还没有隐藏则直接隐藏
        lifecycleScope.launch(Dispatchers.IO) {
            delay(3000)
            withContext(Dispatchers.Main) {
                skeleton?.hide()
                skeleton = null
                binding.libReadActivityFocusCardDetailSkeletonTop.visibility = View.GONE
                binding.libReadClContentSkeleton.visibility = View.GONE
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        binding.libReadActivityFocusCardDetailShareButton.isEnabled = false
        binding.libReadActivityFocusCardDetailFakeShareButton.isEnabled = false

        binding.libReadActivityFocusCardDetailShoppingCartView.isEnabled = false
        binding.libReadActivityFocusCardDetailFakeShoppingCartView.isEnabled = false

        binding.libReadActivityFocusCardDetailWebView.setJsInterface(
            JsIntegration {
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        binding.libReadActivityFocusCardDetailWebView.evaluateJavascript(
                            "javascript:__register__native__api.${it}(\"${
                                versionName(
                                    inBuildVersion = false,
                                    splitSymbol = "."
                                )
                            }\")"
                        ) {}
                    }
                }
            }
        )

        val settings = binding.libReadActivityFocusCardDetailWebView.settings
        settings.loadWithOverviewMode = true
        settings.javaScriptEnabled = true
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.pluginState = WebSettings.PluginState.ON
        settings.allowFileAccess = true
        settings.loadWithOverviewMode = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        binding.libReadActivityFocusCardDetailWebView.webChromeClient = MyWebChromeClient()
        binding.libReadActivityFocusCardDetailWebView.webViewClient =
            object : DefaultSISX5WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    if (url.endsWith("/h5/404.html")) {
                        view.loadUrl("${url}?hidden404Header=1")
                    } else {
                        view.loadUrl(url)
                    }
                    return true
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    initWebView()
                    return true
                }
            }

        binding.libReadActivityFocusCardDetailWebView.viewTreeObserver.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    if (binding.libReadActivityFocusCardDetailWebView.height > 20f.roundPx()) {

                        binding.libReadActivityFocusCardDetailWebView.viewTreeObserver.removeOnGlobalLayoutListener(
                            this
                        )

                        binding.libReadActivityFocusCardDetailWebView.postDelayed({
                            skeleton?.hide()
                            skeleton = null
                            binding.libReadActivityFocusCardDetailSkeletonTop.visibility = View.GONE
                            binding.libReadClContentSkeleton.visibility = View.GONE
                            binding.libReadActivityFocusCardDetailShareButton.alpha = 1f
                            binding.libReadActivityFocusCardDetailFakeShareButton.alpha = 1f

                            binding.libReadActivityFocusCardDetailShareButton.isEnabled = true
                            binding.libReadActivityFocusCardDetailFakeShareButton.isEnabled = true

                            binding.libReadActivityFocusCardDetailShoppingCart.alpha = 1f
                            binding.libReadActivityFocusCardDetailFakeShoppingCart.alpha = 1f

                            binding.libReadActivityFocusCardDetailShoppingCartView.isEnabled = true
                            binding.libReadActivityFocusCardDetailFakeShoppingCartView.isEnabled =
                                true
                        }, 300)

                        binding.libReadActivityFocusCardDetailWebView.viewTreeObserver.removeOnGlobalLayoutListener(
                            this
                        )
                    }
                }
            })
    }

    /**
     * 处理H5视频全屏
     */
    inner class MyWebChromeClient : DefaultSISX5WebChromeClient() {
        private var mCustomView: View? = null
        private var mCustomViewCallback: IX5WebChromeClient.CustomViewCallback? = null
        override fun onShowCustomView(view: View, callback: IX5WebChromeClient.CustomViewCallback) {
            super.onShowCustomView(view, callback)
            if (mCustomView != null) {
                callback.onCustomViewHidden()
                return
            }
            mCustomView = view
            binding.libReadActivityFocusVideoFrame.addView(mCustomView)
            mCustomViewCallback = callback
            binding.libReadActivityFocusVideoFrame.visibility = View.VISIBLE
        }

        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
        }

        override fun onHideCustomView() {
            if (mCustomView == null) {
                return
            }
            mCustomView?.visibility = View.GONE
            binding.libReadActivityFocusVideoFrame.removeView(mCustomView)
            mCustomViewCallback?.onCustomViewHidden()
            mCustomView = null
            binding.libReadActivityFocusVideoFrame.visibility = View.GONE
            super.onHideCustomView()
        }
    }

    private fun initFloatRecyclerView() {
        with(binding.libReadActivityFocusCardDetailFloatRecyclerView) {
            this.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            this.adapter = booksAdapter
            (this.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }
    }

    inner class JsIntegration(private val onInvokedCallbackListener: (String) -> Unit = {}) :
        JsBridge {

        @JavascriptInterface
        fun addCart(content: String?) {
            lifecycleScope.launch {
                webAddCart(content)
            }
        }

        @JavascriptInterface
        fun getVersion(content: String?) {
            lifecycleScope.launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    onInvokedCallbackListener("getVersion")
                }
            }
        }
    }

    /**
     * web点击-添加购物车
     */
    private suspend fun webAddCart(content: String?) {
        withContext(Dispatchers.IO) {
            if (null != content && content.isNotEmpty()) {
                val jsonObject = JSONObject(content.urlDecode())
                if (TextUtils.isEmpty(Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION))) {
                    withContext(Dispatchers.Main) {
                        LoginJumpUtils.oneKeyLogin(this@ArticleDetailActivity)
                    }
                } else {
                    try {
                        val spuCode = jsonObject.optString("spuCode")
                        val skuCode = jsonObject.optString("skuCode")
                        withContext(Dispatchers.Main) {
//                            skuBottomSheetGlue?.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = spuCode,
//                                sourceName = "文章页",
//                                fm = supportFragmentManager
//                            ) {
//                                setSkuCode(skuCode)
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        EventBus.getDefault().post(AddShoppingCartEvent())
//                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
//                                        toast(resources.getString(R.string.lib_read_add_car_success))
//                                    } else {
//                                        toast(resources.getString(R.string.lib_read_add_car_fail))
//                                    }
//                                }
//                            }

                            GaugeSelectorDialog().open(
                                supportFragmentManager,
                                spuCode = spuCode,
                                skuCode = skuCode,
                                usageChannel = "CART",
                                onAddShoppingCartListener = object :
                                    OnAddShoppingCartListenerCallback {
                                    override fun onAddShoppingCartListener(
                                        isSuccess: Boolean,
                                        count: Int
                                    ) {
                                        if (isSuccess) {
                                            EventBus.getDefault().post(AddShoppingCartEvent())
                                            EventBus.getDefault()
                                                .post(ShoppingCartOfNewAddEvent(true))
                                            toast(resources.getString(R.string.lib_read_add_car_success))
                                        } else {
                                            toast(resources.getString(R.string.lib_read_add_car_fail))
                                        }
                                    }
                                }
                            )
                        }
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }

    //获取文章详情收藏、评论和点赞信息
    private fun requestArticleHotInfo(articleId: String) {
        focusViewModel.getArticleDetailHot(articleId).observe(this@ArticleDetailActivity) {
            val response = it.response
            if (response?.data == null) {
                return@observe
            }
            isCollection = response.data?.isCollection ?: false
            isThumbs = response.data?.isThumbsUp ?: false
            collectionNum = response.data?.collectionNum ?: 0
            commentNum = response.data?.commentNum ?: 0
            thumbsNum = response.data?.thumbsUpNum ?: 0
            //1、处理当前用户是否收藏该文章、当前用户是否点赞该文章
            dealCollection(isCollection, false)
            dealThumbs(isThumbs, false)
            //2、处理显示收藏、评论和点赞数量
            setCollectionNumView(collectionNum)
            setCommentNumView(commentNum)
            setThumbsUpNumView(thumbsNum)
        }
    }

    //处理当前用户是否收藏该文章
    private fun dealCollection(isCollection: Boolean, isAnimation: Boolean) {
        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvCollectionNum
            .setTextColor(if (isCollection) Color.parseColor("#C50000") else Color.parseColor("#000000"))

        if (!isCollection || !isAnimation) {
            if (isCollection) {
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieCollection.progress =
                    1.0f
            } else {
                EventBus.getDefault().post(FavoritesEvent(FavoritesType.ARTICLE, bookListId, true))
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieCollection.cancelAnimation() // 取消动画执行
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieCollection.progress =
                    0f // 将动画重置到第一帧
            }
        } else if (isCollection) {
            EventBus.getDefault().post(FavoritesEvent(FavoritesType.ARTICLE, bookListId, false))
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieCollection.playAnimation()
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieCollection.addAnimatorListener(
                object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {}

                    override fun onAnimationEnd(animation: Animator) {
                    }

                    override fun onAnimationCancel(animation: Animator) {}

                    override fun onAnimationRepeat(animation: Animator) {}
                })
        }
    }

    //处理当前用户是否点赞该文章
    private fun dealThumbs(isThumbs: Boolean, isAnimation: Boolean) {
        binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvLikeNum
            .setTextColor(if (isThumbs) Color.parseColor("#C50000") else Color.parseColor("#000000"))

        if (!isThumbs || !isAnimation) {
            if (isThumbs) {
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieThumbs.progress =
                    1.0f
            } else {
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieThumbs.cancelAnimation() // 取消动画执行
                binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieThumbs.progress =
                    0f // 将动画重置到第一帧
            }
        } else if (isThumbs) {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieThumbs.playAnimation()
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadLottieThumbs.addAnimatorListener(
                object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {}

                    override fun onAnimationEnd(animation: Animator) {
                    }

                    override fun onAnimationCancel(animation: Animator) {}

                    override fun onAnimationRepeat(animation: Animator) {}
                })
        }
    }

    /**
     * 设置收藏数量
     */
    private fun setCollectionNumView(num: Int) {
        if (0 == num) {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvCollectionNum.text =
                ""
        } else {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvCollectionNum.text =
                if (num > 999) "999+" else "$num"
        }
    }

    /**
     * 设置界面评论数
     */
    private fun setCommentNumView(num: Int) {
        if (0 == num) {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvCommentNum.text =
                ""
        } else {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvCommentNum.text =
                if (num > 999) "999+" else "$num"
        }
    }

    /**
     * 设置界面点赞数
     */
    private fun setThumbsUpNumView(num: Int) {
        if (num > 0) {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvLikeNum.text =
                if (num > 999) "999+" else "$num"
        } else {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadTvLikeNum.text = ""
        }
    }

    //获取文章详情收藏/取消收藏
    private fun requestArticleCollection(articleId: String, oprType: Int) {
        readViewModel.articleCollection(ArticleCollectionRequest().apply {
            this.articleId = articleId
            this.oprType = oprType
        }).observe(this@ArticleDetailActivity) {
            if (it != null) {
                dealCollection(!isCollection, true)
                if (!isCollection) {
                    setCollectionNumView(++collectionNum)
                } else if (collectionNum > 0) {
                    setCollectionNumView(--collectionNum)
                }
                isCollection = !isCollection
            }
        }
    }

    //获取文章详情点赞/取消点赞
    private fun requestArticleThumbs(articleId: String, oprType: Int) {
        readViewModel.articleFabulous(ArticleThumbsRequest().apply {
            this.articleId = articleId
            this.oprType = oprType
        }).observe(this@ArticleDetailActivity) {
            if (it != null) {
                dealThumbs(!isThumbs, true)
                if (!isThumbs) {
                    setThumbsUpNumView(++thumbsNum)
                } else if (thumbsNum > 0) {
                    setThumbsUpNumView(--thumbsNum)
                }
                isThumbs = !isThumbs
            }
        }
    }

    /**
     * 获取文章（书单）详情
     */
    private fun requestArticleDetailInfo(articleId: String) {
        focusViewModel.getArticleDetailInfo(articleId).observe(this@ArticleDetailActivity) {
            val response = it.response
            var isVideo = false
            var coverImageUrl = ""
            var videoUrl = ""
            if (response?.data != null) {
                mArticleDetailInfo = response.data
                if (mArticleDetailInfo?.articleBaseDTO?.style == ArticleCardsType.CARD_ACTIVITY.type
                    && mArticleDetailInfo?.articleBaseDTO?.activityVideo != null
                    && "" != mArticleDetailInfo?.articleBaseDTO?.activityVideo?.trim()
                ) {
                    isVideo = true
                }
                mArticleDetailInfo?.let { articleDetailInfo ->
                    dealArticleDetail(articleDetailInfo, isVideo)
                    if (isFirstRequestArticle) {
                        isFirstRequestArticle = false
                        trackLambda("ArticlePageView") {
                            buildJsonObject {
                                put("ArticleType", articleDetailInfo.style.toString())
                                put("ArticleCode", articleDetailInfo.articleId)
                                put("ArticleName", articleDetailInfo.articleBaseDTO?.title ?: "")
                            }
                        }
                    }
                }
                if (isVideo) {
                    coverImageUrl =
                        mArticleDetailInfo?.articleBaseDTO?.activityVideoCoverImg?.trim() ?: ""
                    videoUrl = mArticleDetailInfo?.articleBaseDTO?.activityVideo?.trim() ?: ""

                    binding.libReadActivityFocusCardDetailFakeActionBar.visibility = View.VISIBLE
                    binding.libReadActivityFocusCardDetailToolbarTitleBar.visibility =
                        View.INVISIBLE

                    binding.libReadActivityFocusCardDetailFakeActionBar.apply {
                        layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                            topMargin = statusBarHeight()
                        }
                    }
                    binding.collapsing.apply {
                        isTitleEnabled = true
                        layoutParams = (this.layoutParams as AppBarLayout.LayoutParams).apply {
                            scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_NO_SCROLL
                        }
                    }
                } else {
                    binding.libReadActivityFocusCardDetailFakeActionBar.visibility = View.GONE
                    binding.libReadActivityFocusCardDetailToolbarTitleBar.visibility = View.VISIBLE

                    binding.toolbar.apply {
                        layoutParams =
                            (binding.toolbar.layoutParams as CollapsingToolbarLayout.LayoutParams).apply {
                                topMargin = statusBarHeight()
                                collapseMode =
                                    CollapsingToolbarLayout.LayoutParams.COLLAPSE_MODE_PIN
                            }
                    }
                    binding.collapsing.apply {
                        layoutParams = (this.layoutParams as AppBarLayout.LayoutParams).apply {
                            scrollFlags = AppBarLayout.LayoutParams.SCROLL_FLAG_SCROLL or
                                            AppBarLayout.LayoutParams.SCROLL_FLAG_ENTER_ALWAYS_COLLAPSED or
                                            AppBarLayout.LayoutParams.SCROLL_FLAG_EXIT_UNTIL_COLLAPSED
                        }
                    }
                }
            }
            // 文章详情适配
            dealShowVideo(isVideo, coverImageUrl, videoUrl)
            monitorScrollChangedListener(isVideo)

            binding.libReadClContentSkeleton.visibility = View.GONE
        }
    }

    /**
     * 处理显示文章详情数据
     */
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun dealArticleDetail(articleEntity: ArticleDetailInfo, isVideo: Boolean) {
        //文章封面
        val coverImageUrl =
            articleEntity.articleBaseDTO?.showImgDTO?.detailImg?.split(",")?.get(0) ?: ""
        //标题
        val articleTitle = articleEntity.articleBaseDTO?.title
        //简介描述
        val articleDesc = articleEntity.articleBaseDTO?.description
        //商品列表
        val articleProducts = articleEntity.articleBaseDTO?.goodsDTOS
        //详情WEB链接
        val articleUrl = articleEntity.pageUrl

        val articleStatus = articleEntity.articleBaseDTO?.status

        /**
         * 对正常状态进行显示处理（正常上架，具体状态码请参考[com.sisyphe.gaea.entity.read.ArticleInfo.status]）
         */
        if (4 != articleStatus) {
            setStatusBarColor(android.R.color.white)
            statusBarLightMode()
            binding.libReadClContentDel.visibility = View.VISIBLE
            // 需要暂时不存在页面
            initFailTwo()
            return
        }
        binding.libReadActivityFocusCardDetailTitle.text = String.format("%s", articleTitle)
        binding.toolbarTitle.text = String.format("%s", articleTitle)
        binding.fakeToolbarTitle.text = String.format("%s", articleTitle)

        binding.libReadActivityFocusCardDetailSubTitle.text = String.format("%s", articleDesc)
        // 测量toolbar高度
        val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        binding.titleLayout.measure(w, h)
        val height =
            binding.titleLayout.measuredHeight + statusBarHeight() + binding.toolbar.measuredHeight + 40f.roundDp()

        val topTitleParams =
            binding.libReadActivityFocusCardDetailTopLayout.layoutParams as CollapsingToolbarLayout.LayoutParams
        if (isVideo) {
            //播放器控件内容布局高度（375*211）+顶部黑边高度所以需要加上状态栏高度
            topTitleParams.height = ((screenWidth / 375f) * 211f + statusBarHeight()).toInt()
        } else {
            topTitleParams.height = height
        }

        binding.libReadActivityFocusCardDetailTopLayout.layoutParams = topTitleParams

        val width = screenWidth.toFloat()

        binding.libReadActivityFocusCardDetailCoverImage.loadSrcImage(
            url = coverImageUrl,
            onResourceReady = { view, bitmap ->
                view.setImageBitmap(bitmap)
            },
            onLoadCleared = { view ->
                view.setImageResource(R.mipmap.lib_read_ic_focus_topic_card)
            },
            transform = { bitmap ->
                cropBitmap(bitmap, width, height.toFloat() + 2f.dp())
            }
        )

        wrapWebContainer()
        setWebUrl(articleUrl)

        if ((articleProducts?.size ?: 0) > 0) {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadClBuy.visibility =
                View.VISIBLE
        } else {
            binding.libReadActivityFocusCardDetailBottomInteractionView.libReadClBuy.visibility =
                View.GONE
            binding.libReadActivityFocusCardDetailFloat.visibility = View.GONE
        }

        // 所有商品的skuCode 缓存用于一键购买
        productIds.clear()
        articleProducts?.forEach { productIds.add(it.spuCode) }
        articleProducts?.let { booksAdapter.addAllData(it) }
    }


    /**
     * 微博分享统计
     */
    override fun onComplete() {
        //是否需要统计分享
    }

    private fun setShoppingCarNum(num: Int) {
        // 不加延迟，界面第一次进入不会显示购物车数量，原因未知
        Handler(Looper.getMainLooper()).postDelayed(
            {
                binding.libReadActivityFocusCardDetailShoppingCartNumber.visibility =
                    if (0 < num) View.VISIBLE else View.GONE
                binding.libReadActivityFocusCardDetailFakeShoppingCartNumber.visibility =
                    if (0 < num) View.VISIBLE else View.GONE

                binding.libReadActivityFocusCardDetailShoppingCartNumber.text =
                    String.format("%s", if (99 < num) "99+" else "$num")
                binding.libReadActivityFocusCardDetailFakeShoppingCartNumber.text =
                    String.format("%s", if (99 < num) "99+" else "$num")
            },
            50
        )
    }


    override fun onCancel() {
    }

    override fun onError(p0: UiError?) {
    }

    /**
     * 初始化缺省图2
     */
    private fun initFailTwo() {
        binding.libReadFocusCardFaileTwo.setFailedDataTips("当前文章已删除")
        binding.libReadFocusCardFaileTwo.setFailedType(FailedView.V2_DELETE)
    }

    private fun onFail() {
        binding.libReadFocusCardFaile.setRefreshShow(true)

        binding.libReadFocusCardFaile.setOnRefreshClickListener(object : OnRefreshClickListener {
            override fun onRefresh() {
                if (!this@ArticleDetailActivity.networkAvailable()) {
                    Toast.makeText(applicationContext, "请检查网络", Toast.LENGTH_SHORT).show()
                } else {
                    bookListId?.let { requestArticleHotInfo(it) }

                    val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
                    if (token.isNotEmpty()) {
                        shoppingCartViewModel.getShoppingCartNumber()
                            .observe(this@ArticleDetailActivity) {
                                val response = it.response
                                if (null != response) {
                                    setShoppingCarNum(response.data)
                                }
                            }
                    }

                    bookListId?.let { requestArticleDetailInfo(it) }
                    binding.libReadActivityFocusCardDetailWebView.reload()
                    binding.libReadFocusCardFaile.setFailedType(FailedView.FAILED_NORMAL)
                    binding.libReadActivityFocusCardDetailBottomInteractionView.root.visibility =
                        View.VISIBLE
                }
            }
        })
        if (!this.networkAvailable()) {
            // 没有网络
            binding.libReadFocusCardFaile.setFailedType(FailedView.V2_NET_FAIL)
            binding.libReadActivityFocusCardDetailBottomInteractionView.root.visibility = View.GONE
        } else {
            binding.libReadFocusCardFaile.setFailedType(FailedView.FAILED_NORMAL)
            binding.libReadActivityFocusCardDetailBottomInteractionView.root.visibility =
                View.VISIBLE
        }
    }
}
