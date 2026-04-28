package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus

/**
 * 线下订单详情
 */
class ShopHomePage : IJumpImpl {
    override fun jumpTarget(
        linkType: String,
        skipValue: String?,
        subSkipValue: String?,
        subSkipType: String?,
        skipName: String?,
        sourceName: String,
        sourceNameComponent: String,
        context: Context?,
        block: (linkType: String) -> Unit
    ) {
//        ARouter.getInstance().build(Router.ActivityScope.offlineOrderDetailActivity)
//            .withString(CommonConstant.BundleKey.ORDERNO, skipValue)
//            .navigation()
//        EventBus.getDefault().post(MainSwitchTabEvent(3))
        ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
            .navigation()
        EventBus.getDefault().post(MainSwitchTabEvent(3))
    }
}