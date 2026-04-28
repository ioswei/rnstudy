package com.sisyphe.framework;


import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import java.util.Objects;

public class LoadingProgressThirdDialog extends Dialog {

    private LoadingProgressThirdDialog(Context context, int theme, String content) {
        super(context, theme);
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
    public static LoadingProgressThirdDialog show(Context context, String type, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        LoadingProgressThirdDialog dialog = new LoadingProgressThirdDialog(context, R.style.lib_framework_LoadingProgress, type);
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
        setContentView(R.layout.lib_framework_layout_third_loading);

        WindowManager.LayoutParams params = Objects.requireNonNull(getWindow()).getAttributes();
        params.width = WindowManager.LayoutParams.WRAP_CONTENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
        getWindow().setAttributes(params);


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
