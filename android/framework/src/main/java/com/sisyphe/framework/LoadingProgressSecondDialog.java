package com.sisyphe.framework;

import static android.view.animation.Animation.INFINITE;
import static com.pocket.doraemon.SystemBarUtilsKt.getScreenHeight;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.sisyphe.toolkit.PixelUtil;

import java.util.Objects;

public class LoadingProgressSecondDialog extends Dialog {

    private final String type;

    private LottieAnimationView lottieAnimationView;
    private RelativeLayout rlDialogOne;
    private LottieAnimationView lottieAnimationViewOne;
    private RelativeLayout rlBg;

    private LoadingProgressSecondDialog(Context context, int theme, String type) {
        super(context, theme);
        this.type = type;
    }

    /**
     * 弹出自定义ProgressDialog
     *
     * @param context        上下文
     * @param type           1: 绿色loading  2: 灰色loading
     * @param cancelable     是否按返回键取消
     * @param cancelListener 按下返回键监听
     * @return LoadingProgressDialog
     */
    public static LoadingProgressSecondDialog show(Context context, String type, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        LoadingProgressSecondDialog dialog = new LoadingProgressSecondDialog(context, R.style.lib_framework_LoadingProgress, type);
        dialog.setTitle("");

        // 按返回键是否取消
        dialog.setCancelable(cancelable);
        // 监听返回键处理
        if (cancelListener != null) {
            dialog.setOnCancelListener(cancelListener);
        }
        // 设置居中
        Objects.requireNonNull(dialog.getWindow()).getAttributes().gravity = Gravity.CENTER;
        WindowManager.LayoutParams lp = dialog.getWindow().getAttributes();
        lp.alpha = 0.7f;
        dialog.getWindow().setAttributes(lp);

        dialog.show();

        return dialog;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lib_framework_layout_second_loading);

        lottieAnimationView = findViewById(R.id.dialog_lav);
        lottieAnimationViewOne = findViewById(R.id.dialog_one);
        rlDialogOne = findViewById(R.id.rl_dialog_one);
        rlBg = findViewById(R.id.lib_framework_layout_second_loading_bg);

        WindowManager.LayoutParams params = Objects.requireNonNull(getWindow()).getAttributes();
        params.width = WindowManager.LayoutParams.WRAP_CONTENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        getWindow().setAttributes(params);

        ConstraintLayout.LayoutParams bgParams = (ConstraintLayout.LayoutParams) rlBg.getLayoutParams();
        if (bgParams != null) {
            bgParams.setMargins(0, (getScreenHeight() / 2 - PixelUtil.roundPx(80)), 0, 0);
            rlBg.setLayoutParams(bgParams);
        }

        initProgressSecondDialogByType(type);
    }

    private void initProgressSecondDialogByType(String type) {
        if ("1".equals(type)) {
            lottieAnimationView.setVisibility(View.VISIBLE);
            rlDialogOne.setVisibility(View.GONE);
            lottieAnimationView.setAnimation("book_flipping_green.json");
            lottieAnimationView.setRepeatCount(INFINITE);
            lottieAnimationView.playAnimation();
        } else if ("2".equals(type)) {
            lottieAnimationView.setVisibility(View.GONE);
            rlDialogOne.setVisibility(View.VISIBLE);
            lottieAnimationViewOne.setAnimation("book_flipping_white.json");
            lottieAnimationViewOne.setRepeatCount(INFINITE);
            lottieAnimationViewOne.playAnimation();
        }
    }

    /**
     * 当窗口焦点改变时调用
     */
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {

    }

    @Override
    public void dismiss() {
        super.dismiss();
    }
}
