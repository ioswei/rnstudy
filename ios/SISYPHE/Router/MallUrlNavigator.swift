//
//  MallUrlNavigator.swift
//  SISYPHE
//
//  Created by sy.best on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import URLNavigator
import SiSYPHEUrlRoutes
import SiSYPHEBase

class MallUrlNavigator: Navigator {
    /// 注册
     static func initialize() {
         
         // MARK: - 搜索
         addNormalHandle(url: URLPathMap.routeStadiumSearchVC) { queryParam, values, context in
             Tracker.track(event: QBuryPoint.CCStorePageSearchBoxClick, properties: nil)
             let searchVc = ChildrenSearchRootVC()
             searchVc.searchSourceType = .cartoon
             searchVc.shadingWord = queryParam?["searchString"] as? String ?? ""
             searchVc.shadingWordArr = context as? [ShadingWordModel] ?? [ShadingWordModel]()
             searchVc.fromView = queryParam?["from"] as? String ?? ""
             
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
    }
}
