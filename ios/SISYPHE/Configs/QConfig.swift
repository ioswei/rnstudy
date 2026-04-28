//
//  QConfig.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/10/29.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import SiSYPHEOCExtensions
import StoreKit
import UIKit

enum QUnion {
    case appId, appKey, appSecret
    var weixin: String {
        switch self {
        #if DEBUG
            case .appId:
                return "wxe40ca4c5e31d20d8"
            case .appSecret:
                return "edd2e8a4a2537bd4d18139aafe9095c2"
            default:
                return ""
        #else
            case .appId:
                return "wxe40ca4c5e31d20d8"
            case .appSecret:
                return "edd2e8a4a2537bd4d18139aafe9095c2"
            default:
                return ""
        #endif
        }
    }
    var getui: String { // 个推
        switch self {
        #if DEBUG
            case .appId:
                return "nHfo7rWjPY7UHVt1KdWdy3"
            case .appKey:
                return "ySYxKjRGbz6GTMvSfPkBj3"
            case .appSecret:
                return "aQrdsoK1jZ51EmIotHw3V7"
        #else
            case .appId:
                return "tzkWw7tCgwAbKnFz2KSxQ4"
            case .appKey:
                return "wCSdiIThcr9qzNujBj7EV5"
            case .appSecret:
                return "fppOkC4hJc8IZojiE7cOC9"
        #endif
        }
    }

    var weibo: String { // 微博
        switch self {
        case .appId: //
            return "1714719419"
        case .appSecret:
            return "269515133f48473c4162a5a5a146e21b"
        default:
            return ""
        }
    }

    var youmeng: String { // 友盟
        switch self {
        #if DEBUG
            case .appKey: //
                return "5f58a32ab4739632429bf2f5"
            default:
                return ""
        #else
            case .appKey: //
                return "5f58aac7b4739632429c15a1"
            default:
                return ""
        #endif
        }
    }

    var appstore: String { // 苹果商店
        return "1493146022"
    }

    /// Bugly
    var bugly: String {
        switch self {
        #if DEBUG
            case .appId:
                return "9706ef8755"
            case .appKey:
                return "4023e33b-0cd9-4e6f-a66b-7f73c67f5d24"
            default:
                return ""
        #else
            case .appId:
                return "3eea97b5cf"
            case .appKey:
                return "1cb05217-bcad-422a-8275-4c745566a4df"
            default:
                return ""
        #endif
        }
    }
}

/// 数据存储标识
enum QKeys: String {
    /// 配置本机地址
    case configurationLocalAdresss
    /// 首次安装
    case first
    /// 记录首次进入的次数
    case indexNumber
    /// 记录更新版本号(对应版本只弹一次)
    case updateVersion
    /// 用户信息
    case user
    /// 积分说明
    case points
    /// 省市区信息
    case area
    /// down url
    case downurl
    /// 个推cid
    case clientid
    /// 首页缓存数据
    case homeSectionArray = "homeSectionArray"
    /// 控制显示三方登陆
    case thirdShow
    /// 猜你喜欢搜索页码
    case hotRecommendedPageNum = "hotSearchPageNum"
    /// 猜你喜欢搜索SpuCode
    case hotRecommendedSpuCode
    case visitRegistPersonal
    case giftRegistpop
    /// 商场类别分类
    case category
    /// 商品详情颜色
    case productDetailImageColorType
    /// 新版商品详情颜色
    case newProductDetailImageColorType
    /// 主题颜色
    case themeImageColorType
    /// 图书通用颜色缓存
    case bookBackColorType
    /// 商场类别分类(榜单场景)
    case rankListcategory
    /// 获取书单全部分类过滤后
    case articleCategoryFilterKey
    /// 获取书单全部分类
    case articleCategoryKey
    /// winwill热门tag
    case winwillTagListKey
    /// winwill热门tag lastCode
    case winwillTagListLaseCodeKey
    /// 专栏all分类
    case articleColumnCategoryDataKey
    /// 千问千问所有内容
    case winWillListQuestionDataKey
    /// 当前千问千问内容
    case winWillCurrentQuestionDataKey
    /// 门店找书用户选择的门店
    case storeFindValue
    /// 逛店-问闻书店 门店找书的引导弹窗
    case willFindAlertValue
    /// 键盘高度
    case ugcKeyboradValue
    /// 扫一扫第一次 跳转地图跳转
    case takeOpenMapAlert
    /// OCR第一次 弹出提示
    case ocrFirstAlert
    /// 书摘OCR第一次 弹出提示
    case bookOcrFirstAlert
    /// 阅历扫码
    case calendarScanFirstAlert
    /// 主题找书详情 第一次进入
    case themeFindBookFirstIn
    /// 记录首次进入主题找书的次数
    case indexThemeNumber
    /// 记录首次退出主题找书的次数
    case indexThemeCloseNumber
    /// 记录逛店位置上次活动ID
    case shopNextActitiveId
    /// 记录当前城市本地活动列表
    case currentCityLocalActivityList
    /// 记录S页的首次登录礼包显示
    case sFirstOpenRedLoginGift
    /// 阅历小精灵引导 每天 只出现一次
    case calendarGuideDayOneShow
    /// 神策缓存
    case saConfig
    /// 导航栏顶部阅历的小红点
    case indexNavCalendarRedPoint
    /// 兑换袋选中状态记录
    case creditsSelectedRecord
    /// 购物车推荐商品
    case cartRecommendGoodsList
    /// 门店缓存
    case storeList
    /// APP 启动广告
    case actionAdv
    /// AI定位提示
    case aiLocationTip
    /// AI键盘是否默认自动弹起
    case aiKeyboardShow
    /// 逛店是否提示Aler
    case shopAroundAler
    /// 逛店不再提示aler
    case shopAroundNoAler
}

/// APP信息/设备信息
struct QInfo {
    static let infoDictionary = Bundle.main.infoDictionary
    /// 应用名称
    static let name = infoDictionary?["CFBundleDisplayName"] as? String
    /// 应用ID
    static let bundleIdentifier = Bundle.main.bundleIdentifier
    /// 应用接口版本（临时紧急发版 改这个字段 列："1.7.4"）
    static let version: String? = infoDictionary?["CFBundleShortVersionString"] as? String
    /// 当前应用版本
    static let currentVersion: String? = infoDictionary?["CFBundleShortVersionString"] as? String
    /// 应用build
    static let build = infoDictionary?["CFBundleVersion"] as? String
    /// 设备系统版本
    static let systemVersion = UIDevice.current.systemVersion
    /// 设备uuid
    static let identifierNumber = UIDevice.vkKeychainIDFV()
    /// 设备系统名称
    static let systemName = UIDevice.current.systemName
    /// 设备名称
    static let model = UIDevice.current.model
    static let localizedModel = UIDevice.current.localizedModel

    /// 客服电话
    static let customerMobile = "023-63256028"
}

/// 评论更多类型 comments
enum CommentsMorePopupType: Int {
    /// 客人态
    case commentsMoreGuest = 0
    /// 主人态
    case commentsMoreMaster = 1
}

enum CommentsMoreType: Int {
    case commentsMoreNotShare = -1 // 当前状态不能分享
    case commentsMoreShare = 0
    case commentsMoreCopy = 1
    case commentsMoreReport = 2
    case commentsMoreDelete = 3
}

enum QNotificationKey: String {
    /// 积分兑换记录 - 确认收货 - 刷新
    case integralExchangeRecordRefresh
    /// 订单刷新
    case orderFresh = "orderfresh"
    /// 线下订单列表刷新
    case orderOfflineRefresh
    /// 购物车刷新
    case cartFresh
    /// 收藏
    case collectionEvent
    /// 视频收藏
    case collectionVideoEvent
    /// 商品收藏
    case collectionGoodsEvent
    /// 文化活动收藏
    case collectionCultural
    /// 注销返回首页
    case accountCancellation
    /// 所有分类加载完成
    case categoriesLoaded
    /// 关注状态变更
    case followStatusChanged
    /// 评论数变更
    case commentCountRefresh
    /// 搜索结果页返回
    case searchResultVCBack = "searchResultVCBackKey"
    /// 活动失效
    case activityExpired
    /// 活动小计刷新
    case addCartActivityPriceTotalRefresh
    /// 售后操作刷新
    case afterOperationRefresh
    /// 线下售后操作刷新
    case afterOfflineOperationRefresh
    /// 文化活动详情刷新
    case activityRefresh
    /// 文化活动报名状态修改通知
    case activityApplyChange
    /// 预售详情刷新
    case productPreSaleDetailRefresh
    /// 预售售罄刷新
    case productPreSaleSoldOutRefresh
    /// 阅读卡新增成功后刷新
    case addCardsSuccessRefresh
    /// 赠送亲情卡成功后刷新
    case giftCardsSuccessRefresh
    /// 储值卡详情操作通知
    case cardDetailOperationFinish
    /// 第一次同意协议
    case agreeProctolNotification
    /// 书评发布通知
    case reviewPublished
    /// 商品详情弹起出版社相关信息
    case bookDeatilJumpPublish
    /// 删除书摘书评
    case deleteDigestComment
    /// 刷新书摘书评
    case refreshBookDetailDigestComment
    /// 刷新地图定位 通知
    case refreshMapLocation
    /// 关闭pop弹窗
    case closePopView
    /// 刷新最近浏览记录 通知
    case refreshRecentBrowseRecord
    /// 单条刷新最近浏览记录 通知
    case refreshSingleSquare

    /// 3D touch 选择扫一扫通知 关闭
    case dissTakeSweep
    /// 补充资料提交成功返回
    case dissTakeSweepErrAlert

    /// 3D touch 选择扫一扫通知 关闭登陆礼包
    case showTakeCloseRed
    case userChooseStore

    /// 门店找书 搜索 切换门店 刷新门店找书中的选中
    case refreshFindBookStore

    /// 订单确认 营销换购选择数量切换
    case sureSwapChangeCount

    /// 支付成功失败状态
    case payStatus
    /// 中奖🔖点击去查看 中奖记录列表
    case IntegralActivityMoreLucky

    /// 主题找书-次级展开 通知所有展开次级更改背景色
    case NewItemGloabRingColorRefrsh
    /// 主题找书-移除二级后次级view
    case NewThemeRemoveThree
    /// 线下订单待支付时间刷新
    case OfflineOrderListRefrsh
    /// 自定义工具（H5）30周年活动 分享好友成功 - 积分任务 分享文创
    case YearsActivesShareGoodsTaskSucessNoti
    /// 阅历活动点击开启宝箱
    case CalendarOpenChestNoti
    /// 阅历活动龙字点击
    case CalendarDragClickPressedNoti
    /// 阅历特殊播放完成
    case CalendarDateLottieComepleteNoti
    /// 阅历正在开宝箱 取消翻页动画
    case CalendarOpenChestCancelPanNoti

    /// 商城首页营销楼层倒计时刷新
    case MallHomePromotionFloorRefrsh

    /// 阅历活动龙字今天点亮
    case CalendarDragLightNoti

    /// 券刷新
    case couponRefreshKey

    /// 导航栏阅历小红点
    case navCalendarRedPointKey

    /// 自定义工具加入购物车回调通知
    case activityAddCartHomeResultKey

    /// 自定义工具分享(渠道点击)回调通知
    case shareClickResultKey
    /// 自定义工具分享(渠道点击)回调通知
    case shareCloseResultKey
    /// 易宝支付宝回调通知
    case yiBaoAliPayResultKey

    /// 逛店活动倒计时刷新
    case storeShoppingActivityCountdownRefresh

    /// 逛店优惠券倒计时刷新
    case storeShoppingCouponCountdownRefresh
    
    var name: Notification.Name {
        return Notification.Name(rawValue)
    }
}
