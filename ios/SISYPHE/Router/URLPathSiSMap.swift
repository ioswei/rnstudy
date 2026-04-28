//
//  URLPathSiSMap.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
// - 路由路径Map

import Foundation

/// 公共路由
class URLPathMap {
    
    /// 回退上页
    static let routePop = "routePop"
    
    /// 弹出用户隐私协议
    static let routeShowUserProtocolAlert = "routeShowUserProtocolAlert"
    
    /// 动漫馆/少儿/文创馆 - 搜索
    static let routeStadiumSearchVC = "routeStadiumSearchVC"
    
    /// 实名认证
    static let routeRealNameVC = "v1/user/realNam"
    
    /// 跳转公共webVC
    static let routeWebsiteVC = "v1/app/website"
    
}

// MARK - 首页
extension URLPathMap {
    
    /// 首页路由 - 事件 地址
    
    /// 首页路由 - VC跳转  地址
    
    /// 阅历
    static let routeCherishCalendarVC = "routeCherishCalendarVC"
    
    /// 首页 - 新书
    static let routeNewBookVC = "routeNewBookVC"
    
    /// 首页 - 榜单
    static let routeSiSYPHEList = "routeSiSYPHEList"
    
    /// 商城-类目列表页
    static let routeSecondLevelGoodsListVC = "routeSecondLevelGoodsListVC"
    
    /// 商城-新品速递
    static let routeSSNewGoodsRootVC = "routeSSNewGoodsRootVC"
    
    /// 首页 新版西西弗阅历 - 领取记录
    static let routeNewCherishCalendarClaimRecordVC = "routeNewCherishCalendarClaimRecordVC"
    
    /// 商城-分类详情
    static let routeMallCategroyListVC = "routeMallCategroyListVC"
    
    /// 首页-重磅聚合
    static let routeHeavyweightAggVC = "routeHeavyweightAggVC"
    
    /// 首页-重磅聚合-日历弹窗
    static let routeHeavyWeightAggCalendarAlert = "routeHeavyWeightAggCalendarAlert"
}

// MARK - S
extension URLPathMap {
    
    /// S - VC跳转  地址
    
    /// 购物车
    static let routeOrderShoppingCart = "routeOrderShoppingCart"

    /// 赠送记录
    static let routeCouponGiftRecordVC = "routeCouponGiftRecordVC"
}

// MARK - 文化活动
extension URLPathMap {
    
    /// 文化活动- 活动回顾 图片列表
    static let routeCulReviewPhotosVC = "routeCulReviewPhotosVC"
    
}

// MARK - 用户相关
extension URLPathMap {
    
    /// 输入验证码
    static let routeSignInCodeVC = "routeSignInCodeVC"
    
    /// 重置密码 - 手机号验证
    static let routeForgetPhoneVC = "routeForgetPhoneVC"
    
    /// 重置密码
    static let routeForgetPasswordVC = "routeForgetPasswordVC"
    
    /// 绑定手机号
    static let routeBindMobileVC = "routeBindMobileVC"
    
}

/// 路由路径枚举
enum SiSYPHEURLPathMap: String, CaseIterable, CustomStringConvertible, Identifiable {
    
    var id: SiSYPHEURLPathMap { self }
    
    // 公共路由
    case routePop = "routePop"  // 回退上页
    case routeShowUserProtocolAlert = "routeShowUserProtocolAlert"  // 弹出用户隐私协议
    /// 应用内打分
    case routeAppStoreStar = "v1/star/appStoreStar"
    /// 动漫馆/少儿/文创馆 - 搜索
    case routeStadiumSearchVC = "routeStadiumSearchVC"
    ///分享
    case routeShare = "v1/share"
    ///通用搜索
    case routeSearchSearchNew = "v1/search/searchNew"
    
    // 首页
    /// 打开扫一扫
    case routeScanScanBook = "v1/scan/scanBook"
    /// 扫一扫 无法识别的三方链接 显示结果页
    case routeScanScanNonSpecifiedType = "v1/scan/scanNonSpecifiedType"
    /// 扫一扫 补充书本信息
    case routeScanScanAddBookInfo = "v1/scan/scanAddBookInfo"
    /// 扫一扫 添加补充信息成功提示页
    case routeScanScanAddBookInfoSuccess = "v1/scan/scanAddBookInfoSuccess"
    case routeCherishCalendarVC = "routeCherishCalendarVC"  // 阅历
    case routeAllBookCatergoryVC = "routeAllBookCatergoryVC"  // 首页-书本分类
    case routeNewBookVC = "routeNewBookVC"  // 首页 - 新书
    case routeSiSYPHEList = "routeSiSYPHEList"  // 首页 - 榜单
    /// 首页- 主题选书
    case routeMarketThemeBookSearchAnim = "v1/market/themeBookSearchAnim"
    ///主题找书主题列表
    case routeMarketThemeSearchBookThemeList = "v1/market/ThemeSearchBookThemeList"
    case routeDayBookVC = "routeDayBookVC"  // 首页 - 每日荐书
    case routeSecondLevelGoodsListVC = "v1/market/productCategoryList"  // 商城-类目列表页
    case routeSSNewGoodsRootVC = "routeSSNewGoodsRootVC"  // 商城-新品速递
    case routeNewCherishCalendarClaimRecordVC = "routeNewCherishCalendarClaimRecordVC"  // 首页 新版西西弗阅历 - 领取记录
    case routeMallCategroyListVC = "routeMallCategroyListVC"  // 商城-分类详情
    case routeHeavyweightAggVC = "routeHeavyweightAggVC"  // 首页-重磅聚合
    case routeHeavyWeightAggCalendarAlert = "routeHeavyWeightAggCalendarAlert"  // 首页-重磅聚合-日历弹窗
    ///阅历龙字点亮成就
    case routeReadCalendarDragonWordAchievement = "routeReadCalendarDragonWordAchievement"
    ///蛇年阅历点亮
    case routeReadRalendarAchievement = "v1/read/calendarAchievement"
    /// 龙字点亮记录
    case routeCalendarDragonRecord = "v1/read/CalendarDragonWordAchievementHistory"
    
    // 发现
    /// 文化活动列表
    case routeFindAllCultural = "v1/culture/cultureList"
    ///文章分类
    case routeReadArticleCategory = "v1/read/articleCategory"
    ///文章(书单)发布器
    case routeReadArticlePublisher = "v1/read/articlePublisher"
    
    // 设置
    /// 去给好评
    case routeStoreRating = "v1/app/rating"
    /// 个人信息
    case routeQPersonVC = "v1/user/userInfo"
    /// 收货地址
    case routeQAddressListVC = "v1/user/addressManager"
    /// 账号安全
    case routeQSafeVC = "v1/user/accountSecurity"
    case routePrivacySettingVC = "routePrivacySettingVC"  // 隐私设置 - 已登录
    case routePrivacySettingUnLoginVC = "routePrivacySettingUnLoginVC"  // 隐私设置 - 未登录
    /// 通用设置
    case routeGeneralSettingVC = "v1/user/settingGeneral"
    /// 通用设置 - 视频自动播放设置
    case routeGeneralVideoSettingVC = "v1/user/settingGeneralVideoNetwork"
    /// 帮助与反馈
    case routeQHelpFeadBackVC = "v1/standard/setting/helperRouteCompose"
    /// 关于我们
    case routeQAboutVC = "v1/user/aboutUs"
    /// 消息通知
    case routeMessageCenterVC = "v1/app/messageNotify"
    
    // S
    /// 我的书摘书评
    case routeReadMyBookDigestReview = "v1/read/myBookDigestReview"
    /// 点赞评论我
    case routeLikeAndCommentMineVC = "v1/user/thumbUpComments"
    /// 联系客服
    case routeContactCustomerService = "v1/framework/customerService"
    /// 我的收藏
    case routeUserMyFavoritesList = "v1/user/myFavoritesList"
    /// 我的文化活动
    case routeMyActitiveVC = "v1/culture/myCultureList"
    /// 我的勋章
    case routeUserUserMedal = "v1/user/userMedal"
    /// 会员码
    case routeUserUserCode = "v1/user/userCode"
    /// 我的订单列表
    case routeMyOrderListVC = "v1/order/orderList"
    /// 售后订单列表
    case routeAfterSaleOrderList = "v1/order/afterSaleOrderList"
    /// 浏览历史
    case routeScanHistoryVC = "v1/market/myFootprint"
    /// 我的卡包
    case routeMyCardPackageVC = "v1/user/cardpackages"
    /// 我的积分
    case routeMyIntergralVC = "v1/user/vipIntegral"
    /// 我的积分明细记录
    case routeMyIntergralDetailVC = "v1/user/vipIntegralList"
    /// 积分兑换记录
    case routeIntegralRecordConversion = "user/vipIntegralRecordConversion"
    /// 批量采购
    case routeBulkPurchaseUrl = "v1/web/bulkPurchase"
    ///优惠券列表
    case routeUserCouponList = "v1/user/couponList"
    ///兑换优惠券
    case routeUserExchangeCoupon = "v1/user/exchangeCoupon"
    /// 赠送优惠券
    case routeUserCouponGive = "v1/user/couponGive"
    case routeCouponGiftRecordVC = "routeCouponGiftRecordVC"  // 赠送记录
    /// 门店找书
    case routeStoreFindBook = "v1/mirror/findBook"
    
    // 文化活动
    case routeCulReviewPhotosVC = "routeCulReviewPhotosVC"  // 文化活动- 活动回顾 图片列表
    
    // 用户相关
    case routeSignInCodeVC = "routeSignInCodeVC"  // 输入验证码
    case routeForgetPhoneVC = "routeForgetPhoneVC"  // 重置密码 - 手机号验证
    case routeForgetPasswordVC = "routeForgetPasswordVC"  // 重置密码
    case routeBindMobileVC = "routeBindMobileVC"  // 绑定手机号
    
    
    
    // Add new cases here
    ///购物车
    case routeOrderShoppingCart = "v1/order/shoppingCart"
    ///普通店全部分类页面
    case routeMirrorStoreCategory = "v1/mirror/storeCategory"
    
    ///首页
    case routeAppMain = "v1/app/main"
    
    ///跳转文章详情
    case routeReadDetail = "v1/read/detail"
    ///跳转文章列表
    case routeReadBookSelectionList = "v1/read/bookSelectionList"
    ///视频详情
    case routeReadVideoDetail = "v1/read/videoDetail"
    ///新品速递
    case routeReadNewBook = "v1/read/newBook"
    
    /// 重磅详情
    case routeHeavyDetails = "v1/market/heavyDetails"
    /// 找相似
    case routeSimilarity = "v1/app/similarity"
    
    /// 动漫馆活动
    case routeAnimeDoings = "v1/market/animeDoings"
    /// 动漫馆
    case routeAnimeDetail = "v1/market/animeDetail"
    
    /// 少儿馆
    case routeChildrenHall = "v1/market/childrenHall"
    
    // 文创首页
    case routeCulturalMuseum = "v1/market/CulturalMuseum"
    // 文创重点推荐列表
    case routeCulturalMuseumImportant = "v1/market/culturalMuseumImportant"
    // 文创榜单
    case routeCulturalMuseumBrandDetail = "v1/market/culturalMuseumBrandDetail"
    /// 榜单详情
    case routeMarketAnnualBrandDetail = "v1/market/annualBrandDetail"
    /// 通用活动页面
    case routeMarketActivityWeb = "v1/market/activityWeb"
    
    // UGC广场发布器-阅读瞬间
    case routePublishDynamicRead = "v1/read/squarePublishDynamicRead"
    
    // 营业执照|公司证照
    case routeUserLicensed = "v1/user/license"
    
    // 注销账号须知页面
    case routeLogoutProtocol = "v1/user/logoutProtocol"
    // 注销账号（入参清单）
    case routeLogoutAccount = "v1/user/logoutAccount2Assets"
    // 注销挽留页
    case routeLogoutAccount2Retain = "v1/user/logoutAccount2Retain"
    // 注销原因页
    case routeLogoutAccount2Reason = "v1/user/logoutAccount2Reason"
    // 注销成功页
    case routeLogoutAccount2Successfully = "v1/user/logoutAccount2Successfully"
    
    // 线下订单电子小票预览
    case routeOfflineDetailTicketPreview = "v1/order/offlineDetailTicketPreview"
    
    // 出版社商品搜索
    case routeSearchPressProduct = "v1/search/pressProduct"
    // 本书其他版本
    case routeOtherVersionBookList = "v1/market/OtherVersionBookList"
    // 书摘列表
    case routeBookExtractList = "v1/read/bookExtractList"
    // 书摘、书摘、动态书单、阅读瞬间详情
    case routeReadBookExtract = "v1/read/bookExtract"
    
    // 月度榜单
    case routeMonthBrandList = "v1/read/MonthBrandList"

    // 少儿馆搜索
    case routeSearchChildren = "v1/market/SearchChildren"
    
    /// 少儿（馆）分类
    case childrenCategory = "v1/market/childrenCategory"
    
    /// 少儿（馆）分类商品列表
    case childrenCategoryProductList = "v1/market/childrenCategoryProductList"
    
    /// 少儿馆榜单列表
    case childrenHallBrandList = "v1/market/childrenHallBrandList"
    
    // 个人信息查询
    case routePersonalInfo = "v1/user/personalInfoCheck"
    
    // 个人信息下载
    case routePersonalDownload = "v1/user/personalMaterialDownload"
    
    // 个人资料
    case routePersonalMaterial = "v1/user/personalMaterial"
    
    // 当前设备信息
    case routeDeviceInfo = "v1/user/deviceInfo"
    
    
    // React Native
    case reactNativeContainer = "v1/app/reactNative"

    /// 积分商品详情
    case integralProductDetails = "v1/user/vipIntegralCouponDetail"
    
    /// 积分订单详情
    case integralOrderDetail = "v1/user/integralOrderDetail"
    
    /// 文化活动详情
    case culturalActivityDetail = "v1/culture/cultureDetail"

    /// 发票列表页
    case invoiceList = "v1/order/invoiceList"
    
    /// 发票预览页
    case invoicePreview = "v1/order/invoicePreview"
    
    /// 修改密码
    case routeModifyPasswordVC = "v1/user/modifyPassword"
    
    /// 修改手机号
    case routeModifyMobileVC = "v1/user/modifyPhone"
    
    /// 个人隐私设置
    case routeSettingPrivacy = "v1/user/settingPrivacy"
    
    /// 意见反馈
    case routeFeedback = "v1/user/feedback"
    
    /// 我的点赞
    case routePersonalFabulous = "v1/user/personalFabulous"
    
    ///登录
    case login = "v1/login/login"

    /// 加购车
    case routeShoppingCardAnimActivity = "v1/framework/ShoppingCardAnimActivity"
    
    /// 作者详情
    case routeAuthorDetail = "v1/account/authorDetail"
    
    /// 出版社信息 - 以前版本
    case routePressInfo = "press/pressInfo"
    
    /// 出版社信息
    case routeV2PressInfo = "v1/press/pressInfo"
    
    /// 商品活动详情
    case routeGoodsPreferentialDetailo = "v1/market/goodsPreferentialDetailo"
    
    /// 作者sheet 列表 - 商详
    case routeAuthorListSheet = "v1/market/authorListSheet"
    
    /// 门店首页
    case routeStoreIndex = "v1/app/storeIndex"
    
    /// 新版商详页面 新版商品详情页（包含图书和文创 赠品）
    case routeNewGoodsDetail = "v1/app/commodityMaterial"
    
    /// 全部分类列表(主列表)
    case routeAllCategoryToMain = "v1/market/AllCategoryToMain"
    
    /// 重磅聚合页
    case routeHeavyAggregate = "v1/market/heavyAggregate"
    
    /// 通知
    case routeMessageNotice = "v1/message/notice"
    
    /// 新增地址
    case routeAddressNew = "v1/user/addressNew"
    
    /// 推荐好物、最新上架、限时特惠、角落好书
    case routeProductList = "v1/market/productList"
    
    /// 商品分组
    case routeGroupProductList = "v1/market/groupProductList"
    
    /// 修改个人简介
    case routeModifyPersonalIntroduce = "v1/user/modifyPersonalIntroduce"
    
    /// 更新昵称
    case routeUpdateNickName = "v1/user/updateNickName"
    
    /// 线上订单详情
    case routeOnlineOrderDetail = "v1/order/onlineOrderDetail"
    
    /// 线下订单详情
    case routeOfflineOrderDetail = "v1/order/offlineOrderDetail"
    
    /// 逛店首页
    case routeShopAroud = "v1/app/shopAround"
    
    // MARK: - Description
    
    var description: String {
        switch self {
        case .routePop:
            return "回退上页"
        case .routeShowUserProtocolAlert:
            return "弹出用户隐私协议"
        case .routeStadiumSearchVC:
            return "动漫馆/少儿/文创馆 - 搜索"
        case .routeScanScanBook:
            return "打开扫一扫"
        case .routeScanScanNonSpecifiedType:
            return "扫一扫 无法识别的三方链接 显示结果页"
        case .routeScanScanAddBookInfo:
            return "扫一扫 补充书本信息"
        case .routeScanScanAddBookInfoSuccess:
            return "扫一扫 添加补充信息成功提示页"
        case .routeCherishCalendarVC:
            return "阅历"
        case .routeAllBookCatergoryVC:
            return "首页-书本分类"
        case .routeNewBookVC:
            return "首页 - 新书"
        case .routeSiSYPHEList:
            return "首页 - 榜单"
        case .routeMarketThemeBookSearchAnim:
            return "首页- 主题选书"
        case .routeDayBookVC:
            return "首页 - 每日荐书"
        case .routeSecondLevelGoodsListVC:
            return "商城-类目列表页"
        case .routeSSNewGoodsRootVC:
            return "商城-新品速递"
        case .routeNewCherishCalendarClaimRecordVC:
            return "首页 新版西西弗阅历 - 领取记录"
        case .routeMallCategroyListVC:
            return "商城-分类详情"
        case .routeHeavyweightAggVC:
            return "首页-重磅聚合"
        case .routeHeavyWeightAggCalendarAlert:
            return "首页-重磅聚合-日历弹窗"
        case .routeFindAllCultural:
            return "文化活动"
        case .routeStoreRating:
            return "去给好评"
        case .routeQPersonVC:
            return "个人信息"
        case .routeQAddressListVC:
            return "收货地址"
        case .routeQSafeVC:
            return "账号安全"
        case .routePrivacySettingVC:
            return "隐私设置 - 已登录"
        case .routePrivacySettingUnLoginVC:
            return "隐私设置 - 未登录"
        case .routeGeneralSettingVC:
            return "通用设置"
        case .routeGeneralVideoSettingVC:
            return "通用设置 - 视频自动播放设置"
        case .routeQHelpFeadBackVC:
            return "帮助与反馈"
        case .routeQAboutVC:
            return "关于我们"
        case .routeMessageCenterVC:
            return "消息通知"
        case .routeReadMyBookDigestReview:
            return "我的书摘书评"
        case .routeLikeAndCommentMineVC:
            return "点赞评论我"
        case .routeContactCustomerService:
            return "联系客服"
        case .routeUserMyFavoritesList:
            return "我的收藏"
        case .routeMyActitiveVC:
            return "我的活动"
        case .routeUserUserMedal:
            return "我的勋章"
        case .routeUserUserCode:
            return "会员码"
        case .routeMyOrderListVC:
            return "我的订单"
        case .routeOrderShoppingCart:
            return "购物车"
        case .routeScanHistoryVC:
            return "浏览历史"
        case .routeMyCardPackageVC:
            return "我的卡包"
        case .routeMyIntergralVC:
            return "我的积分"
        case .routeMyIntergralDetailVC:
            return "我的积分明细记录"
        case .routeBulkPurchaseUrl:
            return "批量采购"
        case .routeCouponGiftRecordVC:
            return "赠送记录"
        case .routeCulReviewPhotosVC:
            return "文化活动- 活动回顾 图片列表"
        case .routeSignInCodeVC:
            return "输入验证码"
        case .routeForgetPhoneVC:
            return "重置密码 - 手机号验证"
        case .routeForgetPasswordVC:
            return "重置密码"
        case .routeBindMobileVC:
            return "绑定手机号"
        case .routeReadDetail:
            return "跳转文章详情"
        case .routeReadBookSelectionList:
            return "跳转文章列表"
        case .routeMirrorStoreCategory:
            return "普通店全部分类页面"
        case .routeHeavyDetails:
            return "重磅详情"
        case .routeAppMain:
            return "首页"
        case .routeReadVideoDetail:
            return "视频详情"
        case .routeReadNewBook:
            return "新品速递"
        case .routeSimilarity:
            return "找相似"
        case .routeAnimeDoings:
            return "动漫馆全部活动页"
        case .routeAnimeDetail:
            return "动漫馆"
        case .routeChildrenHall:
            return "少儿馆"
        case .routeCulturalMuseum:
            return "文创馆"
        case .routeCulturalMuseumImportant:
            return "文创重点推荐列表"
        case .routeCulturalMuseumBrandDetail:
            return "文创馆榜单"
        case .routePublishDynamicRead:
            return "UGC广场发布器-阅读瞬间"
        case .routeUserLicensed:
            return "营业执照|公司证照"
        case .routeLogoutProtocol:
            return "注销账号须知页面"
        case .routeLogoutAccount:
            return "注销账号"
        case .routeLogoutAccount2Retain:
            return "注销挽留页"
        case .routeLogoutAccount2Reason:
            return "注销原因页"
        case .routeLogoutAccount2Successfully:
            return "注销成功页"
        case .routeMarketAnnualBrandDetail:
            return "年度榜单详情"
        case .routeOfflineDetailTicketPreview:
            return "线下订单电子小票预览"
        case .routeMarketActivityWeb:
            return "通用活动页面"
        case .routeShare:
            return "分享"
        case .routeReadArticleCategory:
            return "文章分类"
        case .routeSearchSearchNew:
            return "通用搜索"
        case .routeReadArticlePublisher:
            return "文章(书单)发布器"
        case .routeSearchPressProduct:
            return "出版社商品搜索"
        case .routeReadCalendarDragonWordAchievement:
            return "阅历龙字点亮成就"
        case .routeOtherVersionBookList:
            return "本书其他版本"
        case .routeBookExtractList:
            return "书摘列表"
        case .routeReadBookExtract:
            return "书摘、书摘、动态书单、阅读瞬间详情"
        case .routeMonthBrandList:
            return "月度榜单"
        case .routeSearchChildren:
            return "少儿馆搜索"
        case .routePersonalInfo:
            return "个人信息查询"
        case .routePersonalDownload:
            return "个人信息下载"
        case .routePersonalMaterial:
            return "个人资料"
        case .routeDeviceInfo:
            return "当前设备信息"
        case .reactNativeContainer:
            return "React Native 容器"
        case .integralProductDetails:
            return "积分商品详情"
        case .integralOrderDetail:
            return "积分订单详情"
        case .culturalActivityDetail:
            return "文化活动详情"
        case .childrenCategory:
            return "少儿（馆）分类"
        case .childrenCategoryProductList:
            return "少儿（馆）分类商品列表"
        case .childrenHallBrandList:
            return "少儿馆榜单列表"
        case .routeMarketThemeSearchBookThemeList:
            return "主题找书主题列表"
        case .routeUserCouponList:
            return "优惠券列表"
        case .routeUserExchangeCoupon:
            return "兑换优惠券"
        case .routeUserCouponGive:
            return "赠送优惠券"
        case .invoiceList:
            return "发票列表"
        case .invoicePreview:
            return "发票预览页"
        case .routeModifyPasswordVC:
            return "修改密码"
        case .routeModifyMobileVC:
            return "修改手机号"
        case .routeSettingPrivacy:
            return "个人隐私设置"
        case .routeFeedback:
            return "意见反馈"
        case .routePersonalFabulous:
            return "我的点赞"
        case .login:
            return "登录"
        case .routeStoreFindBook:
            return "门店找书"
        case .routeAfterSaleOrderList:
            return "售后申请"
        case .routeShoppingCardAnimActivity:
            return "加购抛物线动画"
        case .routeAuthorDetail:
            return "作者详情"
        case .routePressInfo:
            return "出版信息 出版社信息"
        case .routeV2PressInfo:
            return "出版信息 出版社信息V2"
        case .routeGoodsPreferentialDetailo:
            return "商品活动详情"
        case .routeAuthorListSheet:
            return "作者列表sheet - 商品详情"
        case .routeAppStoreStar:
            return "应用内打分"
        case .routeStoreIndex:
            return "门店首页"
        case .routeIntegralRecordConversion:
            return "积分兑换记录"
        case .routeReadRalendarAchievement:
            return "蛇年点亮活动"
        case .routeCalendarDragonRecord:
            return "龙字点亮记录"
        case .routeNewGoodsDetail:
            return "新版商品详情页（包含图书和文创）"
        case .routeAllCategoryToMain:
            return "全部分类列表(主列表)"
        case .routeHeavyAggregate:
            return "重磅聚合页"
        case .routeMessageNotice:
            return "通知"
        case .routeAddressNew:
            return "新增地址"
        case .routeProductList:
            return "推荐好物、最新上架、限时特惠、角落好书"
        case .routeGroupProductList:
            return "商品分组"
        case .routeModifyPersonalIntroduce:
            return "修改个人简介"
        case .routeUpdateNickName:
            return "更新昵称"
        case .routeOnlineOrderDetail:
            return "线上订单详情"
        case .routeOfflineOrderDetail:
            return "线下订单详情"
        case .routeShopAroud:
            return "逛店首页"
        }
    }
}
