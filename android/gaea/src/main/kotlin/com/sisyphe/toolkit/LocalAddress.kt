@file:JvmName("LocalAddress")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.config.SisypheConfig
import org.json.JSONObject

private val versionName by lazy { Poseidon.getString(CommonConstant.EXTRA_VERSION_NAME) }

/**
 * 独家定制地址
 */
fun getExclusiveCustomization() = "${SisypheConfig.H5_URL}/h5/exclusive.html"

/**
 * 用户协议H5地址
 */
fun getUserProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=1"

/**
 * 备案网站
 */
fun getFilingProtocol() = "https://beian.miit.gov.cn/"

/**
 * 西西弗亲情卡服务协议H5地址
 */
fun getFamilyCardServiceProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=22"

/**
 * 亲情卡使用说明H5地址
 */
fun getFamilyUseRedMeProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=23"


/**
 * 社区公约H5地址
 */
fun getCommunityConvention() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=13"

/**
 * 隐私政策与用户协议弹窗地址
 */
fun getProtocolDialog() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=10"

/**
 * 隐私政策H5地址
 */
fun getUserPrivacy() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=2"

/**
 * 第三方共享信息清单
 */
fun getThirdSdk() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=12"

/**
 * 社区公约
 */
fun getCommunity() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=13"

/**
 * 储值卡授权弹框
 */
fun getValueCard() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=14"

/**
 * 储值卡授权协议
 */
fun getValueCardPro() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=15"

/**
 * 储值卡使用说明
 */
fun getValueCardInfo() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=16"

/**
 * 西西弗储值卡章程
 */
fun getValueCardRule() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=17"

/**
 * 西西弗儿童个人信息保护政策
 */
fun getChildInfo() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=18"

/**
 * 西西弗APP实名须知
 */
fun getRealName() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=19"

/**
 * 收集个人信息清单
 */
fun getPersonSdk() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=11"

/**
 * 注销须知H5地址
 */
fun getLogoutProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=3"

/**
 * 注销风险H5地址
 */
fun getLogoutRisk() = "${SisypheConfig.H5_URL}/h5/${versionName}/logout/index.html?type=4"

/**
 * 常见问题H5地址
 */
fun getAskQuestion() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=5"

/**
 * 积分协议
 */
fun getIntegralProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=6"

/**
 * 积分规则
 */
fun getIntegralRule() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=7"

/**
 * 文化活动协议
 */
fun getCultureProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=8"

/**
 * 文化活动实名须知
 */
fun getCultureRealNameProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=9"

/**
 * 西西弗APP实名须知
 */
fun getRealNameAuthorizationProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=19"

/**
 * 储值卡使用说明
 */
fun getValueUserReadMe() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=16"

/**
 * 注销提交审核须知
 */
fun getApplyLogoutProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/logout/apply.html"

/**
 * 阅历 H5 地址
 */
fun getCalendarProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/calendar.html"

/**
 * 榜单列表分享
 */
@Deprecated("改地址已废弃")
fun getExampleListProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/rankList.html"

/**
 * 月度榜单列表分享
 */
fun getMonthBrandListProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/rankList.html"

/**
 * 商城榜单列表分享
 */
fun getBrandDetail(rankType: String, code: String): String {
    val url = if (code.isNotEmpty()) {
        "${SisypheConfig.H5_URL}/h5/${versionName}/rank/detail.html?pageType=$rankType&code=$code"
    } else {
        "${SisypheConfig.H5_URL}/h5/${versionName}/rank/detail.html?pageType=$rankType"
    }
    return url
}

/**
 * 少儿馆榜单列表分享
 */
fun getChildrenHallBrandListProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/child-park/rank.html"

/**
 * 积分抽奖分享
 */
fun getIntegralDrawLuckyProtocol(activityId: String) = "${SisypheConfig.H5_URL}/h5/points.html?activityId=$activityId"

/**
 * 优惠券规则说明
 */
fun getCouponRuleProtocol() = "${SisypheConfig.H5_URL}/h5/${versionName}/agreement.html?type=21"

/**
 * 城市文化活动列表分享
 *
 * @param cityName 城市名称（不带后面的“市”字）
 */
fun getCityCultureListProtocol(cityName: String) =
    "${SisypheConfig.H5_URL}/h5/cultural_activity/city.html?cityName=${cityName.replace("市", "")}"

/**
 * 阅历分享
 *
 * @param shareDate 分享日期，格式：2022-01-01
 */
fun getCalendarProtocol(shareDate: String) = "${SisypheConfig.H5_URL}/h5/calendar/share/v2.html?calendarDate=${shareDate}"

/**
 * 营销工具
 */
fun getMarketingTool(token: String, id: String) = "${SisypheConfig.H5_URL}/h5/custom.html?id=${id}&token=${token}"

/**
 * 营销工具分享
 */
fun getMarketingToolShare(id: String) = "${SisypheConfig.H5_URL}/h5/custom.html?id=${id}"

/**
 * 新品（书）速递分享
 */
fun getNewBookProtocol() = "${SisypheConfig.H5_URL}/h5/new-goods/book.html"

/**
 * 小王子
 */
fun getPrinceWeb(token: String, from: String?) =
    if (from?.isNotEmpty() == true) "${getPrinceHeader()}?token=${token}&from=${from}"
    else "${getPrinceHeader()}?token=${token}"

fun getPrinceHeader() = "${SisypheConfig.H5_URL}/h5/activity/2022/xiaowangzi.html"

/**
 * 秒杀
 */
fun getSecKillHeader() = "${SisypheConfig.H5_URL}/h5/seckill.html"

/**
 * 重磅订阅
 */
fun getBlockbusterSubscriptions() = "${SisypheConfig.H5_URL}/h5/sale-calendar/mine.html"

/**
 * 首页-新书二级分类
 */
fun getNewBookSecondCategory(classifyId: String) = "${SisypheConfig.H5_URL}/h5/app-home/category-new-book.html?classifyId=${classifyId}"

/**
 * 阅历分享二维码地址
 */
fun getCalendarShareQrUrl(calendarDate: String, idZodiac: Boolean = false) = "${SisypheConfig.H5_URL}/h5/calendar/share/v2.html?calendarDate=${calendarDate}${if (idZodiac) "&type=dragon" else ""}"

fun webToLink(jsonObject: JSONObject) {
    when (jsonObject.optString("type")) {
        "1" -> {
            /* 用户协议 */
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP用户协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                .navigation()
        }

        "2" -> {
            /*隐私政策 */
            ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP隐私政策")
                .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                .navigation()
        }

        "3" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.logoutProtocol)
                .withString(CommonConstant.BundleKey.HYBRID_URL, getLogoutProtocol())
                .navigation()
        }

        "4" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.logoutProtocol)
                .withString(CommonConstant.BundleKey.HYBRID_URL, getLogoutRisk())
                .navigation()
        }

        "5" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "常见问题")
                .withString(CommonConstant.BundleKey.TURN_URL, getAskQuestion())
                .navigation()
        }

        "6" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗积分服务协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getIntegralProtocol())
                .navigation()
        }

        "7" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗用户积分规则")
                .withString(CommonConstant.BundleKey.TURN_URL, getIntegralRule())
                .navigation()
        }

        "8" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗文化活动用户协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getCultureProtocol())
                .navigation()
        }

        "9" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "文化活动实名须知")
                .withString(CommonConstant.BundleKey.TURN_URL, getCultureRealNameProtocol())
                .navigation()
        }

        "10" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "隐私政策与用户协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getProtocolDialog())
                .navigation()
        }

        "11" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP收集个人信息清单")
                .withString(CommonConstant.BundleKey.TURN_URL, getPersonSdk())
                .navigation()
        }

        "12" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "第三方信息共享清单")
                .withString(CommonConstant.BundleKey.TURN_URL, getThirdSdk())
                .navigation()
        }

        "13" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "社区公约")
                .withString(CommonConstant.BundleKey.TURN_URL, getCommunity())
                .navigation()
        }

        "14" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "储值卡授权弹框")
                .withString(CommonConstant.BundleKey.TURN_URL, getValueCard())
                .navigation()
        }

        "15" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "储值卡授权协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getValueCardPro())
                .navigation()
        }

        "16" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "储值卡使用说明")
                .withString(CommonConstant.BundleKey.TURN_URL, getValueCardInfo())
                .navigation()
        }

        "17" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗储值卡章程")
                .withString(CommonConstant.BundleKey.TURN_URL, getValueCardRule())
                .navigation()
        }

        "18" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗儿童个人信息保护政策")
                .withString(CommonConstant.BundleKey.TURN_URL, getChildInfo())
                .navigation()
        }

        "19" -> {
            ARouter.getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP实名须知")
                .withString(CommonConstant.BundleKey.TURN_URL, getRealName())
                .navigation()
        }

        else -> {
        }
    }
}