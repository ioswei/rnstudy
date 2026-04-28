//
//  OfflineAfterDetailModel.swift
//  SISYPHE
//
//  Created by Link on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

enum OfflineAfterOrderType: String, HandyJSONEnum {
    case REFUND
    case RETURN_GOODS
    case EXCHANGE
    case WITHDRAW
    case REFUND_INTERCEPT_GOODS
}

class OfflineAfterModel: HandyJSON {
    required init() {}
    ///实际商品退款金额
    var actualProductRefundAmount:Double = 0
    ///售后单号
    var afterSaleOrderCode = ""
    ///售后类型,可用值:REFUND,RETURN_GOODS,EXCHANGE,WITHDRAW,REFUND_INTERCEPT_GOODS
    var afterSaleType = ""
    ///售后类型标识
    var afterSaleTypeMark = ""
    ///申请时间(售后创建时间)
    var createTime = ""
    ///售后订单内商品列表
    var goodsList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 订单内附加商品信息列表
    var additionalList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    /// 订单内储值卡信息列表
    var askCardList: [OfflineCardModel] = [OfflineCardModel]()
    /// 订单内赠品信息列表
    var giftList: [OfflineGoodsModel] = [OfflineGoodsModel]()
//    /// 订单内商品列表
//    var goodsList: [OfflineGoodsModel] = [OfflineGoodsModel]()
    ///售后成功(已退款)订单状态标识 - 固定为已退款
    var orderStatusSuccessMark = ""
    ///售后成功(已退款)订单状态展示文案
    var orderStatusSuccessShowMark = ""
    ///退款方式列表
    var returnPayInfoList: [OfflinePayInfoModel] = [OfflinePayInfoModel]()
    ///原订单下单时间
    var sourceCreateTime = ""
    ///原订单编号
    var sourceOrderCode = ""
    ///消费门店(原下单站点名称)
    var sourceStationName = ""
    
    /// 是否是储值卡
    var isCard = false
    
    func didFinishMapping() {
        isCard = !askCardList.isEmpty
    }
}
