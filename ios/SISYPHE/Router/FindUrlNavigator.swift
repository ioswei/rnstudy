//
//  FindUrlNavigator.swift
//  SISYPHE
//
//  Created by awl on 2023/9/26.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUrlRoutes
import UIKit
import Foundation
import URLNavigator
import SiSYPHEUIKit

class FindUrlNavigator: Navigator {
    /// 注册
     static func initialize() {
       
         // MARK: - 文化活动列表
         addNormalPush(url: SiSYPHEURLPathMap.routeFindAllCultural.rawValue) { queryParam, values, context in
             let vc = FindAllCulturalVC()
             if let value = queryParam?["stationCode"] as? String {
                 vc.stationCode = value
             }
             return vc
         }
        
         //MARK: - 文章分类
         addNormalPush(url: SiSYPHEURLPathMap.routeReadArticleCategory.rawValue) { _, _, _ in
             return ArticleBookListCategoryVC()
         }
         
         //MARK: - 文章(书单)发布器
         addNormalHandle(url: SiSYPHEURLPathMap.routeReadArticlePublisher.rawValue) { _, _, _ in
             if !QLink.hasJumpLogin() { return }
             
             //v1.12.0 增加发布管理
             QLoadUserConfiguration.fetchUserBehaviorAuthShield { enabel in
                 if enabel {
                     QToast(message:"当前账号已被禁用发布动态功能")
                     return
                 }
                 let vc =  NewBookListVC()
                 QLink.link(vc)
             }
         }
    }
}
