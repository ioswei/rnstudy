//
//  QCommtentMoreCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QCommtentMoreCell: UITableViewCell {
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
        self.addSubview(iconImageView)
        self.addSubview(titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(64)
            maker.right.equalTo(-16)
        }
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.right.equalTo(titleLabel.snp.left).offset(-18)
            maker.centerY.equalTo(titleLabel.snp.centerY)
            maker.width.height.equalTo(20)
        }
    }
    // MARK: Properties
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .left
        label.text = ""
    }

    lazy var iconImageView = UIImageView().then { (imageView) in
        imageView.contentMode = .scaleAspectFit
        imageView.isUserInteractionEnabled = true
    }
}

