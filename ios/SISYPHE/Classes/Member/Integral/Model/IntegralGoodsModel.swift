//
//  IntegralGoodsModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/10/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation
import UIKit
import SiSYPHEBase

class IntegralGoodsCategory: HandyJSON {
    required init() {}
    var categoryName = ""
    var showingOrder = ""
    var categoryCode = ""
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.categoryCode <-- "id"
    }
}

class IntegralGoodsDetail: HandyJSON {
    
    required init() {}
    var description = ""
    var imgUrl = ""
    var skuCode = ""
}

enum ShelfStatus: String, HandyJSONEnum {
    case NO_UP, UP, DOWN, CANCEL
}

class IntegralGoodsStateInfo: HandyJSON {
    ///限制类型,默认未限制，0 未限制，1 限制日，2 限制周，3 限制月，4 限制年,可用值:NO_LIMIT,LIMIT_DAY,LIMIT_WEEK,LIMIT_MONTH,LIMIT_YEAR
    var limitDateType:  String = ""
    ///限制时间值，如果 xx 天/周/月/年
    var limitDateValue: String = ""
    
    var isLimit = false
    var isSellOut = false
    var needValue = ""
    ///需要积分 显示
    var needValueStr = ""
    var ruleId = 0
    var shelfStatus: ShelfStatus = .UP
    
    ///限制条件内，用户剩余兑换次数，剩余兑换次数
    var userLeftAmount = 0
    var userTotal = 0

    ///用户已经兑换次数
    var userUseAmount = 0
    
    lazy var display: IntegralGoodsStateDisplay = {
        var display = IntegralGoodsStateDisplay()
        if self.shelfStatus == .DOWN {
            display.title = "该商品已下架"
            display.description = "该商品已下架"
        } else {
            if self.isSellOut {
                display.title = "已抢光"
                display.description = "暂无库存"
            } else {
                if !self.isLimit {
                    display.title = ""
                } else {
                    if self.userLeftAmount > 0 {
                        display.title = ""
                    } else {
                        display.title = "已兑换"
                    }
                }
            }
        }
        return display
    }()

    func didFinishMapping() {
     
        needValueStr = needValue.contains(".") ? String(format: "%.2f积分", needValue.double() ?? 0) : "\(needValue)积分"
        
    }
    required init() {}
}

struct IntegralGoodsStateDisplay {
    var title = ""
    var color = UIColor.x046626
    var description = ""
}

/**
 "data": {
     "page": {
       "records": [],
       "total": 0,
       "pages": 0,
       "size": 10,
       "current": 1,
       "hasNextPage": false,
       "hasPreviousPage": false
     },
     "userIntegralAmountStatistics": {
       "totalAmount": 9999,
       "validAmount": 9999,
       "waitAmount": 0,
       "willDueAmount": 0,
       "willDueDate": "2024-08-31"
     }
   },
 */
class IntegralDataViewModel: HandyJSON {
    var page = IntegralPageModel()
    var userIntegralAmountStatistics = IntegralUserAmountModel()
    required init() {}
}

class IntegralPageModel: SModel {
    
    var records = [IntegralGoodsModel]()
}

///兑换袋商品列表信息
class IntegralGoodsModel: HandyJSON {
    
    var detailDTOs: [IntegralGoodsDetail]?
    var productCode = ""
    var productImgList: [String]?
    var productName = ""
    var productType = ""
    var stateInfoDTO: IntegralGoodsStateInfo?
    ///兑换袋里的数量
    var number = 1
    ///兑换袋里是否选中
    var selected = true
    
    // 1.7.4新加----
    /// 商品详情图
    var productDetailImages = [String]()
    /// 商品描述
    var desc = ""
    /// 是否为券商品 ---  true：是卷商品  false：不是卷商品
    var isCouponProduct = false
    /// 地址信息 - 不是后台传的，是前端自己组装，因为兑换实物商品需要地址
    var addressInfo = QAddressModel()
    
    ///辅助信息
    var tooltipMsg = ""
    
    ///限制交易
    var isTied = false
    
    required init() {}
    
    /// 应用 记录选中状态
    func didFinishMapping() {
        ///记录中的选中状态
        if stateInfoDTO?.isSellOut ?? false || stateInfoDTO?.shelfStatus != .UP {
            ///禁买状态
            isTied = true
            selected = false
            QData.creditsiCache.set(value: false, forKey: productCode)
        } else {
            isTied = false
            let recordSelected = QData.creditsiCache.bool(forKey: productCode)
            selected = recordSelected
            
            ///如果没有记录，默认全选
            let recordAllSelected = QData.creditsiCache.string(forKey: QKeys.creditsSelectedRecord.rawValue)
            if recordAllSelected.isEmpty || recordAllSelected == "true" {
                ///第一次进入默认全选
                //////当前默认全部选中
                selected = true
                QData.creditsiCache.set(value: true, forKey: productCode)
            }
            
            
        }
        
    }
}

//用户积分统计信息
class IntegralUserAmountModel: HandyJSON {
    
    ///总积分（当前有效积分+待生效积分
    var totalAmount = ""
    
    ///当前有效积分
    var validAmount = "0"
    
    ///待生效积分
    var waitAmount = ""
    
    ///本月到期积分
    var willDueAmount = ""
    
    ///本月到期时间
    var willDueDate = ""
    
    required init() {}
    
}
