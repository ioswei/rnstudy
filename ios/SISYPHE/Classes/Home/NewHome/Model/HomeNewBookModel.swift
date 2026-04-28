//
//  HomeNewBookModel.swift
//  SISYPHE
//
//  Created by blank on 2023/12/8.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class RxRelay.BehaviorRelay

import UIKit

// MARK: - 重点新书

class HomeNewBookModel: HandyJSON , Equatable {
    static func == (lhs: HomeNewBookModel, rhs: HomeNewBookModel) -> Bool {
        return lhs.appImgUrl == rhs.appImgUrl && lhs.appShowName == rhs.appShowName && lhs.spuCode == rhs.spuCode && lhs.spuName == rhs.spuName
    }
    /// 商品封面图 string
    var appImgUrl: String = ""
    /// 前端展示名 string
    var appShowName: String = ""
    /// 作者适配 array
    var authorAdapter: [AuthorModel] = [AuthorModel]()
    /// 一级前台类目名称 string
    var firstFrontCategoryName: String = ""
    /// 二级前台类目名称 string
    var secondFrontCategoryName: String = ""
    /// 出版社名 string
    var pressName: String = ""
    /// 出版时间 string
    var pressPublishDate: String = ""
    /// 图书策划公司（出版品牌） string
    var publishCompany: String = ""
    /// 小编推荐 string
    var recommendContent: String = ""
    /// spu编码 string
    var spuCode: String = ""
    /// 商品名称 string
    var spuName: String = ""
    /// spuType integer
    var spuType: Int = 0
    /// 三级前台类目名称 string
    var thirdFrontCategoryName: String = ""
    /// 标签名称
    var subjectTagNameList: [String] = []
    /// 今日更新
    var updatedToday: Bool = false
    var authorDisplayText: String = ""
    /// 是否打开推荐信息
    var isOpen = false
    /// 文字颜色(1-白色, 2-黑色)
    var textColor: Int = 1
    var cardColor = ""

    func didFinishMapping() {
        if appShowName.isEmpty {
            appShowName = spuName
        }

        let part1 = AuthorModel.joinedAuthorNamePart1(at: authorAdapter)
        let part2 = AuthorModel.joinedAuthorNamePart2(at: authorAdapter)

        authorDisplayText.append(part1)
        if authorDisplayText.isEmpty {
            authorDisplayText.append(part2)
        } else {
            if !part2.isEmpty {
                authorDisplayText.append(" | " + part2)
            }
        }
    }

    required init() {}
}

// MARK: - 新书楼层分类

class HomeNewBookCategoryModel: HandyJSON, Equatable {
    static func == (lhs: HomeNewBookCategoryModel, rhs: HomeNewBookCategoryModel) -> Bool {
        return lhs.id == rhs.id && lhs.name == rhs.name
    }

    /// 品类id integer
    var id: String = ""
    /// 品类名称 string
    var name: String = ""
    var loadGoodsData = false
    var goodsInfos: [HomeNewBookModel] = [HomeNewBookModel]()
//    var goodsInfoRelay = BehaviorRelay<[HomeNewBookCategoryInfoModel]>(value: [HomeNewBookCategoryInfoModel]())
    required init() {}
}

//// MARK: - 新书楼层分类商品详情信息商品
//
// class HomeNewBookCategoryInfoModel: HandyJSON {
//    /// 商品封面图 string
//    var appImgUrl: String = ""
//    /// 前端展示名 string
//    var appShowName: String = ""
//    /// 作者适配 array
//    var authorAdapter: [AuthorModel] = [AuthorModel]()
//    /// 一级前台类目名称 string
//    var firstFrontCategoryName: String = ""
//    /// 出版社名 string
//    var pressName: String = ""
//    /// 出版时间 string
//    var pressPublishDate: String = ""
//    /// 图书策划公司（出版品牌） string
//    var publishCompany: String = ""
//    /// 小编推荐 string
//    var recommendContent: String = ""
//    /// spu编码 string
//    var spuCode: String = ""
//    /// 商品名称 string
//    var spuName: String = ""
//    /// spuType integer
//    var spuType: Int = 0
//    /// 主题标签 array
//    var subjectTagList: [String] = [String]()
//    /// 三级前台类目名称 string
//    var thirdFrontCategoryName: String = ""
//    /// 标签名称
//    var subjectTagNameList: [String] = []
//    required init() {}
// }
