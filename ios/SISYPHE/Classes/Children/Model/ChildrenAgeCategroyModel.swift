//
//  ChildrenAgeCategroyModel.swift
//  SISYPHE
//
//  Created by sy.best on 2022/11/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

class ChildrenAgeCategroyModel: HandyJSON {
    ///  ====全部分类
    /// 年龄标签code
    var ageTagCode = ""
    /// 年龄标签名称
    var ageTagName = ""
    
    ///  ====向前阅读
    /// 年龄标签code
    var tagCode = ""
    /// 年龄标签名称
    var tagName = ""
    
    func didFinishMapping() {
        if tagCode.count > 0 {
            ageTagCode = tagCode
        }
        if tagName.count > 0 {
            ageTagName = tagName
        }
    }
    
    required init() {}
}

class ChildrenCategoryModel: HandyJSON, Codable, Equatable {
    static func == (lhs: ChildrenCategoryModel, rhs: ChildrenCategoryModel) -> Bool {
        return (lhs.categoryCode == rhs.categoryCode && lhs.categoryName == rhs.categoryName)
    }
    required init() {}
    /// 分类编码
    var categoryCode = ""
    /// 分类名称
    var categoryName = ""
    var tagCode = ""
    var tagName = ""
    var childList: [ChildrenCategoryModel] = [ChildrenCategoryModel]()
    var isChildenCategory: Bool = true
    func didFinishMapping() {
        if self.categoryCode.isEmpty {
            self.categoryCode = self.tagCode
            self.categoryName = self.tagName
        }
    }
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.childList <-- "tags"
    }
}
