package com.sisyphe.read.activities.dialog

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.AlphaAnimation
import androidx.core.animation.doOnEnd
import androidx.fragment.app.FragmentManager
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.mobile.databinding.LibReadDialogCalendarEasterEggBinding
import com.sisyphe.read.activities.adapter.CalendarEasterEggAdapter
import com.sisyphe.toolkit.calculateAxis
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 阅历彩蛋弹窗
 *
 * @param destinationAxis 关闭弹窗时收纳的控件位置（如果为空时则不执行收起的动画）
 */
@AndroidEntryPoint
class CalendarEasterEggDialog(
    private val destinationAxis: IntArray = intArrayOf(),
    private val calendarEasterEggEntity: CalendarEasterEggResponse.CalendarEasterEggEntity,
    private val onDismissListener: () -> Unit = {}
) : BaseDialogFragment(), CoroutineScope by MainScope() {

    private var binding: LibReadDialogCalendarEasterEggBinding? = null

    @Inject
    lateinit var calendarEasterEggAdapter: CalendarEasterEggAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogCalendarEasterEggBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libReadDialogCalendarEasterEggType?.text = String.format("%s", calendarEasterEggEntity.prizeTitle)

        binding?.libReadDialogCalendarEasterEggBox?.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = calendarEasterEggAdapter
            addItemDecoration(object : ItemDecoration() {

                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    when (parent.getChildAdapterPosition(view)) {
                        0 -> {
                            outRect.top = 0.roundPx()
                            outRect.bottom = 6.roundPx()
                        }

                        calendarEasterEggAdapter.itemCount - 1 -> {
                            outRect.top = 6.roundPx()
                            outRect.bottom = 0.roundPx()
                        }

                        else -> {
                            outRect.top = 6.roundPx()
                            outRect.bottom = 6.roundPx()
                        }
                    }
                }
            })
        }

        binding?.libReadDialogCalendarEasterEggNegativeButton?.setOnClickListener {
            /* 关闭时把卡片周围的氛围效果控件全部隐藏 */
            animateHideDecorationWidget()
            animateDismiss()
        }

        expand()
    }

    /**
     * 动画隐藏氛围小挂件
     */
    private fun animateHideDecorationWidget() {
        val alphaAnimation = AlphaAnimation(1f, 0f).apply {
            duration = 150
            interpolator = AccelerateInterpolator()
            fillAfter = true
        }
        binding?.libReadDialogCalendarEasterEggTitle?.startAnimation(alphaAnimation)
        binding?.libReadDialogCalendarEasterEggLeftFlag?.startAnimation(alphaAnimation)
        binding?.libReadDialogCalendarEasterEggRightFlag?.startAnimation(alphaAnimation)
    }

    /**
     * 展开福利数据，组装成列表
     * 此处产品逻辑要求：每层根据 rewardImgUrl 字段是否为空判断；如果为空则使用每种类型的数据渲染每种类型的样式，如果不为空则该种类型所有数据只使用一张远程图片渲染（对的所有数组合并到一张远程图片）
     * what the fuck is it!
     */
    private fun expand() {
        val adapterEntityList = arrayListOf<CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity>()
        /* 根据福利类型组装普通福利列表 */
        when (calendarEasterEggEntity.rewardType) {
            /* 积分 */
            1 -> {
                val welfarePackageUrl = calendarEasterEggEntity.rewardImgUrl
                if (welfarePackageUrl.isNotEmpty()) {
                    adapterEntityList.add(
                        CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                            calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.WELFARE_PACKAGE,
                            welfarePackageUrl = welfarePackageUrl
                        )
                    )
                } else {
                    if (null != calendarEasterEggEntity.integralPrizeRespDTO) {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.NORMAL_INTEGRAL,
                                integralEntity = calendarEasterEggEntity.integralPrizeRespDTO
                            )
                        )
                    }
                }
            }

            /* 券 */
            2 -> {
                val welfarePackageUrl = calendarEasterEggEntity.rewardImgUrl
                if (welfarePackageUrl.isNotEmpty()) {
                    adapterEntityList.add(
                        CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                            calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.WELFARE_PACKAGE,
                            welfarePackageUrl = welfarePackageUrl
                        )
                    )
                } else {
                    calendarEasterEggEntity.applyCouponResponseDTOS.forEach {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.COUPON,
                                couponEntity = it
                            )
                        )
                    }
                }
            }

            /* 图文 */
            3 -> {
                val extraEntity = calendarEasterEggEntity.textResDto
                val imageTextRecommendEntity = calendarEasterEggEntity.imageTextRecommendDTO
                if (null != extraEntity) {
                    val welfarePackageUrl = calendarEasterEggEntity.rewardImgUrl
                    if (welfarePackageUrl.isNotEmpty()) {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.WELFARE_PACKAGE,
                                welfarePackageUrl = welfarePackageUrl
                            )
                        )
                    } else {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.CUSTOM,
                                textResEntity = extraEntity
                            )
                        )
                    }
                } else if (null != imageTextRecommendEntity) {
                    val welfarePackageUrl = calendarEasterEggEntity.rewardImgUrl
                    if (welfarePackageUrl.isNotEmpty()) {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.WELFARE_PACKAGE,
                                welfarePackageUrl = welfarePackageUrl
                            )
                        )
                    } else {
                        adapterEntityList.add(
                            CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity(
                                calendarEasterEggAdapterType = CalendarEasterEggAdapter.CalendarEasterEggAdapterEntity.CalendarEasterEggAdapterType.CUSTOM,
                                textResEntity = CalendarEasterEggResponse.TextResEntity(
                                    buttonText = imageTextRecommendEntity.buttonCopy,
                                    guidingLanguage = "",
                                    imgUrl = imageTextRecommendEntity.recommendImgUrl,
                                    linkType = imageTextRecommendEntity.linkType,
                                    skipName = imageTextRecommendEntity.skipName,
                                    skipValue = imageTextRecommendEntity.skipValue,
                                    subSkipType = imageTextRecommendEntity.subSkipType,
                                    subSkipValue = imageTextRecommendEntity.subSkipValue,
                                    thumbnailUrl = "",
                                )
                            )
                        )
                    }
                }
            }

            else -> {

            }
        }

        calendarEasterEggAdapter.insert(arrayList = adapterEntityList)
    }

    private fun animateDismiss() {
        val targetView = binding?.libReadDialogCalendarEasterEggCard
        if (null != targetView && destinationAxis.isNotEmpty()) {
            targetView.getAnimationInitAxis { axis ->
                if (axis.isNotEmpty()) {
                    with(targetView) {
                        val pathAnimator = ObjectAnimator.ofFloat(this, View.X, View.Y, Path().apply {
                            /* 动画初始位置未卡片展示位置（原点在左上角） */
                            moveTo(axis[0].toFloat(), axis[1].toFloat() - statusBarHeight())
                            quadTo(destinationAxis[0].toFloat() / 2, axis[1].toFloat() - statusBarHeight(), destinationAxis[0].toFloat(), destinationAxis[1].toFloat() - statusBarHeight())
                        }).apply {
                            interpolator = AccelerateInterpolator()

                            doOnEnd {
                                onDismissListener()
                                dismiss()
                            }
                        }

                        val scaleXAnimator = ObjectAnimator.ofFloat(this, View.SCALE_X, 1f, 0.05f).apply {
                            interpolator = FastOutSlowInInterpolator()
                            pivotX = 0f
                            pivotY = 0f
                        }

                        val scaleYAnimator = ObjectAnimator.ofFloat(this, View.SCALE_Y, 1f, 0.05f).apply {
                            interpolator = FastOutSlowInInterpolator()
                            pivotX = 0f
                            pivotY = 0f
                        }

                        AnimatorSet().apply {
                            playTogether(scaleXAnimator, scaleYAnimator, pathAnimator)
                            duration = 500L
                        }.start()
                    }
                } else {
                    dismiss()
                }
            }
        } else {
            dismiss()
        }
    }

    /**
     * 获取动画初始坐标位置
     */
    private fun View.getAnimationInitAxis(block: (IntArray) -> Unit) {
        launch(Dispatchers.IO) {
            val axis = calculateAxis(this@getAnimationInitAxis)
            withContext(Dispatchers.Main) {
                block(axis)
            }
        }
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getHeight(): Int {
        return WindowManager.LayoutParams.MATCH_PARENT
    }

    override fun getDimAmount(): Float {
        return .8f
    }

    fun open(fm: FragmentManager) {
        show(fm, CalendarEasterEggDialog::class.simpleName)
    }
}