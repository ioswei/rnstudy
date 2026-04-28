//
//  MySaleAfterInputModel.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit
/// 货物状态
enum OrderAfterGoodsStatus: Int {
    case unkown = -1
    case unReceived = 0
    case received = 1
    case lost = 2
    var description: String {
        switch self {
        case .unReceived:
            return "未收到货"
        case .received:
            return "已收到货"
        case .lost:
            return "包裹丢失"
        case .unkown:
            return "请选择"
        }
    }
}
class MySaleAfterInputModel: HandyJSON {
    var images: [Any] = []
    var imgs: String = ""
    var ids: [Int] = []
    var reason: String = ""
    var orderNo: String = ""
    var type: QAfterSalesType = .returned
    var afterRefundTypes:  OrderAfterRefundTypes = .singleRefund
    var goodsStatus: OrderAfterGoodsStatus = .unkown
    var afterGoodsModel: [MyOrderGoodsModel] = [MyOrderGoodsModel]()
    required init() {}
}
