package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.LayoutRes
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import java.io.Serializable
import kotlin.math.abs

/**
 * recyclerview轮播器
 */
class RvBanner @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr), Runnable {

    private var bannerLoader: BannerLoader? = null
    private var mInterval = 0
    private var isShowIndicator = false
    private var mSelectedDrawable: Drawable? = null
    private var mUnselectedDrawable: Drawable? = null
    private var mIndicatorSize = 0
    private var mIndicatorSpace = 0
    private var mSpace = 0
    private var rvbBottomSpace = 0

    private var mRecyclerView: RecyclerView
    private var indicatorContainer: RecyclerView
    private var indicatorAdapter: IndicatorAdapter

    private var mAdapter: RecyclerAdapter? = null
    private var onRvBannerClickListener: OnRvBannerClickListener? = null
    private var onSwitchRvBannerListener: OnSwitchRvBannerListener? = null
    private val mData = mutableListOf<Any>()
    private var startX = 0
    private var startY: Int = 0
    private var currentIndex: Int = 0
    private var isPlaying = false
    private var isTouched = false
    private var isAutoPlaying = false
    private var isLoopRoll = false

    @LayoutRes
    private var layoutResId = -1

    init {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.RvBanner)
        mInterval = typedArray.getInt(R.styleable.RvBanner_rvb_interval, 5000)
        isShowIndicator = typedArray.getBoolean(R.styleable.RvBanner_rvb_showIndicator, true)
        isAutoPlaying = typedArray.getBoolean(R.styleable.RvBanner_rvb_autoPlaying, true)
        isLoopRoll = typedArray.getBoolean(R.styleable.RvBanner_rvb_isLoop, true)
        val sd: Drawable? = typedArray.getDrawable(R.styleable.RvBanner_rvb_indicatorSelectedSrc)
        val usd: Drawable? = typedArray.getDrawable(R.styleable.RvBanner_rvb_indicatorUnselectedSrc)
        val bottomMargin = typedArray.getDimension(R.styleable.RvBanner_rvb_indicatorBottomMargin, 0f)
        mSelectedDrawable = if (sd == null) {
            generateDefaultDrawable(Color.WHITE)
        } else {
            if (sd is ColorDrawable) {
                generateDefaultDrawable(sd.color)
            } else {
                sd
            }
        }
        mUnselectedDrawable = if (usd == null) {
            generateDefaultDrawable(Color.GRAY)
        } else {
            if (usd is ColorDrawable) {
                generateDefaultDrawable(usd.color)
            } else {
                usd
            }
        }
        mIndicatorSize = typedArray.getDimensionPixelSize(R.styleable.RvBanner_rvb_indicatorSize, 6.roundPx())
        mIndicatorSpace = typedArray.getDimensionPixelSize(R.styleable.RvBanner_rvb_indicatorSpace, 4.roundPx())
        mSpace = typedArray.getDimensionPixelSize(R.styleable.RvBanner_rvb_space, 0)
        val indicatorMargin = typedArray.getDimensionPixelSize(R.styleable.RvBanner_rvb_indicatorMargin, 0)
        rvbBottomSpace = typedArray.getDimensionPixelSize(R.styleable.RvBanner_rvb_bottom_space, 0)
        val gravity = when (typedArray.getInt(R.styleable.RvBanner_rvb_indicatorGravity, 1)) {
            0 -> {
                GravityCompat.START
            }

            2 -> {
                GravityCompat.END
            }

            else -> {
                Gravity.CENTER
            }
        }
        typedArray.recycle()

        mRecyclerView = RecyclerView(context)

        try {
            val field = mRecyclerView.javaClass.getDeclaredField("mMaxFlingVelocity")
            field.isAccessible = true
            field[mRecyclerView] = 400
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
        }

        val snapHelper: PagerSnapHelper = object : PagerSnapHelper() {
            override fun findTargetSnapPosition(
                layoutManager: RecyclerView.LayoutManager,
                velocityX: Int,
                velocityY: Int
            ): Int {
                if (mData.size <= 0) return 0
                currentIndex = super.findTargetSnapPosition(layoutManager, velocityX, velocityY)
                if (isTouched) {
                    isTouched = false
                    switchIndicator()
                }
                return currentIndex
            }
        }

        mAdapter = RecyclerAdapter()
        with(mRecyclerView) {
            snapHelper.attachToRecyclerView(this)
            layoutManager = LinearLayoutManager(
                context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = mAdapter
        }

        val vpLayoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        vpLayoutParams.bottomMargin = rvbBottomSpace
        addView(mRecyclerView, vpLayoutParams)

        //指示器部分
        indicatorContainer = RecyclerView(context)
        val indicatorLayoutManager =
            LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        indicatorContainer.layoutManager = indicatorLayoutManager
        indicatorAdapter = IndicatorAdapter()
        indicatorContainer.adapter = indicatorAdapter
        val params = LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.BOTTOM or gravity
        params.setMargins(
            indicatorMargin + mSpace - mIndicatorSpace / 2, indicatorMargin,
            indicatorMargin + mSpace - mIndicatorSpace / 2, (indicatorMargin + bottomMargin).toInt()
        )
        addView(indicatorContainer, params)
        if (!isShowIndicator) {
            indicatorContainer.visibility = GONE
        }
    }

    override fun run() {
        if (isLoopRoll || currentIndex < mData.size - 1) {
            mRecyclerView.smoothScrollToPosition(++currentIndex)
            switchIndicator()
        }
        if (isAutoPlaying) {
            postDelayed(this, mInterval.toLong())
        }
    }

    /**
     * 默认指示器是一系列直径为6dp的小圆点
     */
    private fun generateDefaultDrawable(color: Int): GradientDrawable {
        val gradientDrawable = GradientDrawable()
        gradientDrawable.setSize(6.roundPx(), 6.roundPx())
        gradientDrawable.cornerRadius = 6.px()
        gradientDrawable.setColor(color)
        return gradientDrawable
    }

    /**
     * 设置是否显示指示器
     * @param show 显示
     */
    private fun setShowIndicator(show: Boolean) {
        isShowIndicator = show
        indicatorContainer.visibility = if (isShowIndicator) VISIBLE else GONE
    }

    /**
     * 设置轮播间隔时间
     * @param millisecond 时间毫秒
     */
    fun setIndicatorInterval(millisecond: Int) {
        mInterval = millisecond
    }

    fun setRvbBottomSpace(bottomSpace: Int) {
        rvbBottomSpace = bottomSpace
        mRecyclerView.apply {
            post {
                val layouts = this.layoutParams as LayoutParams
                layouts.setMargins(0, 0, 0, bottomSpace)
            }
        }
    }

    /**
     * 设置是否自动播放（上锁）
     * @param playing 开始播放
     */
    @Synchronized
    private fun setPlaying(playing: Boolean) {
        mAdapter?.let {
            if (isAutoPlaying) {
                if (!isPlaying && playing && it.itemCount > 2) {
                    postDelayed(this, mInterval.toLong())
                    isPlaying = true
                } else if (isPlaying && !playing) {
                    removeCallbacks(this)
                    isPlaying = false
                }
            }
        }
    }

    fun play() {
        setPlaying(true)
    }

    fun pause() {
        setPlaying(false)
    }

    /**
     * 设置是否滚动播放
     * @param isAutoPlaying true  是自动滚动播放,false 是禁止自动滚动
     */
    fun setAutoPlaying(isAutoPlaying: Boolean) {
        this.isAutoPlaying = isAutoPlaying
    }

    private fun setLoopRoll(loopRoll: Boolean) {
        isLoopRoll = loopRoll
    }

    fun getCurrentIndex(): Int {
        val leftView = mRecyclerView.layoutManager?.getChildAt(0)
        leftView?.let {
            return mRecyclerView.layoutManager?.getPosition(it) ?: 0
        }
        return 0
    }

    fun getItemCount(): Int {
        return mAdapter?.itemCount ?: 0
    }

    /**
     * 设置轮播数据集
     */
    fun setRvBannerData(data: MutableList<Any>, @LayoutRes layoutResId: Int) {
        if (data.size <= 0) return
        this.layoutResId = layoutResId
        setAutoPlaying(isAutoPlaying && data.size > 1)
        setShowIndicator(isShowIndicator && data.size > 1)
        setLoopRoll(isLoopRoll && data.size > 1)
        setPlaying(false)
        mData.apply {
            clear()
            addAll(data)
        }

        post {
            mAdapter?.notifyDataSetChanged()
            currentIndex = if (isLoopRoll) Int.MAX_VALUE / 2 - Int.MAX_VALUE / 2 % mData.size else 0
            if (isShowIndicator) {
                indicatorAdapter.notifyDataSetChanged()
            }
            switchIndicator()
            mRecyclerView.scrollToPosition(currentIndex)
            setPlaying(mData.size > 1)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        //手动触摸的时候，停止自动播放，根据手势变换
        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                startX = ev.x.toInt()
                startY = ev.y.toInt()
                parent.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_MOVE -> {
                val moveX = ev.x.toInt()
                val moveY = ev.y.toInt()
                val disX = moveX - startX
                val disY = moveY - startY
                val hasMoved = 2 * abs(disX) > abs(disY)
                parent.requestDisallowInterceptTouchEvent(hasMoved)
                if (hasMoved) {
                    setPlaying(false)
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> if (!isPlaying) {
                isTouched = true
                setPlaying(true)
            }

            else -> {}
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setPlaying(true)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        setPlaying(false)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        if (visibility == GONE || visibility == INVISIBLE) {
            // 停止轮播
            setPlaying(false)
        } else if (visibility == VISIBLE) {
            // 开始轮播
            setPlaying(true)
        }
        super.onWindowVisibilityChanged(visibility)
    }

    /**
     * 改变导航的指示点
     */
    private fun switchIndicator() {
        if (mData.size > 0) {
            val indicatorIndex = if (isLoopRoll) {
                currentIndex % mData.size
            } else {
                currentIndex.coerceAtMost(mData.size - 1)
            }

            onSwitchRvBannerListener?.switchBanner(indicatorIndex)

            if (isShowIndicator) {
                indicatorAdapter.setPosition(indicatorIndex)
            }
        }
    }

    fun setImageLoader(imageLoader: BannerLoader) {
        this.bannerLoader = imageLoader
    }

    interface OnSwitchRvBannerListener {
        fun switchBanner(position: Int)
    }

    fun setOnSwitchRvBannerListener(listener: OnSwitchRvBannerListener) {
        onSwitchRvBannerListener = listener
    }

    interface OnRvBannerClickListener {
        fun onClick(position: Int)
    }

    fun setOnRvBannerClickListener(onRvBannerClickListener: OnRvBannerClickListener) {
        this.onRvBannerClickListener = onRvBannerClickListener
    }

    /**
     * 视图与数据加载
     */
    interface BannerLoader : Serializable {
        fun displayBanner(itemView: View, data: Any, position: Int)
    }

    /**
     * RecyclerView适配器
     */
    private inner class RecyclerAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val itemView = LayoutInflater.from(context).inflate(layoutResId, parent, false)
            val params = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            params.leftMargin = mSpace
            params.rightMargin = mSpace
            itemView.layoutParams = params
            return object : RecyclerView.ViewHolder(itemView) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val index = if (isLoopRoll) position % mData.size else position
            bannerLoader?.displayBanner(holder.itemView, mData[index], position)
            holder.itemView.setOnClickListener {
                onRvBannerClickListener?.onClick(if (isLoopRoll) currentIndex % mData.size else currentIndex)
            }
        }

        override fun getItemCount(): Int {
            return if (mData.isNotEmpty()) if (isLoopRoll) Int.MAX_VALUE else mData.size else 0
        }
    }

    /**
     * 标示点适配器
     */
    private inner class IndicatorAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        var currentPosition = 0
        fun setPosition(currentPosition: Int) {
            if (this.currentPosition != currentPosition) {
                val lastPosition = this.currentPosition
                this.currentPosition = currentPosition
                if (lastPosition >= 0) notifyItemChanged(lastPosition)
                if (currentPosition >= 0) notifyItemChanged(currentPosition)
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val mLinearLayout = LinearLayout(context)
            mLinearLayout.orientation = LinearLayout.HORIZONTAL
            mLinearLayout.gravity = Gravity.CENTER
            val lp = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            lp.height = mIndicatorSize
            lp.width = lp.height
            lp.setMargins(mIndicatorSpace / 2, 0, mIndicatorSpace / 2, 0)
            mLinearLayout.layoutParams = lp
            val bannerPoint = ImageView(context)
            val imageParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            mLinearLayout.addView(bannerPoint, imageParams)
            return object : RecyclerView.ViewHolder(mLinearLayout) {}
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val banner = holder.itemView as LinearLayout
            val bannerPoint = banner.getChildAt(0) as ImageView
            bannerPoint.setImageDrawable(if (currentPosition == position) mSelectedDrawable else mUnselectedDrawable)
        }

        override fun getItemCount(): Int {
            return mData.size
        }
    }
}