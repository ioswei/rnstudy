//
//  ElectronicTicketGoodsHeaderCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ElectronicTicketGoodsHeaderCell: UITableViewCell {
    private let titleArray = ["商品", "单价", "数量", "优惠", "应收"]
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        setUpUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state 4
    }

    
    private func setUpUI() {
        var lastLabel = UILabel()
        titleArray.forEach { title in
            let label = UILabel()
            label.text = title
            label.textColor = .black
            label.font = .sBold14
            contentView.addSubview(label)
            label.snp.makeConstraints { make in
                if title == "商品" {
                    make.left.equalTo(contentView).offset(24)
                } else if title == "单价" {
                    make.left.equalTo(contentView).offset(64.fit)
                } else if title == "数量" {
                    make.left.equalTo(contentView).offset(132.fit)
                } else if title == "优惠" {
                    make.left.equalTo(contentView).offset(206.fit)
                } else {
                    make.left.equalTo(lastLabel.snp.right)
                    if title == "应收" {
                        label.textAlignment = .right
                        make.right.equalTo(contentView).offset(-24)
                    } else {
                        label.textAlignment = .center
                    }
                }
                make.top.equalTo(contentView).offset(2)
                make.bottom.equalTo(contentView).offset(-2)
            }
            lastLabel = label
        }
    }

}
