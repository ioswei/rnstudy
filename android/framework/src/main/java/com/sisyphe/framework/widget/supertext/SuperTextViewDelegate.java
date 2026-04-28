package com.sisyphe.framework.widget.supertext;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import com.sisyphe.framework.R;

/**
 * SuperTextView特有代理类
 * 1、增加 CompoundButton 类(CheckBox和RadioButton)增加ButtonDrawable属性
 * 2、增加TextView类设置drawable属性
 * 3、提前增加文本颜色值默认检查
 */
public class SuperTextViewDelegate extends SuperViewDelegate {

    private TextView mTextView;
    private int mTextColor;
    private int mTextPressedColor;
    private int mTextDisabledColor;
    private int mTextSelectedColor;
    private int mTextCheckedColor;

    private float mLeftDrawableColorRadius;
    private boolean mLeftDrawableColorCircleEnable;
    private int mLeftDrawableWidth;
    private int mLeftDrawableHeight;
    private Drawable mLeftDrawable;
    private Drawable mLeftPressedDrawable;
    private Drawable mLeftDisabledDrawable;
    private Drawable mLeftSelectedDrawable;
    private Drawable mLeftCheckedDrawable;

    private float mTopDrawableColorRadius;
    private boolean mTopDrawableColorCircleEnable;
    private int mTopDrawableWidth;
    private int mTopDrawableHeight;
    private Drawable mTopDrawable;
    private Drawable mTopPressedDrawable;
    private Drawable mTopDisabledDrawable;
    private Drawable mTopSelectedDrawable;
    private Drawable mTopCheckedDrawable;


    private float mRightDrawableColorRadius;
    private boolean mRightDrawableColorCircleEnable;
    private int mRightDrawableWidth;
    private int mRightDrawableHeight;
    private Drawable mRightDrawable;
    private Drawable mRightPressedDrawable;
    private Drawable mRightDisabledDrawable;
    private Drawable mRightSelectedDrawable;
    private Drawable mRightCheckedDrawable;

    private float mBottomDrawableColorRadius;
    private boolean mBottomDrawableColorCircleEnable;
    private int mBottomDrawableWidth;
    private int mBottomDrawableHeight;
    private Drawable mBottomDrawable;
    private Drawable mBottomPressedDrawable;
    private Drawable mBottomDisabledDrawable;
    private Drawable mBottomSelectedDrawable;
    private Drawable mBottomCheckedDrawable;

    public SuperTextViewDelegate(TextView view, Context context, AttributeSet attrs) {
        super(view, context, attrs);
    }

    @Override
    protected void initAttributes(Context context, AttributeSet attrs) {
        mTextView = (TextView) mView;
        mTextColor = mTypedArray.getColor(R.styleable.SuperTextView_st_textColor, Integer.MAX_VALUE);
        mTextColor = (mTextColor == Integer.MAX_VALUE ? mTextView.getTextColors().getDefaultColor() : mTextColor);
        mTextPressedColor = mTypedArray.getColor(R.styleable.SuperTextView_st_textPressedColor, mTextColor);
        mTextDisabledColor = mTypedArray.getColor(R.styleable.SuperTextView_st_textDisabledColor, mTextColor);
        mTextSelectedColor = mTypedArray.getColor(R.styleable.SuperTextView_st_textSelectedColor, mTextColor);
        mTextCheckedColor = mTypedArray.getColor(R.styleable.SuperTextView_st_textCheckedColor, mTextColor);

        mLeftDrawableColorRadius = mTypedArray.getDimension(R.styleable.SuperTextView_st_leftDrawableColorRadius, 0);
        mLeftDrawableColorCircleEnable = mTypedArray.getBoolean(R.styleable.SuperTextView_st_leftDrawableColorCircleEnable, false);
        mLeftDrawableWidth = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_leftDrawableWidth, -1);
        mLeftDrawableHeight = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_leftDrawableHeight, -1);
        mLeftDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_leftDrawable);
        mLeftPressedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_leftPressedDrawable);
        mLeftDisabledDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_leftDisabledDrawable);
        mLeftSelectedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_leftSelectedDrawable);
        mLeftCheckedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_leftCheckedDrawable);

        mTopDrawableColorRadius = mTypedArray.getDimension(R.styleable.SuperTextView_st_topDrawableColorRadius, 0);
        mTopDrawableColorCircleEnable = mTypedArray.getBoolean(R.styleable.SuperTextView_st_topDrawableColorCircleEnable, false);
        mTopDrawableWidth = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_topDrawableWidth, -1);
        mTopDrawableHeight = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_topDrawableHeight, -1);
        mTopDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_topDrawable);
        mTopPressedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_topPressedDrawable);
        mTopDisabledDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_topDisabledDrawable);
        mTopSelectedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_topSelectedDrawable);
        mTopCheckedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_topCheckedDrawable);

        mRightDrawableColorRadius = mTypedArray.getDimension(R.styleable.SuperTextView_st_rightDrawableColorRadius, 0);
        mRightDrawableColorCircleEnable = mTypedArray.getBoolean(R.styleable.SuperTextView_st_rightDrawableColorCircleEnable, false);
        mRightDrawableWidth = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_rightDrawableWidth, -1);
        mRightDrawableHeight = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_rightDrawableHeight, -1);
        mRightDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_rightDrawable);
        mRightPressedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_rightPressedDrawable);
        mRightDisabledDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_rightDisabledDrawable);
        mRightSelectedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_rightSelectedDrawable);
        mRightCheckedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_rightCheckedDrawable);

        mBottomDrawableColorRadius = mTypedArray.getDimension(R.styleable.SuperTextView_st_bottomDrawableColorRadius, 0);
        mBottomDrawableColorCircleEnable = mTypedArray.getBoolean(R.styleable.SuperTextView_st_bottomDrawableColorCircleEnable, false);
        mBottomDrawableWidth = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_bottomDrawableWidth, -1);
        mBottomDrawableHeight = mTypedArray.getDimensionPixelSize(R.styleable.SuperTextView_st_bottomDrawableHeight, -1);
        mBottomDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_bottomDrawable);
        mBottomPressedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_bottomPressedDrawable);
        mBottomDisabledDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_bottomDisabledDrawable);
        mBottomSelectedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_bottomSelectedDrawable);
        mBottomCheckedDrawable = mTypedArray.getDrawable(R.styleable.SuperTextView_st_bottomCheckedDrawable);
        super.initAttributes(context, attrs);
    }

    @Override
    public void init() {
        setTextSelector();
        setTextDrawable(mLeftDrawable, mLeftCheckedDrawable,
                mLeftSelectedDrawable, mLeftPressedDrawable, mLeftDisabledDrawable, Gravity.LEFT);
        setTextDrawable(mTopDrawable, mTopCheckedDrawable,
                mTopSelectedDrawable, mTopPressedDrawable, mTopDisabledDrawable, Gravity.TOP);
        setTextDrawable(mRightDrawable, mRightCheckedDrawable,
                mRightSelectedDrawable, mRightPressedDrawable, mRightDisabledDrawable, Gravity.RIGHT);
        setTextDrawable(mBottomDrawable, mBottomCheckedDrawable,
                mBottomSelectedDrawable, mBottomPressedDrawable, mBottomDisabledDrawable, Gravity.BOTTOM);
        super.init();
    }

    /**
     * 设置文本常态颜色
     *
     * @param color
     * @return
     */
    public SuperTextViewDelegate setTextColor(int color) {
        this.mTextColor = color;
        return this;
    }

    /**
     * 设置文本按下颜色
     *
     * @param color
     * @return
     */
    public SuperTextViewDelegate setTextPressedColor(int color) {
        this.mTextPressedColor = color;
        return this;
    }

    /**
     * 设置文本不可点击状态颜色--setEnable(false)时的颜色{@link View#setEnabled(boolean)}
     *
     * @param color
     * @return
     */
    public SuperTextViewDelegate setTextDisabledColor(int color) {
        this.mTextDisabledColor = color;
        return this;
    }

    /**
     * 设置文本selected颜色
     *
     * @param color
     * @return
     */
    public SuperTextViewDelegate setTextSelectedColor(int color) {
        this.mTextSelectedColor = color;
        return this;
    }

    /**
     * 设置文本checked颜色
     *
     * @param color
     * @return
     */
    public SuperTextViewDelegate setTextCheckedColor(int color) {
        this.mTextCheckedColor = color;
        return this;
    }

    public SuperTextViewDelegate setLeftDrawableWidth(int leftDrawableWidth) {
        mLeftDrawableWidth = leftDrawableWidth;
        return this;
    }

    public SuperTextViewDelegate setLeftDrawableHeight(int leftDrawableHeight) {
        mLeftDrawableHeight = leftDrawableHeight;
        return this;
    }

    /**
     * 设置左边drawable
     *
     * @param drawable
     * @return
     */
    public SuperTextViewDelegate setLeftDrawable(Drawable drawable) {
        mLeftDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setLeftDrawable(int resId) {
        return setLeftDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setLeftPressedDrawable(Drawable drawable) {
        mLeftPressedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setLeftPressedDrawable(int resId) {
        return setLeftPressedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setLeftDisabledDrawable(Drawable drawable) {
        mLeftDisabledDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setLeftDisabledDrawable(int resId) {
        return setLeftDisabledDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setLeftSelectedDrawable(Drawable drawable) {
        mLeftSelectedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setLeftSelectedDrawable(int resId) {
        return setLeftSelectedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setLeftCheckedDrawable(Drawable drawable) {
        mLeftCheckedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setLeftCheckedDrawable(int resId) {
        return setLeftCheckedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setTopDrawableWidth(int topDrawableWidth) {
        mTopDrawableWidth = topDrawableWidth;
        return this;
    }

    public SuperTextViewDelegate setTopDrawableHeight(int topDrawableHeight) {
        mTopDrawableHeight = topDrawableHeight;
        return this;
    }

    /**
     * 设置top drawable
     *
     * @param drawable
     * @return
     */
    public SuperTextViewDelegate setTopDrawable(Drawable drawable) {
        mTopDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setTopDrawable(int resId) {
        return setTopDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setTopPressedDrawable(Drawable drawable) {
        mTopPressedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setTopPressedDrawable(int resId) {
        return setTopPressedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setTopDisabledDrawable(Drawable drawable) {
        mTopDisabledDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setTopDisabledDrawable(int resId) {
        return setTopDisabledDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setTopSelectedDrawable(Drawable drawable) {
        mTopSelectedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setTopSelectedDrawable(int resId) {
        return setTopSelectedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setTopCheckedDrawable(Drawable drawable) {
        mTopCheckedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setTopCheckedDrawable(int resId) {
        return setTopCheckedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setRightDrawableWidth(int rightDrawableWidth) {
        mRightDrawableWidth = rightDrawableWidth;
        return this;
    }

    public SuperTextViewDelegate setRightDrawableHeight(int rightDrawableHeight) {
        mRightDrawableHeight = rightDrawableHeight;
        return this;
    }

    /**
     * 设置right drawable
     *
     * @param drawable
     * @return
     */
    public SuperTextViewDelegate setRightDrawable(Drawable drawable) {
        mRightDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setRightDrawable(int resId) {
        return setRightDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setRightPressedDrawable(Drawable drawable) {
        mRightPressedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setRightPressedDrawable(int resId) {
        return setRightPressedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setRightDisabledDrawable(Drawable drawable) {
        mRightDisabledDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setRightDisabledDrawable(int resId) {
        return setRightDisabledDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setRightSelectedDrawable(Drawable drawable) {
        mRightSelectedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setRightSelectedDrawable(int resId) {
        return setRightSelectedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setRightCheckedDrawable(Drawable drawable) {
        mRightCheckedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setRightCheckedDrawable(int resId) {
        return setRightCheckedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setBottomDrawableWidth(int bottomDrawableWidth) {
        mBottomDrawableWidth = bottomDrawableWidth;
        return this;
    }

    public SuperTextViewDelegate setBottomDrawableHeight(int bottomDrawableHeight) {
        mBottomDrawableHeight = bottomDrawableHeight;
        return this;
    }

    /**
     * 设置bottom drawable
     *
     * @param drawable
     * @return
     */
    public SuperTextViewDelegate setBottomDrawable(Drawable drawable) {
        mBottomDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setBottomDrawable(int resId) {
        return setBottomDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setBottomPressedDrawable(Drawable drawable) {
        mBottomPressedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setBottomPressedDrawable(int resId) {
        return setBottomPressedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setBottomDisabledDrawable(Drawable drawable) {
        mBottomDisabledDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setBottomDisabledDrawable(int resId) {
        return setBottomDisabledDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setBottomSelectedDrawable(Drawable drawable) {
        mBottomSelectedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setBottomSelectedDrawable(int resId) {
        return setBottomSelectedDrawable(getDrawable(resId));
    }

    public SuperTextViewDelegate setBottomCheckedDrawable(Drawable drawable) {
        mBottomCheckedDrawable = drawable;
        return this;
    }

    public SuperTextViewDelegate setBottomCheckedDrawable(int resId) {
        return setBottomCheckedDrawable(getDrawable(resId));
    }

    /**
     * 设置TextView的Left、Top、Right、Bottom Drawable属性
     *
     * @param normal
     * @param checked
     * @param selected
     * @param pressed
     * @param disabled
     * @param gravity
     */
    private void setTextDrawable(Drawable normal, Drawable checked, Drawable selected, Drawable pressed,
                                 Drawable disabled, int gravity) {
        if (normal != null || pressed != null || disabled != null
                || selected != null || checked != null) {
            int index = 0;
            int width = mLeftDrawableWidth;
            int height = mLeftDrawableHeight;
            float radius = mLeftDrawableColorCircleEnable ? width + height / 2 : mLeftDrawableColorRadius;
            switch (gravity) {
                case Gravity.TOP:
                    index = 1;
                    width = mTopDrawableWidth;
                    height = mTopDrawableHeight;
                    radius = mTopDrawableColorCircleEnable ? width + height / 2 : mTopDrawableColorRadius;
                    break;
                case Gravity.RIGHT:
                    index = 2;
                    width = mRightDrawableWidth;
                    height = mRightDrawableHeight;
                    radius = mRightDrawableColorCircleEnable ? width + height / 2 : mRightDrawableColorRadius;
                    break;
                case Gravity.BOTTOM:
                    index = 3;
                    width = mBottomDrawableWidth;
                    height = mBottomDrawableHeight;
                    radius = mBottomDrawableColorCircleEnable ? width + height / 2 : mBottomDrawableColorRadius;
                    break;
            }
            StateListDrawable stateDrawable = new StateListDrawable();
            stateDrawable.addState(new int[]{mStateChecked}, getStateDrawable(checked, radius, width, height));
            stateDrawable.addState(new int[]{mStateSelected}, getStateDrawable(selected, radius, width, height));
            stateDrawable.addState(new int[]{mStatePressed}, getStateDrawable(pressed, radius, width, height));
            stateDrawable.addState(new int[]{mStateDisabled}, getStateDrawable(disabled, radius, width, height));
            stateDrawable.addState(new int[]{}, getStateDrawable(normal, radius, width, height));
            DrawableUtil.setDrawableWidthHeight(stateDrawable, width, height);
            Drawable[] drawables = mTextView.getCompoundDrawables();
            drawables[index] = stateDrawable;
            mTextView.setCompoundDrawables(drawables[0], drawables[1], drawables[2], drawables[3]);
        }
    }

    /**
     * 获取不同状态下的Drawable信息
     *
     * @param drawable
     * @param radius
     * @param width
     * @param height
     * @return
     */
    protected Drawable getStateDrawable(Drawable drawable, float radius, int width, int height) {
        if (drawable instanceof ColorDrawable) {
            ColorDrawable colorDrawable = (ColorDrawable) drawable;
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(colorDrawable.getColor());
            gradientDrawable.setCornerRadius(radius);
            gradientDrawable.setSize(width, height);
            drawable = gradientDrawable;
        }
        DrawableUtil.setDrawableWidthHeight(drawable, width, height);
        return drawable;
    }

    /**
     * 设置文本颜色
     */
    private void setTextSelector() {
        mTextView = (TextView) mView;
        mTextColor = (mTextColor == Integer.MAX_VALUE ? mTextView.getTextColors().getDefaultColor() : mTextColor);
        if (mTextColor != Integer.MAX_VALUE
                || mTextPressedColor != Integer.MAX_VALUE
                || mTextDisabledColor != Integer.MAX_VALUE
                || mTextSelectedColor != Integer.MAX_VALUE
                || mTextCheckedColor != Integer.MAX_VALUE) {
            ColorStateList colorStateList =
                    getColorSelector(mTextColor, mTextPressedColor, mTextDisabledColor, mTextSelectedColor, mTextCheckedColor);
            mTextView.setTextColor(colorStateList);
        }
    }

    @TargetApi(Build.VERSION_CODES.HONEYCOMB)
    private ColorStateList getColorSelector(int normalColor, int pressedColor, int DisabledColor, int selectedColor, int checkedColor) {
        return new ColorStateList(
                new int[][]{
                        new int[]{mStateChecked},
                        new int[]{mStateSelected},
                        new int[]{mStatePressed},
                        new int[]{mStateDisabled},
                        new int[]{}
                },
                new int[]{
                        checkedColor,
                        selectedColor,
                        pressedColor,
                        DisabledColor,
                        normalColor
                }
        );
    }

    /**
     * 根据drawable资源id返回drawable对象
     *
     * @param resId
     * @return
     */
    protected Drawable getDrawable(int resId) {
        return mResourceUtil.getDrawable(resId);
    }
}
