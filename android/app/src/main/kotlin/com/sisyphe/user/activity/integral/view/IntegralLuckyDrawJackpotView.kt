package com.sisyphe.user.activity.integral.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.forEach
import androidx.core.view.forEachIndexed
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.LuckyDrawDetailResponse
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawExplainDialog
import com.sisyphe.mobile.databinding.LibUserIntegralLuckyDrawJackpotViewBinding

/**
 * 积分抽奖奖池模块（6个一下使用）
 */
class IntegralLuckyDrawJackpotView : ConstraintLayout {
    private var fragmentManager: FragmentManager? = null

    //最外层控件（View）离屏幕边缘的距离16dp
    private val viewMargin = 12.roundPx()

    //该内容控件离外层控件框的距离（由于每个item设置间距为9dp，左右距离本来是18dp，但是由于左右设置间距1dp，故这里为8dp），
    private val itemMargin = 0.roundPx()

    //每个item的间距为9dp
    private val spacing = 9.roundPx()

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    )

    var binding: LibUserIntegralLuckyDrawJackpotViewBinding? = null

    val totalMargin = itemMargin * 2
    var viewWidth = screenWidth
    var itemWidth = screenWidth

    init {
        binding =
            LibUserIntegralLuckyDrawJackpotViewBinding.inflate(
                LayoutInflater.from(context),
                this,
                true
            )
        layoutParams = ViewGroup.LayoutParams(
            screenWidth - viewMargin * 2,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        this.visibility = GONE
    }

    /**
     * 计算相关View宽度
     */
    private fun computeWidth(spanCount: Int) {
        val totalCount = binding?.libUserIntegralLuckyDrawJackpotItem?.childCount ?: 1
        viewWidth = screenWidth - viewMargin * 2
        itemWidth = (viewWidth - totalMargin - spacing * totalCount) / totalCount
        binding?.libUserIntegralLuckyDrawJackpotItem?.forEachIndexed { index, view ->
            if (spanCount - 1 < index) {
                view.visibility = GONE
            } else {
                view.visibility = VISIBLE
            }
        }
    }

    /**
     * 先调用
     */
    fun dealDataShow(
        prizeBeans: MutableList<LuckyDrawDetailResponse.PrizeBean>,
        supportFragmentManager: FragmentManager
    ) {
        if (prizeBeans.size == 0) {
            return
        }
        this.fragmentManager = supportFragmentManager
        computeWidth(prizeBeans.size)
        updateUI(prizeBeans)
        binding?.libUserIntegralLuckyDrawJackpotItem?.forEach {
            it.layoutParams.width = itemWidth
        }
        this.visibility = VISIBLE
    }

    private fun updateUI(prizeBeans: MutableList<LuckyDrawDetailResponse.PrizeBean>) {
        prizeBeans.forEachIndexed { index, prizeBean ->
            val imageUrl = prizeBean.imgUrl
            val limitCount = prizeBean.prizeTotalLimitAmount
            val prizeName = prizeBean.name
            when (index) {
                0 -> {
                    binding?.libUserIntegralLuckyDrawJackpotItem1CoverImage?.loadSrcImage(
                        url = imageUrl ?: "",
                        placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                        errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                    )
                    binding?.libUserActivityIntegralLuckyDrawJackpotItem1ValueDesc?.text = "共${limitCount}份"
                    binding?.libUserActivityIntegralLuckyDrawJackpotItem1Name?.text = prizeName

                    binding?.libUserIntegralLuckyDrawJackpotItem1Level?.apply {
                        text = when (prizeBean.prizeGrade?.value) {
                            "ONE" -> "一等奖"
                            "TWO" -> "二等奖"
                            "THREE" -> "三等奖"
                            "FOUR" -> "四等奖"
                            else -> "五等奖"
                        }
                        setTextColor(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> Color.parseColor("#C50000")
                                "TWO" -> Color.parseColor("#C37510")
                                "THREE" -> Color.parseColor("#046626")
                                "FOUR" -> Color.parseColor("#165F82")
                                else -> Color.parseColor("#333333")
                            }
                        )
                        setBackgroundResource(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                                "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                                "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                                "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                                else -> R.mipmap.lib_user_ic_integral_award_five_bg
                            }
                        )
                        visibility = if (prizeBean.prizeGrade != null) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }

                    }

                    binding?.libUserIntegralLuckyDrawJackpotItem1?.setRepeatClickListener {
                        jumpPrizeExplain(
                            prizeBean
                        )
                    }
                }

                1 -> {
                    binding?.libUserIntegralLuckyDrawJackpotItem2CoverImage?.loadSrcImage(
                        url = imageUrl ?: "",
                        placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                        errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                    )

                    binding?.libUserActivityIntegralLuckyDrawJackpotItem2ValueDesc?.text = "共${limitCount}份"
                    binding?.libUserActivityIntegralLuckyDrawJackpotItem2Name?.text = prizeName

                    binding?.libUserIntegralLuckyDrawJackpotItem2Level?.apply {
                        text = when (prizeBean.prizeGrade?.value) {
                            "ONE" -> "一等奖"
                            "TWO" -> "二等奖"
                            "THREE" -> "三等奖"
                            "FOUR" -> "四等奖"
                            else -> "五等奖"
                        }
                        setTextColor(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> Color.parseColor("#C50000")
                                "TWO" -> Color.parseColor("#C37510")
                                "THREE" -> Color.parseColor("#046626")
                                "FOUR" -> Color.parseColor("#165F82")
                                else -> Color.parseColor("#333333")
                            }
                        )
                        setBackgroundResource(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                                "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                                "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                                "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                                else -> R.mipmap.lib_user_ic_integral_award_five_bg
                            }
                        )
                        visibility = if (prizeBean.prizeGrade != null) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                    binding?.libUserIntegralLuckyDrawJackpotItem2?.setRepeatClickListener {
                        jumpPrizeExplain(
                            prizeBean
                        )
                    }
                }

                2 -> {
                    binding?.libUserIntegralLuckyDrawJackpotItem3CoverImage?.loadSrcImage(
                        url = imageUrl ?: "",
                        placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                        errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                    )

                    binding?.libUserActivityIntegralLuckyDrawJackpotItem3ValueDesc?.text = "共${limitCount}份"
                    binding?.libUserActivityIntegralLuckyDrawJackpotItem3Name?.text = prizeName
                    binding?.libUserIntegralLuckyDrawJackpotItem3Level?.apply {
                        text = when (prizeBean.prizeGrade?.value) {
                            "ONE" -> "一等奖"
                            "TWO" -> "二等奖"
                            "THREE" -> "三等奖"
                            "FOUR" -> "四等奖"
                            else -> "五等奖"
                        }
                        setTextColor(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> Color.parseColor("#C50000")
                                "TWO" -> Color.parseColor("#C37510")
                                "THREE" -> Color.parseColor("#046626")
                                "FOUR" -> Color.parseColor("#165F82")
                                else -> Color.parseColor("#333333")
                            }
                        )
                        setBackgroundResource(
                            when (prizeBean.prizeGrade?.value) {
                                "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                                "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                                "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                                "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                                else -> R.mipmap.lib_user_ic_integral_award_five_bg
                            }
                        )
                        visibility = if (prizeBean.prizeGrade != null) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }

                    }
                    binding?.libUserIntegralLuckyDrawJackpotItem3?.setRepeatClickListener {
                        jumpPrizeExplain(
                            prizeBean
                        )
                    }
                }
            }
        }
    }

    private fun jumpPrizeExplain(prizeBean: LuckyDrawDetailResponse.PrizeBean) {
        fragmentManager?.let {
            IntegralLuckyDrawExplainDialog(mPrizeBean = prizeBean).show(it, null)
        }
    }

}