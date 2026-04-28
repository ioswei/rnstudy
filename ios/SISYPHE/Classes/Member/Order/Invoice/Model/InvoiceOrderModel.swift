//
//  InvoiceOrderModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import Foundation

class InvoiceOrderModel: HandyJSON {
    var invoiceCompatibleHandleResultDTO = InvoiceCompatibleHandleResultModel()
    var orderInvoiceDetailV2DTO: InvoiceModel = InvoiceModel() // 发票信息 1.4.8及以后启用
    /// 订单商品信息
    var orderListInfoV2DTO: [MyOrderGoodsModel] = [MyOrderGoodsModel]()
    var orderMainInfoDTO = OrderInfoModel() // 订单详细记录 ,
    /// 商品数量
    var goodsCount = 0

    var orderTime = ""

    func didFinishMapping() {
        var count = 0
        orderListInfoV2DTO.forEach { model in
            count += model.amount
        }
        goodsCount = count

        if orderMainInfoDTO.createTime.count > 0 {
            var timeArray = orderMainInfoDTO.createTime.components(separatedBy: ":")
            timeArray.removeLast()
            orderTime = timeArray.joined(separator: ":")
        }
    }

    required init() {}
}

class InvoiceDetailModel: InvoiceModel {
    /// 发票单据状态 ,可用值:APPLY,NO_OPEN_INVOICE,WAIT_OPEN_INVOICE,PROCESSING_INVOICE,PROCESSED_INVOICE,OPEN_INVOICE_FAIL,CANCEL,WITHDRAW    string
    var invoiceBillStatus = InvoiceInfoDTOListBillStatus.APPLY

    /// 销方税号
    var sellerTaxpayerId = ""

    /// 合计金额 (实际支付的钱-需要交税的钱 )
    var totalAmount = 0.0

    /// 合计税额 (用户需要交多少税的钱)
    var totalTaxAmount = 0.0

    var infoDTOList = [InvoiceInfoDTOListModel]()
    var includeTaxAmount = 0.0 // 价税合计 (用户实际支付的钱（合计金额+合计税额）)

    /// 是否可以取消开票
    var hasCancelInvoice = false

    /// 是否可以换开发票
    var hasReplaceInvoice = false

    /// 存在开票中的负数发票申请单时的提示文案（不为空值就跑马灯展示）
    var hasReadInvoiceIngShowText = ""

    required init() {}
}


class InvoiceInfoDTOListModel: HandyJSON {
    var invoiceCode = "" // 发票代码
    var invoiceFileUrl = "" // 源文件下载地址
    var invoiceImageUrl = "" // 图片预览地址

    /// 发票号码
    var invoiceNum = ""

    /// 发票状态;0-正常 2-待开 3-红冲 6-作废,可用值:NORMAL,STAY_OPEN,RED_INVOICE,CANCEL
    var invoiceStatus = OrderInvoiceStatus.normal

    required init() {}
}

enum InvoiceInfoDTOListBillStatus: String, HandyJSONEnum {
    case APPLY
    case NO_OPEN_INVOICE
    case WAIT_OPEN_INVOICE
    case PROCESSING_INVOICE
    case PROCESSED_INVOICE
    case OPEN_INVOICE_FAIL
    case CANCEL
    case WITHDRAW
}

class InvoiceSearchModel: HandyJSON {
    /// 银行账户 string
    var buyerAccount: String = ""
    /// 企业地址 string
    var buyerAddress: String = ""
    /// 开户银行 string
    var buyerBank: String = ""
    /// 发票抬头 string
    var buyerName: String = ""
    /// 纳税人识别号 string
    var buyerTaxpayerId: String = ""
    /// 企业电话 string
    var buyerTel: String = ""

    required init() {}
}
