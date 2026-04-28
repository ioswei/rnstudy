package com.sisyphe.market.fragment.view

import android.content.Context
import androidx.recyclerview.widget.GridLayoutManager

class MarketHomeCustomGridLayoutManager(context: Context?, spanCount: Int, orientation: Int, reverseLayout: Boolean) :
    GridLayoutManager(context, spanCount, orientation, reverseLayout) {

    private var scrollEnabled = true

    fun setScrollEnabled(scrollEnabled: Boolean) {
        this.scrollEnabled = scrollEnabled
    }

    override fun canScrollHorizontally(): Boolean {
        return scrollEnabled && super.canScrollHorizontally()
    }

    override fun canScrollVertically(): Boolean {
        return scrollEnabled && super.canScrollVertically()
    }
}