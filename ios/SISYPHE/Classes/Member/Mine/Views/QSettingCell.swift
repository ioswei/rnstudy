//
//  QSettingCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/8/21.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class QSettingCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.backgroundColor = .white

        self.contentView.addSubview(self.iconImageView)
        self.iconImageView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(24)
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
            maker.top.equalToSuperview().offset(19)
            maker.bottom.equalToSuperview().offset(-19)
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(self.iconImageView)
            maker.left.equalTo(self.iconImageView.snp.right).offset(8)
        }

        self.contentView.addSubview(self.arrowImageView)
        self.arrowImageView.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.width.height.equalTo(16)
            maker.centerY.equalToSuperview()
        }

        self.contentView.addSubview(self.dotView)
        self.dotView.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(10)
            maker.right.equalTo(self.arrowImageView.snp.left).offset(-12)
            maker.centerY.equalTo(self.arrowImageView)
        }

        self.contentView.addSubview(self.seperator)
        self.seperator.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(15)
            maker.trailing.equalToSuperview().offset(-15)
            maker.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }
    }

    // MARK: - lazy properties
    lazy var iconImageView = UIImageView()

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    lazy var dotView = UIView().then { (view) in
        view.backgroundColor = .xE91331
        view.cornerRadius = 5
        view.isHidden = true
    }

    lazy var arrowImageView = UIImageView(image: R.image.ic_setting_arrow())

    lazy var seperator = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
    }
}
