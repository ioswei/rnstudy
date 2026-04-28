//
//  SIJSBridgeTools.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/8/2.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSJSBridge
import UIKit

class SIJSBridgeTools: NSObject {
    static func prepareJSBridge() {
        let configuration = SiSJSBridgeConfiguration.shared()
//        configuration.registerFunction("toTntegral", withInvocationClass: SIJSBridgeInvocation.self)
//        configuration.registerFunction("toLink", withInvocationClass: SIJSBridgeInvocation.self)
        /// 兼容以前业务，业务降级
        configuration.registerFunction("getNetworkingTrafficConfig", withInvocationClass: SIActivitiesJSBridgeInvocation.self)
        /// 跳转
        configuration.registerFunction("navigateTo", withInvocationClass: SIJSBridgePageInvocation.self)
        /// 分享
        configuration.registerFunction("share", withInvocationClass: SIJSBridgeShareInvocation.self)

        // MARK: 基础

        /// 打开地图选择面板
        configuration.registerFunction("openMapsActionSheet", withInvocationClass: SIJSBridgeMapNavInvocation.self)
        /// 开启关闭禁止截屏
        configuration.registerFunction("userCaptureScreen", withInvocationClass: SIJSBridgeOnOffSnapInvocation.self)
        /// 获取页面来源
        configuration.registerFunction("getFromPage", withInvocationClass: SIJSBridgeFromPageInvocation.self)
        /// 显示状态栏 导航栏 - 控制web约束
        configuration.registerFunction("showNavigation", withInvocationClass: SIJSBridgeCustomNavInvocation.self)
        /// 获取版本号 //获取UUID
        configuration.registerFunction("getSystemInfo", withInvocationClass: SIJSBridgeSystemInfoInvocation.self)
        /// 视频设置状态
        configuration.registerFunction("getAppConfig", withInvocationClass: SIJSBridgeAppConfigInvocation.self)
        /// 获取当前定位
        configuration.registerFunction("getCurrentPosition", withInvocationClass: SIJSBridgeGetlocationInvocation.self)
        /// 禁用/开启手势返回
        configuration.registerFunction("navigationBack", withInvocationClass: SIJSBridgeNavigationBackInvocation.self)
        /// 获取签名
        configuration.registerFunction("apiParamsSalt", withInvocationClass: SIJSBridgeAppSignInvocation.self)
        /// 系统日历事件
        configuration.registerFunction("addPhoneCalendar", withInvocationClass: SIJSBridgeAddPhoneCalendarInvocation.self)
        /// 弹一个吐司
        configuration.registerFunction("showToast", withInvocationClass: SIJSBridgeToastInvocation.self)
        /// 传递容器高度
        configuration.registerFunction("setPageHeight", withInvocationClass: SIJSBridgePageHeightInvocation.self)
        /// 振动
        configuration.registerFunction("vibrateShort", withInvocationClass: SIJSBridgeShakeInvocation.self)
        /// 立即购买
        configuration.registerFunction("buyNow", withInvocationClass: SIJSBridgeBuyNowInvocation.self)
        /// 加入购物车
        configuration.registerFunction("addCart", withInvocationClass: SIJSBridgeAddCartInvocation.self)
        /// H5商品详情调取商品活动列表
        configuration.registerFunction("goodsActivities", withInvocationClass: SIJSBridgeGoodsActivitiesInvocation.self)
        /// 上传图片
        configuration.registerFunction("uploadPicture", withInvocationClass: SIJSBridgeUploadPictureInvocation.self)
        /// 弹出用户协议弹窗
        configuration.registerFunction("showPrivacyAgreementModal", withInvocationClass: SIJSBridgeShowPrivacyAgreementInvocation.self)
        /// 聚合页点击想要
        configuration.registerFunction("onSaleCalendarWanted", withInvocationClass: SIJSBridgeOnSaleCalendarWantedInvocation.self)
        /// 获取用户个人信息
        configuration.registerFunction("getUserBaseInfo", withInvocationClass: SIJSBridgeGetUserBaseInfoInvocation.self)
        /// 选择门店
        configuration.registerFunction("openSelectStoreModal", withInvocationClass: SIJSBridgeOpenSelectStoreModalInvocation.self)
        /// 选择城市
        configuration.registerFunction("openSelectCityModal", withInvocationClass: SIJSBridgeOpenSelectCityModalInvocation.self)
        /// 预加载图片
        configuration.registerFunction("preLoadImages", withInvocationClass: SIJSBridgePreLoadImagesInvocation.self)
        /// 一键加购
        configuration.registerFunction("addCartList", withInvocationClass: SIJSBridgeAddCartListInvocation.self)
        /// 打开系统设置
        configuration.registerFunction("openSystemSettings", withInvocationClass: SIJSBridgeOpenSystemSettingsInvocation.self)
        /// 返回上页
        configuration.registerFunction("toFinish", withInvocationClass: SIJSBridgeFinishInvocation.self)
        /// 调起支付
        configuration.registerFunction("openPay", withInvocationClass: SIJSBridgeOpenPayInvocation.self)
        /// 调起小程序
        configuration.registerFunction("navigateToMiniProgram", withInvocationClass: SIJSBridgeNavigateToMiniProgramInvocation.self)

        /// Safari打开URL
        configuration.registerFunction("openURL", withInvocationClass: SIJSBridgeOpenURLInvocation.self)
        /// 下载文件
        configuration.registerFunction("downloadFile", withInvocationClass: SIJSBridgeDownloadFileInvocation.self)
        /// 可用性
        configuration.registerFunction("canIUse", withInvocationClass: SIJSBridgeCanIUseInvocation.self)
        /// 重定向
        configuration.registerFunction("redirectTo", withInvocationClass: SIJSBridgeRedirectToInvocation.self)

        /// 选择区域
        configuration.registerFunction("showRegionPicker", withInvocationClass: SIJSBridgeShowRegionPickerInvocation.self)
        /// 评论组件
        configuration.registerFunction("showCommentEditor", withInvocationClass: SIJSBridgeCommentInvocation.self)
        /// 日期选择组件
        configuration.registerFunction("showDatePicker", withInvocationClass: SIJSBridgeShowDatePickerInvocation.self)

        /// Set Storage
        configuration.registerFunction("setStorage", withInvocationClass: SIJSBridgeSetStorageInvocation.self)
        /// Get Storage
        configuration.registerFunction("getStorage", withInvocationClass: SIJSBridgeGetStorageInvocation.self)
    }
}
