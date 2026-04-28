package com.sisyphe.indoormap.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.ScaleAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibIndoorLayoutStoreBarBinding
import com.sisyphe.toolkit.roundPx
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 门店地图站点控件
 */
@SuppressWarnings("CustomViewStyleable")
class IndoorStoreBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private val binding = LibIndoorLayoutStoreBarBinding.inflate(LayoutInflater.from(context), this, true)

    private var onCollapsedListener: () -> Unit = {}

    private var onChangedListener: () -> Unit = {}

    private var showTheme = Theme.COLLAPSED

    enum class Theme {
        COLLAPSED,
        EXPANDED
    }

    private var hasInitialize = false

    init {
        val ta = context.obtainStyledAttributes(attrs, R.styleable.lib_indoor_IndoorView)
        showTheme = when (ta.getInt(R.styleable.lib_indoor_IndoorView_show_theme, 0)) {
            0 -> Theme.COLLAPSED
            1 -> Theme.EXPANDED
            else -> Theme.COLLAPSED
        }
        ta.recycle()

        initTheme()

//        binding.libIndoorLayoutStoreBarContainer.viewTreeObserver.addOnDrawListener {
//            if (!hasInitialize) {
//                hasInitialize = true
//                val widgetWidth = binding.libIndoorLayoutStoreBarContainer.width
//            }
//        }

        binding.libIndoorLayoutStoreBarContainer.apply {
            layoutParams = layoutParams.apply {
                width = 0
            }
        }

        playAnimation()
    }

    private fun playAnimation() {
        if (Theme.COLLAPSED == showTheme) {
            binding.libIndoorLayoutStoreBarContainer.visibility = View.INVISIBLE
            launch(Dispatchers.IO) {
                delay(1000)
                withContext(Dispatchers.Main) {
                    animateSlideRight()
                }
            }
        }
    }

    fun setShowTheme(showTheme: Theme) {
        this.showTheme = showTheme
        initTheme()
    }

    private fun initTheme() {
        when (showTheme) {
            Theme.COLLAPSED -> {
                binding.libIndoorLayoutStoreBarLocationView.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_shape)
                binding.libIndoorLayoutStoreBarContainer.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_store_shape)
                binding.libIndoorLayoutStoreBarCollapsedButton.visibility = View.GONE

                binding.libIndoorLayoutStoreBarLocationStore.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        setMargins(30.roundPx(), 0, 0, 0)
                    }
                }
            }

            Theme.EXPANDED -> {
                binding.libIndoorLayoutStoreBarLocationView.setBackgroundColor(Color.TRANSPARENT)
                binding.libIndoorLayoutStoreBarContainer.setBackgroundColor(Color.TRANSPARENT)
                binding.libIndoorLayoutStoreBarCollapsedButton.visibility = View.VISIBLE

                binding.libIndoorLayoutStoreBarLocationStore.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        setMargins(18.roundPx(), 0, 0, 0)
                    }
                }
            }
        }
    }

    fun setStoreName(storeName: String) {
        binding.libIndoorLayoutStoreBarLocationStore.text = String.format("%s", storeName)

        playAnimation()
    }

    fun setStoreType(isWinWillStore: Boolean) {
        if (Theme.COLLAPSED == showTheme) {
            if (isWinWillStore) {
                binding.libIndoorLayoutStoreBarLocationView.setColorFilter(Color.parseColor("#D7A462"))
                binding.libIndoorLayoutStoreBarContainer.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_store_shape_win_will)
                binding.libIndoorLayoutStoreBarLocationStore.setTextColor(Color.parseColor("#5C3705"))
                binding.libIndoorLayoutStoreBarChangeButton.setTextColor(Color.parseColor("#5C3705"))
                binding.libIndoorLayoutStoreBarChangeButton.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_change_shape_win_will)
            } else {
                binding.libIndoorLayoutStoreBarLocationView.setColorFilter(Color.parseColor("#046626"))
                binding.libIndoorLayoutStoreBarContainer.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_store_shape)
                binding.libIndoorLayoutStoreBarLocationStore.setTextColor(Color.parseColor("#046626"))
                binding.libIndoorLayoutStoreBarChangeButton.setTextColor(Color.parseColor("#046626"))
                binding.libIndoorLayoutStoreBarChangeButton.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_change_shape)
            }
        } else {
//            if (isWinWillStore) {
//                binding.libIndoorLayoutStoreBarLocationView.setColorFilter(Color.parseColor("#D7A462"))
//                binding.libIndoorLayoutStoreBarContainer.setBackgroundColor(Color.TRANSPARENT)
//                binding.libIndoorLayoutStoreBarLocationStore.setTextColor(Color.parseColor("#5C3705"))
//                binding.libIndoorLayoutStoreBarChangeButton.setTextColor(Color.parseColor("#5C3705"))
//                binding.libIndoorLayoutStoreBarChangeButton.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_change_shape_win_will)
//                binding.libIndoorLayoutStoreBarCollapsedButton.visibility = View.VISIBLE
//            } else {
            binding.libIndoorLayoutStoreBarLocationView.setColorFilter(Color.parseColor("#046626"))
            binding.libIndoorLayoutStoreBarContainer.setBackgroundColor(Color.TRANSPARENT)
            binding.libIndoorLayoutStoreBarLocationStore.setTextColor(Color.parseColor("#046626"))
            binding.libIndoorLayoutStoreBarChangeButton.setTextColor(Color.parseColor("#046626"))
            binding.libIndoorLayoutStoreBarChangeButton.setBackgroundResource(R.drawable.lib_indoor_activity_win_will_map_ic_location_change_shape)
            binding.libIndoorLayoutStoreBarCollapsedButton.visibility = View.VISIBLE
//            }
        }
    }

    /**
     * 门店切换
     */
    fun setSwitchButtonVisibility(visibility: Int) {
        when (visibility) {
            View.VISIBLE -> {
                binding.libIndoorLayoutStoreBarChangeButton.visibility = View.VISIBLE
                binding.libIndoorLayoutStoreBarContainer.isEnabled = true
            }

            else -> {
                binding.libIndoorLayoutStoreBarChangeButton.visibility = View.GONE
                binding.libIndoorLayoutStoreBarContainer.isEnabled = true
            }
        }
    }

    fun setOnChangeStoreListener(onChanged: () -> Unit) {
        this.onChangedListener = onChanged
    }

    fun setOnCollapsedListener(onCollapsed: () -> Unit) {
        this.onCollapsedListener = onCollapsed
    }

    fun bindListener() {
        binding.libIndoorLayoutStoreBarCollapsedButton.setOnClickListener { onCollapsedListener() }
        binding.libIndoorLayoutStoreBarContainer.setOnClickListener { binding.libIndoorLayoutStoreBarChangeButton.performClick() }
        binding.libIndoorLayoutStoreBarChangeButton.setOnClickListener {
            onChangedListener()
        }
    }

    private fun animateSlideRight() {
        binding.libIndoorLayoutStoreBarContainer.startAnimation(
            ScaleAnimation(
                0F, 1F, 1F, 1F,
                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0.5f,
            ).apply {
                duration = 300
                interpolator = AccelerateInterpolator()
                fillBefore = true
                fillAfter = true

                setAnimationListener(object : AnimationListener {
                    override fun onAnimationStart(animation: Animation?) {
                        binding.libIndoorLayoutStoreBarContainer.visibility = View.VISIBLE
                    }

                    override fun onAnimationEnd(animation: Animation?) {
                    }

                    override fun onAnimationRepeat(animation: Animation?) {
                    }
                })
            }
        )
    }

}