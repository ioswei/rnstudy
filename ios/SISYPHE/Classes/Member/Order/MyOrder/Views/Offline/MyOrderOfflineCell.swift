//
//  MyOrderOfflineCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class MyOrderOfflineCell: MyOrderOfflineBaseCell {

    // MARK: - lazy setUpUI

    override func setUpUI() {
        super.setUpUI()
        contentView.addSubviews([mealCodeLabel])       

        mealCodeLabel.snp.makeConstraints { make in
            make.centerY.equalTo(orderNoButton.snp.centerY)
            make.left.equalTo(tagLabel.snp.left)
        }
    }

    // MARK: - Func

    override func showData(data: MyOrderOfflineModel) {
        super.showData(data: data)
        let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", self.model.tradeAmount))")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length - 1))
        priceLabel.attributedText = attr

        mealCodeLabel.text = "取餐码：\(model.coffeeFetchNumber)"
        mealCodeLabel.isHidden = model.coffeeFetchNumber.isEmpty ? true : false
        
    }
    
    // MARK: - lazy properties
    
    /// 取餐码
    private lazy var mealCodeLabel: UILabel = {
        let label = UILabel()
        label.text = "取餐码：43"
        label.textColor = .black
        label.font = .xSemibold(16)
        return label
    }()
}
