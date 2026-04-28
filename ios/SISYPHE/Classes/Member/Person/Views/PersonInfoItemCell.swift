//
//  PersonInfoItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/10.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit

class PersonInfoItemCell: UITableViewCell {

    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
    }

    lazy var describeLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .black
        label.textAlignment = .right
    }

    lazy var arrowImageView = UIImageView(image: R.image.ic_setting_arrow())

    lazy var seperator = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
    }

    var disposeBag = DisposeBag()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    func viewLayout() {
        self.contentView.backgroundColor = .xFAFAFA

        self.contentView.addSubview(self.seperator)
        self.seperator.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.height.equalTo(0.5)
            maker.top.equalToSuperview()
        }

        self.contentView.addSubview(self.arrowImageView)
        self.arrowImageView.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-16)
            maker.width.height.equalTo(15)
            maker.centerY.equalToSuperview()
        }

        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.width.equalTo(56)
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }

        self.contentView.addSubview(self.describeLabel)
        self.describeLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.titleLabel.snp.right).offset(40)
            maker.centerY.equalTo(self.titleLabel)
            maker.right.equalTo(self.arrowImageView.snp.left)
        }
    }
}
