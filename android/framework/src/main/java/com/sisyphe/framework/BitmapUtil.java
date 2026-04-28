package com.sisyphe.framework;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.VectorDrawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.core.content.ContextCompat;
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat;

import com.troy.Trojan;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.net.URLDecoder;


/**
 * Bitmap图片处理工具
 */
public class BitmapUtil {

    private static final Trojan trojan = Trojan.Companion.getFactory(BitmapUtil.class);

    public static Bitmap loadBitmapFromView(View view) {
        if (view == null) {
            return null;
        }
        int w = view.getWidth();
        int h = view.getHeight();
        if (w == 0 || h == 0) {
            return null;
        }
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        view.layout(0, 0, w, h);
        view.draw(canvas);
        return Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight());
    }

    /**
     * 布局转图片
     * 未知宽高适用，但如果布局问题，则存在无法获取正常宽高
     */
    public static Bitmap view2ClusterBitmap(View clusterView) {
        if (clusterView == null) {
            return null;
        }
        clusterView.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        clusterView.layout(0, 0, clusterView.getMeasuredWidth(), clusterView.getMeasuredHeight());
        Bitmap clusterBitmap = Bitmap.createBitmap(clusterView.getMeasuredWidth(), clusterView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(clusterBitmap);
        canvas.drawColor(Color.TRANSPARENT);
        clusterView.draw(canvas);
        return clusterBitmap;
    }

    public static Bitmap loadBitmap2Layout(Context context, Bitmap resource, int backgroundColor) {
        View posterView = LayoutInflater.from(context).inflate(R.layout.lib_framework_share_image_view, null);
        posterView.setBackgroundColor(backgroundColor);
        ImageView imageView = posterView.findViewById(R.id.lib_framework_share_article_image_view);
        imageView.setImageBitmap(resource);
        return BitmapUtil.view2ClusterBitmap(posterView);
    }

    /**
     * 通过降低图片的质量来压缩图片
     *
     * @param bitmap  要压缩的图片位图对象
     * @param maxSize 压缩后图片大小的最大值,单位KB
     * @return 压缩后的图片位图对象
     */
    public static Bitmap compressByQuality(Bitmap bitmap, int maxSize) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int quality = 100;
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        System.out.println("图片压缩前大小：" + baos.toByteArray().length + "byte");
        boolean isCompressed = false;
        while (baos.toByteArray().length / 1024 > maxSize) {
            quality -= 10;
            baos.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            System.out.println("质量压缩到原来的" + quality + "%时大小为："
                    + baos.toByteArray().length + "byte");
            isCompressed = true;
        }
        System.out.println("图片压缩后大小：" + baos.toByteArray().length + "byte");
        if (isCompressed) {
            Bitmap compressedBitmap = BitmapFactory.decodeByteArray(baos.toByteArray(), 0, baos.toByteArray().length);
            recycleBitmap(bitmap);
            return compressedBitmap;
        } else {
            return bitmap;
        }
    }

    /**
     * 回收位图对象
     *
     * @param bitmap
     */
    public static void recycleBitmap(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
            System.gc();
            bitmap = null;
        }
    }

    /**
     * 图片压缩
     */
    public static Bitmap compressBitmapSize(Bitmap bmp, int mWidth) {
        if (bmp.getWidth() <= mWidth) return bmp;
        // 尺寸压缩倍数,值越大，图片尺寸越小
        int ratio = bmp.getWidth() / mWidth;
        // 压缩Bitmap到对应尺寸
        Bitmap result = Bitmap.createBitmap(bmp.getWidth() / ratio, bmp.getHeight() / ratio, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Rect rect = new Rect(0, 0, bmp.getWidth() / ratio, bmp.getHeight() / ratio);
        canvas.drawBitmap(bmp, null, rect, null);
        return result;
    }

    /**
     * 计算图片大小
     */
    public static int getBitmapSize(Bitmap bitmap) {
        return bitmap.getRowBytes() * bitmap.getHeight();
    }

    /**
     * 将字节数转化为MB
     */
    public static double byte2MB(long size) {
        long kb = 1024;
        long mb = kb * 1024;
        if (size >= mb) {
            float f = (float) size / mb;
            String val = String.format(f > 100 ? "%.0f" : "%.1f", f);
            return Double.parseDouble(val);
        }
        return 0;
    }

    public static Bitmap drawable2Bitmap(Drawable drawable) {
        try {
            Bitmap bitmap;
            //如果本身就是BitmapDrawable类型 直接转换即可
            if (drawable instanceof BitmapDrawable) {
                BitmapDrawable bitmapDrawable = (BitmapDrawable) drawable;
                if (bitmapDrawable.getBitmap() != null) {
                    return bitmapDrawable.getBitmap();
                }
            }

            //取得Drawable固有宽高
            if (drawable.getIntrinsicWidth() <= 0 || drawable.getIntrinsicHeight() <= 0) {
                //创建一个1x1像素的单位色图
                bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            } else {
                //直接设置一下宽高和ARGB
                bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            }

            //重新绘制Bitmap
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);

            return bitmap;
        } catch (Exception exception) {
            exception.printStackTrace();
            return null;
        }
    }

    public static Bitmap drawable2Bitmap(Context context, @DrawableRes int drawableId) {
        Drawable drawable = ContextCompat.getDrawable(context, drawableId);

        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        } else if (drawable instanceof VectorDrawable || drawable instanceof VectorDrawableCompat) {
            Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);

            return bitmap;
        } else {
            throw new IllegalArgumentException("unsupported drawable type");
        }
    }

}
