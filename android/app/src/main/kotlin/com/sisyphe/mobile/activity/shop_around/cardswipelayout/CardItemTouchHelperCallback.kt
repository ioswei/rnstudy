package com.sisyphe.mobile.activity.shop_around.cardswipelayout

import android.graphics.Canvas
import android.view.View
import androidx.annotation.NonNull
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ItemTouchHelper
import java.util.*

/**
 * @author yuqirong
 */

class CardItemTouchHelperCallback<T>(
    @NonNull private val adapter: RecyclerView.Adapter<*>,
    @NonNull private var dataList: MutableList<T>
) : ItemTouchHelper.Callback() {

    private var mListener: OnSwipeListener<T>? = null

    // 使用栈结构记录被移除的卡片数据
    private val removedItemsStack: Stack<T> = Stack()

    constructor(
        @NonNull adapter: RecyclerView.Adapter<*>,
        @NonNull dataList: MutableList<T>,
        listener: OnSwipeListener<T>?
    ) : this(adapter, dataList) {
        this.mListener = listener
    }

    private fun <T> checkIsNull(t: T?): T {
        if (t == null) {
            throw NullPointerException()
        }
        return t
    }

    fun setOnSwipedListener(listener: OnSwipeListener<T>?) {
        this.mListener = listener
    }

    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        val dragFlags = 0
        var swipeFlags = 0
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is CardLayoutManager) {

            if (dataList.size > 1) {
                // 允许左右滑动
                swipeFlags = ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
            } else {
                swipeFlags = ItemTouchHelper.RIGHT
            }


        }
        return makeMovementFlags(dragFlags, swipeFlags)
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        return false
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        // 移除 onTouchListener,否则触摸滑动会乱了
        viewHolder.itemView.setOnTouchListener(null)
        val layoutPosition = viewHolder.layoutPosition

        if (direction == ItemTouchHelper.LEFT) {
            // 向左滑动 - 删除卡片
            val removedItem = dataList[layoutPosition]
            dataList.removeAt(layoutPosition)
            // 记录被移除的卡片到栈中
            removedItemsStack.push(removedItem)
            adapter.notifyDataSetChanged()
            mListener?.onSwiped(
                viewHolder,
                removedItem,
                CardConfig.SWIPED_LEFT
            )
        } else if (direction == ItemTouchHelper.RIGHT) {
            // 向右滑动 - 召回上一张卡片
            if (!removedItemsStack.isEmpty()) {
                // 从栈中取出最近移除的卡片
                val recalledItem = removedItemsStack.pop()
                // 将卡片添加回数据集的顶部位置
                dataList.add(0, recalledItem)
                adapter.notifyDataSetChanged()
                mListener?.onCardRecalled(
                    viewHolder,
                    recalledItem
                )
            } else {
                // 没有可召回的卡片，保持原逻辑
                val removedItem = dataList[layoutPosition]
                dataList.removeAt(layoutPosition)
                adapter.notifyDataSetChanged()
                mListener?.onSwiped(
                    viewHolder,
                    removedItem,
                    CardConfig.SWIPED_RIGHT
                )
            }
        }

        // 当没有数据时回调 mListener
        if (adapter.itemCount == 0) {
            mListener?.onSwipedClear()
        }
    }

    override fun isItemViewSwipeEnabled(): Boolean {
        return false
    }

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
        val itemView = viewHolder.itemView
        if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
            val ratio = dX / getThreshold(recyclerView, viewHolder)
            // ratio 最大为 1 或 -1
            val boundedRatio = ratio.coerceIn(-1f, 1f)

            itemView.rotation = boundedRatio * CardConfig.DEFAULT_ROTATE_DEGREE
            val childCount = recyclerView.childCount

            // 处理卡片层叠效果
            if (childCount > CardConfig.DEFAULT_SHOW_ITEM) {
                for (position in 1 until childCount - 1) {
                    val index = childCount - position - 1
                    val view = recyclerView.getChildAt(position)
                    updateCardViewProperties(view, index, boundedRatio, itemView)
                }
            } else {
                for (position in 0 until childCount - 1) {
                    val index = childCount - position - 1
                    val view = recyclerView.getChildAt(position)
                    updateCardViewProperties(view, index, boundedRatio, itemView)
                }
            }

            mListener?.onSwiping(
                viewHolder,
                boundedRatio,
                when {
                    boundedRatio < 0 -> CardConfig.SWIPING_LEFT
                    boundedRatio > 0 -> CardConfig.SWIPING_RIGHT
                    else -> CardConfig.SWIPING_NONE
                }
            )
        }
    }

    private fun updateCardViewProperties(
        view: View,
        index: Int,
        ratio: Float,
        itemView: View
    ) {
        view.scaleX = 1 - index * CardConfig.DEFAULT_SCALE + Math.abs(ratio) * CardConfig.DEFAULT_SCALE
        view.scaleY = 1 - index * CardConfig.DEFAULT_SCALE + Math.abs(ratio) * CardConfig.DEFAULT_SCALE
        view.translationY = if (CardConfig.CARD_DIRECTION_IS_UP) {
            ((index - Math.abs(ratio)) * itemView.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y) * -1
        } else {
            (index - Math.abs(ratio)) * itemView.measuredHeight / CardConfig.DEFAULT_TRANSLATE_Y
        }
    }

    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
        super.clearView(recyclerView, viewHolder)
        viewHolder.itemView.rotation = 0f
    }

    private fun getThreshold(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Float {
        return recyclerView.width * getSwipeThreshold(viewHolder)
    }
}

