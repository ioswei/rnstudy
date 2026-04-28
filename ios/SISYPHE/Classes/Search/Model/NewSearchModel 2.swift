//
//  NewSearchModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation
import HandyJSON

// 底纹词
class ShadingWordModel: HandyJSON {
    /// 底纹词
    var shadingKey = ""
   
    required init() {}
}

// 联想词
class AssociateWordModel: HandyJSON {
    /// 是否被限制，如果被限制，表示当前输入内容包含违禁词
    var restricted = false
    /// 响应结果
    var result: [ConnectWord]?
   
    required init() {}
}

// 联想词子model
class ConnectWord: HandyJSON {
    
    /// 联想词编码，如果是点击词条进行搜索，需要携带当前参数
    var associationKey = ""
    /// 带高亮的联想词
    var associationalTag = ""
    /// 联想词 , 在实际搜索时传递此字段
    var associationalWord = ""
   
    required init() {}
}

// 搜索基本信息
class SearchBaseInfoModel: HandyJSON {
    /// 搜索历史
    var searchHistory: [String]?
    /// 搜索发现
    var discovery: [Discovery]?
   
    required init() {}
}

class Discovery: HandyJSON {
    // 词条
    var discoveryKey = ""
    // 商品组id
    var goodsGroupId = 0
    // 商品id
    var goodsId = 0
    // 商品spu
    var goodsSpu = ""
    // 是否显示热标记
    var hotTag = false
    // 跳转类型,可用值:1-搜索列表,2-应用内商品详情,3-应用内商品组
    var jumpType = ""
    
    required init() {}
}
