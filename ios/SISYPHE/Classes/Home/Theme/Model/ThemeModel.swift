//
//  ThemeModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ThemeModel: HandyJSON, Equatable{
    static func == (lhs: ThemeModel, rhs: ThemeModel) -> Bool {
        return lhs.tagCode == rhs.tagCode
    }
    
    /// 包含商品数量
    var amount = 0
    /// 商品封面图片
    var appImgUrl: [String] = []
    /// 标签描述
    var memo = ""
    /// 标签序号
    var sort = 0
    /// 标签编码
    var tagCode = ""
    /// 标签名称
    var tagName = ""
    /// 标签一级分类编码
    var firstCategoryCode = ""
    /// 完整标签名称：一级分类名/二级分类名/标签名
    var fullTagName = ""
    /// 当前用户是否已经订阅j
    var subscribe: Bool = false
    /// 中文路径
    var categoryPath = ""
    
    required init() {}
}

class ThemeDetailModel: GoodsResultModel {
    var adaptedRecommend = AdaptedRecommend()
}

class AdaptedRecommend: HandyJSON {
    /// 按以下优先级依次取值 1、品管推荐2、编辑推荐 3、内容简介 4、作者简介 均没有，则为空")
    var contentType = 1
    /// "简介描述
    var contentDesc = ""
    required init() {}
    
}
