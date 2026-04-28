package com.sobot.chat.sissyphe

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView


/**
 * 设置grid的间距
 * 左边不设，右边不设
 */
class FunctionItemDecoration(private val spanCount: Int, private var spaceHorizontal: Int, private var spaceVertical: Int) : RecyclerView.ItemDecoration() {


    //private int spacing; //间隔
    private var includeEdge //是否包含边缘
            = false

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        super.getItemOffsets(outRect, view, parent, state)
        //这里是关键，需要根据你有几列来判断
        val position = parent.getChildAdapterPosition(view) // item position
        val column = position % spanCount // item column
        if (includeEdge) {
            outRect.left = spaceHorizontal - column * spaceHorizontal / spanCount // spacing - column * ((1f / spanCount) * spacing)
            outRect.right = (column + 1) * spaceHorizontal / spanCount // (column + 1) * ((1f / spanCount) * spacing)
            if (position < spanCount) { // top edge
                outRect.top = spaceVertical
            }
            outRect.bottom = spaceVertical // item bottom
        } else {
            outRect.left = column * spaceHorizontal / spanCount // column * ((1f / spanCount) * spacing)
            outRect.right = spaceHorizontal - (column + 1) * spaceHorizontal / spanCount // spacing - (column + 1) * ((1f /    spanCount) * spacing)
            if (position >= spanCount) {
                outRect.top = spaceVertical // item top
            }
        }
    }


}