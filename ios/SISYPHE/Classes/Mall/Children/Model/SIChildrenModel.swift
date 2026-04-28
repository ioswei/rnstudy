//
//  SIChildrenModel.swift
//  SISYPHE
//
//  Created by blank on 2025/1/7.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

/// 童书馆
class SIChildrenModel: Codable {
    /// 顶部配置
    var topConfig: SIChildrenTopModel?
    /// 分类信息
    var childV2CategoryList: [SIChildrenCategoryListModel] = []
    /// banner
    var bannerList: [SICartoonAdvModel] = []
    /// 瓷片区
    var styleConfigs: [SICartoonAdvModel] = []
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let topConfig = try? container.decode(SIChildrenTopModel.self, forKey: CodingKeys.topConfig) {
            self.topConfig = topConfig
        }
        
        if let childV2CategoryList = try? container.decode([SIChildrenCategoryListModel].self, forKey: CodingKeys.childV2CategoryList) {
            self.childV2CategoryList = childV2CategoryList
        }
        
        if let bannerList = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.bannerList) {
            self.bannerList = bannerList
        }
        
        if let styleConfigs = try? container.decode([SICartoonAdvModel].self, forKey: CodingKeys.styleConfigs) {
            self.styleConfigs = styleConfigs
        }
    }
}

class SIChildrenCategoryListModel: Codable {
    /// 分类编码
    var categoryCode = ""
    ///  分类名称
    var categoryName = ""
    var childList: [SIChildrenCategoryListModel]?
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let categoryCode = try? container.decode(String.self, forKey: CodingKeys.categoryCode) {
            self.categoryCode = categoryCode
        }
        if let categoryName = try? container.decode(String.self, forKey: CodingKeys.categoryName) {
            self.categoryName = categoryName
        }
        if let childList = try? container.decode([SIChildrenCategoryListModel].self, forKey: CodingKeys.childList) {
            self.childList = childList
        }
    }
}

class SIChildrenTopModel: Codable {
    /// 背景颜色
    var backgroundColor = ""
    /// 字体颜色
    var fontColor: Int = 1
    /// 顶部图片URL
    var imgUrl = ""
    
    var fontColorRaw: String {
        return fontColor == 1 ? "#FFFFFF" : "#000000"
    }
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let backgroundColor = try? container.decode(String.self, forKey: CodingKeys.backgroundColor) {
            self.backgroundColor = backgroundColor
        }
        
        if let fontColor = try? container.decode(Int.self, forKey: CodingKeys.fontColor) {
            self.fontColor = fontColor
        }
        
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
    }
    
}

class SIChildListReponse: Codable {
    var pages: Int = 0
    var current: Int = 0
    var total: Int = 0
    var size: Int = 0
    var hasNextPage: Bool = false
    var hasPreviousPage: Bool = false
    var records: [SIChildListItemModel]?
    
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let pages = try? container.decode(Int.self, forKey: CodingKeys.pages) {
            self.pages = pages
        }
        
        if let current = try? container.decode(Int.self, forKey: CodingKeys.current) {
            self.current = current
        }
        
        if let total = try? container.decode(Int.self, forKey: CodingKeys.total) {
            self.total = total
        }
        
        if let size = try? container.decode(Int.self, forKey: CodingKeys.size) {
            self.size = size
        }
        
        if let hasNextPage = try? container.decode(Bool.self, forKey: CodingKeys.hasNextPage) {
            self.hasNextPage = hasNextPage
        }
        
        if let hasPreviousPage = try? container.decode(Bool.self, forKey: CodingKeys.hasPreviousPage) {
            self.hasPreviousPage = hasPreviousPage
        }
        
        if let records = try? container.decode([SIChildListItemModel].self, forKey: CodingKeys.records) {
            self.records = records
        }
        
    }
    
}

/// 童书馆卡片列表
class SIChildListItemModel: Codable {
    
    var appDetailFirstImage = ""
    var appImage = ""
    var hasVideo: Bool = false
    var recommendInfo = ""
    var price = 0.0
    var spuType = 0
    var spuCode = ""
    var marketingTagList: [String]?
    var title = ""
    var presale = false
    init() {}
    public required init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        if let appImage = try? container.decode(String.self, forKey: CodingKeys.appImage) {
            self.appImage = appImage
        }
        
        if let appDetailFirstImage = try? container.decode(String.self, forKey: CodingKeys.appDetailFirstImage) {
            self.appDetailFirstImage = appDetailFirstImage
        }
        
        if let hasVideo = try? container.decode(Bool.self, forKey: CodingKeys.hasVideo) {
            self.hasVideo = hasVideo
        }
        
        if let recommendInfo = try? container.decode(String.self, forKey: CodingKeys.recommendInfo) {
            self.recommendInfo = recommendInfo
        }
        
        if let price = try? container.decode(Double.self, forKey: CodingKeys.price) {
            self.price = price
        }
        
        if let spuType = try? container.decode(Int.self, forKey: CodingKeys.spuType) {
            self.spuType = spuType
        }
        
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        
        if let marketingTagList = try? container.decode([String].self, forKey: CodingKeys.marketingTagList) {
            self.marketingTagList = marketingTagList
        }
        
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        
        if let presale = try? container.decode(Bool.self, forKey: CodingKeys.presale) {
            self.presale = presale
        }
    }
    
}
