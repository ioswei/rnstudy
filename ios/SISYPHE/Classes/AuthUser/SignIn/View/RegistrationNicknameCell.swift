//
//  RegistrationNicknameCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/2.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import RxCocoa
import class RxSwift.DisposeBag
import SnapKit
import SwifterSwift
import Then
import UIKit

class RegistrationNicknameCell: UITableViewCell {
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "昵称"
    }

    let textField = UITextField().then { textField in
        textField.tintColor = .x046626
        textField.font = .xRegular(14)
        textField.setPlaceHolderTextColor(.x7A7A7A)
        textField.placeholder = "请输入您的昵称"
        textField.text = SiSYPHEAuth.userModel?.nickName
    }

    let icon = UIImageView(image: R.image.registrationNicknameEdit())
    let separator = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.backgroundColor = .clear
        self.contentView.addSubviews([self.titleLabel, self.textField, self.icon, self.separator])
        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20)
            make.centerY.equalToSuperview()
            make.width.equalTo(28)
        }
        self.icon.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-31)
            make.centerY.equalToSuperview()
            make.width.height.equalTo(16)
        }
        self.separator.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(20)
            make.trailing.equalToSuperview().offset(-20)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        self.textField.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(20)
            make.right.equalTo(self.icon.snp.left).offset(-20)
            make.top.bottom.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
