//
//  ChangeAddressModel.swift
//  SISYPHE
//
//  Created by Link on 2023/5/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import UIKit

class ChangeAddressModel: HandyJSON {
    /// 可用收货地址 array
    var availableAddresses: [QAddressModel] = [QAddressModel]()
    /// 不可用收货地址 array
    var unavailableAddresses: [QAddressModel] = [QAddressModel]()
    /// 原订单收货地址
    var originOrderConsigneeInfo: QAddressModel = QAddressModel()

    required init() {}
}

class ChangeCheckModel: HandyJSON {
    /// 上浮金额 number
    var shippingFeeChangeAmount: Double = 0.00
    /// 运费是否上浮 boolean
    var shippingFeeChanged: Bool = false

    required init() {}
}

class ChangeAddressResultModel: HandyJSON {
    /// 是否修改成功 boolean
    var modificationSuccessful: Bool = false
    /// 文案信息 string
    var msg: String = " "

    required init() {}
}
