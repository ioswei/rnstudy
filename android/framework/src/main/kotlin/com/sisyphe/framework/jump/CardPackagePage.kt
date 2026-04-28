package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.event.CommonSwitchEvent
import com.sisyphe.framework.event.SwitchType
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus

/**
 * 卡包跳转
 */
class CardPackagePage : IJumpImpl {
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
        when (linkType) {
            LinkEnums.APP_MY_CARD_BAG.name -> {
                /*我的卡包*/
                EventBus.getDefault().post(CommonSwitchEvent(SwitchType.DIALOG_REQUEST_ACT_CARD_PACKAGE))
            }
            LinkEnums.APP_MAIN_CARD_DETAILS.name -> {
                /* 主卡详情页 */
                ARouter.getInstance().build(Router.ActivityScope.cardDetails)
                    .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, skipValue)
                    .navigation()
            }
            LinkEnums.APP_FAMILY_CARD_INVITATION_RECORD.name -> {
                /* 亲情卡邀请记录页 */
                ARouter.getInstance().build(Router.ActivityScope.familyCardRecord)
                    .withString(CommonConstant.BundleKey.CODE, skipValue)
                    .navigation()
            }
            LinkEnums.APP_FAMILY_CARD_DETAILS.name -> {
                /* 亲情卡详情页 */
                ARouter.getInstance().build(Router.ActivityScope.familyCardDetails)
                    .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, skipValue)
                    .navigation()
            }
        }
    }

}