package com.sisyphe.mirror.view;

import static com.pocket.doraemon.SystemBarUtilsKt.getScreenWidth;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import com.sisyphe.gaea.entity.GoodsClassifyEntity;
import com.sisyphe.mobile.R;
import com.sisyphe.toolkit.SystemUtil;

import java.util.ArrayList;
import java.util.List;

public class ProductsCategoryPopWindow {
    private final List<GoodsClassifyEntity> mBookSelectionCategorys = new ArrayList<>();
    private final Context mContext;
    OnItemClickListener onItemClickListener;
    LinearLayout ll_parent;
    boolean isFirstIn = true;
    private PopupWindow mPopupWindow;
    private TranslateAnimation animation;

    public ProductsCategoryPopWindow(Context context) {
        this.mContext = context;
    }

    public void init(View view, List<GoodsClassifyEntity> datas, OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
        ll_parent = view.findViewById(R.id.ll_parent);
        mBookSelectionCategorys.clear();
        mBookSelectionCategorys.addAll(datas);
        mPopupWindow = new PopupWindow(view, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);

        mPopupWindow.setOnDismissListener(() -> setBackgroundAlpha(1.0f));
        // 设置背景图片， 必须设置，不然动画没作用
        mPopupWindow.setBackgroundDrawable(new BitmapDrawable());
        mPopupWindow.setFocusable(true);

        // 设置点击popupwindow外屏幕其它地方消失
        mPopupWindow.setOutsideTouchable(true);
        mPopupWindow.setOnDismissListener(() -> {
            if (onItemClickListener != null) {
                onItemClickListener.onDismissPopWindow();
            }
        });

        // 平移动画相对于手机屏幕的底部开始，X轴不变，Y轴从1变0
        animation = new TranslateAnimation(Animation.RELATIVE_TO_PARENT, 0, Animation.RELATIVE_TO_PARENT, 0,
                Animation.RELATIVE_TO_PARENT, 1, Animation.RELATIVE_TO_PARENT, 0);
        animation.setInterpolator(new AccelerateInterpolator());
        animation.setDuration(200);

        initDataViewLayout();
    }

    /**
     * 设置添加屏幕的背景透明度
     *
     * @param bgAlpha 屏幕透明度0.0-1.0 1表示完全不透明
     */
    public void setBackgroundAlpha(float bgAlpha) {
        if (mContext instanceof Activity) {
            WindowManager.LayoutParams lp = ((Activity) mContext).getWindow()
                    .getAttributes();
            lp.alpha = bgAlpha;
            ((Activity) mContext).getWindow().setAttributes(lp);
        }
    }

    public void show(View view) {
        if (mPopupWindow == null) {
            return;
        }
        mPopupWindow.showAsDropDown(view, 0, 0);
    }

    public void dismiss() {
        if (mPopupWindow.isShowing()) {
            mPopupWindow.dismiss();
        }
    }

    private void initDataViewLayout() {
        ll_parent.removeAllViews();
        LinearLayout rowLL = new LinearLayout(mContext);
        LinearLayout.LayoutParams rowLP =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
        float rowMargin = mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_16);
        rowLP.setMargins(0, 0, 0, (int) rowMargin);
        rowLL.setLayoutParams(rowLP);
        boolean isNewLayout = false;
        float maxWidth = getScreenWidth() - mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_16);
        //剩下的宽度
        float elseWidth = maxWidth;

        ///////////////////////////////////////////////////////////////////////////

        LayoutInflater mInflater = LayoutInflater.from(mContext);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_32));
        layoutParams.topMargin = 0;
        layoutParams.leftMargin = mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_6);
        layoutParams.rightMargin = mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_6);
        layoutParams.bottomMargin = 0;

        for (int i = 0; i < mBookSelectionCategorys.size(); i++) {
            if (isNewLayout) {
                ll_parent.addView(rowLL);
                rowLL = new LinearLayout(mContext);
                rowLL.setLayoutParams(rowLP);
                isNewLayout = false;
            }

            GoodsClassifyEntity dataBean = mBookSelectionCategorys.get(i);
            RadioButton rv = (RadioButton) mInflater.inflate(R.layout.lib_mirror_item_products_indicator_view, null, false);
            rv.setText(dataBean.getCategoryName());
            rv.setLayoutParams(layoutParams);
            rv.setTag(i);
            rv.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isFirstIn) {
                    isFirstIn = false;
                } else {
                    if (onItemClickListener != null) {
                        onItemClickListener.onSelectItem((Integer) buttonView.getTag());
                        dismiss();
                    }
                }
            });
            if (dataBean.isSelected()) {
                isFirstIn = true;
                rv.setChecked(true);
                rv.setTextColor(Color.parseColor("#DFA450"));
            } else {
                rv.setTextColor(Color.parseColor("#B2000000"));
            }

            rv.measure(0, 0);
//            若是一整行都放不下这个文本框，添加旧的那行，新起一行添加这个文本框
            if (maxWidth < rv.getMeasuredWidth() + mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_16)) {
                ll_parent.addView(rowLL);
                rowLL = new LinearLayout(mContext);
                rowLL.setLayoutParams(rowLP);
                rowLL.addView(rv);
                isNewLayout = true;
                continue;
            }
//            若是剩下的宽度小于文本框的宽度（放不下了）
//            添加旧的那行，新起一行，但是i要-1，因为当前的文本框还未添加
            if (elseWidth < rv.getMeasuredWidth() + mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_16)) {
                isNewLayout = true;
                i--;
//                重置剩余宽度
                elseWidth = maxWidth;
                continue;
            } else {
//                剩余宽度减去文本框的宽度+间隔=新的剩余宽度
                elseWidth -= rv.getMeasuredWidth() + mContext.getResources().getDimensionPixelOffset(R.dimen.lib_framework_dimen_16);
                if (rowLL.getChildCount() != 0) {
                    rv.setLayoutParams(layoutParams);
                }
                rowLL.addView(rv);
            }
        }
        // 添加最后一行，但要防止重复添加
        ll_parent.removeView(rowLL);
        ll_parent.addView(rowLL);
    }

    public interface OnItemClickListener {
        void onSelectItem(int position);

        void onDismissPopWindow();
    }
}
