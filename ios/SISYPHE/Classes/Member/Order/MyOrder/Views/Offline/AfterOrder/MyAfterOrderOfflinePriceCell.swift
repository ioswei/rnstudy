//
//  MyAfterOrderOfflinePriceCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderOfflinePriceCell: MyAfterOrderTotolPriceBaseCell {

    var model: MyAfterOrderOfflineModel =  MyAfterOrderOfflineModel() {
        didSet {
            let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", model.actualProductRefundAmount))")
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length-1))
            self.priceLabel.attributedText = attr
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }

}
