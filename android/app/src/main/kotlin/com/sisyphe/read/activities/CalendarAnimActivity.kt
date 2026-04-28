package com.sisyphe.read.activities

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewTreeObserver.OnPreDrawListener
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.view.CommentInputView
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.CalendarLightEvent
import com.sisyphe.framework.event.ClickCalendarExpandTextEvent
import com.sisyphe.framework.event.EntranceCalendarEvent
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.event.NoTouchCalendarEvent
import com.sisyphe.framework.event.OpenCalendarBoxEvent
import com.sisyphe.framework.event.OpenTreasureBoxEvent
import com.sisyphe.framework.event.SendCloseCalendarAnimEvent
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.pojo.response.CalendarAnimActivityAllConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimGuideConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.read.activities.delegate.CalendarAnimActivityDelegate
import com.sisyphe.read.activities.delegate.ICalendarAnimActivityLauncher
import com.sisyphe.read.activities.dialog.CalendarAnimCommentDialog
import com.sisyphe.read.activities.dialog.CalendarBadEasterEggDialog
import com.sisyphe.read.activities.dialog.CalendarEasterEggDialog
import com.sisyphe.read.activities.dialog.CalendarSeries
import com.sisyphe.read.activities.dialog.CalendarTimeMachineDialog
import com.sisyphe.mobile.databinding.LibReadActivityNativeAnimCalendarBinding
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import com.sisyphe.read.utils.CalendarUtils
import com.sisyphe.read.view.CalendarAnimActionBarView
import com.sisyphe.read.view.CalendarAnimView
import com.sisyphe.read.view.SolarCalenderView
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.calculateAxis
import com.sisyphe.toolkit.roundPx
import com.sobot.chat.camera.util.FileUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Route(path = Router.ActivityScope.calendarActivity, name = "新版原生动画阅历")
@AndroidEntryPoint
class CalendarAnimActivity : AppCompatActivity(), ICalendarAnimActivityLauncher,
    CoroutineScope by MainScope() {

    private lateinit var mBinding: LibReadActivityNativeAnimCalendarBinding

    private var bottomSheetBehavior: BottomSheetBehavior<View>? = null

    /**
     * 逻辑代理类
     */
    private val delegate by lazy { CalendarAnimActivityDelegate(this, this) }

    /**
     * 阅历日期（该字段扫码触发跳转生效）
     */
    @Autowired(name = CommonConstant.BundleKey.CALENDAR_DATE)
    @JvmField
    var calendarDate: String = ""

    /**
     * 阅历类型（该字段扫码触发跳转生效） 1 普通； 2 龙版
     */
    @Autowired(name = CommonConstant.BundleKey.CALENDAR_TYPE)
    @JvmField
    var calendarType: Int = 0

    /**
     * 是否由扫码唤起
     */
    @Autowired(name = CommonConstant.BundleKey.CALENDAR_IS_FROM_SCANNER)
    @JvmField
    var launchByScanner: Boolean = false

    /**
     * 是否是今天
     */
    @Autowired(name = CommonConstant.BundleKey.IS_TODAY)
    @JvmField
    var isToday: Boolean = true

    /**
     * 是否是今天
     */
    @Autowired(name = CommonConstant.BundleKey.IS_THIS_YEAR)
    @JvmField
    var isThisYear: Boolean = true

    /**
     * 是否有彩蛋
     */
    @Autowired(name = CommonConstant.BundleKey.HAS_EASTER_EGG)
    @JvmField
    var hasEasterEgg: Boolean = false

    /**
     * 是否展开评论
     */
    @Autowired(name = CommonConstant.BundleKey.IS_OPEN_COMMENT)
    @JvmField
    var isOpenComment: Boolean = false

    /**
     * 当前选择的数据
     */
    private var mCalendarEntity: CalendarListResponse.CalendarEntity? = null

    /**
     * ui类型  ,true标准版  false 生肖版
     */
    private var mIsNormUi = true

    /**
     * 折叠屏幕后顶部动画布局高度
     */
    private var topAnimViewHeight = 100f.roundPx()

    /**
     * 折叠屏幕后顶部动画布局距离顶部高度
     */
    private var topAnimViewMarginTop = 34f.roundPx()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = LibReadActivityNativeAnimCalendarBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        statusBarDarkModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        Poseidon.putLong(
            CommonConstant.SpKey.CALENDAR_NOTICE_CANCEL_TIME,
            System.currentTimeMillis()
        )
        EventBus.getDefault().postSticky(EntranceCalendarEvent())

        if (YearJudgmentManage.isNewYear) {
            calendarType = 1
        }

        mBinding.libReadActivityNativeAnimCalendarActionBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }
        mBinding.libReadActivityNativeAnimCalendarTabbarParent.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }
        cleanFile()

        if (isToday) {
            /* 此处需要加上当前calendarDate和当前calendarType是否显示过欢迎弹窗 */
            if (hasEasterEgg) {
                /* 扫码进入阅历判断如果是今天并且有隐藏福利时才显示解锁页面 */
                when (calendarType) {
                    1 -> {
                        delegate.openCalendarWelcomeDialog(CalendarSeries.NORMAL)
                    }

                    2 -> {
                        delegate.openCalendarWelcomeDialog(CalendarSeries.DRAGON)
                    }
                }
            } else {
                /* 没有隐藏福利时不显示走正常逻辑 */
                initView()
            }
        } else if (isThisYear) {
            /* 扫码进入发现不是今天但是今年则将时间重置到今天 */
            when (isTimeCorrect(calendarDate)) {
                CalendarTimeMachineDialog.CalendarTime.PAST -> {
                    delegate.openCalendarTimeMachineDialog(CalendarTimeMachineDialog.CalendarTime.PAST)
                }

                CalendarTimeMachineDialog.CalendarTime.FUTURE -> {
                    delegate.openCalendarTimeMachineDialog(CalendarTimeMachineDialog.CalendarTime.FUTURE)
                }

                else -> {
                    /* 当判断日期出错则走正常逻辑 */
                    initView()
                }
            }
        } else {
            when (val calendarTime = isTimeCorrect(calendarDate)) {
                CalendarTimeMachineDialog.CalendarTime.PAST -> {
                    delegate.openCalendarTimeMachineDialog(calendarTime)
                }

                CalendarTimeMachineDialog.CalendarTime.FUTURE -> {
                    delegate.openCalendarTimeMachineDialog(calendarTime)
                }

                else -> {
                    initView()
                }
            }

            calendarDate = ""
        }
    }

    /**
     * 判断时间是否合理
     */
    private fun isTimeCorrect(calendarDate: String): CalendarTimeMachineDialog.CalendarTime? {
        val mChooseTodayTimestamp = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(calendarDate)!!.time
        } catch (e: Exception) {
            0L
        }
        //从扫一扫进入
        if (mChooseTodayTimestamp != 0L) {
            //扫一扫进入的合理时间
            val startTime = "2024-01-01 00:00:00"
            val startTimeL = CalendarUtils.timeStringToLong(startTime)
            val localTimestamp =
                Poseidon.getLong(CommonConstant.SpKey.CALENDAR_CONFIG_TIMESTAMP, 0L)
            val endTimeL = if (0L == localTimestamp) {
                System.currentTimeMillis() - Poseidon.getLong(
                    CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
                    0L
                )
            } else {
                localTimestamp
            }
            return if (mChooseTodayTimestamp < startTimeL) {
                this.calendarDate = ""
                CalendarTimeMachineDialog.CalendarTime.PAST
            } else if (mChooseTodayTimestamp >= endTimeL) {
                this.calendarDate = ""
                CalendarTimeMachineDialog.CalendarTime.FUTURE
            } else {
                null
            }
        }
        return null
    }

    private var mHandler = Handler(Looper.getMainLooper())
    private var mRunnable = Runnable {
        mCalendarEntity?.id?.let { initCommentsData(it) }
    }

    private fun initView() {
        mBinding.libReadActivityNativeAnimCalendarActionBar.getNavBack().setOnClickListener {
            this.finish()
        }

        mBinding.libReadActivityNativeAnimCalendarView.setCalenderChooseListener(object :
            CalendarAnimView.ChooseDataListener {
            override fun onPageSelect(
                nowChoosePosition: Int,
                lastChoosePosition: Int,
                isChooseCurrentDay: Boolean
            ) {
                mBinding.libReadActivityNativeAnimCalendarActionBar.isShowBackToday(
                    isChooseCurrentDay
                )
            }

            override fun onChooseCalendarData(
                data: CalendarListResponse.CalendarEntity,
                isTomorrow: Boolean
            ) {
                mCalendarEntity = data
                mBinding.libReadActivityNativeAnimCalendarSmall.setData(data, calendarType)
                mBinding.libReadActivityNativeAnimCalendarSmall.setShareBlock {
                    mBinding.libReadActivityNativeAnimCalendarActionBar.getShareButton()
                        .performClick()
                }
                if (isTomorrow) {
                    CalendarAnimConfigUtils.setCommentShowOrHideAnim(
                        mBinding.libReadActivityNativeAnimCalendarCommentInput,
                        mBinding.libReadActivityNativeAnimCalendarSlide,
                        false
                    )
                    mBinding.libReadActivityNativeAnimCalendarActionBar.setShareEnable(false)
                } else {
                    if (mBinding.libReadActivityNativeAnimCalendarCommentInput.visibility == View.GONE || mBinding.libReadActivityNativeAnimCalendarSlide.visibility == View.GONE) {
                        CalendarAnimConfigUtils.setCommentShowOrHideAnim(
                            mBinding.libReadActivityNativeAnimCalendarCommentInput,
                            mBinding.libReadActivityNativeAnimCalendarSlide,
                            true
                        )
                    }
                    mBinding.libReadActivityNativeAnimCalendarActionBar.setShareEnable(true)
                }
                mBinding.libReadActivityNativeAnimCalendarCommentInput.apply {
                    setDefaultHintContent(data.commentInputBoxGuide ?: "说下你的想法吧")
                }
                setCommentHeight(data)

                mHandler.removeCallbacks(mRunnable)
                mHandler.postDelayed(mRunnable, 800)
            }

            override fun firstRequestData(data: Long) {
                trackLambda("CalendarPageView") {
                    buildJsonObject {
                        put(
                            "CalendarDate",
                            SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(data)
                        )
                    }
                }
            }

            override fun closeCalendarView() {
                mBinding.libReadActivityNativeAnimCalendarSolar.animateHideDatePicker()
            }

            override fun hideFeedback(data: CalendarListResponse.CalendarEntity) {
                setCommentHeight(data)
            }

            override fun skeletonHide() {
                if (isOpenComment) {
                    isOpenComment = false
                    mBinding.libReadActivityNativeAnimCalendarBottomViewTwo.performClick()
                }
            }

            override fun viewpagerSelectedDone(
                data: CalendarListResponse.CalendarEntity,
                isFirst: Boolean
            ) {
                if (isFirst) {
                    initCommentsData(data.id)
                }
            }
        })

        mBinding.libReadActivityNativeAnimCalendarActionBar.getBackTodayIcon().setOnClickListener {
            mBinding.libReadActivityNativeAnimCalendarView.setBackToday()
        }

        //防止点击事件透传
        mBinding.libReadActivityNativeAnimCalendarUnClickLayout.setOnClickListener {

        }

        mBinding.libReadActivityNativeAnimCalendarUnClickBoxTopLayout.setOnClickListener {
            mBinding.libReadActivityNativeAnimCalendarView.notifyDataSetChangedButNoAnim()
            showOpenBox(false)
        }

        mBinding.libReadActivityNativeAnimCalendarUnClickBoxBottomLayout.setOnClickListener {
            mBinding.libReadActivityNativeAnimCalendarView.notifyDataSetChangedButNoAnim()
            showOpenBox(false)
        }

        //显示隐藏tabBar
        initTabBar()

        //日历控件初始化
        initSolarCalendar()

        //分享
        initShare()

        // 底部评论
        initBottomComment()

        //tabBar
        initActionBar()

        //确定主题风格
        if (!launchByScanner) {
            setThemeUi()
        } else {
            mBinding.libReadActivityNativeAnimCalendarTabbar.chooseIndex(calendarType != 2)
        }

        delegate.requestCalendarAnimActivityAllConfig()
        initMainCalendarView()

    }

    /**
     * 初始化评论数据
     */
    private fun initCommentsData(refId: String) {
        bindCommentInputData(refId)
        bindCommentData(refId)
    }

    /**
     * 设置默认主题风格
     * 切换后，用户下次进入以最后一次选择版本为准；需要将设置与用户关联，用户登出后默认显示标准版，登录后则显示用户设置后的版本
     */
    private fun setThemeUi() {
        val isNorm = Poseidon.getBoolean(CommonConstant.SpKey.IS_CALENDAR_ANIM_THEME_NORM, true)
        updateCalendarTheme(isNorm)
    }

    /**
     * 切换后，需要用户手动点击箭头收起开关；若用户没有收起切换时，便点击其它功能，则都是先收起切换
     * 为了点击任何区域都消失，增加了占位控件TabBarPlaceholder
     */
    private fun initTabBar() {
        mBinding.libReadActivityNativeAnimCalendarActionBar.setTabBarClickListener(object :
            CalendarAnimActionBarView.TabBarClickListener {
            override fun click() {
                if (mBinding.libReadActivityNativeAnimCalendarTabbarParent.visibility == View.VISIBLE) {
                    mBinding.libReadActivityNativeAnimCalendarActionBar.setOpenState(false)
                    mBinding.libReadActivityNativeAnimCalendarTabbarParent.visibility = View.GONE
                } else {
                    mBinding.libReadActivityNativeAnimCalendarActionBar.setOpenState(true)
                    mBinding.libReadActivityNativeAnimCalendarTabbarParent.visibility = View.VISIBLE
                    executeTabBarAnim(48.roundPx(), true)
                    mBinding.libReadActivityNativeAnimCalendarTabbar.resetUi()
                }
            }
        })

        mBinding.libReadActivityNativeAnimCalendarTabbarParent.setOnClickListener {
            mBinding.libReadActivityNativeAnimCalendarActionBar.setOpenState(false)
            mBinding.libReadActivityNativeAnimCalendarTabbarParent.visibility = View.GONE
            executeTabBarAnim(48.roundPx(), false)
        }
    }


    /**
     * tabbar动画
     */
    private fun executeTabBarAnim(height: Int, isAppear: Boolean) {
        CalendarAnimConfigUtils.startValueAnimator(object :
            CalendarAnimConfigUtils.ValueAnimatorListener {
            override fun value(value: Float) {
                if (isAppear) {
                    val top = height * value
                    setAnimCalendarViewMargin(top.toInt())
                } else {
                    val top = height - height * value
                    setAnimCalendarViewMargin(top.toInt())
                }
            }
        })
    }

    private fun setAnimCalendarViewMargin(float: Int) {
        val params =
            mBinding.libReadActivityNativeAnimCalendarView.layoutParams as ConstraintLayout.LayoutParams
        params.topMargin = float
        mBinding.libReadActivityNativeAnimCalendarView.layoutParams = params
    }

    private fun initActionBar() {
        mBinding.libReadActivityNativeAnimCalendarTabbar.setChangeListenerEvent {
            if (mIsNormUi == it) {
                return@setChangeListenerEvent
            }

            mIsNormUi = it
            calendarType = if (mIsNormUi) {
                1
            } else {
                2
            }
            mBinding.libReadActivityNativeAnimCalendarView.setIsNormUi(it)
            changeBackColor(it)
        }

        mBinding.libReadActivityNativeAnimCalendarActionBar.getNavIcon().setOnClickListener {
            this.finish()
        }

    }

    private var mHasShowFeedback: Boolean? = null

    /**
     * 动态设置评论高度
     */
    private fun setCommentHeight(data: CalendarListResponse.CalendarEntity) {
        val hasShowFeedback = data.hasShowFeedback
        mBinding.libReadActivityNativeAnimCalendarView.post {
            // 中间阅历高度
            val bottom = mBinding.libReadActivityNativeAnimCalendarView.bottom
            // 反馈高度
            val heightOne = 38.roundPx() / 2
            val baseHeight =
                mBinding.root.height - bottom - CommentInputView.COMMENT_INPUT_VIEW_HEIGHT.roundPx()
            if (mHasShowFeedback == null) {
                mHasShowFeedback = hasShowFeedback
                bottomSheetBehavior?.peekHeight =
                    (baseHeight + (if (hasShowFeedback) 0 else heightOne))
            } else if (mHasShowFeedback != hasShowFeedback) {
                mHasShowFeedback = hasShowFeedback
                CalendarAnimConfigUtils.startValueAnimator(object :
                    CalendarAnimConfigUtils.ValueAnimatorListener {
                    override fun value(value: Float) {
                        val targetHeight = if (hasShowFeedback) {
                            heightOne - (heightOne * value).toInt()
                        } else {
                            (heightOne * value).toInt()
                        }
                        bottomSheetBehavior?.peekHeight = (baseHeight + targetHeight)
                    }
                })
            } else {
                mHasShowFeedback = hasShowFeedback
            }
        }
    }


    /**
     * 正常供用户选择日期的日历控件
     */
    private fun initSolarCalendar() {
        mBinding.libReadActivityNativeAnimCalendarActionBar.getDatePickerButton()
            .setOnClickListener {
                if (View.GONE == mBinding.libReadActivityNativeAnimCalendarSolar.visibility) {
                    mBinding.libReadActivityNativeAnimCalendarSolar.animateShowDatePicker(
                        mCalendarEntity?.calendarDate
                    )
                } else {
                    mBinding.libReadActivityNativeAnimCalendarSolar.animateHideDatePicker()
                }
            }

        mBinding.libReadActivityNativeAnimCalendarSolar.setCalenderClickListener(object :
            SolarCalenderView.ClickListener {
            override fun chooseCalender(calendar: Calendar) {
                mBinding.libReadActivityNativeAnimCalendarView.setUserClickCalendar(calendar)
            }
        })
    }

    private fun initShare() {
        mBinding.libReadActivityNativeAnimCalendarActionBar.getShareButton().setOnClickListener {
            mBinding.libReadActivityNativeAnimCalendarActionBar.setData(
                mCalendarEntity,
                calendarType,
                mBinding.libReadActivityNativeAnimCalendarComment.getCommentNum() <= 0
            )
        }
    }


    /**
     * 初始化底部评论
     */
    private fun initBottomComment() {
        mBinding.root.viewTreeObserver.addOnPreDrawListener(object : OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (mBinding.root.height > 0) {
                    mBinding.root.viewTreeObserver.removeOnPreDrawListener(this)
                    mBinding.libReadActivityNativeAnimCalendarSlide.apply {
                        val mLayoutParams = layoutParams
                        mLayoutParams.height =
                            mBinding.root.height - topAnimViewHeight - CommentInputView.COMMENT_INPUT_VIEW_HEIGHT.roundPx() - topAnimViewMarginTop
                        layoutParams = mLayoutParams
                    }
                }
                return false
            }
        })
        bottomSheetBehavior =
            BottomSheetBehavior.from(mBinding.libReadActivityNativeAnimCalendarSlide)
        bottomSheetBehavior?.addBottomSheetCallback(object :
            BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    // 折叠状态,就是peekHeight 设置的窥视高度
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        mBinding.libReadActivityNativeAnimCalendarSmall.visibility = View.GONE
                        mBinding.libReadActivityNativeAnimCalendarCommentInput.hideKeyboard()
                        mBinding.libReadActivityNativeAnimCalendarBottomView.visibility =
                            View.VISIBLE
                        mBinding.libReadActivityNativeAnimCalendarBottomViewTwo.visibility =
                            View.VISIBLE
                        mBinding.libReadActivityNativeAnimCalendarSlide.scrollTo(0, 0)
                        showCalendarView(true)
                    }
                    // 完全展开
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        mBinding.libReadActivityNativeAnimCalendarSmall.visibility = View.VISIBLE
                        mBinding.libReadActivityNativeAnimCalendarBottomView.visibility = View.GONE
                        mBinding.libReadActivityNativeAnimCalendarBottomViewTwo.visibility =
                            View.GONE
                        showCalendarView(false)

                    }
                    // 拖动中
                    BottomSheetBehavior.STATE_DRAGGING -> {
                        mBinding.libReadActivityNativeAnimCalendarSmall.visibility = View.VISIBLE
                    }

                    else -> {}
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                mBinding.libReadActivityNativeAnimCalendarActionBar.alpha = 1 - slideOffset
                //tabBar 出现逻辑
                if (slideOffset >= 0.2f) {
                    mBinding.libReadActivityNativeAnimCalendarSmall.setSlideValue(slideOffset)
                    val showAppearAlpha = if (slideOffset == 1f) {
                        1f
                    } else {
                        0.8f - (1f - slideOffset)
                    }
                    //顶部bar出现逻辑
                    mBinding.libReadActivityNativeAnimCalendarSmall.alpha = showAppearAlpha
                    mBinding.libReadActivityNativeAnimCalendarSmall.visibility = View.VISIBLE
                } else {
                    mBinding.libReadActivityNativeAnimCalendarSmall.visibility = View.GONE
                }

                if (slideOffset >= 0.3f) {
                    mBinding.libReadActivityNativeAnimCalendarView.visibility = View.GONE
                } else {
                    mBinding.libReadActivityNativeAnimCalendarView.visibility = View.VISIBLE
                }

                //主阅历隐藏逻辑
                var needValue = slideOffset
                if (slideOffset >= 0.3f) {
                    needValue = 0.3f
                }
                val showAlpha = (0.3f - needValue) * (1 / 0.3f)
                mBinding.libReadActivityNativeAnimCalendarView.alpha = showAlpha
                mBinding.libReadActivityNativeAnimCalendarView.scaleX = 1 - slideOffset
                mBinding.libReadActivityNativeAnimCalendarView.scaleY = 1 - slideOffset
            }
        })

        mBinding.libReadActivityNativeAnimCalendarSmall.setRepeatClickListener {
            // 设置behavior折叠状态
            bottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
        }
        mBinding.libReadActivityNativeAnimCalendarBottomViewTwo.setRepeatClickListener {
            // 设置behavior展开状态
            bottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
        }
        mBinding.libReadActivityNativeAnimCalendarBottomView.setRepeatClickListener {
            // 设置behavior展开状态
            if (LoginJumpUtils.isLoginJump(this, true)) {
                bottomSheetBehavior?.state = BottomSheetBehavior.STATE_EXPANDED
                mBinding.libReadActivityNativeAnimCalendarCommentInput.showKeyboard()
            }
        }
        mBinding.libReadActivityNativeAnimCalendarTop.apply {
            val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
            mLayoutParams.setMargins(0, 0, 0, CommentInputView.COMMENT_INPUT_VIEW_HEIGHT.roundPx())
            layoutParams = mLayoutParams
        }
    }


    /**
     * 显示评论还是阅历主页面
     * 主要用于折叠前效果或者折叠后效果
     */
    private fun showCalendarView(isShow: Boolean) {
        if (isShow) {
            mBinding.libReadActivityNativeAnimCalendarView.visibility = View.VISIBLE
            mBinding.libReadActivityNativeAnimCalendarActionBar.visibility = View.VISIBLE
        } else {
            mBinding.libReadActivityNativeAnimCalendarView.visibility = View.GONE
            mBinding.libReadActivityNativeAnimCalendarActionBar.visibility = View.INVISIBLE
        }
    }

    /**
     * 绑定评论输入框数据
     */
    private fun bindCommentInputData(refId: String) {
        mBinding.libReadActivityNativeAnimCalendarCommentInput.apply {
            bindData(
                refId = refId,
                refType = CommentRefType.REF_EXPERIENCE,
                showTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                isModifyInputViewPosition = true
            )
        }
    }

    /**
     * 绑定评论内容数据
     */
    private fun bindCommentData(refId: String) {
        mBinding.libReadActivityNativeAnimCalendarComment.apply {
            bindData(
                refId = refId,
                refType = CommentRefType.REF_EXPERIENCE,
                isSelectTop = true,
                showTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                fragmentManager = supportFragmentManager,
                commentInputView = mBinding.libReadActivityNativeAnimCalendarCommentInput,
                bottomCommentScrollView = mBinding.libReadActivityNativeAnimCalendarSlide,
                goDetailBlock = { refId: String, refType: CommentRefType, commentCode: String ->
                    showCommentDetail(refId, refType, commentCode)
                },
            )
        }
    }

    /**
     * 显示评论详情
     */
    private fun showCommentDetail(refId: String, refType: CommentRefType, commentCode: String) {
        val commentDetailDialog = CalendarAnimCommentDialog()
        val data = Bundle()
        data.putString(CommonConstant.BundleKey.CATEGORY_ID, refId)
        data.putInt(CommonConstant.BundleKey.COMMENT_REFTYPE, refType.type)
        data.putString(CommonConstant.BundleKey.COMMENT_ID, commentCode)
        commentDetailDialog.arguments = data
        commentDetailDialog.show(supportFragmentManager, "评论详情")
    }

    override fun openEasterEggDialog(calendarEasterEggEntity: CalendarEasterEggResponse.CalendarEasterEggEntity) {
        val giftView = mBinding.libReadActivityNativeAnimCalendarActionBar.getGiftButton()
        launch(Dispatchers.IO) {
            val axis = calculateAxis(giftView)
            withContext(Dispatchers.Main) {
                CalendarEasterEggDialog(
                    destinationAxis = axis,
                    calendarEasterEggEntity = calendarEasterEggEntity
                ) {
                    mBinding.libReadActivityNativeAnimCalendarActionBar.playGiftButtonAnimation()
                    mBinding.libReadActivityNativeAnimCalendarView.notifyDataSetChangedButNoAnim()
                }.open(supportFragmentManager)
            }
        }
    }

    override fun openBadEasterEggDialog(badType: CalendarBadEasterEggDialog.BadType) {
        CalendarBadEasterEggDialog(badType) {
            mBinding.libReadActivityNativeAnimCalendarView.notifyDataSetChangedButNoAnim()
        }.open(supportFragmentManager)
    }

    override fun updateCalendarTheme(calendarSeries: CalendarSeries) {
        val themeIndex = when (calendarSeries) {
            CalendarSeries.NORMAL -> {
                0
            }

            CalendarSeries.DRAGON -> {
                1
            }
        }
        mBinding.libReadActivityNativeAnimCalendarTabbar.chooseIndex(themeIndex)
    }

    override fun updateCalendarTheme(isChooseFirstTheme: Boolean) {
        mBinding.libReadActivityNativeAnimCalendarTabbar.chooseIndex(isChooseFirstTheme)
    }

    override fun updateCalendarGuideConfigTheme(data: CalendarAnimGuideConfigResponse.CalendarEasterEggEntity) {
    }

    override fun onCalendarWelcomeDialogDismissed() {
        initView()
    }

    override fun onCalendarTimeMachineDialogDismissed() {
        initView()
    }

    override fun initMainCalendarView() {
        mBinding.libReadActivityNativeAnimCalendarView.startRequestData(calendarDate)
    }


    override fun updateAllActivityConfig(data: CalendarAnimActivityAllConfigResponse.CalendarActivityAllEntity) {
        CalendarAnimConfigUtils.setAnimConfig(data)
    }

    override fun cleanFile() {
        val file = this.cacheDir
        FileUtil.deleteFileOrFolder(file.path)
    }

    override fun openEasterEggSuccess() {
    }

    override fun openEasterEggFailed() {
    }

    /**
     * 背景的动态切换
     */
    private fun changeBackColor(isUiType: Boolean) {
        val startColor: Int
        val endColor: Int
        if (isUiType) {
            startColor = Color.parseColor("#161817")
            endColor = Color.parseColor("#046626")
        } else {
            startColor = Color.parseColor("#046626")
            endColor = Color.parseColor("#161817")
        }
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), startColor, endColor)
        colorAnimation.addUpdateListener { animator ->
            val animatedValue = animator.animatedValue as Int
            mBinding.libReadActivityNativeAnimCalendarParent.setBackgroundColor(animatedValue)
        }
        colorAnimation.duration = 500
        colorAnimation.start()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //在登录态并且点击了打开宝箱
            is OpenTreasureBoxEvent -> {
                /* 通过扫码跳转并且为龙版阅历并且没有切换过则使用 calendarType=2 请求数据，否则都是用calendarType=1 请求数据 */
                if (launchByScanner && 2 == calendarType && !mBinding.libReadActivityNativeAnimCalendarTabbar.userHasClick()) {
                    delegate.requestEasterEggData(activityId = event.activityId, calendarType = 2)
                } else {
                    delegate.requestEasterEggData(activityId = event.activityId, calendarType = 1)
                }
            }

            //点亮龙字
            is CalendarLightEvent -> {
                mBinding.libReadActivityNativeAnimCalendarView.refreshData()
            }

            //登录
            is LoginResultEvent -> {
                if (event.resultCode == 0) {
                    mBinding.libReadActivityNativeAnimCalendarView.refreshData()
                }
            }

            //退出登录
            is LoginOutEvent -> {
                mBinding.libReadActivityNativeAnimCalendarView.refreshData()
            }

            //关闭所有动画
            is SendCloseCalendarAnimEvent -> {
                mBinding.libReadActivityNativeAnimCalendarView.closeGuideAnim()
            }

            //宝箱的开启或者关闭
            is OpenCalendarBoxEvent -> {
                showOpenBox(event.isOpen)
            }

            //能否点击页面
            is NoTouchCalendarEvent -> {
                if (event.canClick) {
                    mBinding.libReadActivityNativeAnimCalendarUnClickLayout.visibility = View.GONE
                } else {
                    mBinding.libReadActivityNativeAnimCalendarUnClickLayout.visibility =
                        View.VISIBLE
                }
            }

            //点击了阅历介绍页展开更多
            is ClickCalendarExpandTextEvent -> {
                mBinding.libReadActivityNativeAnimCalendarView.clickExpandText()
            }

        }
    }


    /**
     * 打开宝箱或者取消宝箱
     * 当打开宝箱的时候点击任何位置都需要关闭宝箱
     */
    private fun showOpenBox(openBox: Boolean) {
        if (openBox) {
            val baseHeight = mBinding.root.height - mBinding.libReadActivityNativeAnimCalendarView.bottom + 38.roundPx()
            mBinding.libReadActivityNativeAnimCalendarUnClickBoxBottomLayout.apply {
                val layoutParams: ConstraintLayout.LayoutParams =
                    layoutParams as ConstraintLayout.LayoutParams
                layoutParams.height = baseHeight
                visibility = View.VISIBLE
            }
            mBinding.libReadActivityNativeAnimCalendarUnClickBoxTopLayout.visibility = View.VISIBLE
        } else {
            mBinding.libReadActivityNativeAnimCalendarUnClickBoxTopLayout.visibility = View.GONE
            mBinding.libReadActivityNativeAnimCalendarUnClickBoxBottomLayout.visibility = View.GONE
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }
}