package com.sisyphe.framework.widget;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * GridLayoutManager（网格布局）设置item的间隔
 */

public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

    private final int spanCount; //列数
    //private int spacing; //间隔
    private final boolean includeEdge; //是否包含边缘
    private final int spaceHorizontal; //位移间距HORIZONTAL
    private final int spaceVertical;//位移间距VERTICAL
    private final int headerCount;//列表头数量

    public GridSpacingItemDecoration(int spanCount, int spaceHorizontal, int spaceVertical, boolean includeEdge) {
        this.spanCount = spanCount;
        this.spaceHorizontal = spaceHorizontal;
        this.spaceVertical = spaceVertical;
        this.includeEdge = includeEdge;
        headerCount = 0;
    }

    public GridSpacingItemDecoration(int spanCount, int spaceHorizontal, int spaceVertical, boolean includeEdge, int headerCount) {
        this.spanCount = spanCount;
        this.spaceHorizontal = spaceHorizontal;
        this.spaceVertical = spaceVertical;
        this.includeEdge = includeEdge;
        this.headerCount = headerCount;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {

        //这里是关键，需要根据你有几列来判断
        int position = parent.getChildAdapterPosition(view); // item position
        int column = (position - headerCount) % spanCount; // item column
        if (position < headerCount) return;

        if (includeEdge) {
            outRect.left = spaceHorizontal - column * spaceHorizontal / spanCount; // spacing - column * ((1f / spanCount) * spacing)
            outRect.right = (column + 1) * spaceHorizontal / spanCount; // (column + 1) * ((1f / spanCount) * spacing)

            if ((position - headerCount) < spanCount) { // top edge
                outRect.top = spaceVertical;
            }
            outRect.bottom = spaceVertical; // item bottom
        } else {
            outRect.left = column * spaceHorizontal / spanCount; // column * ((1f / spanCount) * spacing)
            outRect.right = spaceHorizontal - (column + 1) * spaceHorizontal / spanCount; // spacing - (column + 1) * ((1f /    spanCount) * spacing)
            if ((position - headerCount) >= spanCount) {
                outRect.top = spaceVertical; // item top
            }
        }
    }
}