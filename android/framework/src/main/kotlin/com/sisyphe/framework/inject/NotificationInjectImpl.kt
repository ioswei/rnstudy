package com.sisyphe.framework.inject

import android.content.Intent
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.event.CommonSwitchEvent
import com.sisyphe.framework.event.SwitchType
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.toCalendar
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getPrinceHeader
import com.sisyphe.toolkit.getSecKillHeader
import com.troy.Trojan
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 * ------PUSH消息跳转-----
 */
class NotificationInjectImpl @Inject constructor() : INotificationInject {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    override fun inject(intent: Intent?) {
        if (null != intent) {
            val type = intent.getStringExtra(CommonConstant.BundleKey.NOTIFICATION_TYPE)
            val url = intent.getStringExtra(CommonConstant.BundleKey.NOTIFICATION_URL)
            if (null != type) {
                trojan.debug("点击了推送消息 -> url:$url\nevent name: ${intent.getStringExtra(CommonConstant.BundleKey.NOTIFICATION_TYPE)}")

                when (type) {
                    NotificationInjectType.EXTERNAL_LINK.name -> {
                        /* 外部URL */
                        when {
                            url == getPrinceHeader() -> {
                                // 小王子
                                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                                    .withSerializable(
                                        CommonConstant.BundleKey.COME_FROM_INFO,
                                        CommonConstant.Scene.PRINCE
                                    )
                                    .navigation()
                            }

                            true == url?.startsWith(getSecKillHeader()) -> {
                                // 秒杀
                                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                                    .withSerializable(
                                        CommonConstant.BundleKey.COME_FROM_INFO,
                                        CommonConstant.Scene.SEC_KILL
                                    )
                                    .withSerializable(
                                        CommonConstant.BundleKey.HYBRID_URL,
                                        String.format("%s", url)
                                    )
                                    .navigation()
                            }

                            else -> {
                                //外部链接
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TURN_URL, url)
                                    .navigation()
                            }
                        }
                    }

                    NotificationInjectType.PRODUCT_COLLECTION.name,
                    NotificationInjectType.APP_INNER_BOOKLIST.name,
                    NotificationInjectType.THEME_TAG.name -> {
                        /* 榜单,应用内书单详情,主题标签页 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.bookListDetail)
                            .withString(CommonConstant.Args.ARTICLE_ID, url)
                            .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "")
                            .navigation()
                    }

                    NotificationInjectType.ORDER.name -> {
                        /* 订单详情 */
                        ARouter.getInstance().build(Router.ActivityScope.onlineOrderDetailActivity)
                            .withString(CommonConstant.BundleKey.ORDERNO, url)
                            .navigation()
                    }

                    NotificationInjectType.COMMENT.name -> {
                        /* 评论 */
                        ARouter.getInstance().build(Router.ActivityScope.oneCommentX)
                            .withString(CommonConstant.BundleKey.COMMENT_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.COUPON.name -> {
                        /* 优惠券页面 */
                        ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                            .withString(CommonConstant.BundleKey.MEMBERCODE, url)
                            .navigation()
                    }

                    NotificationInjectType.AFTER_ORDER.name -> {
                        /* 售后订单详情 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.onlineAfterSaleOrderDetail)
                            .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, url)
                            .withString(CommonConstant.BundleKey.AFTER_SALE_ORDER_STATE, "")
                            .navigation()
                    }

                    NotificationInjectType.REPLENISH.name,
                    NotificationInjectType.APP_INNER_GOOD_DETAIL.name -> {
                        /* 到货提醒,应用内商品详情 */
                        val urlValue = url?.split("&")
                        if ((urlValue?.size ?: 0) > 1) {
                            jumpGoodsDetails(spuCode = urlValue?.get(0) ?: "")
                        }
                    }

                    NotificationInjectType.ACTIVITY_APPLY_SUCCESS.name -> {
                        /* 文化活动报名成功页 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.cultureApplySuccess)
                            .withString(CommonConstant.BundleKey.ACTIVITY_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.SINGLE_ACTIVITY.name -> {
                        /* 单场文化活动 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.cultureDetail)
                            .withString(CommonConstant.BundleKey.ACTIVITY_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.TOUR_ACTIVITY.name -> {
                        /* 巡回文化活动 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.cultureSessionDetail)
                            .withString(CommonConstant.BundleKey.SESSION_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.INTEGRAL_LOTTERY_ACTIVITY.name -> {
                        /* 积分抽奖活动 */
                        ARouter.getInstance().build(Router.ActivityScope.integralLuckyDraw)
                            .withString(CommonConstant.BundleKey.ACTIVITY_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.VIDEO_DETAIL.name -> {
                        /* 视频详情页 */
                        ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                            .withString(CommonConstant.BundleKey.VIDEO_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.MARKETING_UTIL.name -> {
                        /* 营销工具 */
                        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                            .withString(CommonConstant.BundleKey.CATEGORY_ID, url)
                            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.MARKETING_TOOL)
                            .navigation()
                    }

                    NotificationInjectType.INTEGRAL_MALL.name -> {
                        /* 积分商城 */
                        ARouter.getInstance().build(Router.ActivityScope.vipIntegral)
                            .navigation()
                    }

                    NotificationInjectType.APP_CALENDAR.name -> {
                        /* 惜福阅历 */
                        url?.toCalendar()
                    }

                    NotificationInjectType.APP_CHILD.name -> {
                        /* 少儿馆 */
                        ARouter.getInstance().build(Router.ActivityScope.CHILDREN_BOOK_ACTIVITY)
                            .navigation()
                    }

                    NotificationInjectType.APP_CULTURAL_CREATIVITY.name -> {
                        /* 文创馆 */
                        ARouter.getInstance().build(Router.ActivityScope.culturalMuseumActivity)
                            .navigation()
                    }

                    NotificationInjectType.APP_GENERAL_PAVILION.name -> {
                        /* 通用频道馆 */
                    }

                    NotificationInjectType.APP_BOOK_DASH.name -> {
                        /* 新品速递 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.newBookActivity)
                            .navigation()
                    }

                    NotificationInjectType.APP_SUBJECT_SEARCH.name -> {
                        /* 主题找书我的主题 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.themeBookSearchAnimActivity)
                            .withInt(CommonConstant.BundleKey.THEME_BOOK_ORIGIN, 1)
                            .navigation()
                    }

                    NotificationInjectType.APP_THEME_BOOK_SELECTION.name -> {
                        /* 主题找书 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.themeBookSearchAnimActivity)
                            .navigation()
                    }

                    NotificationInjectType.APP_CUSTOMIZED.name -> {
                        /* 独家定制 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.heavyAggregateActivity)
                            .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.ExclusiveSpecial)
                            .navigation()
                    }

                    NotificationInjectType.APP_STORE_SEARCH_BOOK.name -> {
                        /* 门店找书 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.injectCommon)
                            .withString(
                                CommonConstant.BundleKey.INJECT_TYPE,
                                InjectCommonActivity.InjectType.STORE_SELECT_BOOK.name
                            )
                            .navigation()
                    }

                    NotificationInjectType.SEC_KILL.name -> {
                        /* 线上秒杀 */
                        val secKillId = intent.data?.getQueryParameter("id")
                        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                            .withSerializable(
                                CommonConstant.BundleKey.COME_FROM_INFO,
                                CommonConstant.Scene.SEC_KILL
                            )
                            .withSerializable(
                                CommonConstant.BundleKey.HYBRID_URL,
                                String.format("%s?id=%s", getSecKillHeader(), secKillId)
                            )
                            .navigation()
                    }

                    NotificationInjectType.ACTIVITY_LINK.name, NotificationInjectType.APP_CONTENT_TOPIC.name -> {
                        ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                            .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                            .withSerializable(CommonConstant.BundleKey.HYBRID_URL, url)
                            .withSerializable(CommonConstant.BundleKey.SOURCE_NAME, "")
                            .navigation()
                    }

                    NotificationInjectType.APP_OFFLINE_ORDER.name -> {
                        /* 线下订单详情 */
                        ARouter.getInstance().build(Router.ActivityScope.offlineOrderDetailActivity)
                            .withString(CommonConstant.BundleKey.ORDERNO, url)
                            .navigation()
                    }
                    //亲情卡跳转数据
                    NotificationInjectType.APP_MY_CARD_BAG.name -> {
                        /*我的卡包*/
                        EventBus.getDefault().post(CommonSwitchEvent(SwitchType.DIALOG_REQUEST_ACT_CARD_PACKAGE))
                    }

                    NotificationInjectType.APP_MAIN_CARD_DETAILS.name -> {
                        /* 主卡详情页 */
                        ARouter.getInstance().build(Router.ActivityScope.cardDetails)
                            .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.APP_FAMILY_CARD_INVITATION_RECORD.name -> {
                        /* 亲情卡邀请记录页 */
                        ARouter.getInstance().build(Router.ActivityScope.familyCardRecord)
                            .withString(CommonConstant.BundleKey.CODE, url)
                            .navigation()
                    }

                    NotificationInjectType.APP_FAMILY_CARD_DETAILS.name -> {
                        /* 亲情卡详情页 */
                        ARouter.getInstance().build(Router.ActivityScope.familyCardDetails)
                            .withString(CommonConstant.BundleKey.STORED_VALUE_CARD_ID, url)
                            .navigation()
                    }

                    NotificationInjectType.INTEGRAL_ORDER.name -> {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.integralOrderDetailActivity)
                            .withString(CommonConstant.BundleKey.ORDERNO, url)
                            .navigation()
                    }

                    NotificationInjectType.BOOK_DETAIL.name -> {
                        jumpGoodsDetails(spuCode = url ?: "")
                    }
                }
            }
        }
    }

}