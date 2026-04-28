//
//  SettingSectionHeaderView.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class SettingSectionHeaderView: UITableViewHeaderFooterView {

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
    }

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.backgroundColor = .xFAFAFA
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
//            maker.left.top.equalTo(16)
            maker.left.equalTo(16)
            maker.centerY.equalToSuperview()
        }
    }

}
