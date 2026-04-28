package com.sisyphe.mirror.decoration

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.sisyphe.toolkit.roundDp


class SpacesItemDecoration(private val itemDecorationCount: Int, val horizontal: Int, val vertical: Int) : ItemDecoration() {
    private val horizontalSpaces = horizontal.roundDp()
    private val verticalSpaces = vertical.roundDp()
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        if (parent.getChildAdapterPosition(view) % itemDecorationCount == 0) {
            outRect.left = 0
            outRect.right = horizontalSpaces
            outRect.bottom = verticalSpaces
        } else if (parent.getChildAdapterPosition(view) % itemDecorationCount == 1) {
            outRect.left = horizontalSpaces
            outRect.right = 0
            outRect.bottom = verticalSpaces
        }
    }
}