package com.sisyphe.user.widget;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.view.ViewCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.sisyphe.mobile.R;

import org.jetbrains.annotations.NotNull;

public class ParallaxCoordinatorBehavior extends AppBarLayout.Behavior {

    private static final float MAX_ZOOM_HEIGHT = 2000;//放大2倍的阻力，下拉最大高度到3000像素,放大至2倍
    private ImageView mIvScale;
    private CollapsingToolbarLayout mCollapsingToolbar;//折叠区
    private ConstraintLayout mConstraintPersonInfo;//个人信息
    private int mAppBarHeight = 0;//记录AppbarLayout原始高度
    private int mIvScaleHeight;//记录mIvScale高度
    private int mConstraintNoCollapsHeight;//记录mConstraintNoCollaps高度
    private int mConstraintPersonInfoHeight;//记录mConstraintPersonInfo高度
    private int onLayoutChildChild;//记录调用次数
    private float mTotalDy;//手指在Y轴滑动的总距离
    private float mScaleValue;//图片缩放比例
    private ValueAnimator valueAnimator;
    private int currentAppBarHeight;


    public ParallaxCoordinatorBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * AppBarLayout布局时调用
     */
    @Override
    public boolean onLayoutChild(@NotNull CoordinatorLayout parent, @NotNull AppBarLayout appBar, int layoutDirection) {
        boolean handled = super.onLayoutChild(parent, appBar, layoutDirection);
        if (onLayoutChildChild == 0) {//初始化第一次
            init(parent);
            onLayoutChildChild++;
        }
        return handled;
    }

    //第一次初始化
    private void init(CoordinatorLayout parent) {
        mIvScale = parent.findViewById(R.id.lib_user_top_bg);
        //非折叠区
        ConstraintLayout mConstraintNoCollaps = parent.findViewById(R.id.lib_user_homepage_nocollaps);
        mCollapsingToolbar = parent.findViewById(R.id.lib_user_homepage_collapsingtoolbar);
        mConstraintPersonInfo = parent.findViewById(R.id.lib_user_homepage_cl_top);
        //mAppBarHeight = appBar.getHeight();
        mIvScaleHeight = mIvScale.getHeight();
        mConstraintNoCollapsHeight = mConstraintNoCollaps.getHeight();
        mConstraintPersonInfoHeight = mConstraintPersonInfo.getHeight();
    }

    /**
     * 是否接受嵌套滚动,只有它返回true,后面的其他方法才会被调用
     */
    @SuppressLint("NewApi")
    @Override
    public boolean onStartNestedScroll(@NotNull CoordinatorLayout parent, AppBarLayout appBar, @NotNull View directTargetChild, View target, int nestedScrollAxes, int type) {
        mConstraintPersonInfoHeight = mConstraintPersonInfo.getHeight();
        if (appBar.getHeight() > mAppBarHeight && valueAnimator != null) {//非初始高度
            valueAnimator.cancel();//取消动画
        }
        if (mAppBarHeight == 0) {
            mAppBarHeight = appBar.getHeight();
        }
        return true;
    }

    /**
     * 当准备开始嵌套滚动时调用
     */
    @Override
    public void onNestedPreScroll(CoordinatorLayout coordinatorLayout, AppBarLayout appBar, View target, int dx, int dy, int[] consumed, int type) {
        if (appBar.getHeight() > mAppBarHeight && valueAnimator != null && valueAnimator.isRunning()) {//非初始高度且动画运行中
            valueAnimator.cancel();
        }
        //未消费距离
        if (mIvScale != null && appBar.getBottom() >= mAppBarHeight && dy < 0 && type == ViewCompat.TYPE_TOUCH) {//下滑
            zoomHeaderImageView(appBar, dy);
        } else {
            if (mIvScale != null && appBar.getBottom() > mAppBarHeight && dy > 0 && type == ViewCompat.TYPE_TOUCH) {//上滑
                zoomHeaderImageView(appBar, dy);
                consumed[1] = dy;//缩小时禁用recycleView滑动
            } else {
                super.onNestedPreScroll(coordinatorLayout, appBar, target, dx, dy, consumed, type);
            }
        }
    }

    /**
     * 对ImageView进行缩放处理，对AppbarLayout进行高度的设置
     */
    private void zoomHeaderImageView(AppBarLayout appBar, int dy) {
        mTotalDy += -dy;
        mTotalDy = Math.min(mTotalDy, MAX_ZOOM_HEIGHT);
        mScaleValue = Math.max(1f, 1f + mTotalDy / MAX_ZOOM_HEIGHT);

        ViewCompat.setScaleX(mIvScale, mScaleValue);
        ViewCompat.setScaleY(mIvScale, mScaleValue);

        //Appbar的最近一次的底部距离
        int mAppBarLastBottom = mAppBarHeight + (int) (mIvScaleHeight * (mScaleValue - 1) / 2);
        appBar.setBottom(mAppBarLastBottom);//放大AppBar

        mCollapsingToolbar.getLayoutParams().height = mAppBarLastBottom - mConstraintNoCollapsHeight;
        mCollapsingToolbar.requestLayout();//放大折叠区域---->移动非折叠区

        //移动个人信息区
        mConstraintPersonInfo.setTop(mAppBarLastBottom - mConstraintNoCollapsHeight - mConstraintPersonInfoHeight);//如果top也越界mConstraintPersonInfo可能会消失
        mConstraintPersonInfo.setBottom(mAppBarLastBottom - mConstraintNoCollapsHeight);

    }

    /**
     * 当嵌套滚动的子View准备快速滚动时调用
     */
    @Override
    public boolean onNestedPreFling(@NotNull CoordinatorLayout coordinatorLayout, @NotNull AppBarLayout appBar, @NotNull View target, float velocityX, float velocityY) {
        return super.onNestedPreFling(coordinatorLayout, appBar, target, velocityX, velocityY);
    }

    /**
     * 滑动停止的时候，恢复AppbarLayout、ImageView的原始状态
     */
    @Override
    public void onStopNestedScroll(CoordinatorLayout coordinatorLayout, @NotNull AppBarLayout appBar, View target, int type) {
        super.onStopNestedScroll(coordinatorLayout, appBar, target, type);
        if (appBar.getHeight() > mAppBarHeight) {//恢复初始高度
            float mAppbarDistance = appBar.getBottom() - mAppBarHeight;//AppBar增长距离
            mScaleValue = mAppbarDistance * 2 / mIvScaleHeight + 1;//缩小比例
            //决定速度 rate代表放大至两倍收回的要消耗的时间(值越大速度越慢)
            int rate = 600;
            //动画时间 由速率决定
            int duration = (int) ((mScaleValue - 1) * rate);
            if (duration < 0) {
                duration = 0;
            }
            recovery(appBar, duration / 2, mScaleValue, 1f);
        }
    }

    /**
     * 通过属性动画的形式，恢复AppbarLayout、ImageView的原始状态
     */
    private void recovery(AppBarLayout appBar, int duration, float... values) {
        valueAnimator = ValueAnimator.ofFloat(values).setDuration(duration);
        currentAppBarHeight = appBar.getHeight();

        valueAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            ViewCompat.setScaleX(mIvScale, value);
            ViewCompat.setScaleY(mIvScale, value);
            int dt = currentAppBarHeight - mAppBarHeight;
            appBar.setBottom((int) (currentAppBarHeight - (mScaleValue - value) * dt / (mScaleValue - 1)));
            mCollapsingToolbar.getLayoutParams().height = appBar.getBottom() - mConstraintNoCollapsHeight;
            //放大折叠区域---->移动非折叠区
            mCollapsingToolbar.requestLayout();

            //移动个人信息区
            mConstraintPersonInfo.setTop(appBar.getBottom() - mConstraintNoCollapsHeight - mConstraintPersonInfoHeight);//如果top也越界mConstraintPersonInfo可能会消失
            mConstraintPersonInfo.setBottom(appBar.getBottom() - mConstraintNoCollapsHeight);

            mTotalDy = (value - 1) * MAX_ZOOM_HEIGHT;
        });

        valueAnimator.start();
    }
}
