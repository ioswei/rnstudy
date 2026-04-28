//
//  MyAfterOrderTotolPriceCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderTotolPriceCell: MyAfterOrderTotolPriceBaseCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }
    
    func setModelData(_ dataModel: OrderListDetailModel) {
        var actualTotalRefundAmount: Double
        if dataModel.sysAfterOrderStatus == .sucess {
            actualTotalRefundAmount = dataModel.actualTotalRefundAmount
        } else if  dataModel.sysAfterOrderStatus == .courierReturn ||
                    dataModel.sysAfterOrderStatus == .confirmReturn ||
                    dataModel.sysAfterOrderStatus == .refunding || dataModel.sysAfterOrderStatus == .unreciveWarehouse{
            actualTotalRefundAmount = dataModel.actualProductRefundAmount + dataModel.actualFreightRefundAmount
        } else {
            actualTotalRefundAmount = dataModel.applyProductRefundAmount + dataModel.applyFreightRefundAmount
        }
        
        let totalAmount = actualTotalRefundAmount.priceString
        let attr = NSMutableAttributedString(string: "￥\(totalAmount)")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
    
        self.priceLabel.attributedText = attr
    }

}

