//
//  PersonalCenterNavigationBar.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

import SnapKit

class PersonalCenterNavigationBar: UIView {

    lazy var messageButton = UIButton().then { (button) in
        button.setImage(R.image.pub_message(), for: .normal)
    }

    lazy var messageCountLabel = UILabel().then { (label) in
        label.backgroundColor = .xE91331
        label.font = .xRegular(12)
        label.textColor = .white
        label.textAlignment = .center
        label.cornerRadius = 8
        label.isHidden = false
    }

    lazy var settingButton = UIButton().then { (button) in
        button.setImage(R.image.personalIconSetting(), for: .normal)
    }

    lazy var backgroundView = UIView().then { (view) in
        view.backgroundColor = .clear
    }

    lazy var shadowView = UIView().then { (view) in
        view.backgroundColor = .clear
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .clear
        self.addSubview(self.backgroundView)
        self.backgroundView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(36 + 14 + 4)
        }

        self.backgroundView.addSubviews([self.shadowView, self.messageButton, self.settingButton, messageCountLabel])
        self.shadowView.snp.makeConstraints { maker in
            maker.left.right.equalToSuperview()
            maker.top.equalTo(4)
            maker.height.equalTo(36)
        }

        self.messageButton.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(28)
            maker.centerY.equalTo(self.shadowView.snp.centerY)
            maker.trailing.equalToSuperview().offset(-16)
        }

        self.settingButton.snp.makeConstraints { (maker) in
            maker.size.bottom.equalTo(self.messageButton)
            maker.right.equalTo(self.messageButton.snp.left).offset(-14)
        }

        self.addSubview(self.messageCountLabel)
        self.messageCountLabel.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(16)
            maker.top.equalTo(self.shadowView)
            maker.left.equalTo(self.messageButton.snp.right).offset(-10).priority(.high)
            maker.trailing.lessThanOrEqualToSuperview().offset(-4)
        }
    }

    func setMessageCount(_ count: Int) {
        if count > 0 {
            self.messageCountLabel.isHidden = false
            let countString = count > 99 ? "99+" : count.string
            self.messageCountLabel.text = countString
            let labelWidth = countString.si.widthForComment(font: .xRegular(12))
            self.messageCountLabel.snp.updateConstraints { (maker) in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
        } else {
            self.messageCountLabel.isHidden = true
        }
    }

}
