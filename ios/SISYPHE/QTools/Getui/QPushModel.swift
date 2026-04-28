//
//  QPushModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/18.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import SiSYPHEUrlRoutes
import UIKit

enum QLinkType: Int, HandyJSONEnum {
    /// -1：哪都不去
    case none = -1
    /// 0:外部url
    case url = 0
    /// 1:榜单
    case top = 1
    /// 2:书单
    case booklist = 2
    /// 3:主题卡片
    case theme = 3
    /// 4:活动
    case activity = 4
    /// 5:订单详情
    case orderdetail = 5
    /// 6:评论
    case review = 6
    /// 7：订单 待发货列表
    case unsend = 7
    /// 8：订单 已发货列表
    case unrecive = 8
    /// 9：订单 已完成列表
    case finished = 9
    /// 10：优惠券页面
    case coupon = 10
    /// 11:  二级分类
    case category
    /// 12: 全部主题
    case alltheme
    /// 13: 售后订单详情
    case orderAfterDetail
    /// 14: 提醒补货
    case replenish
    /// 文化活动报名成功页
    case culturalActivityApply = 16
    /// 17.商品详情
    case goodsDetail = 17
    /// 18.单场文化活动
    case singleCulturalActivity = 18
    /// 19.巡回文化活动
    case tourCulturalActivity = 19
    /// 22.积分商城
    case integralMall = 22
    /// 23.积分抽奖活动页
    case integralLotteryActivity = 23

    /// 视频详情页
    case video = 20
    /// 营销工具
    case integral_mall = 21

    /// 惜福阅历
    case calendar = 39
    /// 少儿馆
    case child = 40
    /// 新品速递
    case newGood = 43
    /// 主题找书
    case topicSearch = 79
    case subjectSearch = 44
    /// 独家定制
    case customized = 45
    /// 门店找书
    case storeSearchBook = 46

    /// 主卡详情页
    case mainCard = 76
    /// 邀请记录
    case inviteRecord = 77
    /// 情亲卡详情页
    case subCard = 78

    /// 99：书籍详情
    case bookdetail = 99
}

class QPushModel: HandyJSON, Equatable {
//    var pageType: QLinkType = .none
    var linkType: QNewLinkType = .NONE
    // 1图书  3是文创
    var subSkipType = 0

    var url: String?
    var content: String?
    var title: String?
    var subTitle: String?
    var body: String?

    required init() {}

    static func == (lhs: QPushModel, rhs: QPushModel) -> Bool {
        return lhs.linkType == rhs.linkType &&
            lhs.url == rhs.url &&
            lhs.content == rhs.content &&
            lhs.title == rhs.title &&
            lhs.subTitle == rhs.subTitle &&
            lhs.body == rhs.body
    }
}

class QPageLink: NSObject {
    static func skip(type: QNewLinkType, skipValue: String?, skipName: String?, isOut: Bool = false) {
        if isOut {
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(300)) {
            type.linkJump(name: skipName ?? "", skipValue: skipValue ?? "", subSkipType: 0, pageName: "站内信页")
        }
    }

    static func skipHTML(type: QLinkType, prams: String?, title: String?, isOut: Bool = false, pageName: String = "") {
        if isOut ||
            type == .orderdetail ||
            type == .review ||
            type == .unsend ||
            type == .unrecive ||
            type == .finished ||
            type == .coupon ||
            type == .orderAfterDetail ||
            type == .replenish ||
            type == .culturalActivityApply {
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(300)) {
            switch type {
            case .url:
                if prams == QWebUrl.activity2022XiaoWangZiUrl {
                    let toolsVC = ActivitiesToolsVC()
                    toolsVC.pageType = .xiaowangzi_2022
                    QLink.link(toolsVC)
                } else {
                    let webController = QWebVC()
                    webController.urlString = prams
                    webController.naviTitle = title
                    QLink.link(webController)
                }
            case .top:
                let themeDetailController = ArticleDetailVC()
                themeDetailController.OriginPage_Pvar = pageName
                themeDetailController.articleId = prams
                QLink.link(themeDetailController)
            case .booklist,
                 .theme:
                let themeDetailController = ArticleDetailVC()
                themeDetailController.OriginPage_Pvar = pageName
                themeDetailController.articleId = prams
                QLink.link(themeDetailController)
            case .orderdetail:
                routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": prams])
            case .review:
                let commentDetailVC = CommentDetailVC()
                commentDetailVC.commentCode = prams
                QLink.link(commentDetailVC)
            case .unsend:
                routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "2"])
            case .unrecive:
                routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "3"])
            case .finished:
                routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "0"])
            case .coupon:
                /// 优惠券
                routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
            case .alltheme:
                /// 文章分类
                routeToURL(SiSYPHEURLPathMap.routeReadArticleCategory.rawValue)
            case .bookdetail:

                let model = GoodsLinkModel(spuType: 1, spuCode: prams ?? "", sourcePage: pageName)
                QLink.linkGoodsVC(from: model)

            case .orderAfterDetail:
                let afterDetailController = QAfterDetailVC()
                afterDetailController.afterId = prams
                QLink.link(afterDetailController)
            case .replenish, .goodsDetail:
                if let pramsList = prams?.components(separatedBy: "&"), pramsList.count == 2 {
                    if let spuCode = pramsList.first, let supType = pramsList.last?.int {
                        let model = GoodsLinkModel(spuType: supType, spuCode: spuCode, sourcePage: pageName)
                        QLink.linkGoodsVC(from: model)
                    }
                }
            case .singleCulturalActivity:
                let activityVC = CulturalActivityDetailVC()
                activityVC.activityId = prams ?? ""
                QLink.link(activityVC)
            case .tourCulturalActivity:
                let tourActivityVC = ActivitySessionListVC()
                tourActivityVC.tourActivityId = prams ?? ""
                QLink.link(tourActivityVC)
            case .culturalActivityApply:
                let applyInfoDetail = AppliedInfoDetailVC()
                applyInfoDetail.activityId = prams ?? ""
                QLink.link(applyInfoDetail)
            case .integralMall:
                routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
            case .integralLotteryActivity:
                let vc = IntegralActivityVC()
                vc.activityId = prams ?? ""
                QLink.link(vc)

            case .calendar: /// 惜福阅历
                let datefmatter = DateFormatter()
                datefmatter.dateFormat = "yyyy-MM-dd"
                if let prams = prams, let date = datefmatter.date(from: prams) {
                    routeToURL(URLPathMap.routeCherishCalendarVC, ["date": date])
                } else {
                    routeToURL(URLPathMap.routeCherishCalendarVC)
                }
            case .child: /// 少儿馆
                QNewLinkType.APP_CHILD.linkJump(name: "", skipValue: "", subSkipType: 0, pageName: "")
            case .newGood: /// 新品速递
                let vc = SSNewGoodsRootVC()
                QLink.link(vc)

            case .subjectSearch,
                 .topicSearch: /// 主题找书
                routeToURL(SiSYPHEURLPathMap.routeMarketThemeBookSearchAnim.rawValue)
            case .customized: /// 独家定制
                routeToURL(SiSYPHEURLPathMap.routeHeavyAggregate.rawValue, ["select_tab": "ExclusiveSpecial"])
            case .storeSearchBook: /// 门店找书
                routeToURL(SiSYPHEURLPathMap.routeStoreFindBook.rawValue)
            case .video: /// 视频详情页
                let videoDetailVC = VideoDetailVC()
                videoDetailVC.videoId = prams ?? ""
                QLink.link(videoDetailVC)
            case .integral_mall: /// 营销工具
                let activityToolsVC = ActivitiesToolsVC()
                activityToolsVC.activityToolsId = prams
                QLink.link(activityToolsVC)
            case .subCard, .mainCard:
                let cardsDetailVC = CardDetailController()
                cardsDetailVC.viewModel.certificateCode = prams ?? ""
                cardsDetailVC.viewModel.accountType = .ACCOUNT_PREPAID_CARD
                QLink.link(cardsDetailVC)
            case .inviteRecord:
                let recordVc = CardGiftRecordVC()
                recordVc.certificateCode = prams ?? ""
                QLink.link(recordVc)
            default:
                break
            }
        }
    }
}
