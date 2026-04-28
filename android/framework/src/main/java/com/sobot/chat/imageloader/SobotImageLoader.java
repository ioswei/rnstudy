package com.sobot.chat.imageloader;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

public abstract class SobotImageLoader {

    public abstract void displayImage(Context context, ImageView imageView, String path, @DrawableRes int loadingResId, @DrawableRes int failResId, int width, int height, SobotDisplayImageListener displayImageListener);

    public abstract void displayImage(Context context, ImageView imageView, @DrawableRes int targetResId, @DrawableRes int loadingResId, @DrawableRes int failResId, int width, int height, SobotDisplayImageListener displayImageListener);

    public interface SobotDisplayImageListener {
        void onSuccess(View view, String path);
    }

}
