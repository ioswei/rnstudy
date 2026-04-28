package com.sisyphe.framework.widget.flow;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * 瀑布流布局
 */
public class CustomFlowLayout extends ViewGroup {

    private final int offset = 2;//偏移量
    private final Context mContext;
    // 记录当前有多少行
    private List<Line> mLines = new ArrayList<Line>();
    private int horizontalSpace = 15;
    private int verticalSpace = 20;
    private int mLineMaxSize = 5;
    private boolean isWidthAsHeight = false;//是否等高
    private boolean isNotEnoughAvg = false;//不足均分


    public CustomFlowLayout(Context context) {
        super(context);
        mContext = context;
    }

    public CustomFlowLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
    }

    /**
     * 设置间距
     */
    public void setSpace(int horizontalSpace, int verticalSpace) {
        this.horizontalSpace = horizontalSpace;
        this.verticalSpace = verticalSpace;
    }

    /**
     * 设置行内数量
     */
    public void setLineOfCount(int count) {
        this.mLineMaxSize = count;
    }

    /**
     * 设置是否等高
     */
    public void setWidthAsHeight(boolean widthAsHeight) {
        isWidthAsHeight = widthAsHeight;
    }

    /**
     * 设置是否单行不足，均分排列
     */
    public void setNotEnoughAvg(boolean notEnoughAvg) {
        if (isWidthAsHeight) {
            return;
        }
        isNotEnoughAvg = notEnoughAvg;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // 清空
        mLines.clear();
        Line mCurrentLine = null;

        // 获得容器的宽度
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int maxWidth = widthSize - getPaddingLeft() - getPaddingRight() - offset;//偏移量

        int childCount = getChildCount();
        for (int i = 0; i < childCount; i++) {
            View view = getChildAt(i);
            // // measure: 父容器期望孩子的宽度和高度
            // // 32位0010101，头2位模式:
            // // UNSPECIFIED:未声明,孩子宽高随意
            // // EXACTLY:精确的,指定孩子的宽度和高度,后30位 10101-->320px
            // // AT_MOST:最大,宽高不超过某个值，后30位 10101-->320px
            // view.measure(MeasureSpec.makeMeasureSpec(200,
            // MeasureSpec.EXACTLY),
            // MeasureSpec.makeMeasureSpec(200, MeasureSpec.EXACTLY));

            if (view.getVisibility() == View.GONE) {
                continue;
            }

            // 测量孩子
            measureChild(view, widthMeasureSpec, heightMeasureSpec);
            //view.getLayoutParams().width = maxWidth / mLineMaxSize;
            // 将孩子记录到行中
            if (mCurrentLine == null) {
                // 新建行
                mCurrentLine = new Line(maxWidth, horizontalSpace);

                // 记录行
                mLines.add(mCurrentLine);
                // 给行添加孩子
                mCurrentLine.addView(view);
            } else {
                // 判断是否可以添加
                if (mCurrentLine.canAdd(view)) {
                    // 可以添加
                    mCurrentLine.addView(view);
                } else {
                    // 不可以添加
                    // 新建一行
                    mCurrentLine = new Line(maxWidth, horizontalSpace);
                    // 记录行
                    mLines.add(mCurrentLine);

                    // 给行添加孩子
                    mCurrentLine.addView(view);
                }
            }

            fixLineView(mCurrentLine, i, childCount, view, widthMeasureSpec, heightMeasureSpec);
        }

        // 设置自己的宽度和高度
        int measuredHeight = getPaddingTop() + getPaddingBottom();

        // 添加行的高度
        for (int i = 0; i < mLines.size(); i++) {
            measuredHeight += mLines.get(i).height;
        }

        // 间距
        measuredHeight += (mLines.size() - 1) * verticalSpace;

        // 设置自己的宽度和高度
        setMeasuredDimension(widthSize, measuredHeight);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {

        int top = getPaddingTop();
        for (int i = 0; i < mLines.size(); i++) {
            Line line = mLines.get(i);

            // 自己布局
            line.layout(top, getPaddingLeft());

            top += line.height;

            if (i != mLines.size() - 1) {
                top += verticalSpace;
            }
        }

    }

    public void fixLineView(Line currentLine, int currentIndex, int childCount, View view, int widthMeasureSpec, int heightMeasureSpec) {
        int count = mLineMaxSize - currentLine.mViews.size();
        if (currentIndex != childCount - 1 || count <= 0 || isNotEnoughAvg) {
            return;
        }
        for (int i = 0; i < count; i++) {
            View fixView = new View(mContext);
            LayoutParams layoutParams = new LayoutParams(view.getMeasuredWidth(), view.getMeasuredHeight());
            fixView.setLayoutParams(layoutParams);
            // 测量孩子
            measureChild(fixView, widthMeasureSpec, heightMeasureSpec);

            if (currentLine.canAdd(view)) {
                fixView.setVisibility(INVISIBLE);
                // 可以添加
                currentLine.addView(fixView);
            }
        }
    }

    public void clearAllView() {
        mLines = new ArrayList<>();
        this.invalidate();
    }

    private class Line {
        // 属性，方法，构造

        // 行中的控件
        private final List<View> mViews = new ArrayList<View>();

        private final int maxWidth;// 行最大宽度
        private final int space;// view和view之间的间隔
        private int usedWidth;// 已经使用的宽度
        private int height;// 行的高度
        private int itemSize;//view数量

        public Line(int maxWidth, int space) {
            this.space = space;
            this.maxWidth = maxWidth;
        }

        public int getItemSize() {
            return itemSize;
        }

        public void setItemSize(int itemSize) {
            this.itemSize = itemSize;
        }

        public int getMaxWidth() {
            return maxWidth;
        }

        public void layout(int top, int left) {
            // 给view布局
            int extraWidth = maxWidth - usedWidth;
            int avgWidth = (int) (extraWidth * 1f / mViews.size() + 0.5f);// 均分的宽度

            for (int i = 0; i < mViews.size(); i++) {
                View view = mViews.get(i);

                int viewWidth = view.getMeasuredWidth();
                int viewHeight = view.getMeasuredHeight();

                if (avgWidth > 0) {

                    // 重新对孩子进行期望
                    view.measure(MeasureSpec.makeMeasureSpec(viewWidth
                            + avgWidth, MeasureSpec.EXACTLY), MeasureSpec
                            .makeMeasureSpec(viewHeight, MeasureSpec.EXACTLY));

                    viewWidth = view.getMeasuredWidth();
                    viewHeight = view.getMeasuredHeight();
                }

                int avgHeight = (int) ((height - viewHeight) / 2f + 0.5f);

                int vLeft = left;
                int vTop = top + avgHeight;
                int vRight = vLeft + viewWidth;
                int vBottom = vTop + viewHeight;
                view.layout(vLeft, vTop, vRight, vBottom);

                left += space + viewWidth;
            }

        }

        /**
         * 添加view的方法
         *
         * @param view
         */
        public void addView(View view) {
            view.getLayoutParams().width = (maxWidth - space * mLineMaxSize) / mLineMaxSize;//均分itemView的宽度
            if (isWidthAsHeight) {
                view.getLayoutParams().height = (maxWidth - space * mLineMaxSize) / mLineMaxSize;//等高itemView的高度
            }

            int viewWidth = view.getMeasuredWidth();
            int viewHeight = view.getMeasuredHeight();

            if (mViews.size() == 0) {

                if (viewWidth > maxWidth) {
                    usedWidth = maxWidth;
                    height = viewHeight;
                } else {
                    usedWidth = viewWidth;
                    height = viewHeight;
                }
            } else {
                usedWidth += space + viewWidth;
                height = height > viewHeight ? height : viewHeight;// 选择大的高度
            }

            mViews.add(view);
        }

        public void removeView(View view) {
            mViews.remove(view);
        }

        /**
         * 判断是否可以往行中添加控件
         *
         * @param view
         */
        public boolean canAdd(View view) {

            if (mViews.size() == 0) {
                return true;
            }

            // 已经使用的 + 间距+ 要加的view的宽度 > maxWidth ,添加不进来
            if (usedWidth + space + view.getMeasuredWidth() > maxWidth) {
                return false;
            }

            return mViews.size() < mLineMaxSize;
        }
    }

}