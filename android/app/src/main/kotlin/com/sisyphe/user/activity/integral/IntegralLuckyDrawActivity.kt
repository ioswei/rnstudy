package com.sisyphe.user.activity.integral

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AddressViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.UserViewModel
import com.opensource.svgaplayer.SVGACallback
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import com.pocket.doraemon.realScreenHeight
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.event.ShareSuccessEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.request.NotifyShareSuccessRequest
import com.sisyphe.gaea.pojo.request.UserLuckyDrawPrizeRequest
import com.sisyphe.gaea.pojo.response.LuckyDrawDetailResponse
import com.sisyphe.gaea.pojo.response.LuckyDrawRecordResponse
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gaea.pojo.user.bean.DrawActionType
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.getIntegralDrawLuckyProtocol
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.IntegralLuckDrawJackpotAdapter
import com.sisyphe.user.activity.integral.adapter.IntegralLuckDrawJackpotRollAdapter
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawGoingEntityDialog
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawGoingFictitiousDialog
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawGoingMoreDialog
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawGoingOnceAgainDialog
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawGoingThanksDialog
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawRuleDialog
import com.sisyphe.mobile.databinding.LibUserActivityIntegralLuckyDrawBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Route(path = Router.ActivityScope.integralLuckyDraw, name = "积分抽奖")
@AndroidEntryPoint
class IntegralLuckyDrawActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.ACTIVITY_ID)
    lateinit var activityId: String

    private lateinit var binding: LibUserActivityIntegralLuckyDrawBinding

    private val mAdapter by lazy { IntegralLuckDrawJackpotAdapter() }

    private val userViewModel: UserViewModel by viewModels()

    private val addressViewModel: AddressViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private var defaultAddressBean: UserAddressListResponseX.DataBean? = null

    private var activityDetailBean: LuckyDrawDetailResponse.DataBean? = null

    private var prizeDialog: BaseDialogFragment? = null

    private var nomalBookSVGAParser: SVGAParser? = null

    private var turnFlybookSVGAParser: SVGAParser? = null

    /**
     * 是否预加载完飞书动画
     */
    private var isLoadFlyBooksComplete = false

    /**
     * 是否支持抽奖动画
     */
    private var isSupportAnim = true

    /**
     * 是否展示十连抽文案
     */
    private var isShowTenDrawCopy: Boolean = false

    /**
     * 当前的抽奖type(单抽，三连抽，十连抽)
     */
    private var drawAction: DrawActionType? = null

    private var shareTitle = ""

    private var shareSubTitle = ""

    private var sharePicture = ""

    private fun isAllowAnim(isWrite: Boolean): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

        val currentTimeMillis = System.currentTimeMillis()
        val lastTimeMillis = Poseidon.getLong(CommonConstant.SpKey.INTEGRAL_ANIM_CLICK_TIME, 0)

        val currentDate = sdf.format(currentTimeMillis)
        val lastDate = sdf.format(lastTimeMillis)

        val currentDateMillis = sdf.parse(currentDate).time
        val lastDateMillis = sdf.parse(lastDate).time
        var isAllow = false
        if (currentDateMillis != lastDateMillis) {
            isAllow = true
            if (isWrite) {
                Poseidon.putLong(CommonConstant.SpKey.INTEGRAL_ANIM_CLICK_TIME, currentDateMillis)
            }
        }

        return isAllow
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is AddressSelectedEvent -> {
                //判断当前地址数据是否正常，不正常则展示默认或者第一条数据
                defaultAddressBean = getDefaultAddressBean(event.addressBeans)
            }
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityIntegralLuckyDrawBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        ARouter.getInstance().inject(this)

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        SVGAParser.shareParser().init(this)

        nomalBookSVGAParser = SVGAParser.Companion.shareParser()
        turnFlybookSVGAParser = SVGAParser.Companion.shareParser()
        preloadSecondPhaseAnim()
        initFailed()
        requestRefresh()
        initTitleView()
        initView()

        binding.libUserActivityIntegralLuckyDrawShareButton.setOnClickListener {
            share()
        }
        binding.libUserActivityIntegralLuckyOnceDrawContainer.setRepeatClickListener {
            startDraw(DrawActionType.ONE)
        }

        binding.libUserActivityIntegralLuckyThreeDrawContainer.setRepeatClickListener {
            startDraw(DrawActionType.THREE)
        }

        binding.libUserActivityIntegralLuckyTenDrawContainer.setRepeatClickListener {
            startDraw(DrawActionType.TEN)
        }

        binding.libUserActivityIntegralLuckyDrawTitle.layoutParams = (binding.libUserActivityIntegralLuckyDrawTitle.layoutParams as LayoutParams).apply {
            setMargins(0, statusBarHeight(), 0, 0)
        }
    }

    /**
     * 开始抽奖
     * @param type 抽奖方式
     */
    private fun startDraw(type: DrawActionType) {
        drawAction = type
        // 抽奖，执行抽奖动画，同时执行抽奖请求
        if (isLoadFlyBooksComplete && isSupportAnim) {
            binding.libUserActivityIntegralLuckyDrawGoingNormal.isEnabled = false
            // 执行抽奖接口请求，弹出抽奖
            requestLuckyDrawPrize()
        } else if (!isSupportAnim) {
            //不支持动画，直接执行抽奖
            requestLuckyDrawPrize()
        } else {
            toast("请稍后，数据未加载完成")
        }
    }

    /**
     * 预加载第二阶段动画处理
     */
    private fun preloadSecondPhaseAnim() {
        //低分屏与高分屏处理
        binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.scaleType =
            android.widget.ImageView.ScaleType.FIT_XY
        val loadAnimaName = if (screenWidth <= 1080 && realScreenHeight() <= 1920) {
            URL("https://fts.sisyphe.cn/resources/svga/books_flyout_low.svga")
        } else {
            URL("https://fts.sisyphe.cn/resources/svga/books_flyout.svga")
        }
        binding.libUserActivityIntegralLuckyDrawDialog.libFrameworkViewGlobalWaitingParents.visibility = View.VISIBLE
        //执行动画抽奖
        turnFlybookSVGAParser?.decodeFromURL(loadAnimaName,
            object : SVGAParser.ParseCompletion {
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    binding.libUserActivityIntegralLuckyDrawDialog.libFrameworkViewGlobalWaitingParents.visibility = View.GONE
                    isLoadFlyBooksComplete = true
                    binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.setVideoItem(
                        videoItem
                    )
                    binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.callback =
                        object : SVGACallback {
                            override fun onFinished() {
                                //动画结束
                                binding.libUserActivityIntegralLuckyDrawGoingNormal.isEnabled = true
                                //结束动画，隐藏动画控件
                                binding.libUserActivityIntegralLuckyDrawGoingNormal.visibility = View.VISIBLE
                                if (isShowTenDrawCopy) {
                                    binding.libUserActivityIntegralLuckyManyDrawMarketText.apply {
                                        visibility = if (binding.libUserActivityIntegralLuckyTenDrawContainer.visibility == View.GONE) {
                                            View.GONE
                                        } else {
                                            View.VISIBLE
                                        }
                                    }
                                }
                                binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.visibility =
                                    View.GONE
                                binding.libUserActivityIntegralLuckyDrawScroll.setScrollingEnabled(
                                    true
                                )
                                //动画结束，界面的我的积分进行刷新
                                getUserIntegral()
                            }

                            override fun onPause() {
                                //动画暂停
                            }

                            override fun onRepeat() {
                                //重复播放
                            }

                            override fun onStep(frame: Int, percentage: Double) {
                                //动画步骤（动画修改，需要修改帧的位置）
                                if (frame > 168 && prizeDialog?.isAdded == false) {
                                    //直接显示中奖弹窗
                                    prizeDialog?.show(supportFragmentManager, null)
                                }
                            }

                        }
                }

                override fun onError() {
                }
            })
    }


    var count = 1

    /**
     * 显示数字动画
     */
    private fun showDrawAnim() {
        count = 1
        binding.libUserActivityIntegralLuckyDrawAnimCount.text = count.toString()
        binding.libUserActivityIntegralLuckyDrawAnimContainer.apply {
            startAnimation(
                ScaleAnimation(
                    1.4f, 1.0f, 1.4f, 1.0f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f
                ).apply {
                    duration = 200
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            binding.libUserActivityIntegralLuckyDrawAnimContainer.visibility = View.VISIBLE
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            scaleAnimCount()
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })

        }

    }


    /**
     * 隐藏数字动画
     */
    private fun hideDrawAnim() {
        binding.libUserActivityIntegralLuckyDrawAnimContainer.apply {
            startAnimation(
                ScaleAnimation(
                    1.0f, 0.5f, 1.0f, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f,
                    Animation.RELATIVE_TO_SELF, 0.5f
                ).apply {
                    duration = 200
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            binding.libUserActivityIntegralLuckyDrawAnimContainer.visibility = View.GONE
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })

        }
    }


    /***
     * 抽奖时数字缩放动画
     */
    private fun scaleAnimCount() {
        var limitCount = 3
        if (drawAction == DrawActionType.THREE) {
            limitCount = 3
        } else if (drawAction == DrawActionType.TEN) {
            limitCount = 10
        }
        binding.libUserActivityIntegralLuckyDrawAnimCount.apply {
            Handler().postDelayed(Runnable {
                startAnimation(
                    ScaleAnimation(
                        1.0f, 1.4f, 1.0f, 1.4f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                    ).apply {
                        duration = 350
                        setAnimationListener(object : Animation.AnimationListener {
                            override fun onAnimationStart(animation: Animation?) {
                                text = "$count "
                            }

                            override fun onAnimationEnd(animation: Animation?) {
                                if (count < limitCount) {
                                    if (limitCount > 1) {
                                        scaleAnimCount()
                                    } else {
                                        scaleAnimCount()
                                    }
                                } else if (count == limitCount) {
                                    hideDrawAnim()
                                }
                                count++
                            }

                            override fun onAnimationRepeat(animation: Animation?) {
                            }

                        })
                    })
            }, ((3500 - 350 * limitCount) / limitCount).toLong())
        }

    }

    /**
     * 显示第二阶段动画
     */
    private fun showLoadSecondPhaseAnim() {
        if (!isSupportAnim) {
            return
        }
        isAllowAnim(true)
        binding.libUserActivityIntegralLuckyDrawScroll.setScrollingEnabled(false)
        binding.libUserActivityIntegralLuckyDrawGoingNormal.visibility = View.INVISIBLE
        binding.libUserActivityIntegralLuckyManyDrawMarketText.visibility = View.INVISIBLE
        binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.visibility =
            View.VISIBLE
        binding.libUserActivityIntegralLuckyDrawGoingClickAnimBookTurnFly.startAnimation()
        if (drawAction != DrawActionType.ONE) {
            showDrawAnim()
        }
    }


    /**
     * 三个抽奖按钮隐藏动画
     */
    private fun hideButtonAnim() {
        val durationTime = 200L

        Handler(Looper.getMainLooper()).postDelayed({
            showLoadSecondPhaseAnim()
        }, durationTime)

        binding.libUserActivityIntegralLuckyThreeDrawContainer.apply {
            if (visibility == View.VISIBLE) {
                startAnimation(
                    AlphaAnimation(
                        1f, 0f
                    ).apply {
                        duration = durationTime
                    })
            }
        }
        binding.libUserActivityIntegralLuckyOnceDrawContainer.apply {
            if (visibility == View.VISIBLE) {
                startAnimation(
                    AlphaAnimation(
                        1f, 0f
                    ).apply {
                        duration = durationTime
                    })
            }
        }
        binding.libUserActivityIntegralLuckyTenDrawContainer.apply {
            if (visibility == View.VISIBLE) {
                startAnimation(
                    AlphaAnimation(
                        1f, 0f
                    ).apply {
                        duration = durationTime
                    })
            }
        }
    }


    /**
     * 初始化标题
     */
    private fun initTitleView() {
        binding.libUserActivityIntegralLuckyDrawTitle.apply {
            setTitleLeft(0)
            setStateBarVisible(View.GONE)
            setBgColor(Color.parseColor("#00000000"))
            setTitleContent(
                contentStr = "积分抽奖活动",
                contentColor = Color.parseColor("#000000"),
                fontSize = 18f
            )
            setTitleRightStr(
                content = "中奖记录",
                textColor = Color.parseColor("#000000"),
                fontSize = 14f
            )
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> finish()
                    NormalTitleView.CLICK_RIGHT -> {
                        // 中奖记录按钮
                        ARouter.getInstance().build(Router.ActivityScope.luckyDrawRecordsActivity)
                            .navigation()
                    }
                }
            }
        }
    }

    /**
     * 根据后台文案更新标题文案
     */
    private fun updateTitle(title: String, titleRight: String) {
        binding.libUserActivityIntegralLuckyDrawTitle.setTitleContent(
            contentStr = title,
            contentColor = Color.parseColor("#000000"),
            fontSize = 18f
        )
        binding.libUserActivityIntegralLuckyDrawTitle.setTitleRightStr(
            content = titleRight,
            textColor = Color.parseColor("#000000"),
            fontSize = 14f
        )
    }

    private fun initView() {
        binding.libUserActivityIntegralLuckyDrawLuckyRule.setRepeatClickListener {
            // 活动规则按钮，跳转规则框
            activityDetailBean?.base?.let {
                IntegralLuckyDrawRuleDialog(it).show(supportFragmentManager, null)
            }
        }
        binding.libUserActivityIntegralLuckyDrawActionActJackpotReadme.setRepeatClickListener {
            // 中奖概率说明按钮，跳转规则框
            activityDetailBean?.base?.let {
                IntegralLuckyDrawRuleDialog(it).show(
                    supportFragmentManager,
                    null
                )
            }
        }
    }

    /**
     * 更新页面
     */
    private fun updateUI(detailBean: LuckyDrawDetailResponse.DataBean) {
        activityDetailBean = detailBean
        val detailBaseBean = detailBean.base
        val detailPrizeBeans = detailBean.prizeList
        val detailAdvBeans = detailBean.bannerList

        detailBaseBean?.let { updateBaseUI(it) }
        detailPrizeBeans?.let { updatePrizeUI(it) }
        detailAdvBeans?.let { updateAdvertUI(it) }
    }

    /**
     * 更新基础信息界面
     */
    private fun updateBaseUI(baseBean: LuckyDrawDetailResponse.BaseBean) {
        //基础信息
        val activityName = baseBean.name

        shareTitle = baseBean.shareMainTitle
        shareSubTitle = baseBean.shareSubtitles
        sharePicture = baseBean.sharePicturesUrl

        baseBean.startTime.convertToTimestamp().let { convertStamp2Date(it) }

        binding.libUserActivityIntegralLuckyOnceDrawCount.text = baseBean.integralExpendVal

        // 积分抽奖 三/十连抽逻辑
        if (baseBean.threeIntegralExpendVal.isNullOrEmpty()) {
            binding.libUserActivityIntegralLuckyThreeDrawContainer.visibility = View.GONE
        } else {
            binding.libUserActivityIntegralLuckyThreeDrawCount.text = baseBean.threeIntegralExpendVal
            binding.libUserActivityIntegralLuckyThreeDrawContainer.visibility = View.VISIBLE
        }
        if (baseBean.tenIntegralExpendVal.isNullOrEmpty()) {
            binding.libUserActivityIntegralLuckyTenDrawContainer.visibility = View.GONE
        } else {
            binding.libUserActivityIntegralLuckyTenDrawCount.text = baseBean.tenIntegralExpendVal
            binding.libUserActivityIntegralLuckyTenDrawContainer.visibility = View.VISIBLE
        }

        if (baseBean.tenConsecutiveMarketingCopywriting.isNotEmpty()) {
            isShowTenDrawCopy = true
            binding.libUserActivityIntegralLuckyManyDrawMarketText.apply {
                text = baseBean.tenConsecutiveMarketingCopywriting
                visibility = if (binding.libUserActivityIntegralLuckyTenDrawContainer.visibility == View.GONE) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        }
        if (binding.libUserActivityIntegralLuckyThreeDrawContainer.visibility == View.GONE &&
            binding.libUserActivityIntegralLuckyTenDrawContainer.visibility == View.VISIBLE
        ) {
            /* 单抽和十连抽 */
            binding.libUserActivityIntegralLuckyOnceDrawContainer.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.topToTop = LayoutParams.PARENT_ID
                mLayoutParams.leftToLeft = LayoutParams.PARENT_ID
                mLayoutParams.rightToLeft = binding.libUserActivityIntegralLuckyTenDrawContainer.id
                mLayoutParams.rightToRight = LayoutParams.UNSET
                mLayoutParams.setMargins(0, 77f.roundPx(), 0, 0)
                mLayoutParams.horizontalChainStyle = LayoutParams.CHAIN_PACKED
                layoutParams = mLayoutParams
            }
            binding.libUserActivityIntegralLuckyTenDrawContainer.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.topToTop = binding.libUserActivityIntegralLuckyOnceDrawContainer.id
                mLayoutParams.rightToRight = LayoutParams.PARENT_ID
                mLayoutParams.leftToRight = binding.libUserActivityIntegralLuckyOnceDrawContainer.id
                mLayoutParams.bottomToBottom = LayoutParams.UNSET
                mLayoutParams.setMargins(0, 0, 0, 0)
                layoutParams = mLayoutParams
            }
        } else if (binding.libUserActivityIntegralLuckyThreeDrawContainer.visibility == View.VISIBLE &&
            binding.libUserActivityIntegralLuckyTenDrawContainer.visibility == View.GONE
        ) {
            /* 单抽和三连抽 */
            binding.libUserActivityIntegralLuckyOnceDrawContainer.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.topToTop = LayoutParams.PARENT_ID
                mLayoutParams.leftToLeft = LayoutParams.PARENT_ID
                mLayoutParams.rightToLeft = binding.libUserActivityIntegralLuckyThreeDrawContainer.id
                mLayoutParams.rightToRight = LayoutParams.UNSET
                mLayoutParams.setMargins(0, 77f.roundPx(), 0, 0)
                mLayoutParams.horizontalChainStyle = LayoutParams.CHAIN_PACKED
                layoutParams = mLayoutParams
            }
            binding.libUserActivityIntegralLuckyThreeDrawContainer.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.leftToLeft = LayoutParams.UNSET
                mLayoutParams.rightToLeft = LayoutParams.UNSET
                mLayoutParams.topToBottom = LayoutParams.UNSET
                mLayoutParams.topToTop = binding.libUserActivityIntegralLuckyOnceDrawContainer.id
                mLayoutParams.rightToRight = LayoutParams.PARENT_ID
                mLayoutParams.leftToRight = binding.libUserActivityIntegralLuckyOnceDrawContainer.id
                mLayoutParams.setMargins(0, 0, 0, 0)
                layoutParams = mLayoutParams
            }
        } else if (binding.libUserActivityIntegralLuckyThreeDrawContainer.visibility == View.GONE &&
            binding.libUserActivityIntegralLuckyTenDrawContainer.visibility == View.GONE
        ) {
            /* 单抽 */
            binding.libUserActivityIntegralLuckyOnceDrawContainer.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.topToTop = LayoutParams.PARENT_ID
                mLayoutParams.leftToLeft = LayoutParams.PARENT_ID
                mLayoutParams.rightToRight = LayoutParams.PARENT_ID
                mLayoutParams.setMargins(0, 77f.roundPx(), 0, 0)
                layoutParams = mLayoutParams
            }
        }
        val startFormatTime = baseBean.startTime.convertToTimestamp().let { convertStamp2Date(it) }
        val endFormatTime = baseBean.endTime?.convertToTimestamp()
            ?.let { convertStamp2Date(it) }
        val activityTime = "$startFormatTime - $endFormatTime"
        //参与次数和参与次数限制数 都不为零时展示次数限制
        if (baseBean.isShow) {
            binding.libUserActivityIntegralLuckyDrawActionActIntegralUse.visibility = View.VISIBLE
            val countPercent = "${baseBean.participateCount}/${baseBean.joinCount}"
            val limitCountDate = when (baseBean.joinCountTimeLimitWay?.value) {
                "WEEK" -> {
                    "本周已参与"
                }

                "MONTH" -> {
                    "本月已参与"
                }

                else -> {
                    "本日已参与"
                }
            }
            binding.libUserActivityIntegralLuckyDrawActionActUseCount.text = " $countPercent "
            binding.libUserActivityIntegralLuckyDrawActionActUseCount1.text = limitCountDate
        } else {
            binding.libUserActivityIntegralLuckyDrawActionActIntegralUse.visibility = View.INVISIBLE
        }

        val activityStatus = baseBean.activityStatus?.value
        updateTitle(title = activityName, titleRight = "中奖记录")
        binding.libUserActivityIntegralLuckyDrawDateVal.text = activityTime

        binding.libUserActivityIntegralLuckyDrawActionActNotStart.visibility = View.GONE
        binding.libUserActivityIntegralLuckyDrawActionActEnd.visibility = View.GONE
        binding.libUserActivityIntegralLuckyDrawActionActProcessing.visibility = View.GONE
        when (activityStatus) {
            "NOT_START" -> {
                binding.libUserActivityIntegralLuckyDrawActionActNotStart.visibility = View.VISIBLE
            }

            "PROCESSING" -> {
                binding.libUserActivityIntegralLuckyDrawActionActProcessing.visibility =
                    View.VISIBLE
            }

            "OVER" -> {
                binding.libUserActivityIntegralLuckyDrawActionActEnd.visibility = View.VISIBLE
            }
        }

    }


    /**
     * 奖池列表界面
     */
    private fun updatePrizeUI(prizeBeans: MutableList<LuckyDrawDetailResponse.PrizeBean>) {
        if (prizeBeans.size <= 6) {
            //6个及一下的处理
            binding.libUserActivityIntegralLuckyDrawActionActJackpotLess.visibility = View.VISIBLE
            binding.libUserActivityIntegralLuckyDrawActionActJackpotRecyclerView.visibility =
                View.GONE

            val row1Beans = mutableListOf<LuckyDrawDetailResponse.PrizeBean>()
            val row2Beans = mutableListOf<LuckyDrawDetailResponse.PrizeBean>()
            prizeBeans.forEachIndexed { index, prizeBean ->
                if (index < 3) {
                    row1Beans.add(prizeBean)
                } else {
                    row2Beans.add(prizeBean)
                }
            }

            //row 1
            binding.libUserActivityIntegralLuckyDrawActionActJackpotLess1.dealDataShow(
                prizeBeans = row1Beans,
                supportFragmentManager = supportFragmentManager
            )
            //row 2
            binding.libUserActivityIntegralLuckyDrawActionActJackpotLess2.dealDataShow(
                prizeBeans = row2Beans,
                supportFragmentManager = supportFragmentManager
            )
        } else {
            //大于6个的处理
            binding.libUserActivityIntegralLuckyDrawActionActJackpotLess.visibility = View.GONE
            binding.libUserActivityIntegralLuckyDrawActionActJackpotRecyclerView.visibility =
                View.VISIBLE

            binding.libUserActivityIntegralLuckyDrawActionActJackpotRecyclerView.apply {
                val layoutManager = StaggeredGridLayoutManager(2, RecyclerView.HORIZONTAL)
                this.layoutManager = layoutManager
                this.adapter = mAdapter

                addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        val currentPosition = parent.getChildAdapterPosition(view)
                        val totalCount = mAdapter.getCount()
                        val index = currentPosition % totalCount
                        if (totalCount % 2 == 0) {
                            if (index == totalCount - 2 || index == totalCount - 1) {
                                outRect.right = 100f.roundPx()
                            } else {
                                outRect.right = 0f.roundPx()
                            }
                        }
                        outRect.bottom = 11f.roundPx()
                    }
                })
                start()
            }


            //数组前6进行重新排序
            val newArrayList = arrayListOf<LuckyDrawDetailResponse.PrizeBean>()
            newArrayList.add(prizeBeans[0])
            newArrayList.add(prizeBeans[3])
            newArrayList.add(prizeBeans[1])
            newArrayList.add(prizeBeans[4])
            newArrayList.add(prizeBeans[2])
            newArrayList.add(prizeBeans[5])
            prizeBeans.removeAll(newArrayList)
            newArrayList.addAll(prizeBeans)
            mAdapter.updateDate(
                prizeBeans = newArrayList,
                supportFragmentManager = supportFragmentManager
            )
        }
    }

    /**
     * 中奖滚动播报区
     */
    private fun updateRollUI(recordCarouselBeans: MutableList<LuckyDrawRecordResponse.DataBean>) {
        if (recordCarouselBeans.size == 0) {
            binding.libUserActivityIntegralLuckyDrawActionActJackpotWin.visibility = View.GONE
            return
        }

        binding.libUserActivityIntegralLuckyDrawActionActJackpotWin.visibility = View.VISIBLE

        binding.libUserActivityIntegralLuckyDrawActionActJackpotLuckyRollRecyclerView.apply {
            val layoutManager = LinearLayoutManager(this@IntegralLuckyDrawActivity)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            this.layoutManager = layoutManager
            this.adapter = IntegralLuckDrawJackpotRollAdapter(recordCarouselBeans)
        }
    }

    /**
     * 广告Banner区（为你推荐）
     */
    private fun updateAdvertUI(advertBeans: MutableList<LuckyDrawDetailResponse.AdvBean>) {
        when (advertBeans.size) {
            0 -> {
                binding.libUserActivityIntegralLuckyDrawActionActAdBanner.visibility = View.GONE
            }

            1 -> {
                // 广告区域（单图）
                binding.libUserActivityIntegralLuckyDrawActionActAdBannerBg.layoutParams.apply {
                    (15).roundPx().also { (this as LayoutParams).topMargin = it }
                    (133).roundPx().also { (this as LayoutParams).height = it }
                }
                val advertBean = advertBeans[0]
                val imageUrl = advertBean.imgUrl

                binding.libUserActivityIntegralLuckyDrawActionActAdBanner.visibility = View.VISIBLE
                binding.libUserActivityIntegralLuckyDrawActionActAd1.visibility = View.GONE
                binding.libUserActivityIntegralLuckyDrawActionActAd2.visibility = View.GONE
                binding.libUserActivityIntegralLuckyDrawActionActAd3.visibility = View.VISIBLE

                binding.libUserActivityIntegralLuckyDrawActionActAd3Image.loadSrcImage(
                    url = imageUrl ?: "",
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle
                )

                binding.libUserActivityIntegralLuckyDrawActionActAd3Image.loadSrcImage(
                    url = imageUrl ?: "",
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                )

                binding.libUserActivityIntegralLuckyDrawActionActAd3.setRepeatClickListener {
                    jumpNewAction(
                        linkType = advertBean.linkType ?: "",
                        skipValue = advertBean.targetVal,
                        subSkipType = advertBean.targetSubVal,
                        skipName = advertBean.name,
                        sourceName = "积分抽奖"
                    )
                }
            }

            else -> {
                // 广告区域（双图）
                val advertBean0 = advertBeans[0]
                val imageUrl0 = advertBean0.imgUrl

                val advertBean1 = advertBeans[1]
                val imageUrl1 = advertBean1.imgUrl

                binding.libUserActivityIntegralLuckyDrawActionActAdBanner.visibility = View.VISIBLE
                binding.libUserActivityIntegralLuckyDrawActionActAd1.visibility = View.VISIBLE
                binding.libUserActivityIntegralLuckyDrawActionActAd2.visibility = View.VISIBLE
                binding.libUserActivityIntegralLuckyDrawActionActAd3.visibility = View.GONE

                binding.libUserActivityIntegralLuckyDrawActionActAd1Image.loadSrcImage(
                    url = imageUrl0 ?: "",
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                )

                binding.libUserActivityIntegralLuckyDrawActionActAd2Image.loadSrcImage(
                    url = imageUrl1 ?: "",
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                )

                binding.libUserActivityIntegralLuckyDrawActionActAd1.setRepeatClickListener {
                    jumpNewAction(
                        linkType = advertBean0.linkType ?: "",
                        skipValue = advertBean0.targetVal,
                        subSkipType = advertBean0.targetSubVal,
                        skipName = advertBean0.name,
                        sourceName = "积分抽奖"
                    )
                }
                binding.libUserActivityIntegralLuckyDrawActionActAd2.setRepeatClickListener {
                    jumpNewAction(
                        linkType = advertBean1.linkType ?: "",
                        skipValue = advertBean1.targetVal,
                        subSkipType = advertBean1.targetSubVal,
                        skipName = advertBean1.name,
                        sourceName = "积分抽奖"
                    )
                }
            }
        }
    }

    /**
     * 获取默认地址信息
     */
    private fun getDefaultAddressBean(addressBeans: MutableList<UserAddressListResponseX.DataBean>): UserAddressListResponseX.DataBean? {
        var defaultAddressBean: UserAddressListResponseX.DataBean? = null
        addressBeans.forEach { bean ->
            if (bean.isDefault == 1) {
                defaultAddressBean = bean
                return@forEach
            }
        }
        if (defaultAddressBean == null && addressBeans.size > 0) {
            defaultAddressBean = addressBeans[0]
        }

        return defaultAddressBean
    }

    private fun convertStamp2Date(stamp: Long): String {
        val sdf = SimpleDateFormat("yyyy.MM.dd HH:mm")
        sdf.timeZone = TimeZone.getTimeZone("GMT+8:00")
        val date = Date(stamp)
        return sdf.format(date)
    }

    /**
     * 分享
     */
    private fun share() {
        ShareNaviBarDialog(assembleShareObject(), true, this).apply {
            isPosterShow = false
            open()
        }
    }

    /**
     * 包装分享数据
     */
    private fun assembleShareObject(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(this, R.mipmap.lib_share_ic_integral_lucky_draw_square_share_cover)
        return ShareObject(
            stype = ShareEnum.SourceType.INTEGRAL_LUCKY_DRAW,
            qrUrl = "",
            linkUrl = "",
            normalObject = ShareObject.NormalObject(
                title = shareTitle.ifEmpty { "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！" },
                desc = shareSubTitle.ifEmpty { "点击立即参与活动" },
                coverUrl = sharePicture,
                bitmaps = null,
                imageUrls = null,
            ),
            linkObject = ShareObject.LinkObject(
                wechatTitle = shareTitle.ifEmpty { "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！" },
                momentsTitle = shareTitle.ifEmpty { "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！" },
                weiboTitle = shareTitle.ifEmpty { "积分抽奖活动上线！奖品丰厚，快来看看你的运气吧！" },
                desc = shareSubTitle.ifEmpty { "西西弗APP专属，点击立即参与活动" },
                linkUrl = getIntegralDrawLuckyProtocol(activityId),
                coverUrl = sharePicture,
                coverBt = mCoverBitmap,
            ),
            personalLetterObject = ShareObject.PersonalLetterObject(
                type = ShareObject.MessageType.SpecialGuard,
                artwork = null,
                width = 0.0,
                height = 0.0,
                specialObject = ShareObject.SpecialObject(
                    type = ShareObject.SpecialType.IntegralLuckyDraw.type,
                    activityId = activityId,
                    title = shareTitle.ifEmpty { "积分抽奖活动上线！奖品丰厚！" },
                    description = shareSubTitle.ifEmpty { "点击立即参与活动！" },
                    coverImageUrl = sharePicture
                )
            )
        )
    }

    /**
     * 同步活动详情与滚动记录数据
     */
    private fun syncRequest() {
        //获取积分
        val integralBean = lifecycleScope.async {
            with(userViewModel.getUserIntegralStatisticsWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        //活动详情
        val activityDetailBean = lifecycleScope.async {
            with(userViewModel.luckyDrawDetailWithoutSchedule(activityId)) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data == null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        val rollBean = lifecycleScope.async {
            with(userViewModel.luckyDrawRecord2CarouselWithoutSchedule(activityId)) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data == null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        lifecycleScope.launch {
            val integralEntity = integralBean.await()
            val activityDetailEntity = activityDetailBean.await()
            val rollsEntity = rollBean.await()
            withContext(Dispatchers.Main) {
                val activityBaseInfo = activityDetailEntity?.base
                val prizeCount = activityDetailEntity?.prizeList?.size ?: 0
                val advCount = activityDetailEntity?.bannerList?.size ?: 0
                val rollCount = rollsEntity?.size ?: 0
                if (activityBaseInfo == null && prizeCount == 0 && advCount == 0 && rollCount == 0) {
                    //数据为空(活动详情空页面)
                    onFailed(FailedView.V2_NO_DATA)
                } else {
                    //有数据加载
                    activityDetailEntity?.let { updateUI(it) }
                    rollsEntity?.let { updateRollUI(it) }
                    integralEntity?.let {
                        //展示我的总积分
                        binding.libUserActivityIntegralLuckyDrawActionActIntegralVal.text = String.format("%.2f ", it.validAmount)
                    }
                    onFailed(FailedView.FAILED_NORMAL)
                }
            }
        }
    }


    /**
     * 获取用户积分进行界面刷新
     */
    private fun getUserIntegral() {
        userViewModel.getUserIntegralStatistics().observe(this) {
            it?.response?.let { res ->
                binding.libUserActivityIntegralLuckyDrawActionActIntegralVal.text = String.format("%.2f", res.data.validAmount)
            }
        }
    }

    /**
     * 请求地址列表
     */
    private fun requestAddresses() {
        addressViewModel.userAddressList().observe(this) {
            if (it.response?.data == null || it.response?.data?.size == 0) {
                defaultAddressBean = null
                return@observe
            }

            val addressBeans: MutableList<UserAddressListResponseX.DataBean> =
                it.response?.data ?: mutableListOf()

            defaultAddressBean = getDefaultAddressBean(addressBeans)
        }
    }

    /**
     * 抽奖请求
     */
    private fun requestLuckyDrawPrize(againToken: String? = null) {
        showLoading()
        val request = UserLuckyDrawPrizeRequest(activityId = activityId, againToken = againToken, lotteryDrawAction = drawAction?.name)
        userViewModel.luckyDrawPrize(request).observe(this) {
            dismissLoading()
            // 处理抽奖逻辑
            if (it.response != null) {
                val message = it.response?.message
                var drawBean = delDrawData(it.response?.data)
                if (drawBean != null) {
                    productViewModel.notifyShareSuccess(NotifyShareSuccessRequest(integralTaskType = 5)).observe(this) {
                        EventBus.getDefault().post(ShareSuccessEvent())
                    }

                    //showLoadSecondPhaseAnim()
                    hideButtonAnim()
                    val participateCount = drawBean.participateCount
                    val countPercent = binding.libUserActivityIntegralLuckyDrawActionActUseCount.text.toString()
                    binding.libUserActivityIntegralLuckyDrawActionActUseCount.text = countPercent.replaceBefore("/", "$participateCount")

                    if (drawAction == DrawActionType.ONE && drawBean.prizeInfos.size > 0) {
                        drawBean = drawBean.prizeInfos[0]
                    }
                    prizeDialog = when (drawAction) {
                        DrawActionType.ONE -> if (!drawBean.hasHit) {
                            // 谢谢参与
                            IntegralLuckyDrawGoingThanksDialog(mDrawBean = drawBean)
                        } else if (drawBean.prizeType?.value == "REAL" || drawBean.prizeType?.value == "CUSTOM") {
                            //自定义奖品、实物奖品
                            IntegralLuckyDrawGoingEntityDialog(
                                mLuckyDrawBean = drawBean,
                                mDefaultAddressBean = defaultAddressBean
                            )
                        } else if (drawBean.prizeType?.value == "AGAIN") {
                            //再抽一次
                            IntegralLuckyDrawGoingOnceAgainDialog(againToken = drawBean.againToken) { againToken, type ->
                                if (type == 0) {
                                    // 放弃再抽一次
                                    requestLuckyDrawPrizeCancel(againToken = againToken)
                                } else {
                                    // 执行再抽一次奖
                                    requestLuckyDrawPrize(againToken = againToken)
                                }
                            }
                        } else {
                            //虚拟奖品
                            IntegralLuckyDrawGoingFictitiousDialog(mDrawBean = drawBean)
                        }

                        else -> IntegralLuckyDrawGoingMoreDialog(mDrawBean = drawBean.prizeInfos)
                    }
                } else if (message != null && "" != message) {
                    binding.libUserActivityIntegralLuckyDrawGoingNormal.isEnabled = true
                    toast(it.response?.message)
                }
                if (!isSupportAnim) {
                    //直接显示中奖弹窗
                    prizeDialog?.show(supportFragmentManager, null)
                }
            } else if (it.errorResponse != null) {
                binding.libUserActivityIntegralLuckyDrawGoingNormal.isEnabled = true
                val message = it.errorResponse?.errorMessage ?: ""
                val code = it.errorResponse?.errorType

                if ("" != message) {
                    toast(message)
                }
                if (code == 401 || code == 403) {
                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(
                        String.format(
                            "%d",
                            code
                        )
                    )
                }
            }
        }
    }


    /**
     * 处理数据
     */
    private fun delDrawData(data: LuckyDrawResponse.DataBean?): LuckyDrawResponse.DataBean? {
        data?.let {
            for (item in it.prizeInfos) {
                item.hasHit = it.hasHit
                item.participateCount = it.participateCount
                item.hitShow = it.hitShow
            }
        }
        return data
    }

    /**
     * 放弃再抽一次
     */
    private fun requestLuckyDrawPrizeCancel(againToken: String) {
        userViewModel.luckyDrawPrizeCancel(againToken)
            .observe(this) {
                //取消完成
            }

    }

    private fun initFailed() {
        binding.libUserActivityIntegralLuckyDrawFail.setRefreshShow(true)
        binding.libUserActivityIntegralLuckyDrawFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                //重新请求数据（更新）
                requestRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            //没有网络 FailedView.FAILED_NORMAL
            onFailed(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            //有网
            requestAddresses()
            syncRequest()
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libUserActivityIntegralLuckyDrawFail.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            binding.libUserActivityIntegralLuckyDrawFail.setFailedType(failType)
        }
    }
}
