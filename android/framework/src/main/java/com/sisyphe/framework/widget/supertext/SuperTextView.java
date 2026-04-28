package com.sisyphe.framework.widget.supertext;

import android.content.Context;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

/**
 * 多功能文本控制器
 * 用于需要圆角矩形框背景的TextView的情况,减少直接使用TextView时引入的shape资源文件
 */
public class SuperTextView extends AppCompatTextView {

    private SuperTextViewDelegate delegate;

    private long lastClickTime;

    public SuperTextView(Context context) {
        this(context, null);
    }

    public SuperTextView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SuperTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (isInEditMode()) return;
        delegate = new SuperTextViewDelegate(this, context, attrs);
    }

    /**
     * 获取代理类用于Java代码控制shape属性
     */
    public SuperTextViewDelegate getDelegate() {
        return delegate;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (delegate != null && delegate.getWidthHeightEqualEnable() && getWidth() > 0 && getHeight() > 0) {
            int max = Math.max(getWidth(), getHeight());
            int measureSpec = MeasureSpec.makeMeasureSpec(max, MeasureSpec.EXACTLY);
            super.onMeasure(measureSpec, measureSpec);
            return;
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (delegate != null) {
            if (delegate.getRadiusHalfHeightEnable()) {
                delegate.setRadius(getHeight() / 2f);
            }
            delegate.init();
        }
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        if (delegate != null)
            delegate.setSelected(selected);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (delegate != null) {
            delegate.init();
        }
    }

    public void setRadius(float radius) {
        if (delegate != null) {
            delegate.setRadius(radius);
        }
    }

    public void setTopLeftRadius(float radius) {
        if (delegate != null) {
            delegate.setTopLeftRadius(radius);
        }
    }

    public void setTopRightRadius(float radius) {
        if (delegate != null) {
            delegate.setTopRightRadius(radius);
        }
    }

    public void setBottomLeftRadius(float radius) {
        if (delegate != null) {
            delegate.setBottomLeftRadius(radius);
        }
    }

    public void setStrokeColor(int color) {
        if (delegate != null) {
            delegate.setStrokeColor(color);
        }
    }

    public void setStrokeWidth(int strokeWidth) {
        if (delegate != null) {
            delegate.setStrokeWidth(strokeWidth);
        }
    }

    public void setBottomRightRadius(float radius) {
        if (delegate != null) {
            delegate.setBottomRightRadius(radius);
        }
    }

    public void setBackgroundColor_(int color) {
        if (delegate != null) {
            delegate.setBackgroundColor(color);
            delegate.init();
        }
    }

    public void setBackgroundPressedColor(int color) {
        if (delegate != null) {
            delegate.setBackgroundPressedColor(color);
        }
    }

    public void setTextColor_(int color) {
        if (delegate != null) {
            delegate.setTextColor(color);
            delegate.init();
        }
    }

    public void setTextPressedColor_(int color) {
        if (delegate != null) {
            delegate.setTextPressedColor(color);
        }
    }

    public void setRightDrawable(int resourceId) {
        if (delegate != null) {
            delegate.setRightDrawable(resourceId);
            delegate.init();
        }
    }
    
    public void setLeftDrawable(int resourceId) {
        if (delegate != null) {
            delegate.setLeftDrawable(resourceId);
            delegate.init();
        }
    }

    public void setLeftDrawableWidth(int topDrawableWidth) {
        if (delegate != null) {
            delegate.setLeftDrawableWidth(topDrawableWidth);
            delegate.init();
        }
    }

    public void setLeftDrawableHeight(int topDrawableWidth) {
        if (delegate != null) {
            delegate.setLeftDrawableHeight(topDrawableWidth);
            delegate.init();
        }
    }
}
