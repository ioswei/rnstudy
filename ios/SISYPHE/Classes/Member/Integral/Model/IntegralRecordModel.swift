//
//  IntegralRecordModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class IntegralRecordItemModel: HandyJSON {
    /// 数量
    var amount = 0
    /// app前端展示名称
    var appShowName = ""
    /// 券码
//    var couponCode = ""
    /// 执行时间
//    var exeTime = ""
    /// 订单id
    var orderId = 0
    /// sku图片url
    var skuImageUrl = ""
    /// sku编号
    var skuCode = ""
    /// 商品类型
    var productType = ""
    /// ID
    var ruleId = ""
    
    required init() {}
}

class IntegralRecordComboModel: HandyJSON {
    /// 购买数量
    var amount = 0
    /// 套餐编码
    var comboCode = ""
    /// 套餐名称
    var comboName = ""
    /// 套餐定价
    var comboOriginalPrice = ""
    /// 套餐售价
    var comboPrice = ""
    /// 商品图片
    var goodsImage = ""
    /// 套餐ID
    var id = 0
    /// 套餐详情
    var userIntegralOrderDetailDTOList: [IntegralRecordItemModel]?
    /// 商品类型 SKU, PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
    var productType = ""
    /// 积分兑换规则ID
    var ruleId = ""
    
    required init() {}
}

class IntegralRecordModel: HandyJSON {
    /// APP,RETAIL_COFFEE,RETAIL_BOOK,RETAIL_MOBILE,PSBM
    var orderChannel: String = ""
    ///站点编号
    var stationCode: String = ""
    ///站点名称
    var stationName: String = ""
    /// 消耗积分数量
    var consumeIntegralAmount = ""
    /// 创建时间
    var createTime = ""
    /// 订单编号
    var orderCode = ""
    /// 积分订单明细
    var userIntegralOrderDetailDTOList: [IntegralRecordItemModel]?
    /// 套餐信息
    var userIntegralOrderComboInfoList: [IntegralRecordComboModel]?
    /// 商品头图
    var imgUrl = ""
    /// 是否为券商品 --- true：是卷商品（走老逻辑）  false：不是卷商品（实物订单--走新逻辑）
    var isCouponProduct = false
    /// true - 单品， false - 套餐
    var isSingleCombo = false
    /* 订单状态
     WAIT_PAY,            待付款（无按钮）
     WAIT_DELIVER,        待发货（查看物流）
     PART_OF_DELIVER,     部分发货（无按钮）
     WAIT_RECEIVING,      待收货（确认收货，查看物流）
     TRADE_SUCCEED,       交易完成（删除订单，查看物流）
     TRADE_CANCELED,      交易取消（删除订单）
     REFUNDING,           支付退款中（无按钮）
     GIFT_CARD_REFUNDING  礼品卡退款（原型暂无描述）
     */
    var orderStatus = ""
    
    required init() {}
    
    // 积分虚拟商品
    func integralVirtualGoods() -> IntegralGoodsModel {
        let model = IntegralGoodsModel()
        if let combo = self.userIntegralOrderComboInfoList?.first {
            model.productType = combo.productType
            model.productCode = combo.comboCode
            let stateInfo = IntegralGoodsStateInfo()
            stateInfo.ruleId = combo.ruleId.int ?? 0
            model.stateInfoDTO = stateInfo
            model.productName = combo.comboName
        }
        return model
    }
    
    // 积分实物商品
    func integralEntityGoods() -> IntegralGoodsModel {
        let model = IntegralGoodsModel()
        if let combo = self.userIntegralOrderDetailDTOList?.first {
            model.productType = combo.productType
            model.productCode = combo.skuCode
            let stateInfo = IntegralGoodsStateInfo()
            stateInfo.ruleId = combo.ruleId.int ?? 0
            model.stateInfoDTO = stateInfo
            model.productName = combo.appShowName
        }
        return model
    }

}

//MARK: - 兑换袋-兑换记录
class CEIntegralRecordModel: HandyJSON {
    /// 消耗积分数量
    var consumeIntegralAmount: String = ""
    /// 订单编号
    var orderCode: String = ""
    /// 订单状态
    /* 订单状态
     WAIT_PAY,            待付款（无按钮）
     WAIT_DELIVER,        待发货（查看物流）
     PART_OF_DELIVER,     部分发货（无按钮）
     WAIT_RECEIVING,      待收货（确认收货，查看物流）
     TRADE_SUCCEED,       交易完成（删除订单，查看物流）
     TRADE_CANCELED,      交易取消（删除订单）
     REFUNDING,           支付退款中（无按钮）
     GIFT_CARD_REFUNDING  礼品卡退款（原型暂无描述）
     */
    var orderStatus: String = ""
    /// 总共多少个商品
    var skuCount = ""
    /// 商品头图
    var skuImgUrlList = [String]()
    /// 是否为券商品 --- true：是卷商品（走老逻辑）  false：不是卷商品（实物订单--走新逻辑）
    var isCouponProduct = false
    
    required init() {}
}
