//
//  QReportCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QReportCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        self.selectionStyle = .none
        self.viewLayout()
    }
    required init?(coder: NSCoder) {
        super.init(coder: coder)

    }
    func viewLayout() {
        self.addSubview(titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(24)
        }
    }
    // MARK: Properties
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .center
        label.text = ""
    }
}

