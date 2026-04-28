package com.sisyphe.mobile.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.sisyphe.toolkit.PixelUtil;

import java.lang.ref.WeakReference;


/**
 * com.zhehe.sisyphe.widget
 */
public class AutoPollRecyclerView extends RecyclerView {
    private static final long TIME_AUTO_POLL = 40;
    AutoPollTask autoPollTask;
    private boolean running;
    private boolean canRun;


    public AutoPollRecyclerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        autoPollTask = new AutoPollTask(this);
    }

    //开启:如果正在运行,先停止->再开启
    public void start() {
        if (running)
            stop();
        canRun = true;
        running = true;
        postDelayed(autoPollTask, TIME_AUTO_POLL);
    }

    public void stop() {
        running = false;
        removeCallbacks(autoPollTask);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        boolean isTouch = true;
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (running)
                    stop();
                isTouch = true;
                break;
            case MotionEvent.ACTION_UP:
                isTouch = true;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_OUTSIDE:
                if (canRun)
                    start();
                break;
            case MotionEvent.ACTION_MOVE:
                isTouch = false;
                break;
        }
        return isTouch;
    }

    @Override
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.translate(PixelUtil.px(-300), PixelUtil.px(140f));
        canvas.rotate(-30);
    }

    static class AutoPollTask implements Runnable {
        private final WeakReference<AutoPollRecyclerView> mReference;
        private boolean isLeft = true;

        //使用弱引用持有外部类引用->防止内存泄漏
        public AutoPollTask(AutoPollRecyclerView reference) {
            this.mReference = new WeakReference<AutoPollRecyclerView>(reference);
        }

        @Override
        public void run() {
            AutoPollRecyclerView recyclerView = mReference.get();
            if (recyclerView != null && recyclerView.running && recyclerView.canRun) {
                recyclerView.computeVerticalScrollOffset();
                if (Math.abs((int) recyclerView.getTag()) >= PixelUtil.px(500) - PixelUtil.px(30)) {
                    isLeft = false;
                }
                if (Math.abs((int) recyclerView.getTag()) <= 6) {
                    isLeft = true;
                }
                if (isLeft) {
                    recyclerView.scrollBy(1, 1);
                } else {
                    recyclerView.scrollBy(-1, -1);
                }
                recyclerView.postDelayed(recyclerView.autoPollTask, TIME_AUTO_POLL);
            }
        }
    }

}
