//
//  MemberURLMap.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/25.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import Foundation
import SiSYPHEUrlRoutes

/// Member
class MemberUrlNavigator: Navigator {
    
    /// 注册
     static func initialize() {
         
         //MARK: - 我的点赞/评论
         addNormalPush(url: SiSYPHEURLPathMap.routeLikeAndCommentMineVC.rawValue) { queryParam, values, context in
             //埋点
             if QLink.hasJumpLogin() {
                 let vc = SCLikeCommentMeVC()
                 if let typeRaw = queryParam?["setCurrentItemIndex"] as? Int, let setCurrentItemIndex = SCLCMeManagerType.init(rawValue: typeRaw) {
                     vc.type = setCurrentItemIndex
                 }
                 return vc
             }
             return nil
         }
         
         //MARK: - 联系客服
         addNormalHandle(url: SiSYPHEURLPathMap.routeContactCustomerService.rawValue) { _, _, _ in
             if QLink.hasJumpLogin() {
                 SobotKit.openChat()
             }
             Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterCustomer.rawValue)
         }
         
         //MARK: - 我的收藏
         addNormalPush(url: SiSYPHEURLPathMap.routeUserMyFavoritesList.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 let viewController = QMineCollectionManagerVC()
                 viewController.userCode = queryParam?["userCode"] as? String ?? ""
                 viewController.index = queryParam?["index"] as? Int ?? 0
                 return viewController
             }
             return nil
         }
         
         //MARK: - 我的文化活动 - 需要登录
         addNormalHandle(url: SiSYPHEURLPathMap.routeMyActitiveVC.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(MyApplyActivityListVC())
             }
         }
         
         //MARK: - 我的勋章 - 需要登录
         addNormalHandle(url: SiSYPHEURLPathMap.routeUserUserMedal.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(AwardVC())
             }
         }
         
         //MARK: - 会员码
         addNormalHandle(url: SiSYPHEURLPathMap.routeUserUserCode.rawValue) { queryParam, values, context in
             MemberCodeViewModel.instance.refreshMemberCode()
             if QLink.hasJumpLogin() {
                 QLink.link(MemberCodeVC())
             }
         }
         
         //MARK: - 我的订单
         addNormalPush(url: SiSYPHEURLPathMap.routeMyOrderListVC.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 let orderManagerController = MyOrderManagerVC()
                 orderManagerController.index = queryParam?["position"] as? Int ?? 0
                 if queryParam?["position"] as? Int ?? 0 == 0 {
                     //统计上报
                     Tracker.track(event: SysAnalyticsNewAccountEventName.clickAccountCenterOrderStatus.rawValue, properties: ["sisypheOrderStatus": "全部"])
                 }
                 return orderManagerController
             }
             return nil
         }
         
         //MARK: - 购物车
         addNormalHandle(url: URLPathMap.routeOrderShoppingCart) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(CartVC())
             }
         }
         
         //MARK: - 我的券包/优惠券
         addNormalHandle(url: SiSYPHEURLPathMap.routeUserCouponList.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(QCouponManagerVC())
             }
         }
         
         
         //MARK: - 浏览历史
         addNormalHandle(url: SiSYPHEURLPathMap.routeScanHistoryVC.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(BrowseGoodsHistoryVC())
             }
         }
         
         //MARK: - 我的卡包
         addNormalHandle(url: SiSYPHEURLPathMap.routeMyCardPackageVC.rawValue) { queryParam, values, context in
             SCViewModel.instance.showMyCardPackage(queryParam?["showAddCard"] as? Bool ?? false)
         }
         
         //MARK: - 我的积分
         addNormalHandle(url: SiSYPHEURLPathMap.routeMyIntergralVC.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 QLink.link(IntegralMallVC())
             }
             Tracker.track(event: SysAnalyticsUpdateEventName.xxfme_integral.rawValue)
         }
         
         //MARK: - 我的积分明细记录
         addNormalPush(url: SiSYPHEURLPathMap.routeMyIntergralDetailVC.rawValue) { queryParam, values, context in
             if QLink.hasJumpLogin() {
                 let detailVc = IntegralDetailVC()
                 return detailVc
             }
             return nil
         }
         
         //MARK: - 批量采购
         addNormalPush(url: SiSYPHEURLPathMap.routeBulkPurchaseUrl.rawValue) { queryParam, values, context in
             let toolsVC = SIWebviewToolVC()
             toolsVC.url = QWebUrl.bulkPurchaseUrl
             return toolsVC
         }
         
         //MARK: - 去兑换优惠券
         addNormalPush(url: SiSYPHEURLPathMap.routeUserExchangeCoupon.rawValue) { queryParam, values, context in
             return CouponChangeVC()
         }
         
         //MARK: - 赠送优惠券
         addNormalPush(url: SiSYPHEURLPathMap.routeUserCouponGive.rawValue) { queryParam, values, context in
             return CouponGiftChooseVC()
         }
         
         //MARK: - 优惠券转增记录
         addNormalHandle(url: URLPathMap.routeCouponGiftRecordVC) { queryParam, values, context in
             QLink.link(CouponGiftRecordVC())
         }
         
    }
    
}

