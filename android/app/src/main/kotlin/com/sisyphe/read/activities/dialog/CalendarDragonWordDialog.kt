package com.sisyphe.read.activities.dialog

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Matrix
import android.graphics.Path
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.ScaleAnimation
import androidx.core.animation.doOnEnd
import androidx.core.animation.doOnStart
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ReadViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.CalendarLightEvent
import com.sisyphe.framework.getSpecialDayName
import com.sisyphe.framework.getWeekDay
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.request.DragonWordExplainRequest
import com.sisyphe.gaea.pojo.response.DragonWordExplainResponse
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadDialogCalendarDragonWordBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.calculateAxis
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 阅历龙字点亮弹窗
 *
 * @param sceneType 使用场景
 * @param axis 龙字初始位置（用于模拟转场动画， 如果为空则不执行动画）
 * @param calendarDate 指定日期
 * @param isLitUp 是否点亮
 * @param displayWall 是否只是展示
 * @param dragonWordExplainEntity 龙字解释文案数据
 */
class CalendarDragonWordDialog(
    private val sceneType: SceneType?,
    private val axis: IntArray?,
    private val calendarDate: String?,
    private var isLitUp: Boolean = false,
    private val displayWall: Boolean = false,
    private val dragonWordExplainEntity: DragonWordExplainResponse.DragonWordExplainEntity? = null
) : BaseDialogFragment(), CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    enum class SceneType {
        /**
         * 阅历首页
         */
        CALENDAR_MAIN,

        /**
         * 成就墙
         */
        ACHIEVEMENT_WALL
    }

    private var binding: LibReadDialogCalendarDragonWordBinding? = null

    private var dimAmount = 0F

    private val readViewModel: ReadViewModel by viewModels()

    private val isToday by lazy {
        calendarDate == SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L))
    }

    private val formatCalendarDate by lazy {
        try {
            calendarDate!!.split("-").let {
                "${it[0]}年${it[1]}月${it[2]}日"
            }
        } catch (ignore: Exception) {
            calendarDate
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_read_Theme_Dialog_NoActionBar_Dark)

        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarDragonWordBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            if (isLitUp) {
                binding?.libReadDialogCalendarDragonWordDragonWordWidget?.alpha = 1.0f
            } else {
                binding?.libReadDialogCalendarDragonWordDragonWordWidget?.alpha = .15f
            }
        } else {
            binding?.libReadDialogCalendarDragonWordDragonWordWidget?.alpha = .15f
        }
        binding?.libReadDialogCalendarDragonWordDragonWordWidget?.loadSrcImage(url = dragonWordExplainEntity!!.shengxiaoUrl)

        hideAllWidget()

        if (SceneType.CALENDAR_MAIN == sceneType) {
            checkDestinationAxis {
                doNormalAction()
            }
            ValueAnimator.ofFloat(0f, .85f).apply {
                duration = 500
                startDelay = 250
                addUpdateListener {
                    dimAmount = it.animatedValue as Float
                    Handler(Looper.getMainLooper()).post {

                        changeDimAmount(dimAmount)
                    }
                }
            }.start()
        } else if (SceneType.ACHIEVEMENT_WALL == sceneType) {
            binding?.libReadDialogCalendarDragonWordDragonWordWidget?.visibility = View.VISIBLE

            doNormalAction()
        }
    }

    private fun doNormalAction() {
        binding?.libReadDialogCalendarDragonWordDragonWordDismissButton?.setOnClickListener { dismiss() }

        render(dragonWordExplainEntity!!)

        binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.setOnClickListener {
            LoginJumpUtils.isLoginJump(requireContext()) {
                ARouter.getInstance().build(Router.ActivityScope.calendarDragonWordAchievementActivity)
                    .navigation()
            }
        }
    }

    private fun render(dragonWordExplainEntity: DragonWordExplainResponse.DragonWordExplainEntity) {
        if (isAdded) {
            val ranking = dragonWordExplainEntity.ranking
            if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
                if (isToday) {
                    if (displayWall) {
                        binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s已点亮", formatCalendarDate)
                    } else {
                        binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s", "今日龙字已点亮")
                    }
                } else {
                    if (displayWall) {
                        binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s已点亮", formatCalendarDate)
                    } else {
                        if (isLitUp) {
                            binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s已点亮", formatCalendarDate)
                        } else {
                            binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s未点亮", formatCalendarDate)
                        }
                    }
                }
                binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.text = String.format("%s", "查看全部点亮")
            } else {
                if (isToday) {
                    binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s", "登录点亮今日龙字")
                } else {
                    binding?.libReadDialogCalendarDragonWordDragonWordTitle?.text = String.format("%s", "登录查看全部点亮龙字")
                }
                binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.text = String.format("%s", "立即登录")
            }

            binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceTitle?.text = String.format("%s", dragonWordExplainEntity.shengxiaoTitle)
            binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceContent?.apply {
                text = String.format("%s", dragonWordExplainEntity.shengxiaoDescription)
            }

            try {
                binding?.libReadDialogCalendarDragonWordDragonWordMonth?.text = String.format("%s", calendarDate!!.split("-")[1])
                binding?.libReadDialogCalendarDragonWordDragonWordDay?.text = String.format("%s", calendarDate!!.split("-")[2])
                binding?.libReadDialogCalendarDragonWordDragonWordWeek?.text = String.format("%s", calendarDate!!.getWeekDay())
            } catch (e: Exception) {
                trojan.exception(e)
            }

            val specialDayName = calendarDate?.getSpecialDayName() ?: ""
            binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.text = String.format("%s", specialDayName)
            if (specialDayName.isNotEmpty()) {
                binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.visibility = View.VISIBLE
            } else {
                binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.visibility = View.INVISIBLE
            }
            binding?.libReadDialogCalendarDragonWordDragonWordLunar?.text = String.format("%s", dragonWordExplainEntity.lunarCalendar)

            showAllWidget(ranking, specialDayName)
        }
    }

    /**
     * 进入时隐藏除龙字控件外所有控件，待龙字动画执行完后再出现
     */
    private fun hideAllWidget() {
        binding?.libReadDialogCalendarDragonWordDragonWordWidget?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordTitle?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordRank?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordMainMask?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceTitle?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceContent?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.visibility = View.GONE

        binding?.libReadDialogCalendarDragonWordDragonWordMonth?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordDay?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordDivision?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordWeek?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordDragonWordLunar?.visibility = View.INVISIBLE
        binding?.libReadDialogCalendarDragonWordLogo?.visibility = View.INVISIBLE
    }

    private fun showAllWidget(ranking: Int, specialDayName: String) {
        val step = 50L
        var stepCount = 0

        binding?.libReadDialogCalendarDragonWordDragonWordWidget?.visibility = View.VISIBLE

        binding?.libReadDialogCalendarDragonWordDragonWordTitle?.alphaAnimationShow(step, stepCount)

        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            if (isToday) {
                binding?.libReadDialogCalendarDragonWordDragonWordRank?.text = String.format("你是全国第%d位点亮的书友", ranking)
            } else {
                if (isLitUp) {
                    binding?.libReadDialogCalendarDragonWordDragonWordRank?.text = String.format("你是全国第%d位点亮的书友", ranking)
                } else {
                    binding?.libReadDialogCalendarDragonWordDragonWordRank?.text = String.format("%s", "龙字错过点亮啦")
                }
            }
            binding?.libReadDialogCalendarDragonWordDragonWordRank?.alphaAnimationShow(step, ++stepCount)
        } else {
            binding?.libReadDialogCalendarDragonWordDragonWordRank?.visibility = View.INVISIBLE
        }

        binding?.libReadDialogCalendarDragonWordDragonWordMainMask?.apply {
            if (!this.isShown) {
                if (SceneType.CALENDAR_MAIN == sceneType) {
                    this.startAnimation(AlphaAnimation(.6f, 1f).apply {
                        duration = 500
//                        startOffset = step * stepCount
                        interpolator = AccelerateInterpolator()
                        setAnimationListener(object : Animation.AnimationListener {
                            override fun onAnimationStart(animation: Animation?) {
                                visibility = View.VISIBLE
                            }

                            override fun onAnimationEnd(animation: Animation?) {

                            }

                            override fun onAnimationRepeat(animation: Animation?) {

                            }
                        })
                    })
                } else if (SceneType.ACHIEVEMENT_WALL == sceneType) {
                    visibility = View.VISIBLE
                }
            }
        }

        binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceTitle?.alphaAnimationShow(step, ++stepCount)

        binding?.libReadDialogCalendarDragonWordDragonWordDragonIntroduceContent?.alphaAnimationShow(step, ++stepCount)

        binding?.libReadDialogCalendarDragonWordDragonWordMonth?.alphaAnimationShow(step, ++stepCount)

        binding?.libReadDialogCalendarDragonWordDragonWordDay?.alphaAnimationShow(step, stepCount)

        binding?.libReadDialogCalendarDragonWordDragonWordDivision?.alphaAnimationShow(step, stepCount)

        binding?.libReadDialogCalendarDragonWordDragonWordWeek?.alphaAnimationShow(step, stepCount)

        if (specialDayName.isNotEmpty()) {
            binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.alphaAnimationShow(step, stepCount)
        } else {
            binding?.libReadDialogCalendarDragonWordDragonWordSpecialDay?.visibility = View.INVISIBLE
        }

        binding?.libReadDialogCalendarDragonWordDragonWordLunar?.alphaAnimationShow(step, stepCount)

        binding?.libReadDialogCalendarDragonWordLogo?.alphaAnimationShow(step = step, stepCount = stepCount, onEnd = {
            if (isLitUp) {
                try {
//                    binding?.libReadDialogCalendarDragonWordDragonWordBackgroundMask?.visibility = View.VISIBLE
                } catch (e: Exception) {
                    trojan.exception(e)
                }
            }
        })

        when (sceneType!!) {
            SceneType.CALENDAR_MAIN -> {
                binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.alphaAnimationShow(step, ++stepCount) {
                    breathingAnimation()
                }
            }

            SceneType.ACHIEVEMENT_WALL -> {}
        }
    }

    /**
     * 按钮增加呼吸动画
     */
    private fun breathingAnimation() {
        binding?.libReadDialogCalendarDragonWordDragonWordCheckAll?.startAnimation(
            ScaleAnimation(
                .9f, 1.1f, .9f, 1.1f,
                Animation.RELATIVE_TO_SELF, .5f,
                Animation.RELATIVE_TO_SELF, .5f,
            ).apply {
                interpolator = LinearInterpolator()
                repeatCount = Animation.INFINITE
                repeatMode = Animation.REVERSE
                duration = 1500
            }
        )
    }

    private fun changeDimAmount(dimAmount: Float) {
        dialog?.apply {
            setCanceledOnTouchOutside(getCanceledOnTouchOutside())
            setCancelable(getCancelable())
        }?.window?.let {
            it.setBackgroundDrawable(ColorDrawable(getBackgroundColor()))
            val windowParams = it.attributes
            windowParams.gravity = getGravity()
            windowParams.width = getWidth()
            windowParams.height = getHeight()
            windowParams.dimAmount = dimAmount
            it.attributes = windowParams
            it.setWindowAnimations(getAnimationRes())
        }
    }

    private fun View.alphaAnimationShow(step: Long, stepCount: Int, onStart: () -> Unit = {}, onEnd: () -> Unit = {}) {
        if (!this.isShown) {
            if (SceneType.CALENDAR_MAIN == sceneType) {
                this.startAnimation(AlphaAnimation(0f, 1f).apply {
                    duration = 500
                    startOffset = step * stepCount
                    interpolator = AccelerateInterpolator()
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            visibility = View.VISIBLE
                            onStart()
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            onEnd()
                        }

                        override fun onAnimationRepeat(animation: Animation?) {

                        }
                    })
                })
            } else if (SceneType.ACHIEVEMENT_WALL == sceneType) {
                visibility = View.VISIBLE
            }
        }
    }

    private var hasInflate = false

    /**
     * 执行龙字动画（此处需要等待界面渲染完成获取到龙字控件最终坐标位置才能开始播放路径动画）
     */
    private fun checkDestinationAxis(onEnd: () -> Unit) {
        binding?.root?.viewTreeObserver?.addOnPreDrawListener {
            if (!hasInflate) {
                hasInflate = true
                val dragonWidget = binding?.libReadDialogCalendarDragonWordDragonWordWidget
                val mainBody = binding?.libReadDialogCalendarDragonWordDragonWordMainBody
                if (null != dragonWidget && null != mainBody) {
                    launch(Dispatchers.IO) {
                        val startAxis = calculateAxis(mainBody)
                        val destinationAxis = calculateAxis(dragonWidget)
                        withContext(Dispatchers.Main) {
                            playEntranceAnimation(dragonWidget, startAxis, destinationAxis, onEnd)
                        }
                    }
                }
            }
            true
        }
    }

    private fun playEntranceAnimation(view: View, startAxis: IntArray, destinationAxis: IntArray, onEnd: () -> Unit) {
        trojan.debug("弹窗左上角在屏幕中的坐标: ${startAxis[0]} - ${startAxis[1]}")
        trojan.debug("前置页面龙字初始坐标: ${axis!![0]} - ${axis[1]}")
        trojan.debug("弹窗龙字目标坐标在屏幕中的坐标: ${destinationAxis[0]} - ${destinationAxis[1]}")
        val offsetX = -startAxis[0]
        val offsetY = -startAxis[1]
        val matrix = Matrix()
        matrix.setTranslate(offsetX.toFloat(), offsetY.toFloat())

        val floatAxis = floatArrayOf(axis[0].toFloat(), axis[1].toFloat())
        val floatDestinationAxis = floatArrayOf(destinationAxis[0].toFloat(), destinationAxis[1].toFloat())
        matrix.mapPoints(floatAxis)
        matrix.mapPoints(floatDestinationAxis)

        trojan.debug("弹窗页面龙字初始坐标: ${floatAxis[0]} - ${floatAxis[1]}")
        trojan.debug("弹窗页面龙字目标坐标: ${floatDestinationAxis[0]} - ${floatDestinationAxis[1]}")


        val pathAnimator = ObjectAnimator.ofFloat(view, View.X, View.Y, Path().apply {
            /* 动画初始位置为卡片展示位置（原点在左上角） */
            moveTo(floatAxis[0], floatAxis[1])
            quadTo(floatDestinationAxis[0], floatAxis[1], floatDestinationAxis[0], floatDestinationAxis[1])
        }).apply {
            interpolator = AccelerateInterpolator()
        }

        val scaleXAnimator = ObjectAnimator.ofFloat(view, View.SCALE_X, .2f, 1f).apply {
            interpolator = FastOutSlowInInterpolator()
            view.pivotX = .5f
            view.pivotY = .5f
        }

        val scaleYAnimator = ObjectAnimator.ofFloat(view, View.SCALE_Y, .2f, 1f).apply {
            interpolator = FastOutSlowInInterpolator()
            view.pivotX = .5f
            view.pivotY = .5f
        }

        AnimatorSet().apply {
            playTogether(scaleXAnimator, scaleYAnimator, pathAnimator)
            duration = 650L

            doOnStart { binding?.libReadDialogCalendarDragonWordDragonWordWidget?.visibility = View.VISIBLE }
            doOnEnd {
                onEnd()
            }
        }.start()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is LoginResultEvent -> {
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    checkIsUnlock()
                }
            }

            is LoginInfoEvent -> {
                dismiss()
            }
        }
    }

    /**
     * 检测龙字是否点亮
     */
    private fun checkIsUnlock() {
        val timestamp = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(calendarDate)?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }

        readViewModel.checkUnlockDragonWordAchievement(DragonWordExplainRequest(calendarDate!!)).observe(this) { response ->
            response?.response?.let {
                if (it.data.isLitUp) {
                    isLitUp = true
                    binding?.libReadDialogCalendarDragonWordDragonWordWidget?.alpha = 1.0f
                    requestLatestDragonWordExplain()
                    EventBus.getDefault().post(CalendarLightEvent(data = timestamp, isLight = true))
                } else {
                    if (isToday) {
                        unlockDragonWord(timestamp)
                    } else {
                        requestLatestDragonWordExplainNoLitUp()
                    }
                }
            } ?: response?.errorResponse?.let {
                if (isToday) {
                    unlockDragonWord(timestamp)
                } else {
                    requestLatestDragonWordExplainNoLitUp()
                }
            }
        }
    }

    /**
     * 查询最新的龙字信息（已经点亮使用）
     */
    private fun requestLatestDragonWordExplain() {
        readViewModel.requestDragonWordExplainUnlocked(DragonWordExplainRequest(calendarDate!!)).observe(this) { response ->
            response?.response?.let {
                render(it.data)
            } ?: response?.errorResponse?.let {

            }
        }
    }

    /**
     * 解锁龙字成就
     */
    private fun unlockDragonWord(timestamp: Long) {
        readViewModel.unlockDragonWordAchievement().observe(this) { response ->
            response?.response?.let {
                binding?.libReadDialogCalendarDragonWordDragonWordWidget?.alpha = 1.0f
                render(it.data)
                EventBus.getDefault().post(CalendarLightEvent(data = timestamp, isLight = true))
            } ?: response?.errorResponse?.let {
                EventBus.getDefault().post(CalendarLightEvent(data = timestamp, isLight = false))
            }
        }
    }

    /**
     * 请求龙字信息（未点亮）
     */
    private fun requestLatestDragonWordExplainNoLitUp() {
        readViewModel.requestDragonWordExplainNoLitUp(DragonWordExplainRequest(calendarDate!!)).observe(this) { response ->
            response?.response?.let {
                render(it.data)
            } ?: response?.errorResponse?.let {

            }
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, CalendarDragonWordDialog::class.simpleName)
    }

    override fun getWidth(): Int {
        return WindowManager.LayoutParams.MATCH_PARENT
    }

    override fun getHeight(): Int {
        return WindowManager.LayoutParams.MATCH_PARENT
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return true
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getDimAmount(): Float {
        return when (sceneType!!) {
            SceneType.CALENDAR_MAIN -> dimAmount
            SceneType.ACHIEVEMENT_WALL -> .85f
        }
    }

    override fun getAnimationRes(): Int {
        return 0
    }
}