package com.sisyphe.mobile.activity.shop_around.cardswipelayout

import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.core.view.MotionEventCompat
import com.sisyphe.toolkit.roundPx

/**
 * @author yuqirong
 */

class CardLayoutManager(
    private val recyclerView: RecyclerView,
    private val itemTouchHelper: ItemTouchHelper
) : RecyclerView.LayoutManager() {

    init {
        checkNotNull(recyclerView)
        checkNotNull(itemTouchHelper)
    }

    override fun generateDefaultLayoutParams(): RecyclerView.LayoutParams {
        return RecyclerView.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        detachAndScrapAttachedViews(recycler)
        val itemCount = itemCount

        // 当数据源个数大于最大显示数时
        if (itemCount > CardConfig.DEFAULT_SHOW_ITEM) {
            for (position in CardConfig.DEFAULT_SHOW_ITEM downTo 0) {
                layoutCardView(recycler, position)
            }
        } else {
            // 当数据源个数小于或等于最大显示数时
            for (position in itemCount - 1 downTo 0) {
                layoutCardView(recycler, position)
            }
        }
    }

    /**
     * 初始位置
     */
    private fun layoutCardView(recycler: RecyclerView.Recycler, position: Int) {
        val view = recycler.getViewForPosition(position)
        addView(view)
        measureChildWithMargins(view, 0, 0)

        val widthSpace = width - getDecoratedMeasuredWidth(view)
        val heightSpace = height - getDecoratedMeasuredHeight(view)

        // RecyclerView 布局
        layoutDecoratedWithMargins(
            view,
            widthSpace / 2,
            44.roundPx(),
            widthSpace / 2 + getDecoratedMeasuredWidth(view),
            heightSpace / 2 + getDecoratedMeasuredHeight(view)
        )

        // 设置卡片缩放和位移
        when {
            position == CardConfig.DEFAULT_SHOW_ITEM -> {
                view.scaleX = 1 - (position - 1) * CardConfig.DEFAULT_SCALE
                view.scaleY = 1 - (position - 1) * CardConfig.DEFAULT_SCALE
                view.translationY =
                    if (CardConfig.CARD_DIRECTION_IS_UP) {
                        ((position - 1) * view.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y).toFloat() * -1
                    } else {
                        ((position - 1) * view.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y).toFloat()
                    }
            }

            position > 0 -> {
                view.scaleX = 1 - position * CardConfig.DEFAULT_SCALE
                view.scaleY = 1 - position * CardConfig.DEFAULT_SCALE
                if (CardConfig.CARD_DIRECTION_IS_UP) {
                    view.translationY = (position * view.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y).toFloat() * -1
                } else {
                    view.translationY = (position * view.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y).toFloat()
                }
            }

            else -> {
                view.setOnTouchListener(onTouchListener)
            }
        }
    }

    private val onTouchListener = View.OnTouchListener { v, event ->
        val childViewHolder = recyclerView.getChildViewHolder(v)
        if (MotionEventCompat.getActionMasked(event) == MotionEvent.ACTION_DOWN) {
            itemTouchHelper.startSwipe(childViewHolder)
        }
        false
    }
}