//
//  StoreCitySectionHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class StoreCitySectionHeaderView: UITableViewHeaderFooterView {

    static let height: CGFloat = 36

    let background = UIView()
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xLight(14)
        label.textColor = .x999999
    }

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        background.backgroundColor = .xF7F7F7
        self.contentView.addSubview(background)
        background.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
