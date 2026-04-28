//
//  ChoseAddressCell.swift
//  SISYPHE
//
//  Created by Link on 2023/5/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ChoseAddressCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        setupUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setupUI() {
        contentView.addSubviews([titleLabel, choseButton])
        choseButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(18)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(choseButton.snp.right).offset(14)
            make.centerY.equalToSuperview()
            make.top.equalTo(12)
            make.height.equalTo(22)
            make.right.equalTo(-16)
        }
    }

    lazy var choseButton = UIButton().then { button in
        button.isUserInteractionEnabled = false
        button.setImage(R.image.ic_selected_n(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "浙江省杭州市拱墅区祥福街道德胜新13-01栋…", fontColor: .x7A7A7A)
    }
}
