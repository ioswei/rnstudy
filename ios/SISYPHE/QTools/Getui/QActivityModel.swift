//
//  QActivityModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import SiSYPHEUrlRoutes
import UIKit

enum QActivityLinkType: Int, HandyJSONEnum {
    /// -1：哪都不去
    case none = -1
    /// 1:文章详情
    case articleDetail = 1
    /// 2:阅历
    case calendar = 2
    /// 3:商品详情
    case productDetail = 3
    /// 4:活动榜单商品详情
    case activityListProductDetail = 4
    /// 5:活动榜单
    case activityList = 5
    /// 7:门店详情
    case storeDetail = 7
    /// 8:榜单页面
    case rankPage = 8
//    ///9:话题页面
//    case topicPage = 9
    /// 10:千问卡片
    case winWillQuestionPage = 10
    /// 11:商城榜单
    case totalRankMallpage = 11
    /// 作者详情
    case authorDetail = 12
    /// 文化活动详情
    case culturalActivitiesDetail = 13
    /// 文化活动集合页面
    case culturalActivitiesCollection = 14
    /// 城市文化活动集合
    case cityCulturalActivitiesCollection = 15
    /// 积分抽奖
    case integralActivity = 16
    /// 营销活动工具
    case activitiesTools = 17
    /// 视频详情
    case videoDetail = 18
    /// 积分商城页
    case integralMall = 19
    /// 小王子临时需求
    case activitiesGroup = 20
    /// 少儿排行榜
    case childrenRank = 21
    /// 书摘
    case ugcBookDigest = 23
    /// 书评
    case ugcBookComment = 24
    /// 新品速递
    case newBookComment = 26
    /// 阅读计划
    case readPlan = 27
    /// 独家定制
    case exclusiveShare = 25
    /// 商城首页
    case mall = 28
    /// 秒杀活动
    case seckill = 29
    /// 榜单详情页
    case rankDetail = 30
    /// 活动链接
    case activity = 31
    /// 外部劵 (外部 高德  内部 爱奇艺)
    case coupon = 33
    /// 我的卡包
    case mycard = 34
}

class QActivityModel: HandyJSON {
    /// 视频文章ID
    var videoId: String = ""
    /// 营销活动工具ID号
    var activitiesToolsId: String = ""
    var pageType: QActivityLinkType = .none
    /// 文章id
    var articleId: String = ""
    /// 商品详情跳转类型
    var spuType: String = "1"
    /// 商品spuCode
    var spuCode: String = ""
    /// 阅历日期
    var calendarDate: String = ""
    /// 用户code
    var userCode: String = ""
    /// 门店code
    var stationCode: String = ""
    /// 店铺类型
    var mirrorType: MirrorType = .none
    /// 站点类型
    var stationType: StoreLogoType = .custom
    /// 问题code
    var questionCode: String = ""
    /// 作者编码
    var authorCode: String = ""
    /// 文化活动id + 积分抽奖Id
    var activityId: String = ""
    /// 城市名称
    var cityName: String = ""
    /// -1 app内，推广渠道编码二0 （微博）1（贴吧）2（豆瓣）3（短信）4（用户分享）
//    var from: Int = -1
    var from: String = ""
    /// 动态ID
    var reviewId: String = ""
    /// 阅读计划
    var readingPlanCode: String = ""
    var babyCode: String = ""

    var rankDetailType: NewTotalRankDetailType = .none
    var rankDetailCode: String = ""

    /// 外部活动跳转地址
    var url: String = ""
    /// 外部跳转地址
    var activityUrl: String = "" {
        didSet {
            let target = String.paramValueOfUrl(url: activityUrl, with: "target") ?? ""
            self.pageType = QActivityLinkType(rawValue: target.int ?? 0) ?? .none
            self.stationType = StoreLogoType(rawValue: String.paramValueOfUrl(url: activityUrl, with: "stationType") ?? "") ?? .custom
            self.spuType = String.paramValueOfUrl(url: activityUrl, with: "spuType") ?? ""
            self.spuCode = String.paramValueOfUrl(url: activityUrl, with: "spuCode") ?? ""
            self.articleId = String.paramValueOfUrl(url: activityUrl, with: "articleId") ?? ""
            self.calendarDate = String.paramValueOfUrl(url: activityUrl, with: "calendarDate") ?? ""
            self.userCode = String.paramValueOfUrl(url: activityUrl, with: "userCode") ?? ""
            self.stationCode = String.paramValueOfUrl(url: activityUrl, with: "stationCode") ?? ""
            self.questionCode = String.paramValueOfUrl(url: activityUrl, with: "questionCode") ?? ""
            self.mirrorType = MirrorType(rawValue: String.paramValueOfUrl(url: activityUrl, with: "mirrorType") ?? "") ?? .none
            self.authorCode = String.paramValueOfUrl(url: activityUrl, with: "authorCode") ?? ""
            self.activityId = String.paramValueOfUrl(url: activityUrl, with: "activityId") ?? ""
            self.cityName = String.paramValueOfUrl(url: activityUrl, with: "cityName") ?? ""
            self.activitiesToolsId = String.paramValueOfUrl(url: activityUrl, with: "id") ?? ""
            self.videoId = String.paramValueOfUrl(url: activityUrl, with: "id") ?? ""
//            self.from = (String.paramValueOfUrl(url: activityUrl, with: "from") ?? "-1").int ?? -1
            self.from = String.paramValueOfUrl(url: activityUrl, with: "from") ?? "-1"
            self.reviewId = String.paramValueOfUrl(url: activityUrl, with: "reviewId") ?? ""
            self.readingPlanCode = String.paramValueOfUrl(url: activityUrl, with: "readingPlanCode") ?? ""
            self.babyCode = String.paramValueOfUrl(url: activityUrl, with: "babyCode") ?? ""
            self.rankDetailType = NewTotalRankDetailType.fetchTypeWihtH5Type(rankType: String.paramValueOfUrl(url: activityUrl, with: "pageType") ?? "")
            self.rankDetailCode = String.paramValueOfUrl(url: activityUrl, with: "code") ?? ""
            self.url = String.paramValueOfUrl(url: activityUrl, with: "url") ?? ""
        }
    }

    required init() {}
}

/// 外部地址跳转
class QActivityPageLink: NSObject {
    @discardableResult
    static func skip(url: String = "", fromBackground: Bool = false) -> Bool {
        if url.isEmpty {
            return false
        }

        if let modalView = QMainWindow?.subviews.last(where: { $0.isKind(of: QModalView.self) }) as? QModalView {
            modalView.dismiss()
        } else if let modalView = QMainWindow?.subviews.last(where: { $0.isKind(of: CardPopBaseView.self) }) as? CardPopBaseView {
            modalView.dismiss()
        } else if let modalView = QMainWindow?.subviews.last(where: { $0.isKind(of: ImageShareActionView.self) }) as? ImageShareActionView {
            modalView.dismiss()
        }

        let activityModel = QActivityModel()
        activityModel.activityUrl = url

        if activityModel.pageType == .none {
            return false
        }

        delayToMainThread(0.8) {
            switch activityModel.pageType {
            case .articleDetail:
                let detailVC = ArticleDetailVC()
                detailVC.articleId = activityModel.articleId
                QLink.link(detailVC)

            case .calendar:
                let datefmatter = DateFormatter()
                datefmatter.dateFormat = "yyyy-MM-dd"
                if let date = datefmatter.date(from: activityModel.calendarDate) {
                    let dateStamp: TimeInterval = date.timeIntervalSince1970
                    let dateStr: Double = Double(dateStamp) * 1000
                    if QTools.shared.isCherishCalendar(oldTime: dateStr) {
                        routeToURL(URLPathMap.routeCherishCalendarVC, ["date": date])
                    } else {
                        let calendarVC = ReadCalendarVC()
                        calendarVC.createTimeLong = dateStr
                        QLink.link(calendarVC)
                    }
                }

            case .productDetail:

                let model = GoodsLinkModel(spuType: activityModel.spuType.int ?? 1, spuCode: activityModel.spuCode, sourcePage: "", stationCode: activityModel.stationCode)
                QLink.linkGoodsVC(from: model)

            case .activityListProductDetail:
                /// 改为实时网络请求，不取本地
                QNetworking.request(MallAPI.banner(parameters: ["page": "CARD"]).mapi) { response in
                    if response.code == .success {
                        var banners = [Banner]()
                        let responseData = response.data as? [Any]
                        if let bannerArray = response.transform(type: Banner.self, data: responseData) {
                            banners.append(contentsOf: bannerArray)
                        }
                        if let nextBanner = banners.first {
                            DispatchQueue.main.async {
                                let webVC = QWebVC()
                                webVC.naviTitle = nextBanner.name
                                webVC.urlString = nextBanner.skipValue
                                webVC.isSelectList = true
                                QActivityPageLink.getCurrentVC()?.navigationController?.pushViewController(webVC)

                                let model = GoodsLinkModel(spuType: activityModel.spuType.int ?? 1, spuCode: activityModel.spuCode)
                                QLink.linkGoodsVC(from: model)
                            }
                        }
                    } else {
                        DispatchQueue.main.async {
                            let model = GoodsLinkModel(spuType: activityModel.spuType.int ?? 1, spuCode: activityModel.spuCode)
                            QLink.linkGoodsVC(from: model)
                        }
                    }
                }

            case .activityList:
                /// 改为实时网络请求，不取本地
                QNetworking.request(MallAPI.banner(parameters: ["page": "CARD"]).mapi) { response in
                    if response.code == .success {
                        var banners = [Banner]()
                        let responseData = response.data as? [Any]
                        if let bannerArray = response.transform(type: Banner.self, data: responseData) {
                            banners.append(contentsOf: bannerArray)
                        }
                        if let nextBanner = banners.first {
                            DispatchQueue.main.async {
                                let webVC = QWebVC()
                                webVC.naviTitle = nextBanner.name
                                webVC.urlString = nextBanner.skipValue
                                webVC.isSelectList = true
                                QLink.link(webVC)
                            }
                        }
                    }
                }
            case .storeDetail:
                if activityModel.mirrorType == .winWill {
                    QLink.linkWinWill(stationCode: activityModel.stationCode, questionCode: activityModel.questionCode)
                } else {
                    let storeDetailVC = VSStoreVC()
                    storeDetailVC.stationType = activityModel.stationType
                    if activityModel.mirrorType == .travelCustom {
                        storeDetailVC.toolBarStyle = .travelCustom
                    } else {
                        storeDetailVC.toolBarStyle = .conventional
                    }

                    storeDetailVC.stationCode = activityModel.stationCode
                    QLink.link(storeDetailVC)
                }

            case .rankPage:
                let rankVC = IndexRankListVC()
                QLink.link(rankVC)

            case .winWillQuestionPage:
                if let navigationController = QActivityPageLink.getCurrentVC()?.navigationController {
                    var viewControllers = navigationController.viewControllers
                    if let questionIndex = viewControllers.firstIndex(where: { $0.isKind(of: WinWillQuestionDetailVC.self) }) {
                        viewControllers.remove(at: questionIndex)
                    }
                    let questionVC = WinWillQuestionDetailVC()
                    questionVC.questionCode = activityModel.questionCode
                    viewControllers.append(questionVC)
                    navigationController.setViewControllers(viewControllers, animated: true)
                    if !fromBackground {
                        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(500)) {
                            TabBarViewController.instance.selectedIndex = 2
                        }
                    }
                }
            case .totalRankMallpage:
                let goodsRank = NewTotalRankListVC()
                QLink.link(goodsRank)

            case .authorDetail:
                routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": activityModel.authorCode])
            case .culturalActivitiesDetail:
                let activityDetailVC = CulturalActivityDetailVC()
                activityDetailVC.activityId = activityModel.activityId
                QLink.link(activityDetailVC)

            case .culturalActivitiesCollection:
                let activityListVC = ActivitySessionListVC()
                activityListVC.tourActivityId = activityModel.activityId
                QLink.link(activityListVC)

            case .none:
                break
            case .cityCulturalActivitiesCollection:
                let cityCulturalActivityVC = CityCulturalActivityVC()
                cityCulturalActivityVC.selectCityName = activityModel.cityName
                QLink.link(cityCulturalActivityVC)
            case .integralActivity:
                let integralActivityVC = IntegralActivityVC()
                integralActivityVC.activityId = activityModel.activityId
                QLink.link(integralActivityVC)
            case .activitiesTools:
                let toolsVC = ActivitiesToolsVC()
                toolsVC.activityToolsId = activityModel.activitiesToolsId
                QLink.link(toolsVC)
            case .videoDetail:
                let videoDetailVC = VideoDetailVC()
                videoDetailVC.videoId = activityModel.videoId
                QLink.link(videoDetailVC)
            case .activitiesGroup:
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .xiaowangzi_2022
                toolsVC.from = activityModel.from
                // 保存from值
                UserDefaults.standard.set(activityModel.from, forKey: "from")
                QLink.link(toolsVC)
            case .integralMall:
                routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
            case .childrenRank:
                routeToURL(SiSYPHEURLPathMap.childrenHallBrandList.rawValue)
            case .ugcBookDigest:
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": activityModel.reviewId, "refType": 9])
            case .ugcBookComment:
                routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": activityModel.reviewId, "refType": 8])
            case .newBookComment:
                // 新品速递
                QLink.link(SSNewGoodsRootVC())
            case .readPlan:
                // 阅读计划
                break
            case .exclusiveShare:
                routeToURL(SiSYPHEURLPathMap.routeHeavyAggregate.rawValue, ["select_tab": "ExclusiveSpecial"])
            case .mall:
                QLink.linkHome(index: 2, 0.8)
            case .seckill:
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .seckill
                toolsVC.activityToolsId = QWebUrl.activitySeckillUrl + "?id=\(activityModel.activitiesToolsId)"
                QLink.link(toolsVC)
            case .rankDetail:
                var parameters: [String : Any] = [:]
                parameters["type"] = activityModel.rankDetailType
                switch activityModel.rankDetailType {
                case .category, .year:
                    parameters["fatherCode"] = activityModel.rankDetailCode
                case .nowRank, .weekRank:
                    parameters["code"] = activityModel.rankDetailType.rawValue
                default:
                    parameters["code"] = activityModel.rankDetailCode
                }
                routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                           parameters)
            case .activity:
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .activity
                toolsVC.activityToolsId = activityModel.url
                QLink.link(toolsVC)
            case .coupon:
                if SiSYPHEAuth.isSignIn {
                    routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
                } else {
                    QTools.switchTabBarRootViewVC()
                }
            case .mycard:
                if SiSYPHEAuth.isSignIn {
                    SCViewModel.instance.showMyCardPackage()
                } else {
                    QLink.linkLogin()
                }
            }
        }

        return true
    }
}
