//
//  QNewLinkType.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/10/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import SiSYPHEUrlRoutes
import UIKit

/// APP页面跳转方案 - 新的跳转
enum QNewLinkType: String, SysAnalytics, HandyJSONEnum, Codable {
    /// 外部url，0
    case EXTERNAL_LINK
    /// 应用内商品详情，1
    case APP_INNER_GOOD_DETAIL
    /// 应用内书单详情，2
    case APP_INNER_BOOKLIST
    /// 应用内商品组，3
    case APP_INNER_GOOD_GROUP
    /// 应用内分类，4
    case APP_INNER_GOOD_CATEGORY
    /// 角落好书，6
    case CORNER_GOOD_BOOK
    /// 精品畅销，7
    case POPULAR_BOOK
    /// 主题标签页，8
    case THEME_TAG
    /// 作者页，9
    case AUTHOR
    /// 营销工具，10
    case MARKETING_UTIL
    /// 搜索结果页，12
    case SEARCH_RESULT
    /// 视频详情页，13
    case VIDEO_DETAIL
    /// 单场文化活动，14
    case SINGLE_ACTIVITY
    /// 巡回文化活动，15
    case TOUR_ACTIVITY
    /// 应用内领劵活动，16
    case APP_INNER_GET_COUPON
    /// 应用内主题，17
    case APP_INNER_TOPIC
    /// 积分抽奖活动，18
    case INTEGRAL_LOTTERY_ACTIVITY
    /// 榜单，19
    case PRODUCT_COLLECTION
    /// 活动，20
    case ACTIVITY
    /// 订单详情，21
    case ORDER
    /// 评论，22
    case COMMENT
    /// 订单发货列表，23
    case DELIVER_PENDING
    /// 订单已发货列表，24
    case DELIVER_ALREADY
    /// 订单已完成列表，25
    case COMPLETE
    /// 优惠券页面，26
    case COUPON
    /// 全部主题，27
    case ALL_THEME
    /// 售后订单详情，28
    case AFTER_ORDER
    /// 提醒补货，29
    case REPLENISH
    /// 文化活动报名成功页，30
    case ACTIVITY_APPLY_SUCCESS
    /// 积分商城，31
    case INTEGRAL_MALL
    /// 哪都不跳，32
    case NONE
    /// 新增少儿馆热门主题
    case CHILD_TOPIC_CATEGORY
    case CHILD_TOPIC_TAG
    /// 书摘书评审核37
    case REVIEW_RESOURCES

    /// 惜福阅历
    case APP_CALENDAR
    /// 少儿馆
    case APP_CHILD
    /// 新品速递
    case APP_BOOK_DASH
    /// 主题找书
    case APP_SUBJECT_SEARCH
    /// 独家定制
    case APP_CUSTOMIZED
    /// 门店找书
    case APP_STORE_SEARCH_BOOK

    /// 镜像店跳转
    case APP_MIRROR_STORE

    /// 排行详情
    case RANK
    /// 商品全部分类
    case CATEGORY

    /// "活动链接" 423阅读月 活动 (52, "活动链接")
    case ACTIVITY_LINK

    /// 1.16.3 邬松要求添加，和ACTIVITY_LINK 一样操作
    case APP_CONTENT_TOPIC

    /// 年度榜单
    case APP_YEAR_PRODUCT_COLLECTION

    /// 阅读活动
    case READING_REVIEW_RESOURCES

    /// 文创分类
    case APP_CULTURAL_CLASSIFY

    /// 文创首页
    case APP_CULTURAL_CREATIVITY

    /// 出版社
    case APP_PRESS

    /// 线下订单
    case APP_OFFLINE_ORDER

    /// 主题选书
    case APP_THEME_BOOK_SELECTION

    /// 重磅发售
    case APP_HEAVYWEIGHT_RELEASE

    /// 重磅发售 消息恢复通知
    case APP_HEAVYWEIGHT_RELEASE_DETAIL

    /// 少儿分类
    case CHILD_TOPIC_CATEGORY_PAGE

    /// 少儿排行
    case CHILD_RANK

    /// 活动页面
    case APP_ACTIVITY_LIST_PAGE

    ///  主卡详情页
    case APP_MAIN_CARD_DETAILS

    ///   亲情卡邀请记录页
    case APP_FAMILY_CARD_INVITATION_RECORD

    ///  亲情卡详情页
    case APP_FAMILY_CARD_DETAILS
    /// 我的卡包
    case APP_MY_CARD_BAG

    /// 榜单
    case APP_LIST

    /// 分类
    case APP_CLASSIFICATION

    /// 新人专区
    case APP_NEW_USER_ZONE

    /// 我的积分
    case APP_MY_POINTS

    /// 文化活动列表
    case APP_CULTURAL_ACTIVITY_LIST

    /// 会员码
    case APP_MY_DYNAMIC_QR_CODE

    /// 我的收藏
    case APP_MY_COLLECT

    /// 逛店首页
    case APP_SHOP_HOMEPAGE

    /// 动漫馆
    case APP_ANIME

    /// 动漫馆活动楼层页 - 全部活动
    case APP_ANIME_ACTIVITY_FLOOR_PAGE

    /// 重磅聚合页
    case APP_AGG_PAGE
    
    /// 店铺商品详情
    case STORE_GOOD_DETAIL
    
    /// 积分订单详情
    case INTEGRAL_ORDER
    /// 枚举类型跳转工具
    /// - Parameters:
    ///   - name: 跳转后展示的名称
    ///   - skipValue: 跳转第一个值
    ///   - subSkipValue: 跳转第二个值
    ///   - subSkipType: 跳转子类型
    ///   - searchResult: 当是搜索结果页时，需要回调
    func linkJump(name: String, skipValue: String, subSkipValue: String = "", subSkipType: Int, pageName: String, sourceComponent: String = "") {
        switch self {
        case .EXTERNAL_LINK:
            // 外部链接
            if skipValue == QWebUrl.activity2022XiaoWangZiUrl {
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .xiaowangzi_2022
                QLink.link(toolsVC)
            } else if skipValue.contains(QWebUrl.activitySeckillUrl) { // 自定义页面、营销工具页面跳转
                let toolsVC = ActivitiesToolsVC()
                toolsVC.pageType = .seckill
                toolsVC.activityToolsId = skipValue
                QLink.link(toolsVC)
            } else {
                let webVC = QWebVC()
                webVC.naviTitle = name
                webVC.urlString = skipValue
                QLink.link(webVC)
            }
        case .APP_INNER_GOOD_DETAIL:
            // 商品详情
            if skipValue.contains("&") { // 站内信，推送
                let pramsList = skipValue.components(separatedBy: "&")
                if pramsList.count == 2 {
                    if let spuCode = pramsList.first, let supType = pramsList.last?.int {
                        let model = GoodsLinkModel(spuType: supType, spuCode: spuCode, sourcePage: pageName)
                        QLink.linkGoodsVC(from: model)
                    }
                }
            } else {
                let model = GoodsLinkModel(spuType: subSkipType, spuCode: skipValue, sourcePage: pageName, stationCode: ShareData.instance.stationCode, sourceComponent: sourceComponent)
                QLink.linkGoodsVC(from: model)
            }
        case .APP_SHOP_HOMEPAGE:
            // 逛店首页
            routeToURL(SiSYPHEURLPathMap.routeStoreIndex.rawValue)
        case .APP_INNER_BOOKLIST:
            // 书单详情
            let detailVC = ArticleDetailVC()
            detailVC.OriginPage_Pvar = pageName
            detailVC.articleId = skipValue
            QLink.link(detailVC)
        case .APP_CULTURAL_ACTIVITY_LIST:
            /// 文化活动列表
            routeToURL(SiSYPHEURLPathMap.routeFindAllCultural.rawValue)
        case .APP_MY_DYNAMIC_QR_CODE:
            /// 会员码
            routeToURL(SiSYPHEURLPathMap.routeUserUserCode.rawValue)
        case .APP_MY_COLLECT:
            /// 我的收藏
            routeToURL(SiSYPHEURLPathMap.routeUserMyFavoritesList.rawValue, ["userCode": SiSYPHEAuth.userModel?.userCode])
        case .APP_LIST:
            /// 榜单
            let rankVC = NewTotalRankListVC()
            QLink.link(rankVC)
        case .APP_CLASSIFICATION:
            /// 分类
            routeToURL(SiSYPHEURLPathMap.routeAllCategoryToMain.rawValue)
        case .APP_NEW_USER_ZONE:
            /// 新人专区
            let toolsVC = ActivitiesToolsVC()
            toolsVC.pageType = .activity
            toolsVC.activityToolsId = QWebUrl.newUserActivity
            QLink.link(toolsVC)
        case .APP_MY_POINTS:
            /// 我的积分
            if QLink.hasJumpLogin() {
                routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
            }
        case .APP_INNER_GOOD_GROUP:
            // 商品组
//            let goodsGroupVC = GoodsGroupVC()
//            goodsGroupVC.customTitle = name
//            goodsGroupVC.groupId = skipValue
//            QLink.link(goodsGroupVC)
            routeToURL(SiSYPHEURLPathMap.routeGroupProductList.rawValue, ["groupCurrentCode": skipValue, "groupCurrentName": name])
        case .APP_INNER_GOOD_CATEGORY:
            // 应用内分类
            let category = Category.loadCategory(code: skipValue)
            if category.categoryCode.isEmpty {
                category.categoryCode = skipValue
                category.categoryName = name
            }
            routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: category)
        case .POPULAR_BOOK:
            routeToURL(SiSYPHEURLPathMap.routeProductList.rawValue)
        case .CORNER_GOOD_BOOK:
            // 角落好书，精品畅销
            let specialManagerVC = GoodsSpecialManagerVC()
            specialManagerVC.type = .goodBook
            QLink.link(specialManagerVC)
        case .THEME_TAG:
            // 主题
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": skipValue])
        case .AUTHOR:
            routeToURL(SiSYPHEURLPathMap.routeAuthorDetail.rawValue, ["authorCode": skipValue])
        case .MARKETING_UTIL:
            // 营销工具
            let activityToolsVC = ActivitiesToolsVC()
            activityToolsVC.activityToolsId = skipValue
            QLink.link(activityToolsVC)
        case .SEARCH_RESULT: /// 搜索结果
            if let vc = NSObject.getCurrentVC() {
                if vc is SearchRootVC, let searchVC = vc as? SearchRootVC {
                    searchVC.showResultVC(keywords: skipValue)
                    return
                }
                if vc is ChildrenSearchRootVC, let searchVC = vc as? ChildrenSearchRootVC {
                    searchVC.showResultVC(keywords: skipValue)
                    return
                }
            }
        case .VIDEO_DETAIL:
            // 视频详情
            let videoDetailVC = VideoDetailVC()
            videoDetailVC.videoId = skipValue
            QLink.link(videoDetailVC)
        case .SINGLE_ACTIVITY:
            // 文化活动
            let culturalActivityVC = CulturalActivityDetailVC()
            culturalActivityVC.activityId = skipValue
            QLink.link(culturalActivityVC)
        case .TOUR_ACTIVITY:
            // 巡回活动
            let activitySessionVC = ActivitySessionListVC()
            activitySessionVC.tourActivityId = skipValue
            QLink.link(activitySessionVC)
        case .APP_INNER_GET_COUPON:
            break
        case .APP_INNER_TOPIC:
            // 主题
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue, ["categoryCode": skipValue])
        case .INTEGRAL_LOTTERY_ACTIVITY:
            // 积分抽奖活动
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
            } else {
                let integralActivityVC = IntegralActivityVC()
                integralActivityVC.activityId = skipValue
                QLink.link(integralActivityVC)
            }
        case .PRODUCT_COLLECTION:
            break
        case .ACTIVITY:
            break
        case .ORDER:
            // 订单详情
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            routeToURL(SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue, ["orderNo": skipValue])
        case .COMMENT:
            let commentDetailVC = CommentDetailVC()
            commentDetailVC.commentCode = skipValue
            QLink.link(commentDetailVC)
        case .DELIVER_PENDING:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "2"])
        case .DELIVER_ALREADY:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "3"])
        case .COMPLETE:
            routeToURL(SiSYPHEURLPathMap.routeMyOrderListVC.rawValue, ["position": "0"])
        case .COUPON:
            /// 优惠券
            routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
        case .ALL_THEME:
            /// 文章分类
            routeToURL(SiSYPHEURLPathMap.routeReadArticleCategory.rawValue)
        case .AFTER_ORDER:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let afterDetailController = QAfterDetailVC()
            afterDetailController.afterId = skipValue
            QLink.link(afterDetailController)
        case .REPLENISH:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            if skipValue.contains("&") { // 站内信，推送
                let pramsList = skipValue.components(separatedBy: "&")
                if pramsList.count == 2 {
                    if let spuCode = pramsList.first, let supType = pramsList.last?.int {
                        let model = GoodsLinkModel(spuType: supType, spuCode: spuCode, sourcePage: pageName)
                        QLink.linkGoodsVC(from: model)
                    }
                }
            }
        case .ACTIVITY_APPLY_SUCCESS:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            let applyInfoDetail = AppliedInfoDetailVC()
            applyInfoDetail.activityId = skipValue
            QLink.link(applyInfoDetail)
        case .INTEGRAL_MALL:
            routeToURL(SiSYPHEURLPathMap.routeMyIntergralVC.rawValue)
        case .CHILD_TOPIC_CATEGORY, .CHILD_TOPIC_TAG:
            let vc = ChildrenGoodsListVC()
            vc.categoryCode = skipValue
            vc.ageTagCode = subSkipValue
            if subSkipType == 10 {
                vc.floorTitle = name
            }
            QLink.link(vc)
        case .NONE:
            break
        case .REVIEW_RESOURCES:
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
            if skipValue.contains("&") { // 站内信，推送
                let pramsList = skipValue.components(separatedBy: "&")
                if pramsList.count == 2 {
                    if let reviewId = pramsList.first, let type = pramsList.last?.int {
                        if type == 1 {
                            routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": 8])
                        } else {
                            routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": 9])
                        }
                    }
                }
            }
        case .APP_CALENDAR:
            let datefmatter = DateFormatter()
            datefmatter.dateFormat = "yyyy-MM-dd"
            if let date = datefmatter.date(from: skipValue), skipValue.count > 0 {
                routeToURL(URLPathMap.routeCherishCalendarVC, ["date": date])
            } else {
                routeToURL(URLPathMap.routeCherishCalendarVC)
            }
        case .APP_CHILD: /// 少儿馆
            routeToURL(SiSYPHEURLPathMap.routeChildrenHall.rawValue)
        case .APP_BOOK_DASH: /// 新品速递
            let vc = SSNewGoodsRootVC()
            QLink.link(vc)
        case .APP_SUBJECT_SEARCH: /// 主题找书
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeBookSearchAnim.rawValue, ["themeBookOrigin": 1])
        case .APP_CUSTOMIZED: /// 独家定制
            routeToURL(SiSYPHEURLPathMap.routeHeavyAggregate.rawValue, ["select_tab": "ExclusiveSpecial"])
        case .APP_STORE_SEARCH_BOOK: /// 门店找书
            routeToURL(SiSYPHEURLPathMap.routeStoreFindBook.rawValue)
        case .APP_MIRROR_STORE: /// 镜像店跳转
//        skipValue: 站点编码
//        subSkipValue: mirrorType-stationType
            let arr = subSkipValue.components(separatedBy: "-")
            if !skipValue.isEmpty && arr.count == 2 {
                if let mirrorTypeStr = arr.first,
                   let stationTypeStr = arr.last,
                   let mirrorType = MirrorType(rawValue: mirrorTypeStr),
                   let stationType = StoreLogoType(rawValue: stationTypeStr)
                {
                    if mirrorType == .winWill {
                        // 问闻书店
                        QLink.linkWinWill(stationCode: skipValue)
                    } else {
                        let storeDetailVC = VSStoreVC()
                        storeDetailVC.stationType = stationType
                        if mirrorType == .travelCustom {
                            // 旅行定制店
                            storeDetailVC.toolBarStyle = .travelCustom
                        } else {
                            // 默认店
                            storeDetailVC.toolBarStyle = .conventional
                        }

                        storeDetailVC.stationCode = skipValue
                        QLink.link(storeDetailVC)
                    }
                }
            }
        case .RANK:
            QLink.link(NewTotalRankListVC())
        case .CATEGORY:
            routeToURL(SiSYPHEURLPathMap.routeAllCategoryToMain.rawValue)
        case .ACTIVITY_LINK, .APP_CONTENT_TOPIC:
            /// 423阅读月活动
            let toolsVC = ActivitiesToolsVC()
            toolsVC.pageType = .activity
            toolsVC.pageFrom = pageName
            toolsVC.activityToolsId = skipValue
            QLink.link(toolsVC)
        case .APP_YEAR_PRODUCT_COLLECTION:
            routeToURL(SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue,
                       ["fatherCode": skipValue, "type": NewTotalRankDetailType.year, "code": subSkipValue])
            case .READING_REVIEW_RESOURCES:
            let pramsList = skipValue.components(separatedBy: "&")
            if pramsList.count == 2 {
                if let reviewId = pramsList.first, let type = pramsList.last?.int {
                    if type == 4 {
                        /// 1-书评,2-书摘,3-视频,4-书单,5-阅读动态,可用值:1,2,3,4,5
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": CommentRefType.bookList.rawValue, "commentSourceFrom": pageName])
                    } else {
                        routeToURL(SiSYPHEURLPathMap.routeReadBookExtract.rawValue, ["categoryId": reviewId, "refType": CommentRefType.readMonth.rawValue, "commentSourceFrom": pageName])
                    }
                }
            }
        case .APP_CULTURAL_CLASSIFY: // 文创分类
            let category = Category.loadCategory(code: skipValue)
            if category.categoryCode.isEmpty {
                category.categoryCode = skipValue
                category.categoryName = name
            }
            routeToURL(URLPathMap.routeSecondLevelGoodsListVC, context: category)
        case .APP_CULTURAL_CREATIVITY: // 文创首页
            routeToURL(SiSYPHEURLPathMap.routeCulturalMuseum.rawValue)
        case .APP_PRESS: // 出版社
            routeToURL(SiSYPHEURLPathMap.routeSearchPressProduct.rawValue, ["searchPressSearchName": skipValue, "searchPressSearchType": subSkipValue])
        case .APP_OFFLINE_ORDER:
            routeToURL(SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue, ["orderNo": skipValue])
        case .APP_THEME_BOOK_SELECTION: // 主题找书
            routeToURL(SiSYPHEURLPathMap.routeMarketThemeBookSearchAnim.rawValue)
        case .APP_HEAVYWEIGHT_RELEASE: // 重磅发售
            let toolsVC = ActivitiesToolsVC()
            toolsVC.pageType = .blockbuster
            QLink.link(toolsVC)
        case .APP_HEAVYWEIGHT_RELEASE_DETAIL: // 重磅发售 消息恢复通知
            let toolsVC = ActivitiesToolsVC.blockbusterDetailVC(skipValue)
            QLink.link(toolsVC)
        case .CHILD_TOPIC_CATEGORY_PAGE: /// 少儿分类
            let childrenFullCategoryVC = ChildrenFullCategoryVC()
            QLink.link(childrenFullCategoryVC)
        case .CHILD_RANK: /// 少儿排行
            routeToURL(SiSYPHEURLPathMap.childrenHallBrandList.rawValue)
        case .APP_ACTIVITY_LIST_PAGE: /// 活动列表
            let activityDetailVC = GoodsActivityDetailVC()
            let activityModel = ProductActivityModel()
            activityModel.activityCode = skipValue
            activityDetailVC.activityModel = activityModel
            QLink.link(activityDetailVC)
        case .APP_MAIN_CARD_DETAILS, .APP_FAMILY_CARD_DETAILS:
            let cardsDetailVC = CardDetailController()
            cardsDetailVC.viewModel.certificateCode = skipValue
            cardsDetailVC.viewModel.accountType = .ACCOUNT_PREPAID_CARD
            QLink.link(cardsDetailVC)
        case .APP_FAMILY_CARD_INVITATION_RECORD:
            let recordVc = CardGiftRecordVC()
            recordVc.certificateCode = skipValue
            QLink.link(recordVc)
        case .APP_MY_CARD_BAG:
            routeToURL(SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue)
        case .APP_ANIME: /// 动漫馆
            routeToURL(SiSYPHEURLPathMap.routeAnimeDetail.rawValue)
        case .APP_ANIME_ACTIVITY_FLOOR_PAGE: /// 动漫馆全部活动
            routeToURL(SiSYPHEURLPathMap.routeAnimeDoings.rawValue)
        case .APP_AGG_PAGE: /// 重磅聚合页
            if skipValue == "goods" {
                routeToURL(URLPathMap.routeHeavyweightAggVC)
            } else if skipValue == "new-book" {
                routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["cardType": SIHomeCardTypeEnum.EXQUISITE_BIG_CARD])
            } else if skipValue == "will-publish" {
                routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["cardType": SIHomeCardTypeEnum.SOON_UP_BIG_CARD])
            } else if skipValue == "exclusive" {
                routeToURL(SiSYPHEURLPathMap.routeHeavyAggregate.rawValue, ["select_tab": "ExclusiveSpecial"])
            } else if skipValue == "high-popularity" {
                routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["selectIndex": 2])
            } else if skipValue == "valuable-collectible" {
                routeToURL(URLPathMap.routeHeavyweightAggVC, context: ["selectIndex": 1])
            } else {
                routeToURL(URLPathMap.routeHeavyweightAggVC)
            }
        case .INTEGRAL_ORDER:
            routeToURL(SiSYPHEURLPathMap.integralOrderDetail.rawValue, ["orderCode": skipValue])
        case .STORE_GOOD_DETAIL:
            guard let stationCode = SIWindowShoppingManager.instance.station?.stationCode else { return }
            let vc = SIWSStronglyGoodsInfoVC()
            vc.spuCode = skipValue
            vc.stationCode = stationCode
            vc.sourcePage = pageName
            vc.sourceComponent = sourceComponent
            QLink.link(vc)
        }
    }
}
