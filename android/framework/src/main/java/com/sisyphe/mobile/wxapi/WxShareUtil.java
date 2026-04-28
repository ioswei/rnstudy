package com.sisyphe.mobile.wxapi;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.text.TextUtils;
import android.widget.Toast;

import com.sisyphe.framework.BitmapUtil;
import com.sisyphe.framework.R;
import com.sisyphe.framework.manager.PhotoManager;
import com.sisyphe.toolkit.CommonConstant;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.tencent.mm.opensdk.modelmsg.WXImageObject;
import com.tencent.mm.opensdk.modelmsg.WXMediaMessage;
import com.tencent.mm.opensdk.modelmsg.WXMusicObject;
import com.tencent.mm.opensdk.modelmsg.WXTextObject;
import com.tencent.mm.opensdk.modelmsg.WXVideoObject;
import com.tencent.mm.opensdk.modelmsg.WXWebpageObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * com.zhehe.etown.tool
 */
public class WxShareUtil {

    private static final int TIMELINE_SUPPORTED_VERSION = 0x21020001;
    /**
     * 缩略图大小
     */
    private static final int THUMB_SIZE = 100;
    private static WxShareUtil instance;
    private static String appID;
    private final Context mContext;
    private IWXAPI mWxApi;

    private WxShareUtil(String appID, Context context) {
        WxShareUtil.appID = appID;
        mContext = context;
    }

    public static WxShareUtil getInstance(Context context) {
        if (instance == null) {
            synchronized (WxShareUtil.class) {
                if (instance == null) {
                    if (appID == null) {
                        //获取清单文件中的APP_ID
                        appID = CommonConstant.WX_APP_ID;
                    }
                    instance = new WxShareUtil(appID, context);
                }
            }
        }
        return instance;
    }

    public void regToWeiXin() {
        mWxApi = WXAPIFactory.createWXAPI(mContext, appID, true);
        mWxApi.registerApp(appID);
    }

    /**
     * 判断是否安装微信
     */
    public boolean isWeiXinAppInstall() {
        if (mWxApi == null) {
            mWxApi = WXAPIFactory.createWXAPI(mContext, appID);
        }
        if (mWxApi.isWXAppInstalled()) {
            return true;
        } else {
            Toast.makeText(mContext.getApplicationContext(), "未安装微信", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    /**
     * 是否支持分享到朋友圈
     */
    public boolean isWXAppSupportAPI() {
        if (isWeiXinAppInstall()) {
            int wxSdkVersion = mWxApi.getWXAppSupportAPI();
            return wxSdkVersion >= TIMELINE_SUPPORTED_VERSION;
        } else {
            return false;
        }
    }

    public String buildTransaction(String type) {
        return (type == null) ? String.valueOf(System.currentTimeMillis()) : type + System.currentTimeMillis();
    }

    public IWXAPI getWxApi() {
        if (mWxApi == null) {
            mWxApi = WXAPIFactory.createWXAPI(mContext, appID);
        }

        return mWxApi;
    }

    /**
     * 分享文本类型
     *
     * @param text 文本内容
     * @param type 微信会话或者朋友圈等
     */
    public void shareTextToWx(String text, int type) {
        if (text == null || text.length() == 0) {
            return;
        }

        WXTextObject textObj = new WXTextObject();
        textObj.text = text;

        WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = textObj;
        msg.description = text;

        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("text");
        req.message = msg;
        req.scene = type;

        getWxApi().sendReq(req);
    }

    /**
     * 分享图片到微信
     */

    public void shareImageToWx(final String imgUrl, String title, String desc, final int wxSceneSession) {
        Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.lib_framework_ic_share_download_logo);
        WXImageObject imgObj = new WXImageObject(bmp);

        final WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = imgObj;
        msg.title = title;
        msg.description = desc;
        final Bitmap[] thumbBmp = {Bitmap.createScaledBitmap(bmp, THUMB_SIZE, THUMB_SIZE, true)};
        bmp.recycle();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    InputStream imageStream = getImageStream(imgUrl);
                    Bitmap bitmap = BitmapFactory.decodeStream(imageStream);
                    thumbBmp[0] = Bitmap.createScaledBitmap(bitmap, THUMB_SIZE, THUMB_SIZE, true);
                    bitmap.recycle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                msg.thumbData = bmpToByteArray(thumbBmp[0], true);

                SendMessageToWX.Req req = new SendMessageToWX.Req();
                req.transaction = buildTransaction("img");
                req.message = msg;
                req.scene = wxSceneSession;
                getWxApi().sendReq(req);
            }
        }).start();
    }

    /**
     * 分享bitmap图片
     *
     * @param context
     * @param bmp
     * @param mTargetScene
     */
    public void sharePic(Context context, Bitmap bmp, int mTargetScene) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        //Bitmap bmp = BitmapFactory.decodeResource(context.getResources(), R.drawable.send_img);
        WXImageObject imgObj = new WXImageObject(bmp);

        WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = imgObj;

        if (bmp != null) {
            Bitmap thumbBmp = Bitmap.createScaledBitmap(bmp, THUMB_SIZE, THUMB_SIZE, true);
            bmp.recycle();
            msg.thumbData = bmpToByteArray(thumbBmp, true);
        }

        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("img");
        req.message = msg;
        req.scene = mTargetScene;
        getWxApi().sendReq(req);
    }

    /**
     * 分享本地图片
     *
     * @param context
     * @param bitmap
     * @param path
     * @param mTargetScene
     */
    /*
    public void sharePic(Context context, Bitmap bitmap, String path, int mTargetScene) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        //初始化WXImageObject和WXMediaMessage对象
        WXImageObject imageObject;
        if (!TextUtils.isEmpty(path)) {
            imageObject = new WXImageObject();
            imageObject.setImagePath(path);
        } else {
            imageObject = new WXImageObject(bitmap);
        }
        WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = imageObject;
        //设置缩略图
        if (bitmap != null) {
            Bitmap thumbBmp = Bitmap.createScaledBitmap(bitmap, THUMB_SIZE, THUMB_SIZE, true);
            bitmap.recycle();
            msg.thumbData = bmpToByteArray(thumbBmp, true);
        }
        //构造一个Req
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("img");
        req.message = msg;
        //表示发送给朋友圈  WXSceneTimeline  表示发送给朋友  WXSceneSession
        req.scene = mTargetScene;
        //调用api接口发送数据到微信
        getWxApi().sendReq(req);
    }
     */


    /**
     * 分享本地图片
     *
     * @param context
     * @param bitmap
     * @param uri
     * @param mTargetScene
     */
    public void sharePic(Context context, Bitmap bitmap, String uri, int mTargetScene) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        //初始化WXImageObject和WXMediaMessage对象
        WXImageObject imageObject;
        if (!TextUtils.isEmpty(uri)) {
            imageObject = new WXImageObject();
            imageObject.setImagePath(uri);
        } else {
            imageObject = new WXImageObject(bitmap);
        }
        WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = imageObject;
        //设置缩略图
        if (bitmap != null) {
            Bitmap thumbBmp = Bitmap.createScaledBitmap(bitmap, THUMB_SIZE, THUMB_SIZE, true);
            bitmap.recycle();
            msg.thumbData = bmpToByteArray(thumbBmp, true);
        }
        //构造一个Req
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("img");
        req.message = msg;
        //表示发送给朋友圈  WXSceneTimeline  表示发送给朋友  WXSceneSession
        req.scene = mTargetScene;
        //调用api接口发送数据到微信
        getWxApi().sendReq(req);
    }

    /**
     * 分享音乐
     *
     * @param musicUrl       音乐资源地址
     * @param title          标题
     * @param desc           描述
     * @param wxSceneSession
     */
    public void shareMusicToWx(final String musicUrl, final String title, final String desc, final String iconUrl, final int wxSceneSession) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        WXMusicObject music = new WXMusicObject();
        music.musicUrl = musicUrl;

        final WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = music;
        msg.title = title;
        msg.description = desc;

        Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.lib_framework_ic_share_download_logo);
        final Bitmap[] thumbBmp = {Bitmap.createScaledBitmap(bmp, THUMB_SIZE, THUMB_SIZE, true)};
        bmp.recycle();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    InputStream imageStream = getImageStream(iconUrl);
                    Bitmap bitmap = BitmapFactory.decodeStream(imageStream);
                    thumbBmp[0] = Bitmap.createScaledBitmap(bitmap, THUMB_SIZE, THUMB_SIZE, true);
                    bitmap.recycle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                msg.thumbData = bmpToByteArray(thumbBmp[0], true);
                SendMessageToWX.Req req = new SendMessageToWX.Req();
                req.transaction = buildTransaction("music");
                req.message = msg;
                req.scene = wxSceneSession;
                getWxApi().sendReq(req);
            }
        }).start();
    }

    /**
     * 分享视频
     *
     * @param videoUrl       视频地址
     * @param title          标题
     * @param desc           描述
     * @param wxSceneSession
     */

    public void shareVideoToWx(String videoUrl, String title, String desc, final String iconUrl, final int wxSceneSession) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        WXVideoObject video = new WXVideoObject();
        video.videoUrl = videoUrl;

        final WXMediaMessage msg = new WXMediaMessage(video);
        msg.title = title;
        msg.description = desc;
        Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.lib_framework_ic_share_download_logo);
        final Bitmap[] thumbBmp = {Bitmap.createScaledBitmap(bmp, THUMB_SIZE, THUMB_SIZE, true)};
        bmp.recycle();
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    InputStream imageStream = getImageStream(iconUrl);
                    Bitmap bitmap = BitmapFactory.decodeStream(imageStream);
                    thumbBmp[0] = Bitmap.createScaledBitmap(bitmap, THUMB_SIZE, THUMB_SIZE, true);
                    bitmap.recycle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                msg.thumbData = bmpToByteArray(thumbBmp[0], true);

                SendMessageToWX.Req req = new SendMessageToWX.Req();
                req.transaction = buildTransaction("video");
                req.message = msg;
                req.scene = wxSceneSession;
                getWxApi().sendReq(req);
            }
        }).start();
    }

    /**
     * 分享url地址
     *
     * @param url            地址
     * @param title          标题
     * @param desc           描述
     * @param wxSceneSession 类型(0 会话 1 朋友圈 2 收藏)
     * @param sharePicUrl 分享图标
     */
    public void shareUrlToWx(String url, String title, String desc, final String iconUrl, final int wxSceneSession, String sharePicUrl) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(mContext.getApplicationContext(), "分享链接为空，无法唤起微信", Toast.LENGTH_SHORT).show();
        }

        WXWebpageObject webpage = new WXWebpageObject();
        webpage.webpageUrl = url;
        WXMediaMessage msg = new WXMediaMessage(webpage);
        msg.title = title;
        msg.description = desc;

        PhotoManager.returnBitMap(sharePicUrl, mContext, bitmap -> {
            if (bitmap != null) {
                int colorVal = Color.parseColor("#FFFFFF");
                if (wxSceneSession == SendMessageToWX.Req.WXSceneTimeline) {
                    colorVal = Color.parseColor("#F7F7F7");
                }
                Bitmap thumbBmp = Bitmap.createScaledBitmap(BitmapUtil.loadBitmap2Layout(mContext, bitmap, colorVal), THUMB_SIZE, THUMB_SIZE, true);
                msg.thumbData = bmpToByteArray(thumbBmp, true);
            } else {
                Bitmap logoBmp = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.lib_framework_ic_share_download_logo);
                Bitmap[] thumbBmp = {Bitmap.createScaledBitmap(logoBmp, THUMB_SIZE, THUMB_SIZE, true)};
                try {
                    InputStream imageStream = getImageStream(iconUrl);
                    Bitmap iconBmp = BitmapFactory.decodeStream(imageStream);
                    thumbBmp[0] = Bitmap.createScaledBitmap(iconBmp, THUMB_SIZE, THUMB_SIZE, true);
                    logoBmp.recycle();
                    iconBmp.recycle();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                msg.thumbData = bmpToByteArray(thumbBmp[0], true);

            }
            SendMessageToWX.Req req = new SendMessageToWX.Req();
            req.transaction = buildTransaction("webpage");
            req.message = msg;
            req.scene = wxSceneSession;
            getWxApi().sendReq(req);
        });
    }

    /**
     * 分享url地址
     *
     * @param url            地址
     * @param title          标题
     * @param desc           描述
     * @param wxSceneSession 类型(0 会话 1 朋友圈 2 收藏)
     */
    public void shareUrlToWx(String url, String title, String desc, final String iconUrl, final int wxSceneSession, String sharePicUrl, Bitmap sharePicBt) {
        if (!isWeiXinAppInstall()) {
            return;
        }
        if (url == null || url.trim().equals("")) {
            Toast.makeText(mContext.getApplicationContext(), "分享链接为空，无法唤起微信", Toast.LENGTH_SHORT).show();
        }

        WXWebpageObject webpage = new WXWebpageObject();
        webpage.webpageUrl = url;
        WXMediaMessage msg = new WXMediaMessage(webpage);
        msg.title = title;
        msg.description = desc;

        PhotoManager.returnBitMap(sharePicUrl, mContext, bitmap -> {
            if (bitmap != null) {
                int colorVal = Color.parseColor("#FFFFFF");
                if (wxSceneSession == SendMessageToWX.Req.WXSceneTimeline) {
                    colorVal = Color.parseColor("#F7F7F7");
                }

                Bitmap thumbBmp = Bitmap.createScaledBitmap(BitmapUtil.loadBitmap2Layout(mContext, bitmap, colorVal), THUMB_SIZE, THUMB_SIZE, true);

                msg.thumbData = bmpToByteArray(thumbBmp, true);
            } else if (sharePicBt != null) {
                Bitmap thumbBt = BitmapUtil.compressBitmapSize(sharePicBt, 120);
                msg.thumbData = bmpToByteArray(thumbBt, false);
            }
            SendMessageToWX.Req req = new SendMessageToWX.Req();
            req.transaction = buildTransaction("webpage");
            req.message = msg;
            req.scene = wxSceneSession;
            getWxApi().sendReq(req);
        });
    }


    public InputStream getImageStream(String path) throws Exception {
        URL url = new URL(path);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(5 * 1000);
        conn.setRequestMethod("GET");
        if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
            return conn.getInputStream();
        }
        return null;
    }

    /**
     * 复制内容到剪切板
     *
     * @param copyStr
     * @return
     */
    public boolean copy(String copyStr) {
        try {
            //获取剪贴板管理器
            ClipboardManager cm = (ClipboardManager) mContext.getSystemService(Context.CLIPBOARD_SERVICE);
            // 创建普通字符型ClipData
            ClipData mClipData = ClipData.newPlainText("Label", copyStr);
            // 将ClipData内容放到系统剪贴板里。
            cm.setPrimaryClip(mClipData);
            return true;
        } catch (Exception e) {
            return false;
        }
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