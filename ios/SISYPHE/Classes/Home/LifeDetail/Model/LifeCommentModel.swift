//
//  LifeCommentModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/4/21.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import protocol HandyJSON.HandyJSON

/// 没有评论时cell的默认高度
private let kNoCommentHeight: CGFloat = 100

class LifeCommentModel: HandyJSON {
    var list = [CommentListModel]()
    var total = 0
    var totalStr: String {
        return total < 1000 ? "\(total)" : "999+"
    }

    var cellHeight: CGFloat = kNoCommentHeight

    required init() {
    }
}

class GoodsCommentModel: HandyJSON {
    var list = [ReviewExcerptListModel]()
    var total = 0
    var totalStr: String {
        return total < 1000 ? "\(total)" : "999+"
    }

    required init() {
    }
}

/// 保障文案
class LifeGuardModel: HandyJSON {
    var title = "" // 标题
    var content = "" // 内容
    var spuCode = "" // 文案对应商品SPU
    var support = true // 是否支持
    required init() {
    }
}

///
class LifeNearStoreModel: HandyJSON {
    var addressDetail = ""
    var blatitude = 0.0
    var blongitude = 0.0
    var distance = 0.0 //   直线距离 单位公里
    var glatitude = 0.0
    var glongitude = 0.0
    /// 显示名字
    var showName = ""
    var stock: Bool = false
    var wlatitude = 0.0
    var wlongitude = 0.0
    /// 站点编码
    var stationCode = ""
    func conversionStoreModel() -> StoreInfoModel {
        let infoModel = StoreInfoModel()
        infoModel.blatitude = blatitude
        infoModel.blongitude = blongitude
        infoModel.glatitude = glatitude
        infoModel.glongitude = glongitude
        infoModel.wlatitude = wlatitude
        infoModel.wlongitude = wlongitude
        infoModel.showName = showName
        infoModel.addressDetail = addressDetail
        return infoModel
    }

    required init() {
    }
}
