//
//  ThemeTableCell.swift
//  SISYPHE
//
//  Created by Link on 2022/5/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ThemeTableCell: UITableViewCell {
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "", fontColor: .black)
        label.numberOfLines = 2
    }
    var isChildenCategory: Bool = false
    var isSelectedCell = false {
        didSet{
            if isSelectedCell {
                if self.isChildenCategory {
                    titleLabel.textColor = UIColor(hex: 0x9A5913)
                    backgroundColor = UIColor(hex: 0xFFE8C4)
                } else {
                    titleLabel.textColor = .x046626
                    backgroundColor = .white
                }
            }else{
                titleLabel.textColor = .black
                if self.isChildenCategory {
                    backgroundColor = .white
                } else {
                    backgroundColor = .xF7F7F7
                }
            }
        }
    }
    
    func layoutUI() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
