//
//  IntegralAfterOrderModel.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

class IntegralAfterOrderModel: HandyJSON {
    /// 实际运费退款金额 number
    var actualFreightRefundAmount: Double = 0.00
    /// 实际商品退款金额 number
    var actualProductRefundAmount: Double = 0.00
    /// 实际退回总积分 number
    var actualRefundIntegralAmount: Double = 0.00
    /// 申请退回总积分
    var applyRefundIntegralAmount: Double = 0.00
    /// 实际总退款金额（含运费） number
    var actualTotalRefundAmount: Double = 0.00
    /// 售后单编号 string
    var afterSaleOrderCode: String = ""
    /// 申请运费退款金额 number
    var applyFreightRefundAmount: Double = 0.00
    /// 申请的商品退款金额 number
    var applyProductRefundAmount: Double = 0.00
    /// 取消原因 string
    var cancelReason: String = ""
    /// 创建时间 string
    var createTime: String = ""
    /// 售后单详情 array
    var detailList: [IntegralAfterDetailListModel] = [IntegralAfterDetailListModel]()
    /// 积分到期时间（积分售后单使用） string
    var expireTime: String = ""
    /// 售后失败原因 string
    var failReason: String = ""
    /// 售后订单状态 1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消;9:撤单处理中;10:售后取消中;11:售后撤回;12:待仓库收货;15:待换货审核; 16:待换货寄回; 17:待仓库发货;18:已部分发货;19:待用户收货 integer
    var orderStatus: Int = 0
    /// 订单状态描述 string
    var orderStatusMark: String = ""
    /// 订单状态文案 string
    var orderStatusShowMark: String = ""
    /// 原订单编号 string
    var sourceOrderCode: String = ""
    /// 本地使用
    var isOpen: Bool = false
    required init() {}
}

class IntegralAfterDetailListModel: HandyJSON {
    /// 预计申请退回积分
    var applyRefundIntegralAmount: Double = 0.00
    /// 实际商品退款金额 number
    var actualRefundAmount: Double = 0.00
    /// 实际退回积分 number
    var actualRefundIntegralAmount: Double = 0.00
    /// 售后数量 integer
    var afterSaleAmount: Int = 0
    /// 售后状态 0无售后 1售后中 2已退款 integer
    var afterState: Int = 0
    /// 数量 integer
    var amount: Int = 0
    /// app展示商品名字 string
    var appShowName: String = ""
    /// 前端展示名称 string
    var appSkuName: String = ""
    /// 申请的商品退款金额 number
    var applyRefundAmount: Double = 0.00
    /// 发货数量 integer
    var deliverAmount: Int = 0
    /// 优惠金额 number
    var discountAmount: Double = 0.00
    /// 查询限制  0-正常  1-被限制 integer
    var openSearch: Int = 0
    /// 订单明细id integer
    var orderDetailId: Int = 0
    /// 订单id integer
    var orderId: Int = 0
    /// 原价 number
    var originalPrice: Double = 0.00
    /// 特殊优惠金额 number
    var peculiarDiscountAmount: Double = 0.00
    /// 预售时间 string
    var presellTime: String = ""
    /// 售价 number
    var price: Double = 0.00
    /// 出版社 string
    var publisher: String = ""
    /// sku关键属性 string
    var skuAttribute: String = ""
    /// sku编号 string
    var skuCode: String = ""
    /// sku图片url string
    var skuImageUrl: String = ""
    /// sku名称 string
    var skuName: String = ""
    /// sku类型 1图书 3文创 integer
    var skuType: Int = 0
    ///  string
    var spuCode: String = ""
    ///  string
    var spuName: String = ""
    /// 是否只送不卖 0否 1是 integer
    var unSale: Int = 0

    required init() {}
}
