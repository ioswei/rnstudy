package com.sobot.chat.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.ColorRes;
import androidx.core.graphics.drawable.DrawableCompat;

@Deprecated
public class ScreenUtils {

    public static void setBubbleBackGroud(Context context, View view, int coumterResId) {
        if (view == null) {
            return;
        }

        Drawable tintDrawable = tintDrawable(context, view.getBackground(), coumterResId);
        setBackground(view, tintDrawable);
    }

    public static Drawable tintDrawable(Context context, Drawable drawable, @ColorRes int color) {
        if (drawable == null) {
            return null;
        }

        final Drawable wrappedDrawable = DrawableCompat.wrap(drawable);
        DrawableCompat.setTint(wrappedDrawable, context.getResources().getColor(color));
        return wrappedDrawable;
    }

    private static void setBackground(View v, Drawable bgDrawable) {
        if (v == null) {
            return;
        }
        v.setBackground(bgDrawable);
    }

    /**
     * 是否是全屏
     *
     * @return
     */
    public static boolean isFullScreen(Activity activity) {
        if (activity == null) {
            return false;
        }
        return (activity.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_FULLSCREEN) == WindowManager.LayoutParams.FLAG_FULLSCREEN;
    }
}