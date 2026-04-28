package com.sisyphe.framework.jump

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.framework.event.CommonSwitchEvent
import com.sisyphe.framework.event.SwitchType
import com.sisyphe.framework.jump.impl.IJumpImpl
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.ui.util.getHeavyGroup
import com.sisyphe.ui.util.getNewUserZone
import org.greenrobot.eventbus.EventBus

class Fixed : IJumpImpl {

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
        when (skipValue) {
            "APP_LIST" -> {
                /* 榜单 */
                ARouter.getInstance().build(Router.ActivityScope.brandHomeActivity).navigation()
            }

            "APP_NEW_BOOK" -> {
                /* 新书速递 */
                ARouter.getInstance().build(Router.ActivityScope.newBookActivity).navigation()
            }

            "APP_THEME_BOOK_SELECTION" -> {
                /* 主题选书 */
                ARouter.getInstance().build(Router.ActivityScope.themeBookSearchAnimActivity).navigation()
            }

            "APP_HEAVYWEIGHT_RELEASE" -> {
                /* 重磅发售 */
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                    .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyGroup()).navigation()
            }

            "APP_DAILY_RECOMMENDATION" -> {
                /* 每日荐书 */
                EventBus.getDefault().post(CommonSwitchEvent(SwitchType.DIALOG_TODAYBOOK))
            }

            "APP_CLASSIFICATION" -> {
                /* 分类 */
                ARouter.getInstance()
                    .build(Router.ActivityScope.allCategorys)
                    .withBoolean(CommonConstant.BundleKey.DEAL_POINT, false)
                    .navigation()
            }

            "APP_STORE_SEARCH_BOOK" -> {
                /* 门店找书 */
                EventBus.getDefault().post(CommonSwitchEvent(SwitchType.FRAGMENT_BOOK_SHOP))
            }

            "APP_MY_CARD_BAG" -> {
                /* 我的卡包 */
                EventBus.getDefault().post(CommonSwitchEvent(SwitchType.DIALOG_REQUEST_ACT_CARD_PACKAGE))
            }

            "APP_MY_POINTS" -> {
                /* 我的积分 */
                ARouter.getInstance().build(Router.ActivityScope.vipIntegral).navigation()
            }

            "APP_NEW_USER_ZONE" -> {
                /* 新人专区 */
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                    .withString(CommonConstant.BundleKey.HYBRID_URL, getNewUserZone()).navigation()
            }

            "APP_MY_DYNAMIC_QR_CODE" -> {
                /* 会员码 */
                ARouter.getInstance().build(Router.ActivityScope.userCode).navigation()
            }

            /*文化活动列表 */
            "APP_CULTURAL_ACTIVITY_LIST" -> {
                ARouter.getInstance().build(Router.ActivityScope.cultureList)
                    .navigation()
            }

            "APP_MY_COLLECT" -> {
                /*我的收藏 */
                ARouter.getInstance()
                    .build(Router.ActivityScope.myFavoritesList)
                    .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, Cache.userInfo?.userCode)
                    .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
                    .navigation()
            }

            "COUPON" -> {
                /*优惠券 */
                ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                    .withString(CommonConstant.BundleKey.MEMBERCODE, skipValue)
                    .navigation()
            }
        }
    }
}