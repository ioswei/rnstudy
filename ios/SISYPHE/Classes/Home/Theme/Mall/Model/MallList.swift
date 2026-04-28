//
//  MallList.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/5/12.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
//  西西弗榜单

import protocol HandyJSON.HandyJSON
import Foundation

class MallList: HandyJSON {
    
    /// 背景色
    var color = ""
    /// 描述
    var describe = ""
    /// 是否默认配置：0.品类榜单；1.默认配置
    var isDefault = 0
    /// 榜单编码：品类榜单使用，分类编码
    var rankCode = ""
    /// 榜单名称
    var rankName = ""
    /// 榜单描述
    var rankDescribe = ""
    var rankDesc = ""
    /// 排序序号
    var sort = 0
    /// 是否为文创榜
    var isBr = false
    
    /// 榜单类型,可用值:REAL,WEEK,NEW,CATEGORY,SUBJECT,YEAR
    var rankType:NewTotalRankDetailType = .none
    
    /// 榜单商品列表
    var goodsList = [GoodsResultModel]()
    
    required init() {}
}
