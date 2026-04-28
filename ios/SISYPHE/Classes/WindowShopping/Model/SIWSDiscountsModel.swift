//
//  SIWSDiscountsModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/23.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SIWSDiscountsCategoryModel: Codable, Equatable {
    
    static func == (lhs: SIWSDiscountsCategoryModel, rhs: SIWSDiscountsCategoryModel) -> Bool {
        return lhs.marketingCategory == rhs.marketingCategory
    }
    /// 活动分类名称    string
    var marketingCategoryName = ""
    
    /// 活动分类
    var marketingCategory: SIWSHomeActivityType = .BOOK
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let marketingCategoryName = try? container.decode(String.self, forKey: .marketingCategoryName) {
            self.marketingCategoryName = marketingCategoryName
        }
        if let marketingCategory = try? container.decode(SIWSHomeActivityType.self, forKey: .marketingCategory) {
            self.marketingCategory = marketingCategory
        }
    }
}

class SIWSDiscountsRechargeModel: Codable {
    
    /// 充值优惠图片
    var imgUrl = ""
    
    init() {}
    
    required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let imgUrl = try? container.decode(String.self, forKey: .imgUrl) {
            self.imgUrl = imgUrl
        }
    }
}

class SIWSDiscountsModel: NSObject {

}

