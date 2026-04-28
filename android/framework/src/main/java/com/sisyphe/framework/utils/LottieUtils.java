package com.sisyphe.framework.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieComposition;
import com.troy.Trojan;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

public class LottieUtils {

    private static final Trojan trojan = Trojan.Companion.getFactory(LottieUtils.class);

    /**
     * 加载本地动画资源
     *
     * @param lottieAnimationView 展示动画view
     * @param imagesPath          本地动画资源图片地址
     * @param dataPath            本地动画资源json数据地址
     */
    public static void loadLottie(LottieAnimationView lottieAnimationView, String imagesPath, String dataPath) {
        // 动效图片资源
        final File imagesFiles = new File(imagesPath);

        // data.json路径
        final File jsonFile = new File(dataPath);
        if (!jsonFile.exists() || !imagesFiles.exists()) {
            trojan.warn("动画资源不存在");
            return;
        }

        try {
            FileInputStream fis = new FileInputStream(jsonFile);
            final String absolutePath = imagesFiles.getAbsolutePath();

            // 设置动画文件夹代理类
            lottieAnimationView.setImageAssetDelegate(asset -> {
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inScaled = true;
                Bitmap bitmap = null;
                try {
                    bitmap = BitmapFactory.decodeFile(absolutePath + File.separator + asset.getFileName(), opts);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return bitmap;
            });

            // 设置动画
            LottieComposition.Factory.fromInputStream(fis, composition -> {
                lottieAnimationView.setComposition(composition);
                lottieAnimationView.playAnimation();
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }

            });
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

    }

}
