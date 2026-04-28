//
//  PublicURLMap.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import URLNavigator
import Foundation
import SiSYPHEUrlRoutes

import class SensorsAnalyticsSDK.SensorsAnalyticsSDK

struct URLNavigationMap {
    static func initialize() {
        ///注册 所有的路由
        ///公共路由
        PublicUrlNavigator.initialize()
        
        /// 首页相关
        HomeUrlNavigator.initialize()
        
        /// 发现相关
        FindUrlNavigator.initialize()
        
        /// 设置模块
        SettingUrlNavigator.initialize()
        
        /// Member
        MemberUrlNavigator.initialize()
        
        /// 文创
        LifeGoodsUrlNavigator.initialize()
        
        /// 文化活动
        CulturalUrlNavigator.initialize()
        
        /// 用户
        AuthUserUrlNavigator.initialize()
        
        /// 商城
        MallUrlNavigator.initialize()
        
        /// 新规则
        SINewRouterURLMap.initialize()
    }
}

/// 公共路由
class PublicUrlNavigator: Navigator {
    /// 注册
     static func initialize() {
       
         //MARK: - 返回上页
         addNormalHandle(url: URLPathMap.routePop) { _, _, _ in
             print(URLTools.getCurrentViewController() as Any)
         }
         
         //MARK: - 弹出用户隐私协议
         addNormalHandle(url: URLPathMap.routeShowUserProtocolAlert) { queryParam, values, context in
             UserProtocolAlertView.display()
         }
         
         //MARK: - 通用搜索
         addNormalHandle(url: SiSYPHEURLPathMap.routeSearchSearchNew.rawValue) { queryParam, values, context in
             let searchVc = SearchRootVC()
             if let model = SIConversionTool<SISearchRouteInfo>().parseDic(queryParam) {
                 if let shadingWord = model.searchShading {
                     searchVc.shadingWord = shadingWord
                 }
                 if let shadingWordArr = model.shadings {
                     searchVc.shadingWordArr = shadingWordArr
                 }
                 if let fromView = model.sourceFrom {
                     searchVc.fromView = fromView
                 }
                 if let keywords = model.keywords {
                     searchVc.keywords = keywords
                     searchVc.showResultAfterAppear = true
                 }
             }
             let searchRootVC = searchVc.si.addNavigation()
             searchRootVC.modalPresentationStyle = .custom
             searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
             searchRootVC.modalPresentationCapturesStatusBarAppearance = true
             if let currentVC = NSObject.getCurrentVC() {
                 ///当前VC
                 currentVC.present(searchRootVC, animated: true) {
                     searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                 }
             } else {
                 ///根VC
                 guard let rootVC = AppDelegate.instance.window?.rootViewController else { return }
                 rootVC.present(searchRootVC, animated: true) {
                     searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                 }
             }
             
         }
         
         addNormalPush(url: URLPathMap.routeRealNameVC) { queryParams, values, context in
             return RealNameVC()
         }
         
         addNormalPush(url: URLPathMap.routeWebsiteVC) { queryParams, values, context in
             let webVC = QWebVC()
             if let url = queryParams?["url"] as? String {
                 webVC.urlString = url.urlDecoded
             }
             if let title = queryParams?["title"] as? String {
                 webVC.naviTitle = title
             }
             return webVC
         }
    }
    
}

