//
//  ThemeTableSubCell.swift
//  SISYPHE
//
//  Created by Link on 2022/5/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ThemeTableSubCell: UITableViewCell {

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "", fontColor: .x333333)
    }
    
    lazy var pointView = UIView().then { view in
        view.backgroundColor = .x046626
        view.cornerRadius = 2
    }
    var isChildenCategory: Bool = false
    var isSelectedCell = false {
        didSet{
            pointView.isHidden = !isSelectedCell
            if isSelectedCell {
                if self.isChildenCategory {
                    titleLabel.textColor = UIColor(hex: 0x9A5913)
                    pointView.backgroundColor = UIColor(hex: 0x9A5913)
                    backgroundColor = UIColor(hex: 0xFFE8C4)
                    titleLabel.font = .xRegular(12)
                } else {
                    titleLabel.textColor = .x046626
                    pointView.backgroundColor = .x046626
                    backgroundColor = .white
                    titleLabel.font = .xMedium(14)
                }
                
            }else{
                if self.isChildenCategory {
                    backgroundColor = .white
                    titleLabel.font = .xRegular(12)
                } else {
                    backgroundColor = .xF7F7F7
                    titleLabel.font = .xRegular(14)
                }
                titleLabel.textColor = .x333333
                
            }
        }
    }
    
    func layoutUI() {
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.top.bottom.equalToSuperview()
            make.left.equalToSuperview().offset(16)
        }
        
        contentView.addSubview(pointView)
        pointView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(4)
            make.centerY.equalTo(titleLabel)
            make.width.height.equalTo(4)
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .white
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
