package com.sisyphe.framework.widget.snapHelper

import android.view.View
import androidx.recyclerview.widget.*

/**
 * 每次滑动一页（itemCount为每页滑动的数量）
 */
class ItemCountPagerSnapHelper(private val itemCount: Int) : SnapHelper() {

    private val TAG = "PagerSnapHelper"

    //垂直滑动
    private var mVerticalHelper: OrientationHelper? = null

    //水平滑动
    private var mHorizontalHelper: OrientationHelper? = null

    //宽
    private var mRecyclerViewWidth = 0

    //高
    private var mRecyclerViewHeight = 0

    //需要滑动距离
    private var mCurrentScrolledX = 0
    private var mCurrentScrolledY = 0

    //滑动距离
    private var mScrolledX = 0
    private var mScrolledY = 0

    //防止惯性滑动
    private var mFlung = false

    //当前页码
    private var currentPage = 0

    /**
     * RecyclerView 滑动监听器 获取滑动总距离
     */
    private val mScrollListener = object : RecyclerView.OnScrollListener() {
        private var scrolledByUser = false

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            if (newState == RecyclerView.SCROLL_STATE_DRAGGING) scrolledByUser = true
            if (newState == RecyclerView.SCROLL_STATE_IDLE && scrolledByUser) {
                scrolledByUser = false
            }
        }

        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            mScrolledX += dx
            mScrolledY += dy
            if (scrolledByUser) {
                mCurrentScrolledX += dx
                mCurrentScrolledY += dy
            }
        }
    }
    override fun onFling(velocityX: Int, velocityY: Int): Boolean {
        super.onFling(velocityX, velocityY)
        return false
    }

    override fun attachToRecyclerView(recyclerView: RecyclerView?) {
        super.attachToRecyclerView(recyclerView)
        recyclerView?.run {
            addOnScrollListener(mScrollListener)
            post {
                println("$TAG RecyclerViewWidth: $width===$height")

                mRecyclerViewWidth = width
                mRecyclerViewHeight = height
            }
        }
    }

    /**
     * 找到需要对齐的 ItemView
     *  out[0] 是水平轴的距离 （x）   out[1] 垂直轴的距离(y)
     */
    override fun calculateDistanceToFinalSnap(
        layoutManager: RecyclerView.LayoutManager,
        targetView: View
    ): IntArray {
        val out = IntArray(2)
        if (layoutManager.canScrollHorizontally()) {
            out[0] =
                getHorizontalHelper(layoutManager)?.let { distanceToStart(targetView, it) } ?: 0
            out[1] = 0
        } else if (layoutManager.canScrollVertically()) {
            out[0] = 0
            out[1] = getVerticalHelper(layoutManager)?.let { distanceToStart(targetView, it) } ?: 0
        }
        return out
    }

    private fun distanceToStart(targetView: View, orientationHelper: OrientationHelper): Int {
        return orientationHelper.getDecoratedStart(targetView) - orientationHelper.startAfterPadding
    }

    /**
     *计算 snapView 到要对齐的位置之间的距离。
     */
    override fun findTargetSnapPosition(
        layoutManager: RecyclerView.LayoutManager?,
        velocityX: Int,
        velocityY: Int
    ): Int {
        //获取当前滑动到的位置：targetPosition如果为-1代表滑动到头了  不能在进行滑动
        val targetPosition = getTargetPosition(layoutManager)
        mFlung = targetPosition != RecyclerView.NO_POSITION
        println("$TAG findTargetSnapPosition, pos: $targetPosition")
        return targetPosition
    }

    /**
     * 是用来帮助对齐 ItemView 的
     */
    override fun findSnapView(layoutManager: RecyclerView.LayoutManager?): View? {
        if (mFlung) {
            resetCurrentScrolled()
            mFlung = false
            return null
        }
        if (layoutManager == null) return null
        val targetPosition = getTargetPosition(layoutManager)
        println("$TAG findSnapView, pos: $targetPosition")
        if (targetPosition == RecyclerView.NO_POSITION) return null
        layoutManager.startSmoothScroll(createScroller(layoutManager).apply {
            this?.targetPosition = targetPosition
        })
        return null
    }

    private fun getTargetPosition(layoutManager: RecyclerView.LayoutManager?): Int {
        /**
         * 计算最大分页
         */
        val modularVal = (layoutManager?.itemCount ?: 0f).toFloat() % itemCount.toFloat()
        var maxPage = if (modularVal > 0f) {
            (layoutManager?.itemCount ?: 0) / itemCount + 1
        } else {
            (layoutManager?.itemCount ?: 0) / itemCount
        }
        --maxPage

        /**
         * 临时解决方案，当前列表刷新显示数据处于第一页时，同步该PagerSnapHelper当前页currentPage不一致的计算方法（主要应对刷新后页面显示第一页，而与helper中当前页码不一致的问题，暂时无法计算实现显示页与helper页码一致的问题）
         */
        val firstPosition = when (layoutManager) {
            is StaggeredGridLayoutManager -> {
                layoutManager.findFirstVisibleItemPositions(IntArray(2))[0]
            }

            is GridLayoutManager -> {
                layoutManager.findFirstVisibleItemPosition()
            }

            is LinearLayoutManager -> {
                layoutManager.findFirstVisibleItemPosition()
            }

            else -> {
                ((currentPage - 1) * itemCount) + 1
            }
        }
        if (firstPosition == 0) {
            currentPage = 0
        }

        /**
         * page 获取需要滑动Item个数
         */
        val page = when {
            //向右滑动
            mCurrentScrolledX > 0 -> ++currentPage//mScrolledX / mRecyclerViewWidth + 1
            //向左滑动
            mCurrentScrolledX < 0 -> --currentPage//mScrolledX / mRecyclerViewWidth
            //向下滑动
            mCurrentScrolledY > 0 -> ++currentPage//mScrolledY / mRecyclerViewHeight + 1
            //向上滑动
            mCurrentScrolledY < 0 -> --currentPage//mScrolledY / mRecyclerViewHeight
            else -> RecyclerView.NO_POSITION
        }

        /**
         * 最大值和最小值校验
         */
        if (currentPage > maxPage) {
            currentPage = maxPage
        } else if (currentPage <= 0) {
            currentPage = 0
        }

        println("$TAG getTargetPosition, mScrolledX: $mScrolledX, mCurrentScrolledX: $mCurrentScrolledX page: $page, currentPage: $currentPage")

        resetCurrentScrolled()
        return if (currentPage == RecyclerView.NO_POSITION) RecyclerView.NO_POSITION else currentPage * itemCount
    }

    //重新赋值xy
    private fun resetCurrentScrolled() {
        mCurrentScrolledX = 0
        mCurrentScrolledY = 0
    }

    private fun getVerticalHelper(layoutManager: RecyclerView.LayoutManager): OrientationHelper? {
        if (mVerticalHelper == null || mVerticalHelper?.layoutManager !== layoutManager) {
            mVerticalHelper = OrientationHelper.createVerticalHelper(layoutManager)
        }
        return mVerticalHelper
    }

    private fun getHorizontalHelper(layoutManager: RecyclerView.LayoutManager): OrientationHelper? {
        if (mHorizontalHelper == null || mHorizontalHelper?.layoutManager !== layoutManager) {
            mHorizontalHelper = OrientationHelper.createHorizontalHelper(layoutManager)
        }
        return mHorizontalHelper
    }
}
