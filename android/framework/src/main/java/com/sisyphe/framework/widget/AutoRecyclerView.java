package com.sisyphe.framework.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

public class AutoRecyclerView extends RecyclerView {
    private boolean isCanTouch;

    public AutoRecyclerView(Context context) {
        super(context);
    }

    public AutoRecyclerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public AutoRecyclerView(Context context, @Nullable AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    public void setCanTouch(boolean touch) {
        isCanTouch = touch;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (!isCanTouch) {
//            pause();
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public void setLayoutManager(LayoutManager layout) {
        super.setLayoutManager(layout);
//        pause();
    }
}
