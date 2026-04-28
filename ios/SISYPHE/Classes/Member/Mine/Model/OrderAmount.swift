//
//  OrderAmount.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import Foundation

class OrderAmount: HandyJSON {

    private static let kOrderAmount = "kOrderAmount"

    class var instance: OrderAmount {
        get {
            let json = QData.cache.string(forKey: kOrderAmount)
            guard let model = OrderAmount.deserialize(from: json) else { return OrderAmount() }
            return model
        }
        set {
            QData.cache.set(string: newValue.toJSONString() ?? "", forKey: kOrderAmount)
        }
    }

    /// 待收货订单数量
    var unReceiptAmount = 0
    /// 未发货订单数量
    var unDeliveryAmount = 0
    /// 售后订单数量
    var afterSaleAmount = 0
    /// 未支付订单数量
    var unPayAmount = 0

    required init() {}
}
