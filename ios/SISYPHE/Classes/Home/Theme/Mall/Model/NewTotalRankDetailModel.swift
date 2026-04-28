//
//  NewTotalRankDetailModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import UIKit

enum NewTotalRankDetailType: String, Codable, HandyJSONEnum {
    // 热门
    case nowRank = "REAL"
    case weekRank = "WEEK"
    // 分类
    case category = "CATEGORY"
    // 新书
    case newBook = "NEW"
    // 年度
    case year = "YEAR"
    // 主题
    case subject = "SUBJECT"
    case none = "NONE"

    func fetchH5ShareLink() -> String {
        switch self {
        case .nowRank, .weekRank:
            return "trend"
        case .category:
            return "classify"
        case .newBook:
            return "new"
        case .year:
            return "annual"
        case .subject:
            return "theme"
        default:
            return "none"
        }
    }

    static func fetchTypeWihtH5Type(rankType: String) -> NewTotalRankDetailType {
        if rankType == "trend" {
            return .nowRank
        } else if rankType == "classify" {
            return .category
        } else if rankType == "new" {
            return .newBook
        } else if rankType == "annual" {
            return .year
        } else if rankType == "theme" {
            return .subject
        } else {
            return .none
        }
    }
}

enum RankDetailTimeType: String, Codable {
    case day = "DAY"
    case week = "WEEK"
    case month = "MONTH"

    func showStrig() -> String {
        switch self {
        case .day:
            return "近24小时"
        case .week:
            return "最近一周"
        case .month:
            return "最近一月"
        }
    }
}

class NewTotalRankDetailYearModel: HandyJSON {
    // 编码
    var code = ""
    // 名称
    var name = ""

    required init() {}

    func coverToBaseModel() -> NewTotalRankDetailRankCategoryModel {
        let model = NewTotalRankDetailRankCategoryModel()
        model.code = code
        model.name = name
        return model
    }

    func mapping(mapper: HelpingMapper) {
        mapper <<< code <-- "rankYearSubId"
        mapper <<< name <-- "rankYearSubName"
    }
}

class NewTotalRankDetailRankModel: HandyJSON {
    // 编码
    var code = ""
    // 名称
    var name = ""

    required init() {}

    func coverToBaseModel() -> NewTotalRankDetailRankCategoryModel {
        let model = NewTotalRankDetailRankCategoryModel()
        model.code = code
        model.name = name
        return model
    }

    func mapping(mapper: HelpingMapper) {
        mapper <<< code <-- "value" // 热门关注榜类型枚举值. REAL：实时趋势. WEEK：一周趋势
        mapper <<< name <-- "label" // 热门关注榜类型展示文本：实时趋势. 一周趋势
    }
}

class NewTotalRankDetailCategoryModel: HandyJSON {
    // 编码
    var code = ""
    // 名称
    var name = ""

    required init() {}

    func coverToBaseModel() -> NewTotalRankDetailRankCategoryModel {
        let model = NewTotalRankDetailRankCategoryModel()
        model.code = code
        model.name = name
        return model
    }

    func mapping(mapper: HelpingMapper) {
        mapper <<< code <-- "categoryCode"
        mapper <<< name <-- "categoryName"
    }
}

class NewTotalRankDetailRankCategoryModel: HandyJSON {
    // 编码
    var code = ""
    // 名称
    var name = ""

    required init() {}
}

class NewTotalRankDetailTopModel: HandyJSON {
    // 排行榜描述
    var description = ""
    // 榜单名称
    var name = ""
    // 排行榜商品数
    var top = "100"
    // 年度榜单年份
    var yearRank = ""
    // 年度子榜信息年度榜单
    var yearSubs: [NewTotalRankDetailYearModel] = [NewTotalRankDetailYearModel]()
    // 新品畅销榜
    var categories: [NewTotalRankDetailCategoryModel] = [NewTotalRankDetailCategoryModel]()
    // 热门关注榜单
    var rankTypes: [NewTotalRankDetailRankModel] = [NewTotalRankDetailRankModel]()

    var categorys: [NewTotalRankDetailRankCategoryModel] = [NewTotalRankDetailRankCategoryModel]()

    required init() {}

    func didFinishMapping() {
        if yearSubs.count > 0 {
            for model in yearSubs {
                categorys.append(model.coverToBaseModel())
            }
        }
        if categories.count > 0 {
            for model in categories {
                categorys.append(model.coverToBaseModel())
            }
        }
        if rankTypes.count > 0 {
            for model in rankTypes {
                categorys.append(model.coverToBaseModel())
            }
        }
    }
}
