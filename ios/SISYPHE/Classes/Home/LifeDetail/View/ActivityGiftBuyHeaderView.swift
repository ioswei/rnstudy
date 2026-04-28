//
//  ActivityGiftBuyHeaderView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/10/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class ActivityGiftBuyHeaderView: UITableViewHeaderFooterView {
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(16)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    let titleLabel = UILabel.label(.xRegular(14), textColor: .black, text: "")
}
