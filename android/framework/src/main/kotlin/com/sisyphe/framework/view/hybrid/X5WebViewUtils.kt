package com.sisyphe.framework.view.hybrid

import android.content.Context
import com.tencent.smtt.export.external.TbsCoreSettings
import com.tencent.smtt.sdk.QbSdk
import com.tencent.smtt.sdk.QbSdk.PreInitCallback

object X5WebViewUtils {

    fun inject(context: Context) {
        QbSdk.initX5Environment(context.applicationContext, object : PreInitCallback {

            override fun onCoreInitFinished() {
            }

            override fun onViewInitFinished(p0: Boolean) {
            }

        })

        QbSdk.setDownloadWithoutWifi(false)

        QbSdk.initTbsSettings(
            hashMapOf<String, Any>(
                TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER to true,
                TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE to true,
            )
        )
    }

}