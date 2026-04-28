//
//  ExclusiveModel.swift
//  SISYPHE
//
//  Created by sy.best on 2022/12/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
enum ExclusiveGoodsCardType: String,HandyJSONEnum {
    case LARGE_CARDS,SMALL_CARDS
}

class ExclusiveBannerModel: HandyJSON, Equatable {
    static func == (lhs: ExclusiveBannerModel, rhs: ExclusiveBannerModel) -> Bool {
        return lhs.bannerImageUrl == rhs.bannerImageUrl &&
        lhs.bannerTitle == rhs.bannerTitle &&
        lhs.skipName == rhs.skipName &&
        lhs.subSkipType == rhs.subSkipType &&
        lhs.linkType == rhs.linkType
    }
    
    var bannerTitle = ""
    var bannerImageUrl = ""
    var skipName = ""
    var skipValue = ""
    var subSkipType = 1
    var subSkipValue = ""
    var linkType: QNewLinkType = .APP_INNER_GOOD_DETAIL
    required init() {}
}

class ExclusiveCategoryModel: HandyJSON {
    var goodsType = ""
    var desc = "全部"
    required init() {}
    func mapping(mapper: HelpingMapper) {
        mapper <<<
            self.goodsType <-- "tagCode"

        mapper <<<
            self.desc <-- "tagName"
    }
}

class ExclusiveGoodsModel: HandyJSON {
    var cardImageUrl = ""
    var showCopy = ""
    var goodsType = ""
    var linkType: QNewLinkType = .APP_INNER_GOOD_DETAIL
    var skipName = ""
    var skipValue = ""
    var subSkipType = 1
    var subSkipValue = ""
    var cardType: ExclusiveGoodsCardType = .SMALL_CARDS
    var goodsLabelInfos: [ExclusiveGoodsLabelModel]?
    var goodsActivityDTOS: [ProductActivityModel]?
    required init() {}
    func didFinishMapping() {
        if let goodsLabelInfos = self.goodsLabelInfos {
            var newActivityDTOS = [ProductActivityModel]()
            goodsLabelInfos.forEach {
                if !$0.labelName.isEmpty {
                    let activityModel = ProductActivityModel()
                    activityModel.description = $0.labelName
                    activityModel.activityType = .CONDITION
                    newActivityDTOS.append(activityModel)
                }
            }
            self.goodsActivityDTOS = newActivityDTOS
        }
    }
}

class ExclusiveGoodsLabelModel: HandyJSON {
    var labelName = ""
    required init() {
        
    }
}

