//
//  RankHotEumeModel.swift
//  SISYPHE
//
//  Created by Link on 2023/3/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import protocol HandyJSON.HandyJSONEnum
import UIKit

class RankHotEumeModel: HandyJSON, Equatable {
    static func == (lhs: RankHotEumeModel, rhs: RankHotEumeModel) -> Bool {
        return lhs.code == rhs.code && lhs.goodsList == rhs.goodsList
    }

    var code: NewTotalRankDetailType = .none
    var label = ""
    /// 商品列表
    var goodsList = [GoodsResultModel]()

    required init() {}
}

class RankNewBookModel: HandyJSON, Equatable {
    static func == (lhs: RankNewBookModel, rhs: RankNewBookModel) -> Bool {
        return lhs.categoryCode == rhs.categoryCode && lhs.goodsList == rhs.goodsList
    }

    var categoryCode = ""
    var categoryName = ""
    var isBr = false // 是否是文创
    /// 商品列表
    var goodsList = [GoodsResultModel]()

    required init() {}
}

/// 主题分类
class RankThemeBookModel: HandyJSON, Equatable {
    static func == (lhs: RankThemeBookModel, rhs: RankThemeBookModel) -> Bool {
        return lhs.subjectCode == rhs.subjectCode && lhs.goodsList == rhs.goodsList
    }

    var subjectCode = ""
    var subjectName = ""
    /// 商品列表
    var goodsList = [GoodsResultModel]()

    required init() {}
}
