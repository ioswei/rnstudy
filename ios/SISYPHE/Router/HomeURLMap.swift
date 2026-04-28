//
//  HomeURLMap.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes
import UIKit
import URLNavigator
import HandyJSON
import class HandyJSON.JSONDeserializer
import SiSYPHEBase

/// 公共路由
class HomeUrlNavigator: Navigator {
    /// 注册
    static func initialize() {
        // MARK: - 弹出扫一扫
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeScanScanBook.rawValue) { queryParams, _, _ in
            var stationCode: String?
            if let value = queryParams?["stationCode"] as? String {
                stationCode = value
            }
            QLink.linkTakeSweepVC(stationCode)
        }
        
        // MARK: - 扫一扫无法识别的结果 显示页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeScanScanNonSpecifiedType.rawValue) { queryParams, _, _ in
            SSOtherResultViewController(url: queryParams?["url"] as? String ?? "")
        }
        
        // MARK: - 扫一扫 补充书本信息
        
        addNormalPush(url: SiSYPHEURLPathMap.routeScanScanAddBookInfo.rawValue) { queryParams, _, _ in
            SSSuppleBooksViewController(inputText: queryParams?["scanISBN"] as? String ?? "")
        }
        
        // MARK: - 扫一扫 添加补充信息成功提示页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeScanScanAddBookInfoSuccess.rawValue) { _, _, _ in
            SSSBSucessViewController()
        }
        
        // MARK: - 新版西西弗阅历
        
        addNormalPush(url: URLPathMap.routeCherishCalendarVC) { queryParams, _, context in
            
            let calendarVC = NCherishCalendarVC()
            
            /// 是否要求阅历版本
            var ccType = NCCalendarType.norm
            if context == nil {
                ccType = UserConfigurationData.instance.calendarType
            } else {
                // 处理获取类型
                if let type = context as? String {
                    /// 传入了类型
                    ccType = NCCalendarType(rawValue: type) ?? .norm
                }
            }
            
            if let query = queryParams, query.keys.contains("date") {
                // 日期
                let dateFormatter = DateFormatter()
                dateFormatter.dateFormat = "yyyy-MM-dd"
                if let date = dateFormatter.date(from: query["date"] as? String ?? "") {
                    calendarVC.selectDate = date
                } else {}
            }
            
            if let sweep = queryParams?["sweep"] as? String, let glag = sweep.bool {
                // 扫码
                calendarVC.isSweep = glag
            }
            
            if let fromType = queryParams?["fromType"] as? Int {
                // 来源
                calendarVC.fromType = NCCalendarFromType(rawValue: fromType) ?? NCCalendarFromType.none
            }
            
            if let refId = queryParams?["refId"] as? String {
                // 评论ID
                calendarVC.refId = refId
            }
            
            calendarVC.calendarType = ccType
            calendarVC.segmentView.currentType = ccType
            /// 导航栏阅历小红点 时间存储
            QData.cache.set(date: QSign.shared.getSystemTime(), forKey: QKeys.indexNavCalendarRedPoint.rawValue)
            /// 更新导航栏小红点
            QNotification.post(name: QNotificationKey.navCalendarRedPointKey.name, object: nil)
            return calendarVC
        }
        
        // MARK: - 阅历龙字成就页面
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadCalendarDragonWordAchievement.rawValue) { _, _, _ in
            CalendarPlayVC()
        }
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadRalendarAchievement.rawValue) { queryParams, _, _ in
            if QLink.hasJumpLogin() {
                let playVC = SISnakeCalendarPlayVC()
                if let sign = queryParams?["sign"] as? Bool {
                    playVC.isGetSign = sign
                }
                return playVC
            }
            return nil
        }
        
        // MARK: - 龙字点亮记录
        addNormalPush(url: SiSYPHEURLPathMap.routeCalendarDragonRecord.rawValue) { queryParams, _, _ in
            return CalendarPlayDragonLightVC()
        }
        
        // MARK: - 新书 - 首页
        
        addNormalPush(url: URLPathMap.routeNewBookVC) { _, _, _ in
            SSNewGoodsRootVC()
        }
        
        // MARK: - 榜单 - 首页
        
        addNormalPush(url: URLPathMap.routeSiSYPHEList) { _, _, _ in
            NewTotalRankListVC()
        }
        
        // MARK: - 主题选书
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeMarketThemeBookSearchAnim.rawValue) { queryParams, _, _ in
            let indexVc = NewIndexThemeVC()
            QLink.link(indexVc)
            if let index = queryParams?["themeBookOrigin"] as? Int, index == 1 {
                /// 打开我的订阅
                indexVc.showMyBookingTheme()
            }
        }
        
        // MARK: - 商城-类目列表页
        
        addNormalPush(url: URLPathMap.routeSecondLevelGoodsListVC) { _, _, context in
            if let category = context as? Category {
                let secondLevelGoodsListVC = SecondLevelGoodsListVC()
                secondLevelGoodsListVC.category = category
                return secondLevelGoodsListVC
            }
            return nil
        }
        
        addNormalPush(url: SiSYPHEURLPathMap.routeSecondLevelGoodsListVC.rawValue) { queryParams, _, _ in
            guard let queryParams = queryParams,
                  let categoryCodes = (queryParams["categoryCodes"] as? String)?.split(separator: ",").map(String.init),
                  let categoryCode = categoryCodes.last,
                  let levelString = queryParams["level"] as? String,
                  let level = Int(levelString),
                  let categoryName = queryParams["categoryName"] as? String else { return nil }
            let category = Category()
            category.level = level
            category.categoryCodes = categoryCodes
            category.categoryName = categoryName
            category.categoryCode = categoryCode
            let secondLevelGoodsListVC = SecondLevelGoodsListVC()
            secondLevelGoodsListVC.category = category
            return secondLevelGoodsListVC
        }
        
        // MARK: - 商城-新品速递
        
        addNormalPush(url: URLPathMap.routeSSNewGoodsRootVC) { _, _, _ in
            SSNewGoodsRootVC()
        }
        
        // MARK: - 新版西西弗阅历 领取记录
        
        addNormalPush(url: URLPathMap.routeNewCherishCalendarClaimRecordVC) { _, _, _ in
            NCCalendarClaimRecordVC()
        }
        
        // MARK: - 首页-重磅聚合
        
        addNormalPush(url: URLPathMap.routeHeavyweightAggVC) { _, _, context in
            let vc = SIHeavyweightAggVC()
            guard let context = context, let data = context as? [String: Any] else { return vc }
            if let selectIndex = data["selectIndex"] as? Int {
                vc.selectIndex = selectIndex
            }
            if let cardType = data["cardType"] {
                vc.cardType = cardType as? SIHomeCardTypeEnum ?? .EXQUISITE_BIG_CARD
            }
            return vc
        }
        
        // MARK: - 首页-重磅聚合 - 重磅日历弹窗
        
        addNormalHandle(url: URLPathMap.routeHeavyWeightAggCalendarAlert) { queryParams, _, context in
            let alertView = SIHWCalendarAlertView()
            if let item = context as? (SIHWCalendarAlertDelegate, String) {
                alertView.delegate = item.0
                alertView.setupCurrentDate(item.1, queryParams?["id"] as? Int)
            }
            NSObject.getCurrentVC()?.view.addSubview(alertView)
            alertView.snp.makeConstraints { make in
                make.edges.equalTo(UIEdgeInsets(horizontal: 0, vertical: 0))
            }
            alertView.show()
        }
    }
}
