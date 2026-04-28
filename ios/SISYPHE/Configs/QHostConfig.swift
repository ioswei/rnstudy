//
//  QHostConfig.swift
//  SISYPHE
//
//  Created by AWL on 2020/6/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

enum QServer {
    /// 开发地址
    static let developAPIHost: String = {
        let enviment = UserDefaults.standard.string(forKey: "environmentDeveopStr")
        if let enviment = enviment {
            return enviment
        } else {
            return "https://mobile.api.dev.sisyphe.tech/"
        }
    }()

    static let developWebHost = "\(developAPIHost.replacingOccurrences(of: ".api", with: ""))h5/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))/"
    static let devShareWebHost = "https://mobile.dev.sisyphe.tech/h5/"
    /// fts 域名
    static let developFtsHost = "https://oss-common.dev.sisyphe.tech/"

    /// 测试地址
    static let testAPIHost = "https://mobile.api.test.sisyphe.tech/"
    static let testFtsAPIHost = "https://oss-common.test.sisyphe.tech/"
    static let testWebHost = "https://mobile.test.sisyphe.tech/h5/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))/"
    static let testShareWebHost = "https://mobile.test.sisyphe.tech/h5/"
    static let testImageHost = "https://imagetestapp.sisyphe.cn/"

    /// 第二套测试地址
    static let largeAPIHost = "https://mobile.api.test-large.sisyphe.tech/"
    static let largeWebHost = "https://mobile.test-large.sisyphe.tech/h5/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))/"
    static let largeShareWebHost = "https://mobile.test-large.sisyphe.tech/h5/"
    static let largeImageHost = "https://imagetestapp.sisyphe.cn/"

    /// 预发布地址
    static let preProdAPIHost = "https://mobile.api.preprod.sisyphe.tech/"
    static let preProdFtsAPIHost = "https://oss-app.preprod.sisyphe.tech/"
    static let preProdWebHost = "https://mobile.preprod.sisyphe.tech/h5/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))/"
    static let preProdShareWebHost = "https://mobile.preprod.sisyphe.tech/h5/"
    static let preProdImageHost = "https://imagetestapp.sisyphe.cn/"
    /// 生产地址
    static let productAPIHost = "https://mobile.api.sisyphe.cn/"
    static let productFtsAPIHost = "https://oss-app.sisyphe.cn/"
    static let productWebHost = "https://mobile.sisyphe.cn/h5/\(QInfo.version!.replacingOccurrences(of: ".", with: "_"))/"
    static let productShareWebHost = "https://mobile.sisyphe.cn/h5/"
    static let productImageHost = "https://imageapp.sisyphe.cn/"

    /// 埋点统计域名
    static let statisticsDev = "https://collect.dev.sisyphe.tech:15443/app-sensorsdata-api/szk61iu1/sa"
    static let statisticsTest = "https://collect.test.sisyphe.tech:16443/app-sensorsdata-api/nho298gj/sa"
    static let statisticsPre = "https://collect.preprod.sisyphe.tech:17443/app-sensorsdata-api/sy0eunaw/sa"
    static let statisticsProduct = "https://collect.sisyphe.top:18443/app-sensorsdata-api/jma7uifq/sa"

    /// AI
//    static let AIDev = "ai.dev.sisyphe.tech"
//    static let AITest = "ai.test.sisyphe.tech"
    static let AIDev = "chat.dev.sisyphe.tech"
    static let AITest = "chat.test.sisyphe.tech"
    static let AIpreprod = "ai.preprod.sisyphe.tech"
    static let AIproduct = "chat.sisyphe.top"
}

enum QWebUrl {
    /// 小王子活动链接
    static let activity2022XiaoWangZiUrl = "\(QHostConfig.mainDomain)h5/activity/2022/xiaowangzi.html".replacingOccurrences(of: ".api", with: "")
    /// 秒杀活动链接
    static let activitySeckillUrl = "\(QHostConfig.mainDomain)h5/seckill.html".replacingOccurrences(of: ".api", with: "")
    /// 亲情卡介绍
    static let familyCardInvite = "\(QHostConfig.mainDomain)h5/family-card/invite.html".replacingOccurrences(of: ".api", with: "")

//    static let activity2022XiaoWangZiUrl = "http://172.16.13.190:8001/h5/1_7_6/activity/2022/xiaowangzi?from=2&from_wecom=1"
    /// 营销工具地址
    static let activityToolsUrl = "\(QHostConfig.webMainDomain)custom.html"
    /// 阅历地址
    static let sisypheCalendar = "\(QHostConfig.webMainDomain)calendar.html"
    /// 用户协议
    static let userProtocol = "\(QHostConfig.webMainDomain)agreement.html?type=1"
    /// 亲情卡用户服务协议
    static let familyUserProtocol = "\(QHostConfig.webMainDomain)agreement.html?type=22"
    /// 亲情卡使用说明协议
    static let useFamilyProtocol = "\(QHostConfig.webMainDomain)agreement.html?type=23"
    /// 隐私协议
    static let userPrivacy = "\(QHostConfig.webMainDomain)agreement.html?type=2"
    /// 会员章程
    static let vipPrivacy = "\(QHostConfig.webMainDomain)agreement.html?type=24"
    /// 注销须知
    static let logoutAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=3"
    /// 注销提交风险须知
    static let logoutHomeAgreement = "\(QHostConfig.webMainDomain)logout/index.html?type=4"
    /// 常见问题
    static let askQuestion = "\(QHostConfig.webMainDomain)agreement.html?type=5"
    /// 西西弗积分服务协议
    static let integralServicesAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=6"
    /// 西西弗用户积分规则
    static let integralRule = "\(QHostConfig.webMainDomain)agreement.html?type=7"
    /// 西西弗文化活动用户协议
    static let culturalActivitiesAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=8"
    /// 文化活动实名须知
    static let autonymAgree = "\(QHostConfig.webMainDomain)agreement.html?type=9"
    /// 用户协议及隐私政策提示
    static let protocolAlert = "\(QHostConfig.webMainDomain)agreement.html?type=10"
    /// 西西弗APP收集个人信息清单
    static let collectionInfo = "\(QHostConfig.webMainDomain)agreement.html?type=11"
    /// 第三方信息共享清单
    static let thirdPart = "\(QHostConfig.webMainDomain)agreement.html?type=12"
    /// 社区公约
    static let communityConvention = "\(QHostConfig.webMainDomain)agreement.html?type=13"
    /// 西西弗APP实名须知
    static let realName = "\(QHostConfig.webMainDomain)agreement.html?type=19"
    /// 阅读卡首次弹框协议
    static let cardsAlertAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=14"
    /// 阅读卡授权协议
    static let cardsAuthorizationAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=15"
    /// 阅读卡使用说明
    static let cardsUseIntroduce = "\(QHostConfig.webMainDomain)agreement.html?type=16"
    /// 西西弗储值卡章程
    static let cardAssociation = "\(QHostConfig.webMainDomain)agreement.html?type=17"
    /// 西西弗儿童个人信息保护政策
    static let childProtectionPolicy = "\(QHostConfig.webMainDomain)agreement.html?type=18"
    /// 西西弗实名须知
    static let realnameAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=19"
    /// 西西弗优惠券规则说明
    static let couponRuleAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=21"
    /// 西西弗亲情卡服务使用协议
    static let familyCardAgreement = "\(QHostConfig.webMainDomain)agreement.html?type=22"
    /// 西西弗亲情卡使用说明
    static let familyCardUsagePage = "\(QHostConfig.webMainDomain)agreement.html?type=23"
    /// 注销提交审核
    static let logoutAudit = "\(QHostConfig.webMainDomain)logout/apply.html"
    /// 榜单
    static let indexRankListUrl = "\(QHostConfig.webMainDomain)rankList.html"
    /// 话题
    static let indexTopicListUrl = "\(QHostConfig.webMainDomain)topic.html"
    /// 积分活动分享
    static let integralActivityUrl = "\(QHostConfig.webShareMainDomain)points.html"
    /// 商城榜单
    static let mallRankListUrl = "\(QHostConfig.webMainDomain)bestseller.html"
    /// 少儿馆排行榜
    static let childrenRankListUrl = "\(QHostConfig.mainDomain)h5/child-park/rank.html".replacingOccurrences(of: ".api", with: "")
    /// 文化活动城市分享页面(不需要版本号)
    static let activityCityShareUrl = "\(QHostConfig.mainDomain)h5/cultural_activity/city.html".replacingOccurrences(of: ".api", with: "")
    /// 新阅历分享地址
    static let cherishCalendarShareUrl = "\(QHostConfig.mainDomain)h5/calendar/share/v2.html".replacingOccurrences(of: ".api", with: "")
    /// 新书速递分享地址
    static let newBookShareUrl = "\(QHostConfig.mainDomain)h5/new-goods/book.html".replacingOccurrences(of: ".api", with: "")
    /// 独家定制地址
    static let exclusiveShareUrl = "\(QHostConfig.mainDomain)h5/exclusive.html".replacingOccurrences(of: ".api", with: "")
    /// 换购弹框地址
    static let eplacementUrl = "\(QHostConfig.webMainDomain)exchange.html"
    /// 重磅列表
    static let blockbusterListUrl = "\(QHostConfig.mainDomain)h5/sale-calendar.html".replacingOccurrences(of: ".api", with: "")
    /// 重磅商品详情
    static let blockbusterDetailUrl = "\(QHostConfig.mainDomain)h5/sale-calendar/detail.html".replacingOccurrences(of: ".api", with: "")
    /// 批量采购
    static let bulkPurchaseUrl = "\(QHostConfig.webShareMainDomain)custom.html?id=156"
    /// 新人专区
    static let newUserActivity = "\(QHostConfig.webShareMainDomain)new-user-activity.html"
    /// 盗墓笔记01活动
    static let notes01Activity = "\(QHostConfig.webShareMainDomain)activity/2024/dm01.html"

    /// ICP备案号：渝ICP备20001350号-2A
    static let settingBeian = "https://beian.miit.gov.cn/"

    /// 首页新书分类
    static let homeNewBookClassify = "\(QHostConfig.mainDomain)h5/app-home/category-new-book.html".replacingOccurrences(of: ".api", with: "")

    /// 重磅-我的订阅
    static let saleCalendarMine = "\(QHostConfig.webShareMainDomain)sale-calendar/mine.html"

    /// 蓝色禁区
    static let blueLock = "\(QHostConfig.webShareMainDomain)activity/2024/07/blue-lock.html"
}

class QHostConfig {
    static var mainDomain: String {
        #if DEBUG
            return QHostConfig.getDetailEnviment
        #else
            return QServer.productAPIHost
        #endif
    }

    /// 快捷域名-多域名
    static var ftsDomain: String {
        #if DEBUG
            return QHostConfig.getFtsDetailEnviment
        #else
            return QServer.productFtsAPIHost
        #endif
    }

    static var webMainDomain: String {
        #if DEBUG
            return QHostConfig.getWebDetailEnviment
        #else
            return QServer.productWebHost
        #endif
    }

    static var webShareMainDomain: String {
        #if DEBUG
            return QHostConfig.getShareWebDetailEnviment
        #else
            return QServer.productShareWebHost
        #endif
    }

    static var enviroment = { () -> Int in
        let enviment = UserDefaults.standard.integer(forKey: "environment")
        return enviment
    }()

    /// AI域名
    static var getAiEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.AIDev
            case .test:
                return QServer.AITest
            case .preProduction:
                return QServer.AIpreprod
            case .production:
                return QServer.AIproduct
            }
        #else
            return QServer.AIproduct
        #endif
    }

    static var getDetailEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.developAPIHost
            case .test:
                return QServer.testAPIHost
            case .preProduction:
                return QServer.preProdAPIHost
            case .production:
                return QServer.productAPIHost
            }
        #else
            return QServer.productAPIHost

        #endif
    }

    /// 多域名快捷域名
    static var getFtsDetailEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.developFtsHost
            case .test:
                return QServer.testFtsAPIHost
            case .preProduction:
                return QServer.preProdFtsAPIHost
            case .production:
                return QServer.productFtsAPIHost
            }
        #else
            return QServer.productFtsAPIHost
        #endif
    }

    ///  埋点域名
    static var getStatisticsEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.statisticsDev
            case .test:
                return QServer.statisticsTest
            case .preProduction:
                return QServer.statisticsPre
            case .production:
                return QServer.statisticsProduct
            }
        #else
            return QServer.statisticsProduct
        #endif
    }

    static var getWebDetailEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.developWebHost
            case .test:
                return QServer.testWebHost
            case .preProduction:
                return QServer.preProdWebHost
            case .production:
                return QServer.productWebHost
            }
        #else
            return QServer.productWebHost
        #endif
    }

    static var getShareWebDetailEnviment: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return QServer.devShareWebHost
            case .test:
                return QServer.testShareWebHost
            case .preProduction:
                return QServer.preProdShareWebHost
            case .production:
                return QServer.productShareWebHost
            }
        #else
            return QServer.productShareWebHost
        #endif
    }
}

/// 不同意用户协议时，进入A PP 浏览h5 对应的界面ID
enum QVisitorIdConfig {
    static var getVisitorH5Id: String {
        #if DEBUG
            switch DebugSettings.shared.environment {
            case .development:
                return "9"
            case .test:
                return "9"
            case .preProduction:
                return "89"
            case .production:
                return "89"
            }
        #else
            return "89"
        #endif
    }
}
