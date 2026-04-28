//
//  MyAfterOrderOfflineListTopCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyAfterOrderOfflineNoCell: MyAfterOrdeNoBaseCell {
    
    var model: MyAfterOrderOfflineModel =  MyAfterOrderOfflineModel() {
        didSet {
            self.saleAfterLabel.text = "售后单号：\(model.afterSaleOrderCode)"
            self.saleTypeLabel.text = model.afterSaleTypeMark
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
    }
    
}
