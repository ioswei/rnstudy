package com.sisyphe.framework.inject

import android.content.Intent
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.toCalendar
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.framework.viewModel.TopActivityViewModel
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.gaea.provider.FocusCardViewProvider
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getSecKillHeader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.util.Calendar
import javax.inject.Inject

/**
 * ------外部链接进入APP跳转-----
 */
class ExternalInjectImpl @Inject constructor(private val viewModel: TopActivityViewModel) : IExternalInject, CoroutineScope by MainScope() {

    override fun inject(intent: Intent?) {
        when (intent?.data?.getQueryParameter("target")) {
            ExternalInjectType.BOOK_LIST.type -> {
                val bookListId = intent.data?.getQueryParameter("articleId")
                if (null != bookListId) {
                    ARouter.getInstance().build(Router.ActivityScope.bookListDetail)
                        .withString(CommonConstant.Args.ARTICLE_ID, bookListId)
                        .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "")
                        .navigation()
                }
            }

            ExternalInjectType.CALENDAR.type -> {
                val calendarDate = intent.data?.getQueryParameter("calendarDate")
                if (true == calendarDate?.isNotEmpty()) {
                    calendarDate.toCalendar()
                } else {
                    val calendar = Calendar.getInstance()
                    val year = calendar.get(Calendar.YEAR)
                    val month = calendar.get(Calendar.MONTH) + 1
                    val day = calendar.get(Calendar.DAY_OF_MONTH)
                    "$year-$month-$day".toCalendar()
                }
            }

            ExternalInjectType.PRODUCT.type -> {
                skipToProductDetail(intent)
            }

            ExternalInjectType.TOP_LIST_PRODUCT.type -> {
                viewModel.getBannerList(FocusCardViewProvider.BannerType.TYPE_CARD).observeForever {
                    val response = it.response?.data
                    if (null != response && 0 < response.size) {
                        val url = response[0].skipValue
                        ARouter.getInstance().build(Router.ActivityScope.topActivityWebViewActivity)
                            .withString(CommonConstant.BundleKey.TURN_URL, url)
                            .navigation()
                    }

                    launch(Dispatchers.IO) {
                        delay(500)
                        withContext(Dispatchers.Main) {
                            skipToProductDetail(intent)
                        }
                    }
                }
            }

            ExternalInjectType.TOP_LIST.type -> {
                viewModel.getBannerList(FocusCardViewProvider.BannerType.TYPE_CARD).observeForever {
                    val response = it.response?.data
                    if (null != response && 0 < response.size) {
                        val url = response[0].skipValue
                        ARouter.getInstance().build(Router.ActivityScope.topActivityWebViewActivity)
                            .withString(CommonConstant.BundleKey.TURN_URL, url)
                            .navigation()
                    }
                }
            }

            ExternalInjectType.PERSONAL_HOMEPAGE.type -> {
                val date = intent.data?.getQueryParameter("userCode")
                if (null != date) {
                    jumpPersonal(date)
                }
            }

            ExternalInjectType.MIRROR_HOME.type -> {
                val date = intent.data?.getQueryParameter("stationCode")
                val storeType = intent.data?.getQueryParameter("stationType")
                when (intent.data?.getQueryParameter("mirrorType")) {
                    "DEFAULT" -> {
                        if (null != date) {
                            ARouter.getInstance().build(Router.ActivityScope.mirrorStoreHome)
                                .withString(CommonConstant.BundleKey.STATION_CODE, date)
                                .withString(CommonConstant.BundleKey.STORE_CURRENT_TYPE, storeType)
                                .navigation()
                        }
                    }

                    "WINWILL" -> {
                        val questionCode = intent.data?.getQueryParameter("questionCode")
                        ARouter.getInstance().build(Router.ActivityScope.winWillStoreHome)
                            .withString(CommonConstant.BundleKey.STATION_CODE, date)
                            .withString(CommonConstant.BundleKey.QUESTION_CODE, questionCode)
                            .navigation()
                    }

                    "TRAVEL" -> {
                        if (null != date) {
                            ARouter.getInstance().build(Router.ActivityScope.travelStoreHome)
                                .withString(CommonConstant.BundleKey.STATION_CODE, date)
                                .navigation()
                        }
                    }
                }
            }

            ExternalInjectType.QUESTION_CARD.type -> {
                val questionCode = intent.data?.getQueryParameter("questionCode")
                ARouter.getInstance().build(Router.ActivityScope.winWillQuestion)
                    .withString(CommonConstant.BundleKey.QUESTION_CODE, questionCode)
                    .navigation()
                // 跳转到店铺首页tab
                EventBus.getDefault().post(MainSwitchTabEvent(1))
            }

            ExternalInjectType.BRAND_HOME.type -> {
                ARouter.getInstance().build(Router.ActivityScope.brandHomeActivity).navigation()
            }

            ExternalInjectType.AUTHOR_DETAIL.type -> {
                val authorCode = intent.data?.getQueryParameter("authorCode")
                ARouter.getInstance()
                    .build(Router.ActivityScope.authorDetail)
                    .withString(CommonConstant.BundleKey.AUTHOR_CODE, authorCode)
                    .navigation()
            }

            ExternalInjectType.CULTURAL_ACTIVITIES_DETAIL.type -> {
                val activityId = intent.data?.getQueryParameter("activityId")
                ARouter.getInstance()
                    .build(Router.ActivityScope.cultureDetail)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, "ExternalInjectImpl")
                    .navigation()
            }

            ExternalInjectType.CULTURAL_GROUP_LIST.type -> {
                val sessionId = intent.data?.getQueryParameter("activityId")
                ARouter.getInstance()
                    .build(Router.ActivityScope.cultureSessionDetail)
                    .withString(CommonConstant.BundleKey.SESSION_ID, sessionId)
                    .navigation()
            }

            ExternalInjectType.CITY_CULTURAL_LIST.type -> {
                val cityName = intent.data?.getQueryParameter("cityName")
                ARouter.getInstance()
                    .build(Router.ActivityScope.areaCultureList)
                    .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, cityName)
                    .navigation()
            }

            ExternalInjectType.INTEGRAL_LUCKY_DRAW.type -> {
                val activityId = intent.data?.getQueryParameter("activityId")
                ARouter.getInstance().build(Router.ActivityScope.integralLuckyDraw)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                    .navigation()
            }

            ExternalInjectType.MARKETING_TOOL.type -> {
                val id = intent.data?.getQueryParameter("id")
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .withString(CommonConstant.BundleKey.CATEGORY_ID, id)
                    .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.MARKETING_TOOL)
                    .navigation()
            }

            ExternalInjectType.VIDEO_DETAIL.type -> {
                val id = intent.data?.getQueryParameter("id")
                ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                    .withString(CommonConstant.BundleKey.VIDEO_ID, id)
                    .navigation()
            }

            ExternalInjectType.INTEGRAL_MARKET.type -> {
                ARouter.getInstance().build(Router.ActivityScope.vipIntegral)
                    .navigation()
            }

            ExternalInjectType.PRICE_WEB.type -> {
                val from = intent.data?.getQueryParameter("from")
                Poseidon.putString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, "")
                if (from?.isNotEmpty() == true) {
                    Poseidon.putString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, from)
                }
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .navigation()
            }

            ExternalInjectType.CHILDREN_HALL_BRAND_LIST.type -> {
                ARouter.getInstance().build(Router.ActivityScope.childrenHallBrandListActivity)
                    .navigation()
            }

            ExternalInjectType.UGC_BOOK_DIGEST.type -> {
                val bookDigestId = intent.data?.getQueryParameter("reviewId")
                // 书摘跳转,COMMENT_REFTYPE 8:书评，9书摘
                ARouter.getInstance()
                    .build(Router.ActivityScope.bookExtractActivity)
                    .withString(CommonConstant.BundleKey.CATEGORY_ID, bookDigestId)
                    .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 9)
                    .navigation()
            }

            ExternalInjectType.UGC_BOOK_COMMENT.type -> {
                val bookCommentId = intent.data?.getQueryParameter("reviewId")
                // 书评跳转,COMMENT_REFTYPE 8:书评，9书摘
                ARouter.getInstance()
                    .build(Router.ActivityScope.bookExtractActivity)
                    .withString(CommonConstant.BundleKey.CATEGORY_ID, bookCommentId)
                    .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 8)
                    .navigation()
            }

            ExternalInjectType.EXCLUSIVE_CUSTOMIZATION.type -> {
                //独家定制
                ARouter.getInstance()
                    .build(Router.ActivityScope.heavyAggregateActivity)
                    .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.ExclusiveSpecial)
                    .navigation()
            }

            ExternalInjectType.NEW_BOOK.type -> {
                //新品（书）速递
                ARouter.getInstance()
                    .build(Router.ActivityScope.newBookActivity)
                    .navigation()
            }

            ExternalInjectType.MARKET_HOME.type -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withInt(CommonConstant.BundleKey.POSITION, 1)
                    .navigation()
            }

            ExternalInjectType.SEC_KILL.type -> {
                val secKillId = intent.data?.getQueryParameter("id")
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.SEC_KILL)
                    .withSerializable(CommonConstant.BundleKey.HYBRID_URL, String.format("%s?id=%s", getSecKillHeader(), secKillId))
                    .navigation()
            }

            ExternalInjectType.BRAND_DETAIL.type -> {
                when (intent.data?.getQueryParameter("pageType")) {
                    "trend" -> {
                        ARouter.getInstance().build(Router.ActivityScope.hotBrandDetailActivity)
                            .withSerializable(CommonConstant.BundleKey.RANK_TYPE, BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL)
                            .navigation()
                    }

                    "new" -> {
                        ARouter.getInstance().build(Router.ActivityScope.newBookBrandDetailActivity)
                            .withString(CommonConstant.BundleKey.CATEGORY_CODE, "NEW")
                            .navigation()
                    }

                    "classify" -> {
                        val categoryId = intent.data?.getQueryParameter("code")
                        ARouter.getInstance().build(Router.ActivityScope.categoryBrandDetailActivity)
                            .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryId)
                            .navigation()
                    }

                    "theme" -> {
                        val themeIdStr = intent.data?.getQueryParameter("code")
                        val themeId = try {
                            themeIdStr?.toInt() ?: 0
                        } catch (ignore: java.lang.Exception) {
                            0
                        }
                        ARouter.getInstance().build(Router.ActivityScope.themeBrandDetailActivity)
                            .withInt(CommonConstant.BundleKey.THEME_ID, themeId)
                            .navigation()
                    }

                    "annual" -> {
                        val rankYearIdStr = intent.data?.getQueryParameter("code")
                        val rankYearId = try {
                            rankYearIdStr?.toInt() ?: 0
                        } catch (ignore: java.lang.Exception) {
                            0
                        }
                        ARouter.getInstance().build(Router.ActivityScope.annualBrandDetailActivity)
                            .withInt(CommonConstant.BundleKey.RANK_YEAR_ID, rankYearId)
                            .navigation()
                    }
                }
            }

            ExternalInjectType.ACTIVITY_LINK.type -> {
                val url = intent.data?.getQueryParameter("url")
                ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                    .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                    .withSerializable(CommonConstant.BundleKey.HYBRID_URL, url)
                    .withSerializable(CommonConstant.BundleKey.SOURCE_NAME, "")
                    .navigation()
            }

            ExternalInjectType.COUPON.type -> {
                if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "").isNotEmpty()) {
                    ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                        .navigation()

                    launch(Dispatchers.IO) {
                        delay(500)
                        withContext(Dispatchers.Main) {
                            ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                                .navigation()
                        }
                    }
                } else {
                    ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                        .navigation()
                }
            }

            ExternalInjectType.MY_CARD.type -> {
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withBoolean(CommonConstant.BundleKey.JUMP_MY_CARD_PACKAGES, true)
                    .navigation()
            }

            else -> {
                ARouter.getInstance()
                    .build(Router.ActivityScope.MAIN_ACTIVITY)
                    .navigation()
            }
        }
    }

    /**
     * 跳转商品详情
     */
    private fun skipToProductDetail(intent: Intent) {
        val spuCode = intent.data?.getQueryParameter("spuCode")
        val stationCode = intent.data?.getQueryParameter("stationCode")
        if (null != spuCode) {
            jumpGoodsDetails(
                spuCode = spuCode,
                storeCode = stationCode ?: "",
                sourceFrom = "TopActivity"
            )
        }
    }

}