//
//  CulturalURLMap.swift
//  SISYPHE
//
//  Created by sy.best on 2024/1/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import SiSYPHEUrlRoutes
import Foundation

/// 文化活动
class CulturalUrlNavigator: Navigator {
    /// 注册
    static func initialize() {
        
        ///文化活动 活动回顾 图片列表VC
        addNormalPush(url: URLPathMap.routeCulReviewPhotosVC) { queryParam, values, context in
            let culPhotoVC = CulReivewPhotosVC()
            culPhotoVC.photoReviewInfos = context as? [PhotoReviewInfosModel] ?? [PhotoReviewInfosModel]()
            return culPhotoVC
        }
        
        addNormalPush(url: SiSYPHEURLPathMap.culturalActivityDetail.rawValue) { queryParam, values, context in
            guard let id = queryParam?["activityId"] as? String ?? (queryParam?["activityId"] as? Int)?.string else {
                return nil
            }
            let culDetailVC = CulturalActivityDetailVC()
            culDetailVC.activityId = id
            return culDetailVC
        }
        
    }
}
