//
//  IntegralGoodsDetailCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SnapKit
import SwifterSwift
import Then


class IntegralGoodsDetailCell: UITableViewCell {
    
    let descriptionLabel = UILabel().then { label in
        label.font = .xLight(13)
        label.textColor = .black
        label.numberOfLines = 0
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        
        self.contentView.addSubview(descriptionLabel)
        self.descriptionLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-16)
            make.top.bottom.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ model: IntegralGoodsModel) {
        self.descriptionLabel.text = model.desc
        descriptionLabel.si.lineHeight(21)
    }

}
