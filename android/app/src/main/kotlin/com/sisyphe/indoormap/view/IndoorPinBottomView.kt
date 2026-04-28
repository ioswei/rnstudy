package com.sisyphe.indoormap.view

import android.content.Context
import android.graphics.Color
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.TranslateAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.mobile.R
import com.sisyphe.indoormap.adapter.IndoorHotWordsAdapter
import com.sisyphe.mobile.databinding.LibIndoorLayoutIndoorPinBottomBinding
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class IndoorPinBottomView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibIndoorLayoutIndoorPinBottomBinding.inflate(LayoutInflater.from(context), this, true)

    private var onChangeStoreListener: () -> Unit = {}

    private var onSearchBarClickListener: () -> Unit = {}

    private var onHotWordsClickListener: (String) -> Unit = {}

    private var onAnimationEndListener: (ViewState) -> Unit = {}

    private var currentState = ViewState.OPEN

    enum class ViewState {
        OPEN,
        CLOSE
    }

    @Inject
    lateinit var hotWordsAdapter: IndoorHotWordsAdapter

    private val standardSearchIcon =
        ResourcesCompat.getDrawable(context.resources, R.drawable.lib_indoor_layout_indoor_search_icon_collapsed, null)?.apply {
            setBounds(0, 0, minimumWidth, minimumHeight)
        }

    private val winWillSearchIcon =
        ResourcesCompat.getDrawable(context.resources, R.drawable.lib_indoor_layout_indoor_search_icon_collapsed_win_will, null)
            ?.apply {
                setBounds(0, 0, minimumWidth, minimumHeight)
            }

    fun setOnChangeStoreListener(onChangeStoreListener: () -> Unit) {
        this.onChangeStoreListener = onChangeStoreListener
    }

    fun setOnSearchBarClickListener(onSearchBarClickListener: () -> Unit) {
        this.onSearchBarClickListener = onSearchBarClickListener
    }

    fun setOnHotWordsClickListener(onHotWordsClickListener: (String) -> Unit) {
        this.onHotWordsClickListener = onHotWordsClickListener
    }

    fun setOnAnimationEndListener(onAnimationEndListener: (ViewState) -> Unit) {
        this.onAnimationEndListener = onAnimationEndListener
    }

    init {
        with(binding.libIndoorLayoutIndoorPinBottomStoreBarView) {
            setOnChangeStoreListener {
                onChangeStoreListener()
            }

            bindListener()
        }

        /* 搜索框按钮 */
        with(binding.libIndoorLayoutIndoorPinBottomSearchBar) {
            setOnClickListener {
                onSearchBarClickListener()
            }
        }

        /* 热词 */
        with(binding.libIndoorLayoutIndoorPinBottomHotWordsRecyclerView) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = hotWordsAdapter.apply {
                setOnClickListener {
                    onHotWordsClickListener(it)
                }
            }

            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    val position = (view.layoutParams as RecyclerView.LayoutParams).viewLayoutPosition

                    if (position < (parent.adapter?.itemCount ?: 0) - 1) {
                        outRect.set(0, 0, 12.roundPx(), 0)
                    }
                }
            })
        }
    }

    fun setStoreName(storeName: String) {
        binding.libIndoorLayoutIndoorPinBottomStoreBarView.setStoreName(storeName)
    }

    fun setStoreType(isWinWillStore: Boolean) {
        binding.libIndoorLayoutIndoorPinBottomStoreBarView.setStoreType(isWinWillStore)
        if (isWinWillStore) {
            binding.libIndoorLayoutIndoorPinBottomHotWordsRecyclerView.setBackgroundColor(Color.parseColor("#25262D"))
            binding.libIndoorLayoutIndoorPinBottomSearchBar.setCompoundDrawables(winWillSearchIcon, null, null, null)
        } else {
            binding.libIndoorLayoutIndoorPinBottomHotWordsRecyclerView.setBackgroundColor(Color.WHITE)
            binding.libIndoorLayoutIndoorPinBottomSearchBar.setCompoundDrawables(standardSearchIcon, null, null, null)
        }

        hotWordsAdapter.notifyThemeUpdate(isWinWillStore)
    }

    /**
     * 门店切换
     */
    fun setSwitchButtonVisibility(visibility: Int) {
        binding.libIndoorLayoutIndoorPinBottomStoreBarView.setSwitchButtonVisibility(visibility)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestHotWords()
    }

    /**
     * 请求热词
     */
    private fun requestHotWords() {
        searchViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = "4")).observe(activity) { response ->
            response?.cacheResponse?.let {
                hotWordsAdapter.insert(it.data.pick { hotWordsEntity -> hotWordsEntity.shadingKey })
            }
        }
    }

    fun open() {
        if (ViewState.CLOSE == currentState) {
            slideFromOutsideToBottom()
        }
    }

    fun close(isOpenMonitor: Boolean = true) {
        if (ViewState.OPEN == currentState) {
            slideToOutside(isOpenMonitor)
        }
    }

    private fun slideToOutside(isOpenMonitor: Boolean) {
        this.startAnimation(
            TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0F, Animation.RELATIVE_TO_SELF, 0F,
                Animation.RELATIVE_TO_SELF, 0F, Animation.RELATIVE_TO_SELF, 1F
            ).apply {
                duration = 200
                interpolator = AccelerateInterpolator()
                fillBefore = true
                fillAfter = true

                setAnimationListener(object : AnimationListener {
                    override fun onAnimationStart(animation: Animation?) {
                    }

                    override fun onAnimationEnd(animation: Animation?) {
                        currentState = ViewState.CLOSE
                        if (isOpenMonitor) {
                            onAnimationEndListener(ViewState.CLOSE)
                        }
                    }

                    override fun onAnimationRepeat(animation: Animation?) {
                    }
                })
            }
        )
    }

    private fun slideFromOutsideToBottom() {
        this.startAnimation(
            TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0F, Animation.RELATIVE_TO_SELF, 0F,
                Animation.RELATIVE_TO_SELF, 1F, Animation.RELATIVE_TO_SELF, 0F
            ).apply {
                duration = 150
                interpolator = AccelerateInterpolator()
                fillBefore = true
                fillAfter = true

                setAnimationListener(object : AnimationListener {
                    override fun onAnimationStart(animation: Animation?) {
                    }

                    override fun onAnimationEnd(animation: Animation?) {
                        currentState = ViewState.OPEN
                        onAnimationEndListener(ViewState.OPEN)
                    }

                    override fun onAnimationRepeat(animation: Animation?) {
                    }

                })
            }
        )
    }

}