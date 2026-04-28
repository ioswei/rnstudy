package com.sisyphe.framework.widget.supertext;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

/**
 * 资源文件获取帮助类
 */
public class ResourceUtil {

    private Context mContext;

    public ResourceUtil(Context context) {
        this.mContext = context;
    }

    public CharSequence getText(int res) {
        CharSequence txt = null;
        try {
            txt = mContext.getText(res);
        } catch (Exception e) {

        }
        return txt;
    }

    public Drawable getDrawable(int res) {
        Drawable drawable = null;
        try {
            drawable = ContextCompat.getDrawable(mContext, res);
        } catch (Exception e) {

        }
        return drawable;
    }

    public int getColor(int res) {
        int result = 0;
        try {
            result = ContextCompat.getColor(mContext, res);
        } catch (Exception ignored) {
        }
        return result;
    }

    public float getDimension(int res) {
        float result = 0;
        try {
            result = mContext.getResources().getDimension(res);
        } catch (Exception ignored) {
        }
        return result;
    }

    public int getDimensionPixelSize(int res) {
        int result = 0;
        try {
            result = mContext.getResources().getDimensionPixelSize(res);
        } catch (Exception e) {
        }
        return result;
    }
}
