package com.sisyphe.mobile.wxapi;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.widget.Toast;

import com.sina.weibo.sdk.api.ImageObject;
import com.sina.weibo.sdk.api.WebpageObject;
import com.sina.weibo.sdk.api.WeiboMultiMessage;
import com.sina.weibo.sdk.auth.AuthInfo;
import com.sina.weibo.sdk.openapi.IWBAPI;
import com.sina.weibo.sdk.openapi.WBAPIFactory;
import com.sisyphe.framework.BitmapUtil;
import com.sisyphe.framework.manager.PhotoManager;
import com.sisyphe.toolkit.CommonConstant;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 微博分享工具
 */
public class WeiBoShareUtil {

    private final Activity mContext;

    private static WeiBoShareUtil instance;

    private WeiBoShareUtil(Activity context) {
        mContext = context;
    }

    private static IWBAPI mWBAPI;

    public static WeiBoShareUtil getInstance(Activity context) {
        if (null == instance) {
            instance = new WeiBoShareUtil(context);
        }
        if (null == mWBAPI) {
            AuthInfo authInfo = new AuthInfo(context, CommonConstant.WEIBO_APP_ID, CommonConstant.REDIRECT_URL, CommonConstant.SCOPE);
            mWBAPI = WBAPIFactory.createWBAPI(context);
            mWBAPI.registerApp(context, authInfo);
            mWBAPI.setLoggerEnable(true);
        }

        return instance;
    }

    public IWBAPI getWBApi() {
        return mWBAPI;
    }

    /**
     * 是否安装微博
     */
    public boolean isWeiboInstalled() {
        PackageManager pm;
        try {
            if (mContext == null || mContext.getApplicationContext() == null || (pm = mContext.getApplicationContext().getPackageManager()) == null) {
                return false;
            }
            List<PackageInfo> packages = pm.getInstalledPackages(0);
            for (PackageInfo info : packages) {
                String name = info.packageName.toLowerCase(Locale.ENGLISH);
                if ("com.sina.weibo".equals(name)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    public void shareWeiBo(String title, String shareContent, String shareUrl, String sharePicUrl, Bitmap sharePicBt) {
        if (isWeiboInstalled()) {
            WeiboMultiMessage message = new WeiboMultiMessage();
            //文案链接
            WebpageObject webObject = new WebpageObject();
            webObject.identify = UUID.randomUUID().toString();
            webObject.title = title;
            webObject.description = shareContent;
            webObject.actionUrl = shareUrl;
            webObject.defaultText = "分享网页";
            //图片
            ImageObject imageObject = new ImageObject();

            PhotoManager.returnBitMap(sharePicUrl, mContext, bitmap -> {
                Bitmap mThumbBmp = null;
                if (bitmap != null) {
                    mThumbBmp = bitmap;
                } else if (sharePicBt != null) {
                    mThumbBmp = sharePicBt;
                }
                if (mThumbBmp != null) {
                    int colorVal = Color.parseColor("#FFFFFFFF");
                    int ratio = mThumbBmp.getWidth() / 120;
                    if (ratio == 0) {
                        return;
                    }
                    Bitmap thumbBmp = Bitmap.createScaledBitmap(BitmapUtil.loadBitmap2Layout(mContext, mThumbBmp, colorVal), mThumbBmp.getWidth() / ratio, mThumbBmp.getHeight() / ratio, true);
                    //缩略图
                    webObject.thumbData = bmpToByteArray(thumbBmp, true);
                    //原图
                    imageObject.setImageData(mThumbBmp);
                    message.mediaObject = webObject;
                    message.imageObject = imageObject;
                    mWBAPI.shareMessage(mContext, message, true);
                } else {
                    Toast.makeText(mContext, "缩略图错误", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(mContext.getApplicationContext(), "未安装微博", Toast.LENGTH_SHORT).show();
        }
    }

    public void sharePicToWeb(Bitmap bitmap) {
        if (!isWeiboInstalled()) {
            Toast.makeText(mContext.getApplicationContext(), "未安装微博", Toast.LENGTH_SHORT).show();
            return;
        }
        WeiboMultiMessage message = new WeiboMultiMessage();


        // 分享图片
        ImageObject imageObject = new ImageObject();

        imageObject.setImageData(BitmapUtil.compressByQuality(bitmap, 400));
        message.imageObject = imageObject;


        mWBAPI.shareMessage(mContext, message, true);
    }

    public byte[] bmpToByteArray(final Bitmap bmp, final boolean needRecycle) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, output);
        if (needRecycle) {
            bmp.recycle();
        }

        byte[] result = output.toByteArray();
        try {
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}