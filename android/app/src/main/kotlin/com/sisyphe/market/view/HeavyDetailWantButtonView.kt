package com.sisyphe.market.view

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutHeavyWantButtonBinding
import com.sisyphe.toolkit.animateShow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

/**
 * 我的想要
 */
class HeavyDetailWantButtonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val binding: LibMarketLayoutHeavyWantButtonBinding = LibMarketLayoutHeavyWantButtonBinding.inflate(LayoutInflater.from(context), this, true)

    private companion object {
        const val ANIMATION_DURATION = 600L
    }

    private lateinit var heavyWantButtonEntity: HeavyWantButtonEntity

    private var onWantButtonClick: (HeavyWantButtonEntity) -> Unit = {}

    fun setOnWantButtonClick(onWantButtonClick: (HeavyWantButtonEntity) -> Unit) {
        this.onWantButtonClick = onWantButtonClick
    }

    init {
        binding.libMarketLayoutHeavyWantNumber.visibility = View.INVISIBLE
        binding.libMarketLayoutHeavyWantButton.visibility = View.INVISIBLE
        binding.libMarketLayoutHeavyWantButtonIcon.visibility = View.VISIBLE
        binding.libMarketLayoutHeavyWantButton.addAnimatorListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                updateHeavyWantButtonEntity(heavyWantButtonEntity)
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }

        })

        binding.root.setOnClickListener {
            LoginJumpUtils.isLoginJump(context) {
                if (this.heavyWantButtonEntity.isWant) {
                    this.heavyWantButtonEntity.isWant = false
                    this.heavyWantButtonEntity.wantNumber = (this.heavyWantButtonEntity.wantNumber - 1)

                    updateHeavyWantButtonEntity(this.heavyWantButtonEntity)
                } else {
                    this.heavyWantButtonEntity.isWant = true
                    this.heavyWantButtonEntity.wantNumber = (this.heavyWantButtonEntity.wantNumber + 1)

                    binding.libMarketLayoutHeavyWantButton.visibility = View.VISIBLE
                    binding.libMarketLayoutHeavyWantButtonIcon.visibility = View.INVISIBLE
                    binding.libMarketLayoutHeavyWantNumber.visibility = View.INVISIBLE

                    binding.libMarketLayoutHeavyWantButton.progress = 1f
                    binding.libMarketLayoutHeavyWantButton.playAnimation()
                }

                onWantButtonClick(this.heavyWantButtonEntity)
            }
        }
    }

    fun updateHeavyWantButtonEntity(heavyWantButtonEntity: HeavyWantButtonEntity) {
        this.heavyWantButtonEntity = heavyWantButtonEntity

        if (0 == this.heavyWantButtonEntity.wantNumber) {
            binding.libMarketLayoutHeavyWantNumber.visibility = View.INVISIBLE
            binding.libMarketLayoutHeavyWantButton.visibility = View.INVISIBLE

            if (this.heavyWantButtonEntity.isWant) {
                binding.libMarketLayoutHeavyWantButtonIcon.apply {
                    animateShow(animationDuration = ANIMATION_DURATION)
                    setImageResource(R.drawable.like_filled)
                    imageTintList = ColorStateList.valueOf(Color.parseColor("#FFC50000"))
                }
            } else {
                binding.libMarketLayoutHeavyWantButtonIcon.apply {
                    animateShow(animationDuration = ANIMATION_DURATION)
                    setImageResource(R.drawable.like_line)
                    imageTintList = if (1 == heavyWantButtonEntity.themeColor) {
                        ColorStateList.valueOf(Color.parseColor("#FFFFFF"))
                    } else {
                        ColorStateList.valueOf(Color.parseColor("#000000"))
                    }
                }
            }
        } else {
            binding.libMarketLayoutHeavyWantNumber.apply {
                animateShow(animationDuration = ANIMATION_DURATION)
                text = heavyWantButtonEntity.wantNumber.toString()
            }
            binding.libMarketLayoutHeavyWantButton.visibility = View.INVISIBLE

            if (this.heavyWantButtonEntity.isWant) {
                binding.libMarketLayoutHeavyWantButtonIcon.apply {
                    animateShow(animationDuration = ANIMATION_DURATION)
                    if (1 == heavyWantButtonEntity.themeColor) {
                        setImageResource(R.drawable.gap_like_filled)
                        imageTintList = ColorStateList.valueOf(Color.parseColor("#FFC50000"))
                    } else {
                        setImageResource(R.drawable.gap_like_filled)
                        imageTintList = ColorStateList.valueOf(Color.parseColor("#FFC50000"))
                    }
                }

                if (1 == this.heavyWantButtonEntity.themeColor) {
                    binding.libMarketLayoutHeavyWantNumber.setTextColor(ColorStateList.valueOf(Color.parseColor("#C50000")))
                } else {
                    binding.libMarketLayoutHeavyWantNumber.setTextColor(ColorStateList.valueOf(Color.parseColor("#C50000")))
                }
            } else {
                binding.libMarketLayoutHeavyWantButtonIcon.apply {
                    animateShow(animationDuration = ANIMATION_DURATION)
                    setImageResource(R.drawable.gap_like_line)
                    imageTintList = if (1 == heavyWantButtonEntity.themeColor) {
                        ColorStateList.valueOf(Color.parseColor("#FFFFFF"))
                    } else {
                        ColorStateList.valueOf(Color.parseColor("#000000"))
                    }
                }

                binding.libMarketLayoutHeavyWantNumber.setTextColor(
                    if (1 == this.heavyWantButtonEntity.themeColor) {
                        ColorStateList.valueOf(Color.parseColor("#FFFFFF"))
                    } else {
                        ColorStateList.valueOf(Color.parseColor("#000000"))
                    }
                )
            }
        }
    }
}

data class HeavyWantButtonEntity(
    var id: Int,
    var wantNumber: Int,
    var isWant: Boolean,
    var themeColor: Int
)