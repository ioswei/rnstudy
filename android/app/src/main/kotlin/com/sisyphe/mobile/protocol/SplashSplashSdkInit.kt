package com.sisyphe.mobile.protocol

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.net.Uri
import com.amap.api.location.AMapLocationClient
import com.sisyphe.framework.view.hybrid.X5WebViewUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.SplashActivity
import com.sisyphe.toolkit.CommonConstant


/**
 * android 启动页sdk初始化提出
 * 主要用于隐私协议同意后移
 * 1、高德地图
 * 2、X5Core
 * 3、桌面快捷
 */
class SplashSplashSdkInit(private var mContext: Context) : SplashSdkInitImpl {

    override fun initAMap() {
        AMapLocationClient.updatePrivacyShow(mContext, true, true)
        AMapLocationClient.updatePrivacyAgree(mContext, true)
    }

    override fun initX5Core() {
        X5WebViewUtils.inject(mContext)
    }

    override fun initShortcut() {
        val shortcutManager = mContext.getSystemService(ShortcutManager::class.java)
        shortcutManager.removeAllDynamicShortcuts()
        val shortcutInfo = ShortcutInfo.Builder(mContext, "1")
            .setShortLabel("搜图书")
            .setLongLabel("搜图书")
            .setIcon(Icon.createWithResource(mContext, R.mipmap.ic_app_search))
            .setIntents(
                arrayOf(
                    Intent(Intent.ACTION_VIEW, Uri.EMPTY, mContext, SplashActivity::class.java).apply {
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO, true)
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, SplashActivity.LogoClickType.TYPE_CLICK_SEARCH.type)
                    }
                )
            )
            .build()
        val shortcutInfo1 = ShortcutInfo.Builder(mContext, "2")
            .setShortLabel("扫一扫")
            .setLongLabel("扫一扫")
            .setIcon(Icon.createWithResource(mContext, R.mipmap.ic_app_scan))
            .setIntents(
                arrayOf(
                    Intent(Intent.ACTION_VIEW, Uri.EMPTY, mContext, SplashActivity::class.java).apply {
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO, true)
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, SplashActivity.LogoClickType.TYPE_CLICK_SCAN.type)
                    }
                )
            )
            .build()
        val shortcutInfo2 = ShortcutInfo.Builder(mContext, "3")
            .setShortLabel("会员码")
            .setLongLabel("会员码")
            .setIcon(Icon.createWithResource(mContext, R.mipmap.ic_app_code))
            .setIntents(
                arrayOf(
                    Intent(Intent.ACTION_VIEW, Uri.EMPTY, mContext, SplashActivity::class.java).apply {
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO, true)
                        putExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, SplashActivity.LogoClickType.TYPE_CLICK_CODE.type)
                    }
                )
            )
            .build()
        val shortcutInfoList: MutableList<ShortcutInfo> = ArrayList()
        shortcutInfoList.add(shortcutInfo)
        shortcutInfoList.add(shortcutInfo1)
        shortcutInfoList.add(shortcutInfo2)
        shortcutManager.addDynamicShortcuts(shortcutInfoList)
    }
}