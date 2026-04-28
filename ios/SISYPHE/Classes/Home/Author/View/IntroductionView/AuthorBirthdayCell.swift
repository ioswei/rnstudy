//
//  AuthorBirthdayCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class AuthorBirthdayCell: BaseCell {
  
    override func viewLayout() {
        self.contentView.backgroundColor = .clear
        self.contentView.addSubview(self.birthdayLabel)
        self.birthdayLabel.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.top.equalTo(2)
            maker.height.equalTo(20)
            maker.bottom.equalToSuperview()
        }
    }

    override var model: Any? {
        didSet {
            if let birthday = self.model as? String {
                self.birthdayLabel.text = birthday
            }
        }
    }

    lazy var birthdayLabel: UILabel = {
        let birthdayLabel = UILabel()
        birthdayLabel.font = .sRegular(12)
        birthdayLabel.textColor = .white
        birthdayLabel.textAlignment = .left
        birthdayLabel.lineBreakMode = .byTruncatingTail

        return birthdayLabel
    }()
}


