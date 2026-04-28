package com.sisyphe.user.widget

import android.R.attr
import android.content.Context
import android.util.AttributeSet

import android.view.View
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import com.pocket.doraemon.screenDpi
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan

class AuthorScrollBehavior(context: Context?, attrs: AttributeSet?) : CoordinatorLayout.Behavior<View>(context, attrs) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val titleHeight = 44f.roundPx() + statusBarHeight()

    private var isFirstOpen = true

    // 折叠高度
    private var isFoldHeight = IS_FOLD_HEIGHT

    // 展开高度
    private var noFoldHeight = NO_FOLD_HEIGHT

    // 下部布局高度
    private var bodyHeight = (screenWidth.toFloat() - titleHeight)

    // 是否折叠
    private var isFold = true

    // 顶部视图
    private var topView: View? = null
    private var childView: View? = null
    private var parentView: CoordinatorLayout? = null
    private var mTargetView: View? = null

    // 折叠状态监听 1：是否折叠；2：顶部是否划出屏幕
    private var mBlock: ((Boolean?, Boolean?) -> Unit)? = null

    // 滚动回调
    private var mScrollBlock: ((Float) -> Unit)? = null

    override fun onLayoutChild(parent: CoordinatorLayout, child: View, layoutDirection: Int): Boolean {
        topView = parent.getChildAt(0)
        childView = child
        parentView = parent
        if (isFirstOpen) {
            isFirstOpen = false
            trojan.debug("onLayoutChild.....")
            bodyHeight = (parent.height - titleHeight).toFloat()
            val params = child.layoutParams as CoordinatorLayout.LayoutParams
            params.height = bodyHeight.toInt()
            child.layoutParams = params
            child.layout(0, 0, parent.width, bodyHeight.toInt())
            child.translationY = if (isFold) {
                isFoldHeight
            } else {
                noFoldHeight
            }
            val topLayoutParams = topView?.layoutParams
            topLayoutParams?.height = if (isFold) {
                isFoldHeight.toInt()
            } else {
                noFoldHeight.toInt()
            }
            topView?.layoutParams = topLayoutParams
            topView?.layout(
                0, 0, parent.width, if (isFold) {
                    isFoldHeight.toInt()
                } else {
                    noFoldHeight.toInt()
                }
            )
            return true
        }
        return super.onLayoutChild(parent, child, attr.layoutDirection)
    }

    override fun onStartNestedScroll(coordinatorLayout: CoordinatorLayout, child: View, directTargetChild: View, target: View, axes: Int, type: Int): Boolean {
        trojan.debug("onStartNestedScroll:${(axes and ViewCompat.SCROLL_AXIS_VERTICAL) != 0}")
        return (axes and ViewCompat.SCROLL_AXIS_VERTICAL) != 0
    }

    override fun onNestedPreScroll(coordinatorLayout: CoordinatorLayout, child: View, target: View, dx: Int, dy: Int, consumed: IntArray, type: Int) {
        super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type)
        trojan.debug("onStartNestedScroll: $dy")
        if (target.id != -1) {
            mTargetView = target
        }
        val topView = coordinatorLayout.getChildAt(0)
        if (mTargetView?.id == child.id || topView.measuredHeight <= isFoldHeight) {
            // 在这个方法里面只处理向上滑动
            if (dy < 0) {
                return
            }

            var consumedY = dy
            var transY = child.translationY - dy
            var topTransY = transY - topView.measuredHeight

            trojan.debug(">>>>>>>>>transY:${transY}child.translationY:${child.translationY}dy:${dy}topView.height:${topView.height}")

            // 处理上滑到顶部的边界值（滑动后的位置小于最顶部的位置，不滑动又没有到顶部，所以直接将滑动值设置到顶部）
            if (transY < titleHeight && child.translationY > titleHeight) {
                // 滑动下部控件时，将滑动距离剪掉后，剩余的滑动值（该值需要被手动消耗掉）
                if (mTargetView?.parent != topView) {
                    consumedY = (child.translationY - titleHeight).toInt()
                }
                transY = titleHeight.toFloat()
                topTransY = transY - topView.measuredHeight
            }

            if (transY >= titleHeight) {
                child.translationY = transY
                // 如果头部布局的高度大于折叠后的高度，就进行折叠处理，否则进行滑动处理
                if (topView.measuredHeight > isFoldHeight) {
                    topView.apply {
                        translationY = 0f
                        val topParams = layoutParams
                        topParams.height = if ((measuredHeight - dy) < isFoldHeight) {
                            isFoldHeight.toInt()
                        } else {
                            measuredHeight - dy
                        }
                        layoutParams = topParams
                    }
                } else {
                    topView.translationY = topTransY
                    mBlock?.invoke(true, null)
                    isFold = true
                    if (topTransY < 0) {
                        mBlock?.invoke(null, true)
                    } else {
                        mBlock?.invoke(null, false)
                    }
                }
                mScrollBlock?.invoke(child.translationY - titleHeight)
                consumed[1] = consumedY
            }
            // 处理头部滑动到顶部后的惯性消耗（不处理会引发头部布局内部滚动）
            if (mTargetView?.parent == topView && child.translationY.toInt() == titleHeight) {
                consumed[1] = consumedY
            }
        }
    }

    override fun onNestedScroll(
        coordinatorLayout: CoordinatorLayout,
        child: View,
        target: View,
        dxConsumed: Int,
        dyConsumed: Int,
        dxUnconsumed: Int,
        dyUnconsumed: Int,
        type: Int,
        consumed: IntArray
    ) {
        super.onNestedScroll(coordinatorLayout, child, target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, type, consumed)
        if (target.id != -1) {
            mTargetView = target
        }
        val topView = coordinatorLayout.getChildAt(0)

        if (mTargetView?.id == child.id || topView.measuredHeight <= isFoldHeight) {
            // 在这个方法里只处理向下滑动
            if (dyUnconsumed > 0) {
                return
            }

            var transY = child.translationY - dyUnconsumed
            var topTransY = transY - topView.measuredHeight

            if (transY > isFoldHeight && child.translationY < isFoldHeight) {
                transY = isFoldHeight
                topTransY = 0f
            }
            if (transY >= titleHeight && transY <= isFoldHeight) {
                child.translationY = transY
                topView.translationY = topTransY
            }

            // 头部控件将要被新增的高度
            var modifyHeight = dyUnconsumed
            // 处理临界值，滑动距离大于剩余处理距离时，这是无法获取到需要修改的距离，就将剩余距离设置为需要修改的距离
            if (!isFold && transY > noFoldHeight && child.translationY < noFoldHeight) {
                transY = noFoldHeight
                modifyHeight = (child.translationY - noFoldHeight).toInt()
                trojan.debug("~~~~~~~~~~transY:$transY")
            }
            if (!isFold && transY >= isFoldHeight && transY <= noFoldHeight) {
                child.translationY = transY
                val topParams = topView.layoutParams
                topParams.height = (topView.measuredHeight - modifyHeight)
                topView.layoutParams = topParams
            }
            if (topTransY < 0) {
                mBlock?.invoke(null, true)
            } else {
                mBlock?.invoke(null, false)
            }
            mScrollBlock?.invoke(child.translationY - titleHeight)
        }
    }

    /**
     * 设置折叠状态
     * @param state true折叠 false展开
     */
    fun setFoldState(state: Boolean) {
        isFold = state
        childView?.apply {
            layout(0, 0, parentView?.width ?: 0, bodyHeight.toInt())
            // 折叠的高度
            val foldValue = (noFoldHeight - isFoldHeight)
            // 根据动画执行位置修改头部控件高度（只修改折叠部分）
            animate().setUpdateListener {
                val animateFoldValue = (it.animatedValue.toString().toFloat() * foldValue)
                topView?.apply {
                    val topLayoutParams = layoutParams
                    topLayoutParams?.height = if (isFold) {
                        (noFoldHeight - animateFoldValue).toInt()
                    } else {
                        (isFoldHeight + animateFoldValue).toInt()
                    }
                    layoutParams = topLayoutParams
                    layout(
                        0, 0, parentView?.width ?: 0, if (isFold) {
                            isFoldHeight.toInt()
                        } else {
                            noFoldHeight.toInt()
                        }
                    )
                }
                mScrollBlock?.invoke(translationY - titleHeight)
            }
            animate().translationY(
                if (isFold) {
                    isFoldHeight
                } else {
                    noFoldHeight
                }
            )
        }
        topView?.animate()?.translationY(0f)
        mBlock?.invoke(isFold, null)
    }

    /**
     * 折叠监听
     */
    fun setFoldBlock(foldBlock: ((Boolean?, Boolean?) -> Unit)? = null) {
        this.mBlock = foldBlock
    }

    /**
     * 滚动监听
     */
    fun setScrollBlock(scrollBlock: ((Float) -> Unit)? = null) {
        this.mScrollBlock = scrollBlock
    }

    companion object {
        fun from(view: View): AuthorScrollBehavior? {
            val mParams = view.layoutParams
            var mBehavior: AuthorScrollBehavior? = null
            if (mParams is CoordinatorLayout.LayoutParams) {
                mParams.behavior?.let {
                    if (it is AuthorScrollBehavior) {
                        mBehavior = it
                    }
                }
            }
            return mBehavior
        }

        // 标准dip
        private var standardDpi = 440

        // 标准比例
        private var standardProportion = screenWidth.toFloat() / standardDpi.toFloat()

        // 标准差值
        private var standardDifference = screenDpi.toFloat() - standardDpi.toFloat()

        // 折叠高度
        val IS_FOLD_HEIGHT = (screenWidth.toFloat() / 3.75f * 3.80f) + ((screenDpi.toFloat() - standardDpi.toFloat()) * (screenWidth.toFloat() / standardDpi.toFloat())) + 5

        // 展开高度
        val NO_FOLD_HEIGHT = (screenWidth.toFloat() / 3.75f * 5.27f) + ((screenDpi.toFloat() - standardDpi.toFloat()) * (screenWidth.toFloat() / standardDpi.toFloat())) + 5
    }

}