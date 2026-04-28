package com.sisyphe.framework.view

import android.content.Context
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

/**
 * 第一个ItemView放大效果
 */
class EnlargeLinearLayoutManager(context: Context?, orientation: Int, reverseLayout: Boolean) :
    LinearLayoutManager(
        context,
        orientation,
        reverseLayout
    ) {
    override fun scrollHorizontallyBy(
        dx: Int,
        recycler: RecyclerView.Recycler?,
        state: RecyclerView.State?
    ): Int {
        var d = 0f
        var b = 0f
        val view = findViewByPosition(findFirstVisibleItemPosition())
        if (view != null) {
            d = view.paddingTop * 2f / view.height
            b = abs(view.x) / view.width
            view.scaleX = 1 + d * (1 - b)
            view.scaleY = 1 + d * (1 - b)
        }
        val view2 = if (dx > 0) {
            findViewByPosition(findFirstVisibleItemPosition() + 1)
        } else {
            findViewByPosition(findFirstCompletelyVisibleItemPosition())
        }
        if (view2 != null) {
            view2.scaleX = 1 + d * b
            view2.scaleY = 1 + d * b
        }
        return super.scrollHorizontallyBy(dx, recycler, state)
    }
}