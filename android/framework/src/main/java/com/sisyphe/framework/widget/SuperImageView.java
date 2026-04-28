package com.sisyphe.framework.widget;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.animation.LinearInterpolator;

import androidx.appcompat.widget.AppCompatImageView;

import com.sisyphe.framework.R;

/**
 * Description: 多功能图片显示器 可设置宽高比/圆角/边线/点击回弹动画/暴力点击等
 */
public class  SuperImageView extends AppCompatImageView {

    /**
     * 控件比例  比例 = 宽度 / 高度
     */
    private float mRatio;

    private final RectF allRect = new RectF();
    private final RectF roundRect = new RectF();
    private final RectF rectF = new RectF();

    private float rect_radius;
    private float super_top_radius;
    private final Paint maskPaint = new Paint();
    private final Paint zonePaint = new Paint();

    /**
     * 边线
     */
    private final RectF strokeRect = new RectF();
    private final RectF innerStrokeRect = new RectF();
    private final Paint strokePaint = new Paint();
    private final Paint innerStrokePaint = new Paint();
    private float stroke_width = 0;
    private float inner_stroke_width = 0;
    private float stroke_padding = 0;

    /**
     * 动画持续时长
     */
    private static final int DURATION = 50;
    /**
     * 快速点击的时间间隔
     */
    private static final int TIME_DELAY = 100;
    /**
     * 缩放的scale
     */
    private static final float SMALL_SCALE = 0.95f;
    /**
     * 初始scale
     */
    private static final float ONE_SCALE = 1f;
    /**
     * 判断缩小动画有没有执行过
     */
    private boolean hasDoneAnimation;
    /**
     * 点击事件监听
     */
    private OnClickListener listener;
    /**
     * 开始动画
     */
    private AnimatorSet beginAnimatorSet;
    /**
     * scale返回动画
     */
    private AnimatorSet backAnimatorSet;
    private float downX;
    private float downY;
    private long lastClickTime;
    private boolean scaleAnim = false;
    private final int touchSlop;

    public SuperImageView(Context context) {
        this(context, null);
    }

    public SuperImageView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SuperImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        init(context, attrs);
    }

    private void init(Context mContext, AttributeSet attrs) {
        TypedArray typedArray = mContext.obtainStyledAttributes(attrs, R.styleable.SuperImageView);
        mRatio = typedArray.getFloat(R.styleable.SuperImageView_super_ratio, 0);
        /**
         * 圆角
         */
        rect_radius = typedArray.getDimension(R.styleable.SuperImageView_super_radius, 0);
        super_top_radius = typedArray.getDimension(R.styleable.SuperImageView_super_top_radius, 0);
        scaleAnim = typedArray.getBoolean(R.styleable.SuperImageView_super_scale_anim, false);
        stroke_width = typedArray.getDimension(R.styleable.SuperImageView_super_stroke_width, 0);
        inner_stroke_width = typedArray.getDimension(R.styleable.SuperImageView_super_inner_stroke_width, 0);
        stroke_padding = typedArray.getDimension(R.styleable.SuperImageView_super_stroke_padding, 0);
        int stroke_color = typedArray.getColor(R.styleable.SuperImageView_super_stroke_color, Color.parseColor("#e5e5e5"));
        int inner_stroke_color = typedArray.getColor(R.styleable.SuperImageView_super_inner_stroke_color, Color.parseColor("#e5e5e5"));
        typedArray.recycle();

        maskPaint.setAntiAlias(true);
        maskPaint.setFilterBitmap(true);
        maskPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));

        zonePaint.setAntiAlias(true);
        zonePaint.setFilterBitmap(true);
        zonePaint.setColor(Color.WHITE);

        strokePaint.setAntiAlias(true);
        strokePaint.setFilterBitmap(true);
        strokePaint.setColor(stroke_color);//颜色
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(stroke_width);

        innerStrokePaint.setAntiAlias(true);
        innerStrokePaint.setFilterBitmap(true);
        innerStrokePaint.setColor(inner_stroke_color);//颜色
        innerStrokePaint.setStyle(Paint.Style.STROKE);
        innerStrokePaint.setStrokeWidth(inner_stroke_width);
        initAnimation();
    }

    /**
     * Init scale animation
     */
    private void initAnimation() {
        ObjectAnimator beginXAnimation = ObjectAnimator.ofFloat(this, "scaleX", ONE_SCALE, SMALL_SCALE).setDuration(DURATION);
        beginXAnimation.setInterpolator(new LinearInterpolator());
        ObjectAnimator beginYAnimation = ObjectAnimator.ofFloat(this, "scaleY", ONE_SCALE, SMALL_SCALE).setDuration(DURATION);
        beginYAnimation.setInterpolator(new LinearInterpolator());
        ObjectAnimator backXAnimation = ObjectAnimator.ofFloat(this, "scaleX", SMALL_SCALE, ONE_SCALE).setDuration(10);
        backXAnimation.setInterpolator(new LinearInterpolator());
        ObjectAnimator backYAnimation = ObjectAnimator.ofFloat(this, "scaleY", SMALL_SCALE, ONE_SCALE).setDuration(10);
        backYAnimation.setInterpolator(new LinearInterpolator());
        beginAnimatorSet = new AnimatorSet();
        beginAnimatorSet.play(beginXAnimation).with(beginYAnimation);
        backAnimatorSet = new AnimatorSet();
        backAnimatorSet.play(backXAnimation).with(backYAnimation);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        //宽模式
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        //宽大小
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        //高模式
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        //高大小
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        //只有宽的值是精确的才能对高做精确的比例校对
        if (widthMode == MeasureSpec.EXACTLY && mRatio > 0) {
            heightSize = (int) (widthSize * mRatio);
            heightMeasureSpec = MeasureSpec.makeMeasureSpec(heightSize, MeasureSpec.EXACTLY);
        } else if (heightMode == MeasureSpec.EXACTLY && mRatio > 0) {
            widthSize = (int) (heightSize / mRatio);
            widthMeasureSpec = MeasureSpec.makeMeasureSpec(widthSize, MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        int w = getWidth();
        int h = getHeight();
        roundRect.set(stroke_padding, stroke_padding, w - stroke_padding, h - stroke_padding);
        rectF.set(stroke_padding, stroke_padding + super_top_radius, w - stroke_padding, h - stroke_padding);
        allRect.set(0, 0, w, h);
        strokeRect.set(stroke_width / 2, stroke_width / 2, w - stroke_width / 2, h - stroke_width / 2);
        innerStrokeRect.set(inner_stroke_width / 2 + stroke_padding, inner_stroke_width / 2 + stroke_padding,
                w - inner_stroke_width / 2 - stroke_padding, h - inner_stroke_width / 2 - stroke_padding);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.saveLayer(allRect, zonePaint, Canvas.ALL_SAVE_FLAG);
        if (super_top_radius > 0) {
            canvas.drawRoundRect(roundRect, super_top_radius, super_top_radius, zonePaint);
            canvas.drawRect(rectF, zonePaint);
        } else {
            canvas.drawRoundRect(roundRect, rect_radius, rect_radius, zonePaint);
        }
        canvas.saveLayer(allRect, maskPaint, Canvas.ALL_SAVE_FLAG);
        super.draw(canvas);
        canvas.restore();
        // 画边框
        if (stroke_width > 0) {
            canvas.drawRoundRect(strokeRect,
                    rect_radius - stroke_width / 2,
                    rect_radius - stroke_width / 2,
                    strokePaint);
        }
        if (inner_stroke_width > 0) {
            canvas.drawRoundRect(innerStrokeRect,
                    rect_radius - inner_stroke_width / 2,
                    rect_radius - inner_stroke_width / 2,
                    innerStrokePaint);
        }
    }

    public void setmRatio(float mRatio) {
        this.mRatio = mRatio;
        invalidate();
    }

    public void setRadius(float rect_radius) {
        this.rect_radius = rect_radius;
        invalidate();
    }

    public void setRatioRadius(float mRatio, float rect_radius) {
        this.mRatio = mRatio;
        this.rect_radius = rect_radius;
        invalidate();
    }

    public void setTopRadius(float super_top_radius) {
        this.super_top_radius = super_top_radius;
        invalidate();
    }

    public void setStrokeColor(int stroke_color) {
        strokePaint.setColor(stroke_color);
        invalidate();
    }

    public void setStrokeWidth(float strokeWidth) {
        this.stroke_width = strokeWidth;
        strokePaint.setStrokeWidth(strokeWidth);
        strokeRect.set(strokeWidth / 2, strokeWidth / 2, getMeasuredWidth() - strokeWidth / 2, getMeasuredHeight() - strokeWidth / 2);
        invalidate();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return super.dispatchTouchEvent(event);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!scaleAnim) return super.onTouchEvent(event);
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                /**
                 * 判断是不是快速点击
                 */
                if (isFastClick()) {
                    return true;
                }
                /**
                 * 请求父类不要拦截我的事件,意思是让我来处理接下来的滑动或别的事件
                 */
                getParent().requestDisallowInterceptTouchEvent(true);
                downX = event.getX();
                downY = event.getY();
                hasDoneAnimation = false;
                post(new Runnable() {
                    @Override
                    public void run() {
                        beginAnimatorSet.start();
                    }
                });
                break;
            case MotionEvent.ACTION_MOVE:
                float moveX = event.getX();
                float moveY = event.getY();
                float moveDistanceX = Math.abs(moveX) - downX;
                float moveDistanceY = Math.abs(moveY) - downY;
                if (!hasDoneAnimation
                        && (Math.abs(moveDistanceX) >= touchSlop
                        || Math.abs(moveDistanceY) >= touchSlop)) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                    hasDoneAnimation = true;
                    post(new Runnable() {
                        @Override
                        public void run() {
                            backAnimatorSet.start();
                        }
                    });
                }
                break;
            case MotionEvent.ACTION_UP:
                /**
                 * 这里如果我们是单纯的点击事件就会执行
                 */
                if (!hasDoneAnimation) {
                    hasDoneAnimation = true;
                    post(new Runnable() {
                        @Override
                        public void run() {
                            backAnimatorSet.start();
                        }
                    });
                    post(new Runnable() {
                        @Override
                        public void run() {
                            /**
                             * 接口回调点击事件
                             */
                            if (listener != null) {
                                listener.onClick(SuperImageView.this);
                            }
                        }
                    });
                }
                break;
        }
        return true;
    }

    public void setOnSuperClickListener(OnClickListener l) {
        listener = l;
    }

    /**
     * Judge is fast click event.
     *
     * @return Is fast click or not.
     */
    public boolean isFastClick() {
        long time = System.currentTimeMillis();
        long timeD = time - lastClickTime;
        if (timeD < TIME_DELAY) {
            return true;
        } else {
            lastClickTime = time;
            return false;
        }
    }
}