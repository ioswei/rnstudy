//
//  SettingURLMap.swift
//  SISYPHE
//
//  Created by sy.best on 2023/9/21.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import SiSYPHEUrlRoutes
import Foundation


/// 公共路由
class SettingUrlNavigator: Navigator {
    /// 注册
     static func initialize() {
       
         // MARK: - 去给好评
         addNormalHandle(url: SiSYPHEURLPathMap.routeStoreRating.rawValue) { _, _, _ in
             QAppReview.request()
         }
         
         // MARK: - 个人信息
         addNormalPush(url: SiSYPHEURLPathMap.routeQPersonVC.rawValue) { _, _, _ in
             if !SiSYPHEAuth.isSignIn {
                 QLink.linkLogin(from: NSObject.getCurrentVC())
                 return nil
             }
             return QPersonVC()
         }
         
         // MARK: - 收货地址
         addNormalPush(url: SiSYPHEURLPathMap.routeQAddressListVC.rawValue) { _, _, _ in
             if !SiSYPHEAuth.isSignIn {
                 QLink.linkLogin(from: NSObject.getCurrentVC())
                 return nil
             }
             return QAddressListVC()
         }
         
         // MARK: - 帮助与反馈
         addNormalPush(url: SiSYPHEURLPathMap.routeQHelpFeadBackVC.rawValue) { _, _, _ in
             return QHelpFeadBackVC()
         }
         
         // MARK: - 关于我们
         addNormalPush(url: SiSYPHEURLPathMap.routeQAboutVC.rawValue) { _, _, _ in
             return QAboutVC()
         }
         
         // MARK: - 消息通知
         addNormalPush(url: SiSYPHEURLPathMap.routeMessageCenterVC.rawValue) { _, _, _ in
             if !SiSYPHEAuth.isSignIn {
                 QLink.linkLogin(from: NSObject.getCurrentVC())
                 return nil
             }
             return MessageCenterController()
         }
         
         
    }
    
}
