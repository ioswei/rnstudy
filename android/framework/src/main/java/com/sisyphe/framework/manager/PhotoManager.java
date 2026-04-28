package com.sisyphe.framework.manager;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.annotation.RequiresApi;

import com.bumptech.glide.Glide;
import com.sisyphe.toolkit.ToastUtil;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * @author admin
 */
public class PhotoManager {

    public static void saveBmp2Gallery(Context context, Bitmap bmp, String picName) {
        ToastUtil.toast(context, "保存到相册成功");
        String fileName;

        if (Build.VERSION_CODES.Q <= Build.VERSION.SDK_INT) {
            String galleryPath = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) + File.separator;
            // 声明文件对象
            File file = null;
            // 声明输出流
            FileOutputStream outStream = null;

            try {
                // 如果有目标文件，直接获得文件对象，否则创建一个以filename为名称的文件
                file = new File(galleryPath, picName + ".png");

                // 获得文件相对路径
                fileName = file.toString();

                // 获得输出流，如果文件中有内容，追加内容
                outStream = new FileOutputStream(fileName);
                bmp.compress(Bitmap.CompressFormat.PNG, 90, outStream);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (outStream != null) {
                        outStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    ToastUtil.toast(context, "保存失败");
                }
            }
            if (null != file) {
                saveImageWithAndroidQ(context, file, file.getName());
            }
        } else {
            //系统相册目录
            String galleryPath = Environment.getExternalStorageDirectory() + File.separator + Environment.DIRECTORY_PICTURES + File.separator + "sisyphe" + File.separator;
            File dir = new File(galleryPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // 声明文件对象
            File file = null;
            // 声明输出流
            FileOutputStream outStream = null;

            try {
                // 如果有目标文件，直接获得文件对象，否则创建一个以filename为名称的文件
                file = new File(galleryPath, picName + ".png");

                // 获得文件相对路径
                fileName = file.toString();

                // 获得输出流，如果文件中有内容，追加内容
                outStream = new FileOutputStream(fileName);
                bmp.compress(Bitmap.CompressFormat.PNG, 90, outStream);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try {
                    if (outStream != null) {
                        outStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    ToastUtil.toast(context, "保存失败");
                }
            }
            //通知相册更新
            Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            Uri uri = Uri.fromFile(file);
            intent.setData(uri);
            context.sendBroadcast(intent);
        }
    }

    /**
     * 通过MediaStore保存，兼容AndroidQ，保存成功自动添加到相册数据库，无需再发送广播告诉系统插入相册
     *
     * @param context      context
     * @param sourceFile   源文件
     * @param saveFileName 保存的文件名
     * @return 成功或者失败
     */
    private static boolean saveImageWithAndroidQ(Context context, File sourceFile, String saveFileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, saveFileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");//image/jpeg
        values.put(MediaStore.Images.Media.TITLE, saveFileName);
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/sisyphe");

        Uri external = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        ContentResolver resolver = context.getContentResolver();

        Uri insertUri = resolver.insert(external, values);
        BufferedInputStream inputStream = null;
        OutputStream os = null;
        boolean result;
        try {
            inputStream = new BufferedInputStream(new FileInputStream(sourceFile));
            if (insertUri != null) {
                os = resolver.openOutputStream(insertUri);
            }
            if (os != null) {
                byte[] buffer = new byte[1024 * 4];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
                os.flush();
            }
            result = true;
        } catch (IOException e) {
            result = false;
        } finally {
            try {
                if (null != os) {
                    os.close();
                }
                if (null != inputStream) {
                    inputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 适配Android11沙盒存储
     *
     * @param context
     * @param resource
     * @param imageFileName
     */
    @RequiresApi(api = Build.VERSION_CODES.R)
    public static void saveImage2Gallery(Context context, Bitmap resource, String imageFileName) {
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, imageFileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
        Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri != null) {
            try {
                try (OutputStream out = resolver.openOutputStream(uri)) {
                    if (!resource.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        ToastUtil.toast(context.getApplicationContext(), "保存失败");
                    } else {
                        ToastUtil.toast(context, "保存到相册成功");
                    }
                }
                values.clear();
                values.put(MediaStore.MediaColumns.IS_PENDING, 0);
                values.putNull(MediaStore.MediaColumns.DATE_EXPIRES);
                resolver.update(uri, values, null, null);
            } catch (IOException e) {
                resolver.delete(uri, null);
            }
        }
    }

    public static void returnBitMap(String url, Context context, OnTurnBitmapListener onTurnBitmapListener) {
        new AsyncTask<Void, Void, Bitmap>() {
            @Override
            protected Bitmap doInBackground(Void... params) {
                Bitmap bitmap = null;
                try {
                    bitmap = Glide.with(context)
                            .asBitmap()
                            .load(url)
                            .submit(360, 480).get();
                } catch (Exception e) {
                    e.printStackTrace();
                    if (onTurnBitmapListener != null) {
                        onTurnBitmapListener.onTurnSuccess(bitmap);
                    }
                }
                return bitmap;
            }

            @Override
            protected void onPostExecute(Bitmap bitmap) {
                if (onTurnBitmapListener != null && bitmap != null) {
                    onTurnBitmapListener.onTurnSuccess(bitmap);
                }
            }
        }.execute();
    }

    public interface OnTurnBitmapListener {
        void onTurnSuccess(Bitmap bitmap);
    }
}
