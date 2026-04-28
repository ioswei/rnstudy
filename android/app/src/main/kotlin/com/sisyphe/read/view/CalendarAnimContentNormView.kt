package com.sisyphe.read.view

import android.animation.Animator
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.DecelerateInterpolator
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.poseidon.Poseidon
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.click
import com.sisyphe.framework.event.ClickCalendarExpandTextEvent
import com.sisyphe.framework.event.NoTouchCalendarEvent
import com.sisyphe.framework.event.OpenCalendarBoxEvent
import com.sisyphe.framework.event.OpenTreasureBoxEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.toChineseMouth
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.framework.utils.getGreenCalendarDayPic
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimContentNormViewBinding
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.read.utils.CalendarAnimConfigUtils
import com.sisyphe.read.view.abstract_layer.DragonWordDialogPreAbstractImpl
import com.sisyphe.read.view.abstract_layer.IDragonWordDialogPreAbstract
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import org.greenrobot.eventbus.EventBus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


/**
 * 新版阅历内容view
 * 共计2个版本
 */
class CalendarAnimContentNormView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(),
    IDragonWordDialogPreAbstract by DragonWordDialogPreAbstractImpl(context),
    ViewModelAccessor by ViewModelInjector(context) {

    private var mCalendarEntity: CalendarListResponse.CalendarEntity? = null
    private val mDaySdf by lazy { SimpleDateFormat("d", Locale.CHINA) }
    private val mMouthSdf by lazy { SimpleDateFormat("M", Locale.CHINA) }
    private var mBinding: LibReadViewCalendarAnimContentNormViewBinding =
        LibReadViewCalendarAnimContentNormViewBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
    private val mWeekSdf by lazy { SimpleDateFormat("EEEE", Locale.CHINA) }
    private var mHasActivity = false
    private var mClickStorehouseListener: CalendarAnimContentView.ClickStorehouseListener? = null
    private var mTodayTimestamp: Long = 0L
    private var mIsPlayOpenBox = false

    /**
     * 防重复点击标志位
     */
    private var mClickMillis = 0L

    init {
        initView()
    }

    private fun initView() {

        mBinding.libReadViewCalendarAnimViewDay.setOnClickListener {
            val test = AlphaAnimation(0f, 1f).apply {
                duration = 300
                interpolator = DecelerateInterpolator()
            }
            it.startAnimation(test)
        }

        mBinding.libReadViewCalendarAnimContentViewBookContentClick1.setOnClickListener {
            onclickListener(1)
        }
        mBinding.libReadViewCalendarAnimContentViewBookContentClick2.setOnClickListener {
            onclickListener(2)
        }
        mBinding.libReadViewCalendarAnimContentViewBookContentClick3.setOnClickListener {
            onclickListener(3)
        }
        mBinding.libReadViewCalendarAnimContentViewBookContentClick4.setOnClickListener {
            onclickListener(4)
        }
        mBinding.libReadViewCalendarAnimContentViewBookContentClick5.setOnClickListener {
            onclickListener(5)
        }

        mBinding.libReadViewCalendarAnimViewDayContent.click {
            jumpStore()
        }

        mBinding.libReadViewCalendarAnimContentNormViewBookMessage.click {
            jumpStore()
        }

        //设置行高为当前的1.5倍
        mBinding.libReadViewCalendarAnimContentViewAlertLeft0.setLineSpacing(0f, 1.1f)
        mBinding.libReadViewCalendarAnimContentViewAlertLeft1.setLineSpacing(0f, 1.1f)

        //设置行高为当前的1.5倍
        mBinding.libReadViewCalendarAnimViewDayContent.setLineSpacing(0f, 1.1f)
    }

    private fun jumpStore() {
        mCalendarEntity?.let {
            jumpGoodsDetails(
                spuCode = it.spu,
                sourceFrom = "CalendarAnimContentNormView"
            )
        }
    }

    /**
     * 数据更新
     */
    fun update(calendarEntity: CalendarListResponse.CalendarEntity?) {
        this.mCalendarEntity = calendarEntity
        calendarEntity?.let {
            mBinding.libReadViewCalendarAnimViewDayDescribe.text =
                String.format("%s", calendarEntity.ask)
            isShowOrHideBookData(it.isOpenText)
            setSpreadTextView(String.format("        %s", calendarEntity.excerpt), it.isOpenText)
            mBinding.libReadViewCalendarAnimContentViewBookTitle.text =
                String.format("《%s》", calendarEntity.bookName)
            mBinding.libReadViewCalendarAnimContentViewBookContent.text =
                String.format("%s", calendarEntity.author)
            calendarEntity.chineseEra?.let { chineseEra ->
                val year = if (chineseEra.length > 2) {
                    chineseEra.substring(0, 2)
                } else {
                    chineseEra
                }
                mBinding.libReadViewCalendarAnimContentViewAlertLeft0.text =
                    String.format("%s年", year)
            }

            mBinding.libReadViewCalendarAnimContentViewAlertLeft1.text =
                calendarEntity.lunarCalendar
            val chatter = if (calendarEntity.chatter == "") {
                "吃早餐 多运动 不熬夜 常反思"
            } else {
                calendarEntity.chatter
            }
            chatter.let { text ->
                val chatterText = text.replace("", "\n").trim()
                mBinding.libReadViewCalendarAnimContentViewAlertRight.text = chatterText
            }

            mBinding.libReadViewCalendarAnimContentViewAlertFestivalNorm.text =
                String.format("%s", calendarEntity.specialDay)
            mBinding.libReadViewCalendarAnimContentViewBook.loadSrcImage(
                url = it.appImgUrl,
                placeResource = R.mipmap.lib_framework_product_default
            )

            mBinding.libReadViewCalendarAnimContentViewDragonFount.loadSrcImage(
                url = it.shengxiaoUrl ?: ""
            )

            if (!it.isLitUp) {
                mBinding.libReadViewCalendarAnimContentViewDragonFount.alpha = .5f
            } else {
                mBinding.libReadViewCalendarAnimContentViewDragonFount.alpha = 1f
            }
            showData(it)
            hideBox()
            setBottomDragonUi(it.calendarDate, it.isLitUp)
        }
    }

    /**
     * 阅历底部龙字点亮的显示逻辑
     * 需要动态判断
     */
    private fun setBottomDragonUi(calendarDate: Long, isLitUp: Boolean) {
        //当前时间大于龙年，则显示签到功能
        val todayTimestamp = System.currentTimeMillis() - Poseidon.getLong(
            CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
            Calendar.getInstance(Locale.CHINA).timeInMillis
        ) * 1000L

        mBinding.libReadViewCalendarAnimContentViewDragonFount.visibility = View.INVISIBLE

        if (isLitUp) {
            mBinding.libReadViewCalendarAnimContentViewHasPunchIn.visibility = View.VISIBLE
            mBinding.libReadViewCalendarAnimContentViewPunchInImg.visibility = View.GONE
            mBinding.libReadViewCalendarAnimContentViewHasPunchIn.text = "已签到"
            mBinding.libReadViewCalendarAnimContentViewHasPunchIn.setOnClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY)
                    .withBoolean(CommonConstant.BundleKey.IS_LIT_UP, false)
                    .navigation()
            }
        } else {

            //当前日历时间小于今天，则显示未签到
            if (calendarDate < todayTimestamp && !YearJudgmentManage.areSameDay(
                    calendarDate,
                    todayTimestamp
                )
            ) {
                mBinding.libReadViewCalendarAnimContentViewHasPunchIn.visibility = View.VISIBLE
                mBinding.libReadViewCalendarAnimContentViewPunchInImg.visibility = View.GONE
                mBinding.libReadViewCalendarAnimContentViewHasPunchIn.text = "未签到"
                mBinding.libReadViewCalendarAnimContentViewHasPunchIn.setOnClickListener {
                    LoginJumpUtils.isLoginJump(context) {
                        readViewModel.unlockDragonWordAchievement()
                            .observe(activity) { response ->
                                when (response) {
                                    is RemoteWrapResponse.Error -> {}
                                    is RemoteWrapResponse.Success -> {
                                        val localLitUp = response.response?.data?.litUp ?: false
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY)
                                            .withBoolean(
                                                CommonConstant.BundleKey.IS_LIT_UP,
                                                localLitUp
                                            )
                                            .navigation()
                                        mCalendarEntity?.isLitUp = localLitUp
                                    }
                                }
                            }
                    }
                }
            } else {
                mBinding.libReadViewCalendarAnimContentViewHasPunchIn.visibility = View.GONE
                mBinding.libReadViewCalendarAnimContentViewPunchInImg.visibility = View.VISIBLE
                mBinding.libReadViewCalendarAnimContentViewPunchInImg.setOnClickListener {
                    LoginJumpUtils.isLoginJump(context) {
                        readViewModel.unlockDragonWordAchievement()
                            .observe(activity) { response ->
                                when (response) {
                                    is RemoteWrapResponse.Error -> {}
                                    is RemoteWrapResponse.Success -> {
                                        val localLitUp = response.response?.data?.litUp ?: false
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY)
                                            .withBoolean(
                                                CommonConstant.BundleKey.IS_LIT_UP,
                                                localLitUp
                                            )
                                            .navigation()
                                        mCalendarEntity?.isLitUp = localLitUp
                                        if (localLitUp) {
                                            isSign()
                                        }
                                    }
                                }
                            }
                    }
                }
            }
        }
    }

    private fun isSign() {
        mBinding.libReadViewCalendarAnimContentViewHasPunchIn.visibility =
            View.VISIBLE
        mBinding.libReadViewCalendarAnimContentViewPunchInImg.visibility =
            View.GONE
        mBinding.libReadViewCalendarAnimContentViewHasPunchIn.text =
            "已签到"
        mBinding.libReadViewCalendarAnimContentViewHasPunchIn.setOnClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY)
                .withBoolean(
                    CommonConstant.BundleKey.IS_LIT_UP,
                    false
                )
                .navigation()
        }
    }

    fun isShowing() {
        if (!mHasActivity) {
            return
        }
        clickBeforeAnim()
    }


    fun cleanAllAnim() {
        for (i in 1 until 6) {
            getAreaView(i).clearAnimation()
            getAreaView(i).animation = null
        }
    }

    private fun showData(calendarEntity: CalendarListResponse.CalendarEntity) {
        calendarEntity.calendarDate.let {
            val dayCount = mDaySdf.format(calendarEntity.calendarDate)
            val mouth = mMouthSdf.format(calendarEntity.calendarDate)
            mBinding.libReadViewCalendarAnimViewTitleMouth.text =
                String.format("%s月", mouth.toChineseMouth())
            val week = mWeekSdf.format(calendarEntity.calendarDate)
            mBinding.libReadViewCalendarAnimViewTitle.text = week
            val index = dayCount.toInt() - 1
            mBinding.libReadViewCalendarAnimViewDay.setImageResource((index.toUInt()).getGreenCalendarDayPic())
            //特殊日字体变红
            if (week == "星期六" || week == "星期日") {
                val specialColor = Color.parseColor("#B93A21")
                mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(specialColor)
                mBinding.libReadViewCalendarAnimViewDay.setColorFilter(specialColor)
                mBinding.libReadViewCalendarAnimViewDayLine.setBackgroundColor(specialColor)
                return
            }
            //普通日期
            mBinding.libReadViewCalendarAnimViewDayDescribe.setTextColor(Color.parseColor("#046626"))
            mBinding.libReadViewCalendarAnimViewDay.clearColorFilter()
            mBinding.libReadViewCalendarAnimViewDayLine.setBackgroundColor(Color.parseColor("#81B292"))
        }
    }

    fun setHasActivity(hasActivity: Boolean) {
        mHasActivity = hasActivity
    }

    private fun onclickListener(area: Int) {
        //特殊动画播放时期，不能播放动画
        if (CalendarAnimConfigUtils.getSpecificViewAnimState()) {
            return
        }

        if (!mHasActivity) {
            return
        }

        CalendarAnimConfigUtils.getCalendarAnimEntity()?.let {
            it.clickConfig?.let { clickConfig ->
                //正确的点击位置
                val position = clickConfig.triggerArea
                //点击出错
                if (area != position) {

                    if (clickConfig.clickErrorEffect != -1) {
                        VibratorUtils.showSoftVibrator(context)
                        //点击出错效果
                        val errorView = getAreaView(area)
                        val errorAnim =
                            CalendarAnimConfigUtils.createShakeLeftAndRightAnimation(100, 100)
                        errorView.startAnimation(errorAnim)
                    }
                    return
                }

                //点击正确
                val clickEffect = clickConfig.clickEffect

                //显示动态效果
                val areaView = getAreaView(area)
                val areaAnim = CalendarAnimConfigUtils.getCalendarAnimClickEffect(clickEffect, 3000)
                areaView.startAnimation(areaAnim)
                EventBus.getDefault().post(NoTouchCalendarEvent(false))
                Handler(Looper.getMainLooper()).postDelayed({
                    EventBus.getDefault().post(NoTouchCalendarEvent(true))
                    //请求接口，确认能否领到宝箱
                    mClickStorehouseListener?.clickPosition(area)
                }, 800)


            }
        }
    }

    fun setClickPositionListener(clickStorehouseListener: CalendarAnimContentView.ClickStorehouseListener) {
        mClickStorehouseListener = clickStorehouseListener
    }


    /**
     * 打开宝箱逻辑
     * 1 显示宝箱动画
     * 2 等待用户确认
     */
    fun openStorehouse(activityId: Int) {
        mIsPlayOpenBox = false
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseParent.visibility = View.VISIBLE
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseBaseParent.visibility =
            View.VISIBLE
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseParent.setOnClickListener {}
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseBaseParent.setOnClickListener {}
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseBaseParent.setTouchListener(object :
            CustomConstraintInterceptView.OnTouchListener {
            override fun down() {
                hideBox()
                cleanAllAnim()
            }
        })

        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseParent.setTouchListener(object :
            CustomConstraintInterceptView.OnTouchListener {
            override fun down() {
                hideBox()
                cleanAllAnim()
            }
        })

        mBinding.libReadViewCalendarAnimContentNormViewStoreHouse.playAnimation()
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouse.addAnimatorUpdateListener { animation ->
            val progress = animation.animatedFraction
            if (progress >= 0.403f && !mIsPlayOpenBox) {
                mBinding.libReadViewCalendarAnimContentNormViewStoreHouse.pauseAnimation()
            }
        }

        mBinding.libReadViewCalendarAnimContentNormViewStoreHouse.addAnimatorListener(object :
            Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                BufferingDialog.close()
                if (!isDoubleClick()) {
                    if (LoginJumpUtils.isLoginJump(context = context, true)) {
                        //打开宝箱
                        EventBus.getDefault().post(OpenTreasureBoxEvent(activityId, true))
                        mClickStorehouseListener?.clickOpenBox()
                    }
                }
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })

        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseContent.click {
            BufferingDialog.open(activity.supportFragmentManager)
            cleanAllAnim()
            mIsPlayOpenBox = true
            mBinding.libReadViewCalendarAnimContentNormViewStoreHouse.resumeAnimation()
        }
    }

    private fun hideBox() {
        EventBus.getDefault().post(OpenCalendarBoxEvent(false))
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseParent.visibility = View.GONE
        mBinding.libReadViewCalendarAnimContentNormViewStoreHouseBaseParent.visibility = View.GONE
    }

    /**
     * 点击动画
     */
    private fun clickBeforeAnim() {
        CalendarAnimConfigUtils.getCalendarAnimEntity()?.clickConfig?.let {
            val area = it.triggerArea
            val effects = it.clickBeforeEffect
            val view = getAreaView(area)
            val anim = CalendarAnimConfigUtils.getCalendarAnimClickEffect(effects, 1000)
            view.startAnimation(anim)
        }
    }

    /**
     * 获取当前配置区域关联的view
     */
    private fun getAreaView(area: Int): View {
        return when (area) {
            1 -> {
                mBinding.libReadViewCalendarAnimContentViewAlertLeft
            }

            2 -> {
                mBinding.libReadViewCalendarAnimViewTitleMouthTitleLayout
            }

            3 -> {
                mBinding.libReadViewCalendarAnimContentViewAlertRight
            }

            4 -> {
                mBinding.libReadViewCalendarAnimViewDay
            }

            else -> {
                mBinding.libReadViewCalendarAnimViewDayDescribe
            }
        }
    }

    fun setToDayTime(todayTimestamp: Long = 0L) {
        this.mTodayTimestamp = todayTimestamp
    }


    private fun isDoubleClick(): Boolean {
        val currentMillis = System.currentTimeMillis()
        if (currentMillis - mClickMillis < 800) {
            return true
        }
        mClickMillis = currentMillis
        return false
    }


    /**
     * 展开和收起文案
     */
    private fun setSpreadTextView(text: String, nowIsExpand: Boolean) {
        mBinding.libReadViewCalendarAnimViewDayContent.apply {
            maxLines = 5
            setSuffixColor(Color.parseColor("#046626"))
            if (nowIsExpand) {
                setOpenSuffix("收起")
            } else {
                setOpenSuffix("展开")
            }
            setContentStr(SpannableStringBuilder(text))
            setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                override fun onClickContent() {
                }

                override fun onClickUser(user: String) {
                }

                override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                    EventBus.getDefault().post(ClickCalendarExpandTextEvent(false))
                    isShowOrHideBookData(isExpand)
                    return true
                }
            })

            //修复滑动冲突
            setSuffixAddListener(object : CommentTextView.OnSuffixAddListener {
                override fun needSuffix(hasSuffix: Boolean) {
                    if (hasSuffix) {
                        mBinding.libReadViewCalendarAnimContentNormViewScrollPlaceholder.visibility =
                            View.GONE
                    } else {
                        mBinding.libReadViewCalendarAnimContentNormViewScrollPlaceholder.visibility =
                            View.VISIBLE
                    }
                }
            })
        }
    }


    /**
     * 设置隐藏或者显示书本相关信息
     */
    private fun isShowOrHideBookData(isExpand: Boolean) {
        if (isExpand) {
            mBinding.libReadViewCalendarAnimContentNormViewBottomArea.visibility = View.GONE
        } else {
            mBinding.libReadViewCalendarAnimContentNormViewBottomArea.visibility = View.VISIBLE
        }
    }

}

