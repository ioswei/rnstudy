package com.sisyphe.framework.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.ref.WeakReference;

/**
 * 自动来回滚动组件，支持手动滑动
 */
public class AutoPollRecyclerView2 extends RecyclerView {
    private static final long TIME_AUTO_POLL = 15;
    public boolean isLeft = false;//是否向左滑动
    AutoPollTask autoPollTask;
    private boolean running; //标示是否正在自动轮询
    private boolean canRun;//标示是否可以自动轮询,可在不需要的是否置false

    public AutoPollRecyclerView2(Context context, @Nullable AttributeSet attrs) {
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

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (running)
                    stop();
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_OUTSIDE:
                if (canRun)
                    start();
                break;
        }
        return super.onTouchEvent(e);
    }

    static class AutoPollTask implements Runnable {
        private final WeakReference<AutoPollRecyclerView2> mReference;

        //使用弱引用持有外部类引用->防止内存泄漏
        public AutoPollTask(AutoPollRecyclerView2 reference) {
            this.mReference = new WeakReference<>(reference);
//            AutoPollRecyclerView2 recyclerView = this.mReference.get();
//
//            recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
//                @Override
//                public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
//                    super.onScrollStateChanged(recyclerView, newState);
//                }
//
//                @Override
//                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
//                    super.onScrolled(recyclerView, dx, dy);
//                    LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
//                    if (layoutManager != null) {
//                        int firstCompletelyVisibleItemPosition = layoutManager.findFirstCompletelyVisibleItemPosition();
//                        if (firstCompletelyVisibleItemPosition == 0) {//滑动到顶部
//                            ((AutoPollRecyclerView2) recyclerView).isLeft = false;
//                        }
//
//                        int lastCompletelyVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition();
//                        if (lastCompletelyVisibleItemPosition == layoutManager.getItemCount() - 1) {//滑动到底部
//                            ((AutoPollRecyclerView2) recyclerView).isLeft = true;
//                        }
//                    }
//                }
//            });
        }

        @Override
        public void run() {
            AutoPollRecyclerView2 recyclerView = mReference.get();
            if (recyclerView != null && recyclerView.running && recyclerView.canRun && !recyclerView.isLeft) {
                recyclerView.scrollBy(1, 0);
                recyclerView.postDelayed(recyclerView.autoPollTask, TIME_AUTO_POLL);
            } else if (recyclerView != null && recyclerView.running && recyclerView.canRun) {
                recyclerView.scrollBy(-1, 0);
                recyclerView.postDelayed(recyclerView.autoPollTask, TIME_AUTO_POLL);
            }

        }
    }
}

